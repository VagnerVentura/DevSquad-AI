package com.devsquad.backend.runtime;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

@Component
public class AgentRuntimeClient {

    private static final int MAX_RESPONSE_BYTES = 4096;

    private final RestClient client;
    private final JsonMapper jsonMapper;

    public AgentRuntimeClient(
            @Value("${agent-runtime.base-url}") String baseUrl,
            @Value("${agent-runtime.connect-timeout-ms}") int connectTimeoutMs,
            @Value("${agent-runtime.read-timeout-ms}") int readTimeoutMs,
            JsonMapper jsonMapper
    ) {
        URI uri = URI.create(baseUrl);
        if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                || uri.getHost() == null || uri.getUserInfo() != null
                || uri.getQuery() != null || uri.getFragment() != null
                || !(uri.getPath().isEmpty() || "/".equals(uri.getPath()))
                || uri.getPort() > 65535) {
            throw new IllegalArgumentException("Invalid Agent Runtime base URL");
        }
        if (connectTimeoutMs <= 0 || readTimeoutMs <= 0) {
            throw new IllegalArgumentException("Agent Runtime timeouts must be positive");
        }

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(HttpURLConnection connection, String httpMethod) throws IOException {
                super.prepareConnection(connection, httpMethod);
                connection.setInstanceFollowRedirects(false);
                connection.setUseCaches(false);
            }
        };
        factory.setConnectTimeout(connectTimeoutMs);
        factory.setReadTimeout(readTimeoutMs);
        this.client = RestClient.builder().baseUrl(uri.toString()).requestFactory(factory).build();
        this.jsonMapper = jsonMapper;
    }

    public RuntimeHealth health(String correlationId) {
        try {
            return client.get()
                    .uri("/health")
                    .header("X-Correlation-Id", correlationId)
                    .exchange((request, response) -> readHealthResponse(response));
        } catch (ResourceAccessException ex) {
            throw new AgentRuntimeException(isTimeout(ex)
                    ? AgentRuntimeException.Reason.TIMEOUT : AgentRuntimeException.Reason.UNAVAILABLE);
        } catch (RestClientException ex) {
            throw new AgentRuntimeException(AgentRuntimeException.Reason.INVALID_RESPONSE);
        }
    }

    private RuntimeHealth readHealthResponse(ClientHttpResponse response) throws IOException {
        // Close before Spring's response cleanup can drain an untrusted stream.
        try (InputStream responseBody = response.getBody()) {
            if (response.getStatusCode().is4xxClientError()) {
                throw new AgentRuntimeException(AgentRuntimeException.Reason.REJECTED);
            }
            if (response.getStatusCode().is5xxServerError()) {
                throw new AgentRuntimeException(AgentRuntimeException.Reason.UNAVAILABLE);
            }
            if (response.getStatusCode().value() != 200) {
                throw new AgentRuntimeException(AgentRuntimeException.Reason.INVALID_RESPONSE);
            }
            MediaType contentType;
            try {
                contentType = response.getHeaders().getContentType();
            } catch (InvalidMediaTypeException ex) {
                throw new AgentRuntimeException(AgentRuntimeException.Reason.INVALID_RESPONSE);
            }
            if (contentType == null || !MediaType.APPLICATION_JSON.isCompatibleWith(contentType)) {
                throw new AgentRuntimeException(AgentRuntimeException.Reason.INVALID_RESPONSE);
            }
            byte[] body = responseBody.readNBytes(MAX_RESPONSE_BYTES + 1);
            if (body.length == 0 || body.length > MAX_RESPONSE_BYTES) {
                throw new AgentRuntimeException(AgentRuntimeException.Reason.INVALID_RESPONSE);
            }
            try {
                RuntimeHealth health = jsonMapper.readerFor(RuntimeHealth.class)
                        .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                        .readValue(body);
                if (health == null || !"UP".equals(health.status())) {
                    throw new AgentRuntimeException(AgentRuntimeException.Reason.INVALID_RESPONSE);
                }
                return health;
            } catch (JacksonException ex) {
                throw new AgentRuntimeException(AgentRuntimeException.Reason.INVALID_RESPONSE);
            }
        }
    }

    private static boolean isTimeout(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof SocketTimeoutException || cause instanceof HttpTimeoutException) {
                return true;
            }
        }
        return false;
    }

    public record RuntimeHealth(String status) {
    }
}
