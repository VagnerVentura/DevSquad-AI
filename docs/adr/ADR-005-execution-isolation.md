# ADR-005 — Executar código em ambiente isolado

- **Status:** Proposto
- **Data:** 2026-12-28

## Contexto

O Developer Agent poderá produzir código e comandos que precisam ser executados para validação. Essas saídas são não confiáveis.

## Alternativas

1. Executar no processo do backend/runtime.
2. Executar diretamente no host.
3. Executar em workspace isolado com limites e políticas.
4. Adotar serviço especializado de sandbox.

## Decisão

A execução deve ocorrer fora do processo da API e do runtime, em ambiente isolado, efêmero e limitado. Docker poderá ser usado no protótipo local, mas não será presumido suficiente para produção.

## Consequências

**Positivas:** reduz impacto de comandos e código não confiáveis e permite limpeza por execução.

**Negativas:** aumenta complexidade operacional, latência e necessidade de políticas de filesystem, rede e recursos.

Antes de produção, realizar threat modeling e escolher tecnologia de isolamento adequada.
