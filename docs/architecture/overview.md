# Arquitetura — visão geral

**Estilo proposto:** arquitetura híbrida, com backend Java como control plane e runtime Python como plano de execução/orquestração de agentes.

## 1. Decisão de alto nível

- **Java/Spring Boot:** API de produto, identidade/autorização, projetos, demandas, execuções, persistência transacional, políticas e integração externa.
- **Python/FastAPI/LangGraph:** execução de workflows de IA, estado dos agentes, prompts, chamadas a modelos e coordenação de ferramentas.
- **Execution Engine:** serviço/worker isolado para preparar workspace, executar comandos e testes e devolver resultados.
- **PostgreSQL:** persistência operacional e histórico; pgvector será adicionado quando a busca semântica/RAG justificar.
- **React/TypeScript:** interface web em fase posterior.
- **LLM Gateway/Provider Adapter:** abstração para trocar provedores, modelos e políticas.

## 2. Diagrama lógico

```mermaid
flowchart TD
    U[Usuário] --> FE[Frontend React]
    FE --> API[Backend Java / Spring Boot]
    API --> DB[(PostgreSQL)]
    API --> AR[Agent Runtime / FastAPI]
    AR --> WF[Workflows LangGraph]
    WF --> LLM[LLM Provider]
    WF --> TOOLS[Tools / MCP]
    WF --> EE[Execution Engine isolado]
    EE --> WS[Workspace temporário]
    EE --> TEST[Testes e comandos]
    AR --> API
    API --> FE
```

## 3. Separação de responsabilidades

O backend Java é a fonte de verdade para entidades de produto e autorização. O runtime Python é responsável pelo estado e execução do workflow de agentes. A engine executa comandos em ambiente descartável, sem assumir autoridade de domínio sobre projetos ou usuários.

## 4. Comunicação

Na primeira versão, Java chama Python por HTTP/REST síncrono para reduzir complexidade operacional. O endpoint deve iniciar ou executar um workflow de forma controlada e retornar um identificador/resultado conforme o contrato acordado.

Quando a duração, volume ou necessidade de recuperação justificar, a execução passa a ser assíncrona, com fila/eventos, checkpoints e workers. Kafka não é requisito da primeira entrega.

## 5. Persistência e ownership

- Java controla `Project`, `Requirement`, `Execution`, aprovações e histórico de produto.
- Python mantém estado técnico do grafo e checkpoints do workflow. O estado durável de execução deve ser reconciliável com o backend.
- Artefatos grandes (patches, logs, relatórios) poderão migrar para object storage; PostgreSQL guarda metadados e referências.

## 6. Evolução arquitetural

Começar com poucos deployables e fronteiras claras. Extrair serviços apenas quando houver motivo mensurável: escala independente, isolamento de segurança, ownership ou ciclo de release.
