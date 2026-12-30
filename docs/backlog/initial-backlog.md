# Backlog inicial de desenvolvimento

O backlog é incremental e será repriorizado ao final de cada fase. Estimativas não são fixadas antes de validar o escopo técnico.

## Épico E-01 — Fundação

| ID | Item | Critério de aceite | Prioridade |
|---|---|---|---|
| DS-001 | Estruturar monorepo | Pastas e convenções documentadas | Alta |
| DS-002 | Criar backend Spring Boot | Aplicação inicia e health check responde | Alta — implementado |
| DS-003 | Criar Agent Runtime FastAPI | Aplicação inicia e `/health` responde | Alta — implementado |
| DS-004 | Criar PostgreSQL via Compose | Banco sobe com volume e health check | Alta — implementado |
| DS-005 | Externalizar configurações | Sem segredos commitados; `.env.example` disponível | Alta — implementado |
| DS-006 | Implementar cliente Java → Python | Chamada HTTP testada com timeout e erro tratado | Alta — implementado |
| DS-007 | Documentar execução local | Desenvolvedor reproduz ambiente seguindo README | Alta |

## Épico E-02 — Primeiro workflow

| ID | Item | Critério de aceite | Prioridade |
|---|---|---|---|
| DS-008 | Definir schema de entrada | Payload validado por contrato | Alta |
| DS-009 | Integrar primeiro LLM provider | Chamada configurável e testável | Alta |
| DS-010 | Criar grafo LangGraph inicial | Workflow executa e retorna estado | Alta |
| DS-011 | Criar Product Agent | Requisito estruturado com critérios e dúvidas | Alta |
| DS-012 | Adicionar testes de avaliação | Casos fixos medem aderência da saída | Média |
| DS-013 | Medir tokens e latência | Métricas por execução disponíveis | Média |

## Épico E-03 — Squad

| ID | Item | Critério de aceite | Prioridade |
|---|---|---|---|
| DS-014 | Implementar Architect Agent | Proposta arquitetural estruturada | Alta |
| DS-015 | Implementar Planner Agent | Plano com tarefas e dependências | Alta |
| DS-016 | Implementar Developer Agent | Produz patch em workspace controlado | Alta |
| DS-017 | Implementar QA Agent | Executa/analisa validações e apresenta evidências | Alta |
| DS-018 | Implementar Security Agent | Produz achados classificados | Alta |
| DS-019 | Implementar Reviewer Agent | Avalia diff, critérios e evidências | Alta |
| DS-020 | Implementar Documentation Agent | Atualiza documentação da mudança | Média |
| DS-021 | Implementar aprovação humana | Workflow pausa e retoma após decisão | Alta |

## Épico E-04 — Plataforma e segurança

| ID | Item | Critério de aceite | Prioridade |
|---|---|---|---|
| DS-022 | Implementar workspace efêmero | Workspace isolado criado e removido | Alta |
| DS-023 | Aplicar limites de execução | CPU, memória, tempo e disco limitados | Alta |
| DS-024 | Implementar coleta de artefatos | Diff, logs e resultados vinculados à execução | Alta |
| DS-025 | Adicionar tracing distribuído | Trace correlaciona backend e runtime | Média |
| DS-026 | Implementar quotas e orçamento | Limites por execução/projeto | Média |
| DS-027 | Avaliar sandbox de produção | Threat model e tecnologia aprovados | Alta antes de produção |

## Épico E-05 — Experiência e integração

| ID | Item | Critério de aceite | Prioridade |
|---|---|---|---|
| DS-028 | Criar frontend inicial | Usuário cadastra projeto e demanda | Média |
| DS-029 | Exibir progresso da execução | Etapas e status atualizados | Média |
| DS-030 | Implementar autenticação | Usuário autenticado e autorizado | Alta antes de multiusuário |
| DS-031 | Integrar GitHub | Branch/PR com permissões mínimas | Posterior |
| DS-032 | Criar pipeline CI | Build e testes automatizados | Alta |
| DS-033 | Avaliar deploy Kubernetes | ADR com custo/benefício e requisitos | Posterior |

## Definition of Done inicial

- Código revisado e formatado.
- Testes automatizados relevantes executados.
- Contratos/documentação atualizados.
- Logs sem segredos ou dados sensíveis.
- Tratamento de erro e timeout quando aplicável.
- Critérios de aceite demonstrados.
- Mudanças estruturais acompanhadas de ADR.
