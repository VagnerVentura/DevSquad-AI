# DevSquad AI

**DevSquad AI** é uma plataforma experimental de engenharia de software assistida por IA, baseada em uma squad de agentes especializados que transforma requisitos em entregáveis de software verificáveis.

O projeto também é um laboratório prático para estudar e aplicar três disciplinas: **AI Software Engineering**, **Agentic AI Engineering** e **AI Platform Engineering**.

> **Status:** fundação inicial em implementação. Backend, Agent Runtime e PostgreSQL local possuem serviços mínimos; o workflow de agentes ainda não foi implementado.
>
> **Princípio:** agentes podem propor e produzir mudanças, mas execução de código, acesso a ferramentas e alterações em repositórios devem ocorrer sob políticas explícitas, rastreabilidade e aprovação humana quando necessário.

## Objetivos

- Receber requisitos e histórias de usuário.
- Refinar requisitos, identificar ambiguidades e critérios de aceite.
- Planejar tarefas e propor arquitetura.
- Gerar código e testes.
- Executar testes em ambiente isolado.
- Revisar qualidade, segurança e documentação.
- Apresentar resultados para aprovação humana.
- Evoluir futuramente para integração com GitHub e criação de Pull Requests.

## Documentação

Comece pelo [índice de documentação](docs/README.md).

| Área | Documento |
|---|---|
| Produto | [Visão e escopo](docs/product/vision-and-scope.md) |
| Produto | [Requisitos funcionais e não funcionais](docs/product/requirements.md) |
| Arquitetura | [Visão geral](docs/architecture/overview.md) |
| Arquitetura | [C4 — Contexto](docs/architecture/c4-context.md) |
| Arquitetura | [C4 — Containers](docs/architecture/c4-containers.md) |
| Arquitetura | [C4 — Componentes](docs/architecture/c4-components.md) |
| Arquitetura | [Fluxo de execução](docs/architecture/execution-flow.md) |
| Arquitetura | [Modelo de dados inicial](docs/architecture/data-model.md) |
| Arquitetura | [Contratos de comunicação](docs/architecture/contracts.md) |
| Agentes | [Squad e responsabilidades](docs/agents/squad.md) |
| Roadmap | [Roadmap integrado](docs/roadmap/integrated-roadmap.md) |
| Roadmap | [Sprint 0 — Fundação](docs/roadmap/sprint-0.md) |
| Backlog | [Backlog inicial](docs/backlog/initial-backlog.md) |
| Decisões | [Architecture Decision Records](docs/adr/README.md) |
| Aprendizado | [Trilhas de aprendizagem](docs/learning-path/README.md) |
| Operação | [Ambiente local planejado](docs/operations/local-environment.md) |
| Segurança | [Execução segura e isolamento](docs/architecture/security-and-isolation.md) |

## Stack proposta

- Backend / control plane: Java 21 e Spring Boot.
- Agent Runtime: Python 3.12+, FastAPI e LangGraph.
- Persistência: PostgreSQL; pgvector quando houver necessidade de busca vetorial.
- Frontend: React e TypeScript.
- Execução de código: engine isolado baseada em containers/sandbox.
- Integração inicial entre backend e runtime: HTTP/REST.
- Observabilidade: OpenTelemetry, métricas, logs estruturados e tracing.
- CI/CD: GitHub Actions inicialmente; Kubernetes e GitOps em fase posterior.
- Modelos: camada de provider agnóstica para permitir provedores comerciais e modelos locais.

As versões são referências iniciais e deverão ser fixadas em arquivos de build e imagens quando a implementação começar.

## Princípios de engenharia

1. Começar com um **monólito modular de controle** e um runtime de agentes separado; evitar microserviços prematuros.
2. Preferir workflows explícitos e reproduzíveis a agentes autônomos sem limites.
3. Manter contratos versionáveis entre Java e Python.
4. Tratar toda saída de LLM como entrada não confiável.
5. Não executar código gerado dentro do processo da API.
6. Isolar execução, limitar recursos e negar permissões por padrão.
7. Registrar decisões, versões de prompts/modelos, ferramentas utilizadas e resultados.
8. Exigir aprovação humana para ações de alto impacto.
9. Medir qualidade, latência, consumo de tokens e custo.
10. Evoluir arquitetura com ADRs e evidências, não por antecipação.

## Estado atual e próximos passos

A documentação define a visão, os limites, a arquitetura proposta, as decisões iniciais e o backlog.

### Implementado

- **DS-001 — Monorepo:** diretórios do produto e convenções documentados.
- **DS-002 — Backend Spring Boot:** aplicação Java 21 inicia na porta `8080` e oferece `GET /actuator/health`, com status HTTP `200` e corpo contendo `"status":"UP"`.
- **DS-003 — Agent Runtime FastAPI:** runtime Python 3.12 inicia na porta `8000` e oferece `GET /health`, com status HTTP `200` e corpo `{"status":"UP"}`.
- **DS-004 — PostgreSQL local:** Docker Compose inicia o banco com volume persistente e health check.
- **DS-005 — Configuração externa:** endereços e portas são configuráveis por ambiente, com exemplos locais sem segredos reais.
- **DS-006 — Integração inicial Java → Python:** o backend consulta o health check do runtime com timeouts e erros estruturados.

### Executar o backend

```powershell
cd backend
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Em outro terminal:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/actuator/health"
```

### Executar o Agent Runtime

```powershell
cd agent-orchestrator
.\.venv\Scripts\python.exe -m pytest
.\.venv\Scripts\python.exe -m uvicorn app.main:app
```

Em outro terminal:

```powershell
Invoke-RestMethod -Uri "http://127.0.0.1:8000/health"
```

### Executar o PostgreSQL local

Na raiz do repositório, com Docker e Compose instalados:

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
docker compose up -d
docker compose ps
```

Para Docker no WSL, substitua `docker compose` por `wsl -- docker compose`.
Consulte o [guia local](docs/operations/local-environment.md) e a
[explicação didática da DS-004](docs/learning-path/ds-004-postgresql-compose.md).
Os valores de exemplo são apenas para desenvolvimento, sem dados reais.

Para configurar os serviços localmente, consulte o
[guia de ambiente](docs/operations/local-environment.md#configuração) e a
[explicação didática da DS-005](docs/learning-path/ds-005-configuracao-externa.md).

Com backend e runtime iniciados, consulte `GET http://127.0.0.1:8080/api/v1/runtime/health`.
Veja o [guia didático da DS-006](docs/learning-path/ds-006-cliente-http-runtime.md).

LangGraph, o Execution Engine isolado e a conexão do backend ao banco ainda não foram implementados.
