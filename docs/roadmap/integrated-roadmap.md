# Roadmap integrado do DevSquad AI

**Status:** roadmap inicial proposto. As fases são orientadas a entregáveis e critérios de saída, não a datas fixas.

## Visão geral

| Fase | Nome | Resultado esperado |
|---|---|---|
| 0 | Fundação e documentação | Decisões, monorepo e ambiente local definidos |
| 1 | Plataforma mínima | Java, Python e PostgreSQL funcionando e integrados |
| 2 | Primeiro workflow inteligente | Um fluxo LangGraph simples, observável e testável |
| 3 | Squad especializada | Agentes com contratos e responsabilidades |
| 4 | Execução e validação | Sandbox, testes e coleta de artefatos |
| 5 | Produto utilizável | Interface, autenticação, histórico e aprovações |
| 6 | Integrações e escala | GitHub, processamento assíncrono, observabilidade avançada e Kubernetes |

## Fase 0 — Fundação e documentação

**Objetivo:** alinhar escopo e reduzir decisões implícitas antes de implementar.

Entregáveis:
- Visão e escopo do produto.
- Requisitos funcionais e não funcionais.
- Arquitetura C4.
- Responsabilidades Java/Python.
- Fluxo da squad.
- Modelo de dados conceitual.
- Contratos iniciais.
- ADRs.
- Estratégia de ambiente local.
- Backlog inicial.

Critério de saída: documentação revisada e decisões iniciais aceitas.

## Fase 1 — Plataforma mínima

**Objetivo:** provar que os componentes básicos se comunicam.

Entregáveis:
- Monorepo organizado.
- Backend Java/Spring Boot com health check.
- Agent Runtime Python/FastAPI com health check.
- PostgreSQL local via Docker Compose.
- Comunicação HTTP Java → Python.
- Configuração externa por variáveis de ambiente.
- Testes básicos e README de execução.

Critério de saída: ambiente local sobe e uma chamada originada no backend chega ao runtime e retorna resposta rastreável.

## Fase 2 — Primeiro workflow inteligente

**Objetivo:** validar a integração de LLM e a orquestração com estado.

Entregáveis:
- Integração com um provedor de LLM.
- Abstração mínima de provider.
- Primeiro grafo LangGraph.
- Um agente de refinamento de requisitos.
- Saída estruturada validada por schema.
- Estado e erros do workflow.
- Testes unitários e avaliação com exemplos fixos.
- Métricas básicas de tokens e latência.

Critério de saída: requisito de entrada gera uma especificação estruturada validada e rastreável.

## Fase 3 — Squad especializada

**Objetivo:** decompor o workflow em papéis claros.

Entregáveis:
- Product Agent.
- Architect Agent.
- Planner Agent.
- Developer Agent.
- QA Agent.
- Security Agent.
- Reviewer Agent.
- Documentation Agent.
- Orchestrator com regras e transições.
- Checkpoints e human-in-the-loop.
- Tool registry com autorização.

Critério de saída: uma demanda percorre o fluxo com artefatos por etapa, limites e possibilidade de intervenção humana.

## Fase 4 — Execução e validação

**Objetivo:** permitir alterações de código e testes com segurança.

Entregáveis:
- Workspace temporário.
- Execution Engine isolado.
- Limites de recursos e timeout.
- Execução de comandos permitidos.
- Coleta de diff, logs e relatórios de teste.
- Limpeza garantida.
- Revisão de segurança e política de rede.

Critério de saída: uma tarefa gera patch e executa testes em ambiente isolado sem expor o host ou credenciais.

## Fase 5 — Produto utilizável

**Objetivo:** oferecer uma experiência de uso consistente.

Entregáveis:
- Frontend React/TypeScript.
- Autenticação e autorização.
- Gestão de projetos e requisitos.
- Tela de execução e progresso.
- Visualização de artefatos e logs.
- Aprovações e comentários.
- Histórico e busca.
- Gestão de configurações e limites.

Critério de saída: usuário consegue conduzir uma execução do início à aprovação pela interface.

## Fase 6 — Integrações e escala

**Objetivo:** integrar ao ciclo real de desenvolvimento e preparar operação.

Entregáveis:
- GitHub App/OAuth com permissões mínimas.
- Clone controlado de repositório.
- Branch e Pull Request.
- Webhooks e atualização de status.
- Processamento assíncrono e filas quando necessário.
- OpenTelemetry, métricas, logs e tracing.
- Gestão de custos, quotas e rate limits.
- CI/CD e imagens versionadas.
- Kubernetes/GitOps quando houver necessidade operacional.
- Backup, retenção, recuperação e runbooks.

Critério de saída: execução confiável em ambiente compartilhado, com auditoria, limites e operação monitorável.

## Dependências e caminho crítico

1. Contratos e persistência antes de workflow distribuído.
2. Workflow estruturado antes de multiplicar agentes.
3. Sandbox e política de segurança antes de executar código não confiável.
4. Evidências de QA antes de automação de PR.
5. Observabilidade desde o início; stack completa pode evoluir.
6. Kubernetes e Kafka entram por necessidade, não como pré-requisito de aprendizado.

## Regra de evolução

Ao final de cada fase, revisar arquitetura, riscos, custo, qualidade e backlog. Mudanças estruturais devem gerar ou atualizar ADR.
