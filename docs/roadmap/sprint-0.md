# Sprint 0 — Fundação do DevSquad AI

**Objetivo:** estabelecer a base de documentação e decisões para iniciar o desenvolvimento com clareza.

## 1. Definição oficial do produto

Construir uma plataforma de engenharia de software assistida por IA que coordena agentes especializados para transformar requisitos em código e artefatos verificáveis, com execução controlada, rastreabilidade e aprovação humana.

## 2. Primeira decisão arquitetural

Adotar arquitetura híbrida:
- Java + Spring Boot para backend de produto e control plane.
- Python + FastAPI + LangGraph para Agent Runtime.
- PostgreSQL para persistência operacional.
- React + TypeScript para frontend futuro.
- Execution Engine isolado para comandos e testes.
- REST na integração inicial.

## 3. Arquitetura inicial — visão C4

A documentação C4 está dividida em:
- Nível 1: contexto do sistema.
- Nível 2: containers.
- Nível 3: componentes principais.

Consulte os documentos específicos na pasta `docs/architecture/`.

## 4. Fluxo de uma execução

Usuário submete demanda → backend registra execução → runtime inicia workflow → Product refina → Architect desenha → Planner decompõe → usuário aprova quando exigido → Developer implementa → sandbox executa testes → QA e Security verificam → Reviewer avalia → Documentation consolida → usuário recebe relatório e aprova entrega.

## 5. Entregáveis da Sprint 0

- [x] Visão e escopo documentados.
- [x] Requisitos funcionais e não funcionais documentados.
- [x] Arquitetura C4 proposta.
- [x] Responsabilidades de Java e Python descritas.
- [x] Squad e workflow documentados.
- [x] Modelo de dados conceitual.
- [x] Contratos iniciais de comunicação.
- [x] ADRs iniciais.
- [x] Roadmap integrado.
- [x] Backlog inicial.
- [ ] Revisão final das decisões pelo mantenedor.
- [ ] Publicação da documentação no repositório GitHub.

## 6. Critério de conclusão

A Sprint 0 termina quando a documentação estiver versionada no GitHub, decisões iniciais estiverem revisadas e o primeiro backlog de implementação estiver priorizado.

## 7. Próxima sprint

A Sprint 1 implementará o esqueleto do monorepo: Spring Boot, FastAPI, PostgreSQL local, health checks e primeira chamada HTTP entre Java e Python.
