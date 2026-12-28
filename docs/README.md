# Índice de documentação

Esta documentação é a referência funcional, arquitetural e de evolução do DevSquad AI. Ela deve ser atualizada junto com o produto.

## Documento de continuidade entre assistentes

- `../AI_HANDOFF_CONTEXT.md`: contexto mestre para outro cliente de IA assumir o projeto, entender decisões e identificar de onde continuar.

## Organização

- `product/`: visão, escopo, personas e requisitos.
- `architecture/`: arquitetura C4, responsabilidades, dados, contratos, fluxo e segurança.
- `agents/`: squad, papéis e regras de colaboração.
- `roadmap/`: fases, marcos e Sprint 0.
- `backlog/`: épicos e itens iniciais de trabalho.
- `adr/`: decisões arquiteturais registradas.
- `learning-path/`: trilhas de aprendizado nas três disciplinas.
- `operations/`: ambiente local, execução e operação.

## Como manter

- Use Markdown (`.md`) para documentação.
- Atualize o documento afetado quando uma decisão ou comportamento mudar.
- Registre decisões estruturais em um ADR, incluindo contexto, alternativas, decisão e consequências.
- Marque itens como **proposto**, **aprovado**, **em andamento** ou **implementado**. Não descreva uma intenção como funcionalidade pronta.
- Mantenha exemplos de contratos sincronizados com os schemas e testes reais quando forem implementados.
- Prefira diagramas Mermaid versionados em vez de imagens difíceis de manter.
