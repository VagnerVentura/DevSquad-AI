# ADR-006 — Manter camada agnóstica de provedor LLM

- **Status:** Proposto
- **Data:** 2026-12-28

## Contexto

O produto poderá usar provedores comerciais, serviços gerenciados ou modelos locais. Preço, latência, disponibilidade e capacidade variam.

## Alternativas

1. Acoplar diretamente a um único SDK.
2. Criar uma abstração própria mínima.
3. Adotar gateway externo desde o início.

## Decisão

Criar uma interface/adaptador mínimo no Agent Runtime, mantendo modelos e provedores configuráveis. Evitar abstração genérica excessiva antes de existirem dois provedores reais.

## Consequências

**Positivas:** facilita testes, fallback planejado e comparação de modelos.

**Negativas:** recursos específicos de cada provedor podem exigir extensões e capacidades não equivalentes.

Registrar provider, model, versão de prompt e uso por invocação.
