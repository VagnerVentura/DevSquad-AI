# ADR-002 — Separar Backend Java e Agent Runtime Python

- **Status:** Proposto
- **Data:** 2026-12-28

## Contexto

Java/Spring Boot é adequado ao backend transacional e integrações do produto. O ecossistema Python oferece bibliotecas maduras para workflows e aplicações de IA, incluindo LangGraph.

## Alternativas

1. Implementar tudo em Java.
2. Implementar tudo em Python.
3. Arquitetura híbrida Java + Python.

## Decisão

Adotar Java para o control plane e Python para o Agent Runtime, comunicando-se por contratos HTTP versionados.

## Consequências

**Positivas:** aproveita pontos fortes dos ecossistemas e mantém responsabilidades explícitas.

**Negativas:** exige dois runtimes, dois toolchains, observabilidade distribuída e contratos entre linguagens.

A fronteira deve permanecer pequena e estável. Não duplicar regras de domínio nos dois serviços.
