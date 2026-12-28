# C4 — Nível 3: Componentes principais

Este nível descreve os componentes lógicos internos. Os nomes são propostas; os pacotes e módulos finais serão ajustados à implementação.

## Backend Java

| Componente | Responsabilidade |
|---|---|
| Project API | Endpoints para projetos |
| Requirement API | Cadastro e consulta de demandas |
| Execution API | Iniciar, consultar, cancelar e aprovar execuções |
| Application Services | Orquestrar casos de uso do domínio |
| Domain Model | Entidades, regras e transições de estado |
| Agent Runtime Client | Cliente HTTP tipado para o serviço Python |
| Persistence Adapters | Repositórios e mapeamento para PostgreSQL |
| Security / Policy | Autorização e políticas de ações |

## Agent Runtime Python

| Componente | Responsabilidade |
|---|---|
| API Layer | Receber comandos de execução e health checks |
| Workflow Factory | Construir o grafo LangGraph apropriado |
| Orchestrator | Controlar transições e delegação |
| Agent Nodes | Executar papéis especializados |
| Prompt Registry | Versionar e carregar prompts |
| Model Gateway | Chamar provedores e aplicar políticas |
| Tool Registry | Expor ferramentas permitidas |
| State / Checkpoint | Persistir estado recuperável do workflow |
| Evaluation | Avaliar saídas e critérios de qualidade |

## Execution Engine

| Componente | Responsabilidade |
|---|---|
| Workspace Manager | Criar e remover workspaces temporários |
| Policy Enforcer | Aplicar limites de CPU, memória, tempo, rede e filesystem |
| Command Runner | Executar comandos autorizados |
| Test Runner | Executar testes e coletar resultados |
| Artifact Collector | Capturar logs, relatórios e diffs |
| Cleanup | Destruir recursos ao final ou em falha |

## Direção de dependências

- Domínio Java não depende de classes internas do runtime Python.
- Comunicação entre serviços ocorre por contratos explícitos.
- Agentes não acessam diretamente o banco de domínio.
- Ferramentas não podem ignorar autorização do backend.
- O Execution Engine não recebe credenciais de produção.
