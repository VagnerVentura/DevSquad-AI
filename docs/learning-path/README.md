# Trilhas de aprendizagem integradas

O projeto será construído como produto e como laboratório. Cada entrega deve explicar o problema, conceito, alternativas, decisão, implementação, validação e trade-offs.

## 1. AI Software Engineering

Foco: construir software tradicional com capacidades de IA.

- Integração com LLMs e APIs.
- Prompt engineering e context engineering.
- Tool/function calling.
- Structured outputs e validação de schemas.
- Embeddings, chunking, RAG e pgvector.
- Memória e gerenciamento de contexto.
- Testes de unidade e integração de aplicações LLM.
- Avaliação de qualidade, regressão de prompts e observabilidade de modelos.
- Gestão de tokens, latência e custo.

## 2. Agentic AI Engineering

Foco: construir sistemas de agentes coordenados e confiáveis.

- Agentes especializados e limites de responsabilidade.
- Workflows e grafos com LangGraph.
- Estado, checkpoint e retomada.
- Delegação e comunicação entre agentes.
- Planejamento e decomposição de tarefas.
- Tool calling e integração MCP.
- Human-in-the-loop.
- Guardrails e validação de saídas.
- Avaliação de agentes e workflows.
- Controle de loops, orçamento e falhas.

## 3. AI Platform Engineering

Foco: operar a plataforma que executa IA e código com segurança.

- Docker, containers e sandbox.
- Segurança de execução e isolamento.
- Kubernetes e escalabilidade.
- CI/CD e GitOps.
- Mensageria e processamento assíncrono.
- PostgreSQL e armazenamento de artefatos.
- OpenTelemetry, logs, métricas e tracing.
- Gestão de secrets, quotas e custos.
- Rate limiting, resiliência e recuperação.
- Deploy, operação e troubleshooting.

## Como usar a trilha

Para cada item do backlog, identificar quais disciplinas são exercitadas. O aprendizado não deve ser tratado como leitura isolada: deve resultar em código, teste, documentação ou experimento mensurável.

Ao final de cada implementação, crie nesta pasta um documento Markdown didático,
preferencialmente identificado pelo ID da tarefa. Explique objetivo, conceitos,
funcionamento, alternativas, decisão, arquivos alterados, validação e trade-offs.
Inclua o documento no mesmo pull request da implementação.

## Entregas

- [DS-004 — PostgreSQL local com Docker Compose](ds-004-postgresql-compose.md)
- [DS-005 — Configuração externa dos serviços](ds-005-configuracao-externa.md)
- [DS-006 — Cliente HTTP Java → Agent Runtime](ds-006-cliente-http-runtime.md)
