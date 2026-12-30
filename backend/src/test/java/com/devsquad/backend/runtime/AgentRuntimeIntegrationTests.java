package com.devsquad.backend.runtime;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AgentRuntimeIntegrationTests {

    private HttpServer server;
    private MockMvc mvc;
    private final AtomicReference<HttpHandler> handler = new AtomicReference<>();
    private final AtomicReference<String> receivedCorrelationId = new AtomicReference<>();
    private final AtomicInteger calls = new AtomicInteger();

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/health", exchange -> {
            calls.incrementAndGet();
            receivedCorrelationId.set(exchange.getRequestHeaders().getFirst("X-Correlation-Id"));
            handler.get().handle(exchange);
        });
        server.start();
        AgentRuntimeClient client = new AgentRuntimeClient(
                "http://127.0.0.1:" + server.getAddress().getPort(),
                1000, 250, JsonMapper.builder().build());
        mvc = MockMvcBuilders.standaloneSetup(new AgentRuntimeHealthController(client)).build();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void forwardsHealthAndCorrelationId() throws Exception {
        handler.set(exchange -> reply(exchange, 200, "application/json", "{\"status\":\"UP\"}"));
        String correlationId = UUID.randomUUID().toString();

        mvc.perform(get("/api/v1/runtime/health").header("X-Correlation-Id", correlationId))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Correlation-Id", correlationId))
                .andExpect(jsonPath("$.status").value("UP"));

        assertThat(receivedCorrelationId.get()).isEqualTo(correlationId);
    }

    @Test
    void generatesCorrelationIdWhenAbsent() throws Exception {
        handler.set(exchange -> reply(exchange, 200, "application/json", "{\"status\":\"UP\"}"));
        String correlationId = mvc.perform(get("/api/v1/runtime/health"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getHeader("X-Correlation-Id");

        assertThat(UUID.fromString(correlationId).toString()).isEqualTo(correlationId);
        assertThat(receivedCorrelationId.get()).isEqualTo(correlationId);
    }

    @Test
    void rejectsInvalidCorrelationIdWithoutCallingRuntime() throws Exception {
        mvc.perform(get("/api/v1/runtime/health").header("X-Correlation-Id", "not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_CORRELATION_ID"))
                .andExpect(jsonPath("$.retryable").value(false));

        assertThat(calls.get()).isZero();
    }

    @Test
    void reportsUpstreamServerErrorWithoutLeakingResponse() throws Exception {
        handler.set(exchange -> reply(exchange, 500, "text/plain", "internal details"));
        String correlationId = UUID.randomUUID().toString();
        mvc.perform(get("/api/v1/runtime/health").header("X-Correlation-Id", correlationId))
                .andExpect(status().isBadGateway())
                .andExpect(header().string("X-Correlation-Id", correlationId))
                .andExpect(jsonPath("$.code").value("AGENT_RUNTIME_UNAVAILABLE"))
                .andExpect(jsonPath("$.message").value("Agent Runtime health check failed"))
                .andExpect(jsonPath("$.correlationId").value(correlationId))
                .andExpect(jsonPath("$.retryable").value(true));
    }

    @Test
    void doesNotRetryRejectedRequest() throws Exception {
        handler.set(exchange -> reply(exchange, 401, "text/plain", "unauthorized"));
        mvc.perform(get("/api/v1/runtime/health"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.code").value("AGENT_RUNTIME_REJECTED"))
                .andExpect(jsonPath("$.retryable").value(false));
    }

    @Test
    void rejectsMalformedOrOversizedResponses() throws Exception {
        for (String body : new String[]{
                "{", "{\"status\":\"DOWN\"}", "{\"status\":\"UP\"} {}", "x".repeat(4097)
        }) {
            handler.set(exchange -> reply(exchange, 200, "application/json", body));
            mvc.perform(get("/api/v1/runtime/health"))
                    .andExpect(status().isBadGateway())
                    .andExpect(jsonPath("$.code").value("AGENT_RUNTIME_INVALID_RESPONSE"))
                    .andExpect(jsonPath("$.retryable").value(false));
        }
    }

    @Test
    void rejectsUnexpectedContentType() throws Exception {
        handler.set(exchange -> reply(exchange, 200, "text/plain", "{\"status\":\"UP\"}"));
        mvc.perform(get("/api/v1/runtime/health"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.code").value("AGENT_RUNTIME_INVALID_RESPONSE"));
    }

    @ParameterizedTest
    @CsvSource({
            "200, application/json, AGENT_RUNTIME_INVALID_RESPONSE, true",
            "200, application/json, AGENT_RUNTIME_INVALID_RESPONSE, false",
            "200, text/plain, AGENT_RUNTIME_INVALID_RESPONSE, true",
            "302, application/json, AGENT_RUNTIME_INVALID_RESPONSE, true",
            "401, text/plain, AGENT_RUNTIME_REJECTED, true",
            "500, text/plain, AGENT_RUNTIME_UNAVAILABLE, true"
    })
    void doesNotDrainRejectedStreamingResponse(
            int upstreamStatus, String contentType, String errorCode, boolean chunked)
            throws Exception {
        handler.set(exchange -> {
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(upstreamStatus, chunked ? 0 : 1_000_000_000L);
            try (var output = exchange.getResponseBody()) {
                output.write("x".repeat(4097).getBytes(StandardCharsets.UTF_8));
                output.flush();
                long end = System.nanoTime() + Duration.ofSeconds(3).toNanos();
                while (System.nanoTime() < end) {
                    Thread.sleep(40);
                    output.write('x');
                    output.flush();
                }
            } catch (IOException ex) {
                // The client is expected to close the streaming response.
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            } finally {
                exchange.close();
            }
        });

        long start = System.nanoTime();
        mvc.perform(get("/api/v1/runtime/health"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.code").value(errorCode));
        assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofMillis(1500));
    }

    @Test
    void doesNotFollowRedirects() throws Exception {
        AtomicInteger redirectTargetCalls = new AtomicInteger();
        server.createContext("/other", exchange -> {
            redirectTargetCalls.incrementAndGet();
            reply(exchange, 200, "application/json", "{\"status\":\"UP\"}");
        });
        handler.set(exchange -> {
            exchange.getResponseHeaders().set("Location",
                    "http://127.0.0.1:" + server.getAddress().getPort() + "/other");
            exchange.sendResponseHeaders(302, -1);
            exchange.close();
        });

        mvc.perform(get("/api/v1/runtime/health"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.code").value("AGENT_RUNTIME_INVALID_RESPONSE"));
        assertThat(redirectTargetCalls.get()).isZero();
    }

    @Test
    void reportsReadTimeout() throws Exception {
        handler.set(exchange -> {
            try {
                Thread.sleep(1000);
                reply(exchange, 200, "application/json", "{\"status\":\"UP\"}");
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        });
        mvc.perform(get("/api/v1/runtime/health"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.code").value("AGENT_RUNTIME_TIMEOUT"))
                .andExpect(jsonPath("$.retryable").value(true));
    }

    @Test
    void reportsTimeoutWhileReadingBody() throws Exception {
        handler.set(exchange -> {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, 15);
            try {
                Thread.sleep(1000);
                exchange.getResponseBody().write("{\"status\":\"UP\"}".getBytes(StandardCharsets.UTF_8));
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            } finally {
                exchange.close();
            }
        });
        mvc.perform(get("/api/v1/runtime/health"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.code").value("AGENT_RUNTIME_TIMEOUT"));
    }

    @Test
    void reportsConnectionFailure() throws Exception {
        server.stop(0);
        mvc.perform(get("/api/v1/runtime/health"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.code").value("AGENT_RUNTIME_UNAVAILABLE"));
    }

    @Test
    void rejectsUnsafeConfiguration() {
        JsonMapper mapper = JsonMapper.builder().build();
        assertThatThrownBy(() -> new AgentRuntimeClient("http://user:pass@localhost", 1, 1, mapper))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AgentRuntimeClient("file:///tmp", 1, 1, mapper))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AgentRuntimeClient("http://localhost", 0, 1, mapper))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static void reply(HttpExchange exchange, int statusCode, String contentType, String text)
            throws IOException {
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(statusCode, body.length);
        try (var output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
