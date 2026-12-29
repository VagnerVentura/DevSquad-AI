# AI_HANDOFF_CONTEXT.md — Contexto mestre para continuidade do DevSquad AI

> **Objetivo deste documento:** permitir que outro assistente de IA — por exemplo, GitHub Copilot Chat, ChatGPT, Claude ou outro cliente — compreenda o produto, as decisões, a arquitetura planejada, o estado do trabalho e a forma de colaboração esperada, sem depender do histórico desta conversa.
>
> **Regra de precedência:** este documento é um resumo de contexto e um guia de continuidade. Os documentos específicos em `docs/` são a referência detalhada. O código e os testes, quando existirem, são a fonte da verdade sobre o comportamento implementado. Não trate propostas como funcionalidades prontas.

## 1. Instrução para o novo assistente

Você está assumindo a continuidade do projeto **DevSquad AI**, um produto de engenharia de software assistida por IA com uma squad de agentes especializados.

Antes de sugerir ou alterar código:

1. Leia este documento integralmente.
2. Leia `README.md` e `docs/README.md`.
3. Leia os documentos relevantes em `docs/product/`, `docs/architecture/`, `docs/agents/`, `docs/roadmap/`, `docs/backlog/` e `docs/adr/`.
4. Inspecione o repositório e seu estado Git atual. Não presuma que o roadmap ou backlog já foi implementado.
5. Compare documentação, código, testes e histórico de commits. Em caso de divergência, informe a divergência e proponha a atualização da documentação.
6. Continue a partir do estado real encontrado. Não recrie arquivos, não sobrescreva decisões válidas e não repita etapas concluídas.
7. Faça mudanças pequenas, verificáveis e acompanhadas de testes e documentação.

### Como colaborar

O mantenedor quer aprender enquanto constrói um produto real. Portanto, não entregue apenas blocos de código sem explicação. Para cada atividade relevante, explique:

- **Objetivo:** qual problema estamos resolvendo.
- **Conceito:** qual tecnologia ou fundamento está sendo aplicado.
- **Alternativas:** quais caminhos razoáveis existem.
- **Decisão:** por que a solução escolhida é adequada neste estágio.
- **Implementação:** arquivos e mudanças necessários.
- **Validação:** como executar e provar que funciona.
- **Trade-offs:** limitações, riscos e possíveis evoluções.

Seja prático, progressivo e direto. Evite despejar toda a implementação de uma vez. Não adicione tecnologia só por tendência. Não transforme o projeto em uma arquitetura distribuída complexa antes de existir necessidade comprovada.

## 2. Visão do produto

**DevSquad AI** é uma plataforma que recebe requisitos ou histórias de usuário e coordena agentes de IA especializados para transformar a demanda em entregáveis de engenharia de software verificáveis.

O fluxo pretendido inclui:
- entender e refinar requisitos;
- identificar dúvidas, premissas e critérios de aceite;
- propor arquitetura;
- decompor o trabalho em tarefas;
- gerar ou modificar código;
- executar testes em ambiente isolado;
- revisar qualidade e segurança;
- documentar decisões e resultados;
- apresentar os artefatos para aprovação humana;
- futuramente integrar com GitHub para branches e Pull Requests.

O produto não pretende eliminar a responsabilidade do engenheiro. O humano permanece responsável por decisões e aprovações relevantes. O sistema deve priorizar rastreabilidade, evidências, segurança, reprodutibilidade e controle de custos.

### Escopo inicial do MVP

1. Cadastrar e consultar projetos.
2. Registrar requisitos e critérios de aceite.
3. Iniciar uma execução de workflow.
4. Acompanhar estado e etapas.
5. Refinar requisitos e registrar dúvidas.
6. Gerar plano e proposta arquitetural.
7. Produzir alterações em workspace controlado.
8. Executar testes em sandbox.
9. Revisar qualidade e segurança.
10. Solicitar aprovação ou rejeição humana.
11. Consultar histórico e artefatos.

Não fazem parte do primeiro MVP: deploy autônomo em produção, autonomia irrestrita, acesso livre do sandbox à rede/host, treinamento de modelo fundacional próprio e suporte a todas as linguagens.

## 3. Três disciplinas que o projeto deve desenvolver

