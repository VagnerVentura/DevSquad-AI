# ADR-003 — Usar LangGraph para workflows de agentes

- **Status:** Proposto
- **Data:** 2026-12-28

## Contexto

A squad precisa de estado, transições explícitas, branching, retomada e pontos de intervenção humana. Um conjunto de chamadas LLM independentes não oferece sozinho essa coordenação.

## Alternativas

1. Orquestração manual com código Python.
2. LangGraph.
3. Framework multiagente alternativo ou implementação própria.

## Decisão

Adotar LangGraph como tecnologia inicial de workflow no Agent Runtime.

## Consequências

**Positivas:** grafos explícitos, estado compartilhado, nós especializados e suporte a padrões de checkpoint/human-in-the-loop.

**Negativas:** dependência de framework, curva de aprendizado e necessidade de testar comportamento e persistência.

O fluxo de controle não deve ficar escondido em prompts. Regras críticas devem ser código determinístico.
