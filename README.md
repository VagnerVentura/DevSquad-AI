# DevSquad AI

**DevSquad AI** é uma plataforma experimental de engenharia de software assistida por IA, baseada em uma squad de agentes especializados que transforma requisitos em entregáveis de software verificáveis.

O projeto também é um laboratório prático para estudar e aplicar três disciplinas: **AI Software Engineering**, **Agentic AI Engineering** e **AI Platform Engineering**.

> **Status:** documentação e fundação arquitetural — Sprint 0. A implementação ainda não começou.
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

A documentação define a visão, os limites, a arquitetura proposta, as decisões iniciais e o backlog. A próxima atividade é revisar esta documentação, ajustar decisões e então iniciar a Sprint 0 de implementação.
