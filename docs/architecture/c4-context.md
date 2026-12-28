# C4 — Nível 1: Contexto do sistema

## Objetivo

Mostrar o DevSquad AI e suas interações externas, sem detalhar componentes internos.

```mermaid
flowchart LR
    Dev[Desenvolvedor / Tech Lead]
    GitHub[GitHub]
    LLM[Provedor de LLM]
    DevSquad[DevSquad AI]
    Runtime[Ambiente de execução isolado]
    Obs[Plataforma de observabilidade]

    Dev -->|Requisitos, instruções e aprovações| DevSquad
    DevSquad -->|Status, planos, código e relatórios| Dev
    DevSquad <-->|Branches, commits e Pull Requests — fase posterior| GitHub
    DevSquad <-->|Prompts e respostas| LLM
    DevSquad -->|Comandos e artefatos controlados| Runtime
    DevSquad -->|Logs, métricas e traces| Obs
```

## Atores e sistemas externos

| Elemento | Tipo | Responsabilidade |
|---|---|---|
| Desenvolvedor / Tech Lead | Pessoa | Define demanda, fornece contexto e aprova resultados. |
| GitHub | Sistema externo | Hospeda código e, futuramente, branches, commits e PRs. |
| Provedor de LLM | Sistema externo | Fornece inferência de modelos de linguagem. |
| Execution Environment | Sistema controlado | Executa comandos e testes em workspace isolado. |
| Observabilidade | Sistema de apoio | Recebe telemetria operacional. |

## Limites de confiança

- O texto fornecido pelo usuário e o conteúdo do repositório são dados não confiáveis.
- Respostas do LLM também são dados não confiáveis.
- Ferramentas externas devem validar autorização e argumentos independentemente do agente.
- O sandbox é uma fronteira de segurança; não deve herdar credenciais ou permissões do host.