O projeto também é um laboratório de aprendizagem. Relacione cada entrega a uma ou mais disciplinas:

### 3.1 AI Software Engineering

Construção de aplicações de software que usam IA:
- integração com LLMs;
- prompt engineering e context engineering;
- tool/function calling;
- structured outputs e validação de schemas;
- embeddings, RAG e pgvector;
- memória e gerenciamento de contexto;
- testes de aplicações LLM;
- avaliação de qualidade e regressão de prompts;
- observabilidade, tokens, latência e custo.

### 3.2 Agentic AI Engineering

Construção de workflows e sistemas multiagentes:
- agentes especializados e limites de responsabilidade;
- LangGraph e workflows com estado;
- checkpoint, retomada e branching;
- planejamento e decomposição de tarefas;
- delegação e coordenação;
- tools e MCP;
- human-in-the-loop;
- guardrails e validação de saídas;
- avaliação de agentes;
- controle de loops, tentativas e orçamento.

### 3.3 AI Platform Engineering

Plataforma segura e operável:
- Docker, containers e sandbox;
- segurança e isolamento de execução;
- Kubernetes;
- CI/CD e GitOps;
- mensageria e processamento assíncrono;
- persistência e armazenamento de artefatos;
- OpenTelemetry, logs, métricas e tracing;
- secrets, quotas e custos;
- rate limiting, resiliência e recuperação;
- deploy e troubleshooting.

## 4. Stack tecnológica proposta

| Camada | Tecnologia proposta | Responsabilidade |
|---|---|---|
| Backend / Control Plane | Java 21 + Spring Boot | API, domínio, projetos, requisitos, execuções, aprovações e persistência |
| Agent Runtime | Python 3.12+ + FastAPI | API interna e execução dos workflows de IA |
| Orquestração | LangGraph | Estado, nós, transições e coordenação dos agentes |
| Banco | PostgreSQL | Dados operacionais e metadados |
| Busca vetorial | pgvector, futuramente | Embeddings e recuperação semântica quando houver caso de uso |
| Frontend | React + TypeScript | Interface web, em fase posterior |
| Execução | Execution Engine isolado | Workspaces, comandos e testes |
| Comunicação inicial | HTTP/REST | Backend Java chamando Agent Runtime |
| LLM | Provider Adapter | Troca de provedores/modelos e configuração |
| Observabilidade | OpenTelemetry | Logs, métricas e tracing |
| CI/CD | GitHub Actions, inicialmente | Build, testes e automação |
| Plataforma futura | Kubernetes / GitOps | Escala e operação quando necessário |

As versões são propostas iniciais. Fixe versões reais nos arquivos de build e imagens quando a implementação começar.

## 5. Arquitetura e fronteiras

A arquitetura é híbrida:

- **Java é o control plane e a fonte de verdade do domínio do produto.** É responsável por projetos, requisitos, execuções, aprovações, autorização e histórico.
- **Python é o Agent Runtime.** É responsável por workflows LangGraph, nós de agentes, prompts, chamadas a modelos, estado técnico e ferramentas permitidas.
- **Execution Engine executa código fora dos processos Java e Python.** Deve usar workspace efêmero, limites de recursos e políticas explícitas.
- **PostgreSQL persiste dados operacionais.** O runtime pode manter checkpoints técnicos, mas precisa ser reconciliável com o ID de execução do backend.
- **Frontend será React/TypeScript.** Não é necessário começar pela interface para validar o fluxo técnico.

### Diagrama lógico

```mermaid
flowchart TD
    User[Desenvolvedor / Tech Lead] --> UI[Frontend React - futuro]
    UI --> API[Backend Java / Spring Boot]
    API --> DB[(PostgreSQL)]
    API --> Runtime[Agent Runtime / FastAPI]
    Runtime --> Graph[Workflows LangGraph]
    Graph --> Agents[Agentes especializados]
    Graph --> LLM[LLM Provider]
    Graph --> Tools[Tools / MCP]
    Graph --> Engine[Execution Engine isolado]
    Engine --> Workspace[Workspace temporário]
    Engine --> Tests[Testes e comandos]
    Runtime --> API
    API --> GitHub[GitHub - integração futura]
```

### Comunicação inicial

