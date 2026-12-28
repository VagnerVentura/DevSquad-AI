# Fluxo de execução da squad

## Fluxo ponta a ponta proposto

```mermaid
flowchart TD
    A[Usuário submete requisito] --> B[Backend valida e cria Execution]
    B --> C[Runtime inicia workflow]
    C --> D[Product Agent: refina requisito]
    D --> E{Informações suficientes?}
    E -->|Não| H[Solicitar esclarecimentos]
    H --> U[Usuário responde]
    U --> D
    E -->|Sim| F[Architect Agent: proposta técnica]
    F --> G[Planner Agent: tarefas e dependências]
    G --> I{Aprovação do plano necessária?}
    I -->|Sim| J[Human-in-the-loop]
    J -->|Rejeitar/ajustar| G
    J -->|Aprovar| K[Developer Agent]
    I -->|Não, por política| K
    K --> L[Execution Engine: testes]
    L --> M[QA Agent]
    M --> N[Security Agent]
    N --> O[Reviewer Agent]
    O --> P{Critérios atendidos?}
    P -->|Não| Q[Retorno controlado para correção]
    Q --> K
    P -->|Sim| R[Documenter Agent]
    R --> S[Relatório final e aprovação humana]
```

## Etapas

1. **Intake:** validar projeto, demanda, contexto e permissões.
2. **Refinamento:** extrair objetivo, escopo, restrições, critérios de aceite e dúvidas.
3. **Arquitetura:** sugerir componentes, contratos, dados e riscos.
4. **Planejamento:** decompor em tarefas pequenas, ordenadas e verificáveis.
5. **Aprovação:** solicitar decisão humana em pontos definidos pela política.
6. **Implementação:** gerar patchs em workspace controlado.
7. **Execução:** executar comandos/testes no sandbox.
8. **QA e segurança:** verificar critérios, testes, vulnerabilidades e políticas.
9. **Revisão:** avaliar consistência e qualidade das mudanças.
10. **Documentação:** registrar decisões, uso e limitações.
11. **Entrega:** consolidar diff, evidências, relatório e próxima ação.

## Regras do workflow

- Cada etapa deve produzir saída estruturada, não apenas texto livre.
- Cada saída deve indicar evidências, incertezas e itens não resolvidos.
- Repetições devem ter limite de tentativas e orçamento de tokens.
- O workflow deve ter timeout global e por etapa.
- Erros transitórios podem ser repetidos conforme política; erros de validação não devem entrar em retry infinito.
- Aprovação humana deve ser uma transição explícita de estado.
- O grafo deve permitir checkpoint e retomada quando isso for implementado.

## Papel do orquestrador

O orquestrador será inicialmente um workflow explícito no LangGraph, e não um agente geral com liberdade para decidir qualquer ação. O grafo define sequência, condições, limites e pontos de aprovação. Agentes especializados executam tarefas delimitadas.
