# ADR-001 — Adotar monorepo

- **Status:** Proposto
- **Data:** 2026-12-28

## Contexto

O produto terá componentes Java, Python, frontend, infraestrutura e documentação. No início, esses componentes evoluirão em conjunto e serão mantidos por uma equipe pequena.

## Alternativas

1. Monorepo.
2. Repositórios separados por serviço.
3. Monorepo apenas para código e repositório separado para infraestrutura.

## Decisão

Adotar monorepo inicialmente, com diretórios e ownership claros.

## Consequências

**Positivas:** visão integrada, documentação centralizada, mudanças coordenadas e setup local mais simples.

**Negativas:** pipelines podem precisar de execução seletiva; permissões e releases independentes podem ficar mais complexos com o crescimento.

A separação em repositórios poderá ser reconsiderada quando autonomia de deploy, equipes ou permissões justificarem.