Começar com REST síncrono entre Java e Python, com:
- contratos versionados (`/api/v1`);
- timeouts;
- validação de entrada e saída;
- `correlationId` e propagação de trace;
- erros padronizados;
- autenticação serviço-a-serviço antes de exposição externa.

Não introduzir Kafka na primeira entrega. Avaliar mensageria quando duração dos workflows, volume, buffering, recuperação ou desacoplamento justificarem processamento assíncrono.

## 6. Squad planejada

O orquestrador deve ser um workflow explícito e controlado, não necessariamente um agente autônomo.

| Papel | Responsabilidade |
|---|---|
| Product Agent | Refinar demanda, premissas, dúvidas e critérios de aceite |
| Architect Agent | Propor arquitetura, componentes, contratos e riscos |
| Planner Agent | Decompor trabalho em tarefas e dependências |
| Developer Agent | Gerar alterações em workspace controlado |
| QA Agent | Executar/avaliar testes e apresentar evidências |
| Security Agent | Avaliar riscos de segurança, dependências e configuração |
| Reviewer Agent | Revisar diff, critérios e resultados de QA/segurança |
| Documentation Agent | Atualizar documentação e registrar decisões |

O **Orchestrator** controla estado, transições, tentativas, limites de custo/tempo, aprovações e checkpoints. Agentes recebem somente contexto e ferramentas necessários. Saídas devem ser estruturadas e validadas antes de alimentar o próximo nó.

## 7. Fluxo de execução planejado

1. Usuário submete requisito.
2. Backend valida a demanda e cria uma execução.
3. Runtime inicia o workflow.
4. Product Agent refina o requisito.
5. Se faltarem informações, o workflow pausa e solicita esclarecimentos.
6. Architect Agent propõe desenho técnico.
7. Planner Agent gera tarefas e dependências.
8. Workflow solicita aprovação humana quando a política exigir.
9. Developer Agent produz alterações no workspace.
10. Execution Engine executa comandos e testes isoladamente.
11. QA Agent avalia os critérios e os resultados.
12. Security Agent analisa riscos.
13. Reviewer Agent avalia diff e evidências.
14. Se houver problemas, o fluxo retorna para correção dentro de limites.
15. Documentation Agent consolida documentação.
16. O sistema entrega relatório, artefatos e solicitação de aprovação final.

Cada etapa deve produzir resultado estruturado, evidências, premissas, riscos e dúvidas. Loops devem possuir limites de tentativas, timeout e orçamento de tokens.

## 8. Dados conceituais

Entidades inicialmente previstas:
- `Project`
- `Requirement`
- `Execution`
- `ExecutionStep`
- `Artifact`
- `Approval`
- `AgentInvocation`
- `ExecutionEvent`

O backend Java é dono dos dados de produto. PostgreSQL é o banco inicial. Usar UUIDs e timestamps UTC é a proposta inicial. Não guardar segredos em entidades ou logs. Artefatos grandes poderão migrar para object storage, mantendo metadados e referências no banco.

Estados sugeridos para execução:
`CREATED`, `QUEUED`, `RUNNING`, `WAITING_FOR_INPUT`, `WAITING_FOR_APPROVAL`, `SUCCEEDED`, `FAILED`, `CANCELLED`.

Esses estados ainda precisam ser implementados com transições válidas e testes.

## 9. Segurança — regra inegociável

Código gerado é conteúdo não confiável. Nunca execute código gerado dentro do processo do backend ou do Agent Runtime.

Antes de qualquer uso com código não confiável:
- usar workspace efêmero e ambiente isolado;
- executar sem privilégios;
- limitar CPU, memória, PIDs, disco e tempo;
- negar rede por padrão;
- não montar o socket Docker do host;
- não disponibilizar credenciais de produção;
- validar chamadas de ferramentas no servidor;
- limitar tamanho de logs e artefatos;
- limpar recursos após sucesso, falha ou timeout;
- exigir aprovação humana para ações de alto impacto.

Docker é uma opção para protótipo local, mas Docker Compose por si só não deve ser considerado isolamento de produção suficiente. Avaliar tecnologia de sandbox e threat model antes de produção.

## 10. Roadmap integrado

### Fase 0 — Fundação e documentação
Visão, escopo, requisitos, C4, responsabilidades, fluxo, modelo de dados, contratos, ADRs, ambiente local e backlog. Critério: documentação revisada e decisões iniciais aceitas.

