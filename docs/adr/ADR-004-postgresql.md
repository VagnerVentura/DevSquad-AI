# ADR-004 — PostgreSQL como persistência inicial

- **Status:** Proposto
- **Data:** 2026-12-28

## Contexto

O produto precisa persistir projetos, demandas, execuções, etapas, aprovações e metadados de artefatos. Os dados possuem relacionamentos e transações.

## Alternativas

1. PostgreSQL.
2. Banco documental.
3. Banco relacional e NoSQL desde o início.

## Decisão

Usar PostgreSQL como banco operacional inicial. Avaliar pgvector quando existir caso de uso real para embeddings e busca semântica.

## Consequências

**Positivas:** transações, integridade relacional, JSONB quando útil e ecossistema maduro.

**Negativas:** será necessário desenhar retenção e separar artefatos grandes do banco.

Não introduzir múltiplos bancos sem necessidade demonstrada.
