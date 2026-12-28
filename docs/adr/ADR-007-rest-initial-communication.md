# ADR-007 — REST para comunicação inicial Java → Python

- **Status:** Proposto
- **Data:** 2026-12-28

## Contexto

Na primeira fase, o objetivo é validar integração entre backend e runtime sem adicionar infraestrutura distribuída prematuramente.

## Alternativas

1. HTTP/REST síncrono.
2. Mensageria desde a primeira versão.
3. gRPC.

## Decisão

Usar HTTP/REST com contratos versionados, timeouts, correlação e erros padronizados.

## Consequências

**Positivas:** simples de depurar e executar localmente, com baixo custo operacional inicial.

**Negativas:** requisições longas não devem manter conexões abertas indefinidamente; será necessário evoluir para execução assíncrona quando o workflow justificar.

Kafka ou outra mensageria será avaliada quando houver necessidade real de desacoplamento, volume, buffering ou recuperação.