### Fase 1 — Plataforma mínima
Monorepo, Spring Boot, FastAPI, PostgreSQL via Docker Compose, health checks, configuração externa, testes e chamada HTTP Java → Python. Critério: ambiente local funcional e chamada rastreável entre serviços.

### Fase 2 — Primeiro workflow inteligente
Integração LLM, provider adapter mínimo, primeiro grafo LangGraph, Product Agent, saída estruturada, estado, testes de avaliação e métricas de tokens/latência. Critério: requisito vira especificação estruturada validada.

### Fase 3 — Squad especializada
Architect, Planner, Developer, QA, Security, Reviewer e Documentation Agents; orquestrador, checkpoints, human-in-the-loop e tool registry. Critério: demanda percorre workflow com artefatos e intervenção humana.

### Fase 4 — Execução e validação
Workspace efêmero, Execution Engine, isolamento, limites, comandos autorizados, testes e coleta de diff/logs/relatórios. Critério: patch testado em ambiente isolado.

### Fase 5 — Produto utilizável
Frontend, autenticação, projetos, requisitos, progresso, artefatos, aprovações, histórico e configurações. Critério: usuário conduz execução pela interface.

### Fase 6 — Integrações e escala
GitHub App/OAuth, branch/PR, webhooks, execução assíncrona, filas se justificadas, OpenTelemetry, quotas, CI/CD, Kubernetes/GitOps quando necessário, backup e runbooks. Critério: operação monitorável, segura e recuperável.

## 11. Sprint 0 e primeiro backlog

Sprint 0 é a fase de documentação e alinhamento. A documentação foi preparada como baseline, mas precisa ser publicada no repositório e revisada pelo mantenedor.

Backlog inicial:
- `DS-001`: estruturar monorepo.
- `DS-002`: criar backend Spring Boot com health check.
- `DS-003`: criar Agent Runtime FastAPI com `/health`.
- `DS-004`: PostgreSQL via Docker Compose com volume e health check.
- `DS-005`: externalizar configurações e criar `.env.example`.
- `DS-006`: cliente HTTP Java → Python com timeout e tratamento de erro.
- `DS-007`: documentar execução local.

Depois: schemas, LLM provider, grafo LangGraph, Product Agent, testes de avaliação, agentes restantes, aprovação humana, sandbox, observabilidade, frontend e integração GitHub.

Não marque um item como concluído sem verificar código, testes e evidências.

## 12. ADRs iniciais

Os ADRs foram criados como **propostos**, não como decisões irrevogavelmente aceitas:

- ADR-001: monorepo.
- ADR-002: Java + Python.
- ADR-003: LangGraph.
- ADR-004: PostgreSQL.
- ADR-005: execução isolada.
- ADR-006: LLM provider agnóstico.
- ADR-007: REST na comunicação inicial.

Leia os arquivos em `docs/adr/`. Se mudar uma decisão, explique impacto e registre novo ADR que substitua o anterior. Não edite silenciosamente o histórico de decisões.

## 13. Organização esperada do repositório

```text
devsquad-ai/
├── backend/
├── agent-orchestrator/
│   └── app/
│       ├── agents/
│       ├── workflows/
│       ├── tools/
│       ├── state/
│       └── schemas/
├── frontend/
├── execution-engine/
│   ├── docker/
│   └── policies/
├── infrastructure/
│   ├── docker/
│   ├── database/
│   └── monitoring/
├── docs/
│   ├── product/
│   ├── architecture/
│   ├── agents/
│   ├── roadmap/
│   ├── backlog/
│   ├── adr/
│   ├── learning-path/
│   └── operations/
├── scripts/
├── README.md
└── docker-compose.yml
```

A estrutura pode evoluir, mas preserve separação de responsabilidades e atualize a documentação quando necessário.

## 14. Convenções de trabalho

- Documentação preferencialmente em Markdown (`.md`).
- Commits pequenos e com mensagens claras, por exemplo:
  - `docs: add project roadmap and architecture`
  - `chore: initialize monorepo structure`
  - `feat(backend): add project health endpoint`
  - `test(runtime): cover workflow input validation`
