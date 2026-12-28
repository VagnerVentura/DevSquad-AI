# C4 — Nível 2: Containers

## Containers propostos

| Container | Tecnologia | Responsabilidade | Persistência |
|---|---|---|---|
| Web App | React + TypeScript | Interface, submissão de demandas e acompanhamento | Não é fonte de verdade |
| Backend API | Java 21 + Spring Boot | API, domínio, autorização, execução e histórico | PostgreSQL |
| Agent Runtime | Python + FastAPI + LangGraph | Orquestrar agentes e workflows | Checkpoints/estado técnico |
| Execution Engine | Containers/sandbox | Preparar workspace e executar comandos/testes | Workspace efêmero e artefatos |
| Database | PostgreSQL | Dados de produto e metadados de execução | Volume persistente |
| LLM Provider Adapter | Biblioteca/módulo no runtime | Uniformizar chamadas a provedores | Não aplicável |
| Telemetry Stack | OpenTelemetry + backend de observabilidade | Coletar logs, métricas e traces | Conforme implantação |

## Diagrama

```mermaid
flowchart TB
    Browser[Navegador]
    subgraph Platform[DevSquad AI]
      Web[Web App]
      API[Backend API - Java]
      Runtime[Agent Runtime - Python]
      Engine[Execution Engine]
      DB[(PostgreSQL)]
    end
    LLM[LLM Provider]
    Git[GitHub - futuro]
    Telemetry[OpenTelemetry Collector]

    Browser --> Web
    Web --> API
    API --> DB
    API --> Runtime
    Runtime --> LLM
    Runtime --> Engine
    Engine --> Runtime
    Runtime --> API
    API --> Git
    API -. telemetry .-> Telemetry
    Runtime -. telemetry .-> Telemetry
    Engine -. telemetry .-> Telemetry
```

## Decisões de implantação inicial

- Desenvolvimento local via Docker Compose para dependências, especialmente PostgreSQL.
- API Java e runtime Python podem ser executados localmente durante o desenvolvimento ou em containers.
- O primeiro sandbox será protótipo local, sem dados sensíveis e sem exposição pública.
- Kubernetes fica para fase posterior, após requisitos operacionais reais.
