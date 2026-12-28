# Squad de agentes

## Princípio

A squad é composta por agentes com responsabilidades delimitadas. O orquestrador controla o fluxo; os agentes não têm autonomia irrestrita para executar qualquer ação ou chamar qualquer ferramenta.

## Agentes propostos

| Agente | Responsabilidade | Entradas | Saídas |
|---|---|---|---|
| Product Agent | Entender e refinar a demanda | Descrição, contexto, projeto | Requisito estruturado, dúvidas, critérios de aceite |
| Architect Agent | Propor desenho técnico | Requisito, contexto do sistema | Arquitetura, componentes, contratos, riscos |
| Planner Agent | Decompor trabalho | Requisito e arquitetura | Plano ordenado, dependências, estimativas relativas |
| Developer Agent | Implementar tarefas | Tarefa, contratos, contexto de código | Patch/diff, explicação e arquivos alterados |
| QA Agent | Validar comportamento | Critérios de aceite, código e testes | Resultado dos testes, lacunas e evidências |
| Security Agent | Avaliar riscos de segurança | Diff, dependências, configuração | Achados classificados e recomendações |
| Reviewer Agent | Revisar qualidade e consistência | Diff, plano, resultados de QA/segurança | Aprovação técnica ou lista de correções |
| Documentation Agent | Atualizar documentação | Mudanças e decisões | Documentação, exemplos e notas de release |

## Orchestrator

O Orchestrator não precisa ser um agente LLM. Ele será um workflow determinístico que:

- Mantém estado e controla transições.
- Decide qual nó executar conforme regras explícitas.
- Aplica limites de tentativas, tempo e custo.
- Solicita input ou aprovação humana.
- Registra eventos e checkpoints.
- Encaminha resultados e erros para os nós apropriados.

## Contrato de saída comum

Cada agente deve produzir um envelope estruturado com:

- `agent`: identificador do papel.
- `status`: `SUCCEEDED`, `NEEDS_INPUT`, `BLOCKED` ou `FAILED`.
- `summary`: resumo curto.
- `artifacts`: referências a saídas produzidas.
- `evidence`: evidências e validações.
- `assumptions`: premissas adotadas.
- `open_questions`: dúvidas pendentes.
- `risks`: riscos identificados.
- `usage`: tokens, duração e modelo, quando disponível.

O schema será formalizado no runtime e compartilhado por contrato versionado.

## Regras de colaboração

- Agentes recebem apenas o contexto necessário.
- Saídas de um agente são validadas antes de alimentar outro.
- O Developer não pode alterar políticas de segurança.
- QA deve validar comportamento, não apenas aceitar a explicação do Developer.
- Security deve revisar o diff e configurações relevantes.
- Reviewer deve considerar evidências e critérios, não somente a confiança do agente.
- A decisão final sobre ações relevantes pertence ao usuário.