- Não incluir segredos, tokens, arquivos `.env` ou dados sensíveis no Git.
- Criar testes para regras, contratos e transições de estado.
- Preferir mudanças incrementais e revisáveis.
- Atualizar README, diagramas, contratos e ADRs junto com mudanças relevantes.
- Ao concluir cada implementação, criar um Markdown didático em `docs/learning-path/`
  explicando objetivo, conceitos, funcionamento, alternativas, decisão, arquivos,
  validação e trade-offs.
- Desenvolver cada feature em uma branch própria e abrir PR para `main`; após
  confirmar o merge, atualizar `main` e criar a branch da próxima feature a
  partir dela. Não fazer merge automaticamente nem misturar alterações preexistentes.
- Consultar `.github/agents/mentor-engenharia.agent.md` para o fluxo de mentoria.
- Medir qualidade, latência, tokens e custo desde as primeiras integrações LLM.
- Não introduzir Kafka, Redis, Kubernetes, MCP ou RAG apenas porque estão no roadmap; implementar quando a fase e o caso de uso justificarem.

## 15. Como determinar de onde continuar

Ao assumir o projeto, faça esta verificação:

1. `git status` — identifique alterações locais pendentes.
2. `git log --oneline -10` — entenda os últimos commits.
3. Liste diretórios e arquivos existentes.
4. Leia `README.md` e `docs/README.md`.
5. Compare os itens do backlog com implementação real.
6. Execute os testes e builds existentes, se houver.
7. Identifique o primeiro item não concluído que tenha dependências satisfeitas.
8. Apresente um resumo do estado atual e proponha a próxima tarefa pequena.
9. Aguarde confirmação antes de ações destrutivas, alterações em branch protegida, publicação externa não solicitada ou mudanças de infraestrutura.

### Formato esperado do primeiro relatório do novo assistente

- **Estado atual:** o que existe de fato no repositório.
- **Documentação:** o que está atualizado ou divergente.
- **Implementado:** itens comprovados por código/testes.
- **Pendente:** próximos itens do backlog.
- **Riscos/bloqueios:** decisões ou dependências em aberto.
- **Próxima tarefa recomendada:** um item pequeno com critério de aceite.
- **Plano de execução:** arquivos que pretende criar/alterar e como validar.

## 16. Prompt inicial para outro assistente

Copie o texto abaixo ao iniciar uma nova sessão com outro cliente de IA:

> Você está assumindo o desenvolvimento do repositório DevSquad AI. Leia integralmente `AI_HANDOFF_CONTEXT.md`, `README.md`, `docs/README.md` e os documentos relevantes em `docs/`. Esse projeto é uma plataforma de engenharia de software assistida por IA, com backend Java/Spring Boot, Agent Runtime Python/FastAPI/LangGraph, PostgreSQL e Execution Engine isolado, conforme documentado.
>
> Primeiro inspecione o estado real do repositório, commits, código, testes e documentação. Não presuma que o roadmap foi implementado. Compare o estado real com `docs/backlog/initial-backlog.md` e identifique o primeiro item pendente cujas dependências estejam satisfeitas.
>
> Quero construir o produto progressivamente e aprender AI Software Engineering, Agentic AI Engineering e AI Platform Engineering durante a implementação. Para cada tarefa, explique objetivo, conceito, alternativas, decisão, implementação, validação e trade-offs. Faça mudanças pequenas, teste-as e atualize a documentação. Não introduza complexidade prematura.
>
> Respeite os limites de segurança: código gerado nunca deve executar no processo do backend ou do Agent Runtime; ferramentas devem ser autorizadas no servidor; sandbox deve ter isolamento e limites; ações de alto impacto exigem aprovação humana.
>
> Comece apresentando um relatório do estado atual e recomendando uma única próxima tarefa. Não altere arquivos nem execute ações destrutivas antes de explicar o plano.

## 17. Limitações deste contexto

Este documento registra decisões e planos conhecidos até sua data de criação. Ele não substitui:
- inspeção do estado atual do GitHub;
- leitura dos commits mais recentes;
- execução de builds e testes;
- confirmação do mantenedor sobre decisões ainda propostas;
- atualização após mudanças de arquitetura ou escopo.

**Última atualização deste contexto:** 2026-12-28.
