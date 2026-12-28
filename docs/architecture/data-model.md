# Modelo de dados inicial

**Status:** modelo conceitual, não é ainda um schema SQL definitivo.

## Entidades

| Entidade | Campos conceituais | Observações |
|---|---|---|
| Project | id, name, description, repository_url, created_at | Projeto sob análise/engenharia |
| Requirement | id, project_id, title, description, acceptance_criteria, status | Demanda submetida |
| Execution | id, project_id, requirement_id, status, started_at, finished_at, requested_by | Uma tentativa de execução do workflow |
| ExecutionStep | id, execution_id, step_key, agent, status, started_at, finished_at | Etapa/nó executado |
| Artifact | id, execution_id, type, name, uri, checksum, created_at | Patch, relatório, log ou outro artefato |
| Approval | id, execution_id, step_id, decision, decided_by, comment, decided_at | Decisão humana |
| AgentInvocation | id, execution_step_id, provider, model, prompt_version, input_tokens, output_tokens, latency_ms | Telemetria da chamada LLM |
| ExecutionEvent | id, execution_id, event_type, payload, occurred_at | Histórico/auditoria de eventos |

## Relacionamentos

```mermaid
erDiagram
    PROJECT ||--o{ REQUIREMENT : contains
    PROJECT ||--o{ EXECUTION : has
    REQUIREMENT ||--o{ EXECUTION : triggers
    EXECUTION ||--o{ EXECUTION_STEP : contains
    EXECUTION ||--o{ ARTIFACT : produces
    EXECUTION ||--o{ APPROVAL : requires
    EXECUTION_STEP ||--o{ AGENT_INVOCATION : records
    EXECUTION ||--o{ EXECUTION_EVENT : records
```

## Diretrizes

- Usar UUID como identificador externo, salvo decisão diferente.
- Incluir timestamps UTC e campos de auditoria.
- Definir índices por `project_id`, `requirement_id`, `execution_id`, `status` e datas conforme consultas.
- Não armazenar segredos ou tokens de acesso em entidades de domínio.
- Evitar armazenar prompts completos com dados sensíveis sem política de retenção.
- Artefatos grandes devem ser armazenados fora do banco quando necessário; guardar URI, checksum, tamanho e metadados.
- Definir estratégia de retenção e exclusão antes de uso com dados reais.

## Ownership

O backend Java é dono dos dados de produto e do ciclo de vida da execução. O runtime Python pode persistir checkpoints técnicos próprios, mas deve permitir reconciliação com o identificador de execução do backend.
