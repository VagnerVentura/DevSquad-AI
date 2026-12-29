package com.devsquad.backend.runtime;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AgentRuntimeHealthController {

    private static final Logger log = LoggerFactory.getLogger(AgentRuntimeHealthController.class);
    private final AgentRuntimeClient client;

    public AgentRuntimeHealthController(AgentRuntimeClient client) {
        this.client = client;
    }

    @GetMapping("/api/v1/runtime/health")
    public ResponseEntity<?> health(
            @RequestHeader(value = "X-Correlation-Id", required = false) String suppliedCorrelationId
    ) {
        String correlationId;
        try {
            correlationId = suppliedCorrelationId == null
                    ? UUID.randomUUID().toString()
                    : UUID.fromString(suppliedCorrelationId).toString();
            if (suppliedCorrelationId != null && !correlationId.equalsIgnoreCase(suppliedCorrelationId)) {
                throw new IllegalArgumentException("Invalid correlation ID");
            }
        } catch (IllegalArgumentException ex) {
            String generatedId = UUID.randomUUID().toString();
            return error(HttpStatus.BAD_REQUEST, "INVALID_CORRELATION_ID", false, generatedId);
        }

        try {
            AgentRuntimeClient.RuntimeHealth health = client.health(correlationId);
            return ResponseEntity.ok().header("X-Correlation-Id", correlationId).body(health);
        } catch (AgentRuntimeException ex) {
            log.warn("Agent Runtime health check failed: reason={}, correlationId={}", ex.reason(), correlationId);
            boolean timeout = ex.reason() == AgentRuntimeException.Reason.TIMEOUT;
            return error(timeout ? HttpStatus.GATEWAY_TIMEOUT : HttpStatus.BAD_GATEWAY,
                    "AGENT_RUNTIME_" + ex.reason().name(),
                    timeout || ex.reason() == AgentRuntimeException.Reason.UNAVAILABLE, correlationId);
        }
    }

    private ResponseEntity<ErrorResponse> error(
            HttpStatus status, String code, boolean retryable, String correlationId
    ) {
        String message = status == HttpStatus.BAD_REQUEST
                ? "Invalid correlation ID" : "Agent Runtime health check failed";
        return ResponseEntity.status(status)
                .header("X-Correlation-Id", correlationId)
                .body(new ErrorResponse(code, message, retryable, correlationId));
    }

    public record ErrorResponse(String code, String message, boolean retryable, String correlationId) {
    }
}
