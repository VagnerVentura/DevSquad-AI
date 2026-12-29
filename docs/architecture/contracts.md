# Contratos de comunicação

**Primeira integração:** Backend Java → Agent Runtime Python via HTTP/REST.

Os contratos de execução abaixo são conceituais e serão convertidos em schemas
validados e testes de contrato na implementação. O health check descrito ao
final já possui integração mínima implementada.

## Iniciar execução

`POST /api/v1/agent-runs`

Request ilustrativo:

```json
{
  "executionId": "uuid",
  "projectId": "uuid",
  "requirement": {
    "title": "Adicionar endpoint de consulta",
    "description": "Como usuário, quero consultar...",
    "acceptanceCriteria": [
      "Retornar HTTP 200 para entrada válida",
      "Retornar erro padronizado para entrada inválida"
    ]
  },
  "context": {
    "repository": "https://github.com/org/repo",
    "branch": "feature/example"
  },
  "policy": {
    "maxIterations": 3,
    "requireHumanApprovalBeforeCodeChanges": true
  }
}
```

Response conceitual:

```json
{
  "runId": "uuid",
  "executionId": "uuid",
  "status": "ACCEPTED"
}
```

## Consultar execução

`GET /api/v1/agent-runs/{runId}`

Response conceitual:

```json
{
  "runId": "uuid",
  "executionId": "uuid",
  "status": "RUNNING",
  "currentStep": "ARCHITECT",
  "updatedAt": "2026-12-28T12:00:00Z"
}
```

## Cancelar execução

`POST /api/v1/agent-runs/{runId}/cancel`

A operação deve ser idempotente. O runtime deve interromper o workflow e solicitar limpeza do workspace quando aplicável.

## Health check

`GET /health`

Retorna estado operacional mínimo do runtime, sem expor detalhes sensíveis.

### Consulta pelo backend — implementada

`GET /api/v1/runtime/health` chama o `GET /health` do runtime e retorna
`{"status":"UP"}` quando recebe HTTP 200 e JSON válido com esse status.
A resposta é limitada a 4096 bytes; redirecionamentos não são seguidos.

O cabeçalho opcional `X-Correlation-Id` deve ser um UUID canônico. Se ausente,
o backend gera um UUID; o identificador é enviado ao runtime e devolvido no
cabeçalho da resposta. O runtime ainda não registra esse cabeçalho nem propaga
`traceparent`, portanto isto não é tracing distribuído completo.

| HTTP do backend | Código de erro | Situação |
|---|---|---|
| 400 | `INVALID_CORRELATION_ID` | UUID de entrada inválido |
| 502 | `AGENT_RUNTIME_UNAVAILABLE` | Falha de conexão ou resposta 5xx do runtime |
| 502 | `AGENT_RUNTIME_REJECTED` | Resposta 4xx do runtime |
| 502 | `AGENT_RUNTIME_INVALID_RESPONSE` | Redirecionamento, conteúdo ou status inesperado |
| 504 | `AGENT_RUNTIME_TIMEOUT` | Timeout de conexão ou leitura |

Erros incluem `code`, `message`, `retryable` e `correlationId`, sem corpo
interno do runtime. A indicação `retryable` não executa tentativas automáticas.
A integração é apenas local: ainda não há autenticação entre serviços.

## Requisitos dos contratos

- Versionar prefixo de API (`/api/v1`).
- Validar payloads na entrada e saída.
- Definir timeouts e limites de tamanho.
- Propagar `correlationId`/`traceparent`.
- Usar erros padronizados com `code`, `message`, `retryable` e `correlationId`.
- Não transmitir credenciais em payloads comuns.
- Definir autenticação serviço-a-serviço antes de exposição fora do ambiente local.
- Gerar OpenAPI e validar compatibilidade em CI.
- Não considerar exemplos JSON deste documento como schemas executáveis.
