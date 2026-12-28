# Requisitos funcionais e não funcionais

**Status:** baseline inicial; os requisitos serão refinados conforme protótipos e testes.

## 1. Requisitos funcionais

| ID | Requisito | Prioridade MVP |
|---|---|---|
| FR-001 | Criar e consultar projetos | Alta |
| FR-002 | Registrar demanda, contexto e critérios de aceite | Alta |
| FR-003 | Iniciar uma execução associada a uma demanda | Alta |
| FR-004 | Acompanhar estado e etapa atual da execução | Alta |
| FR-005 | Refinar requisitos e registrar dúvidas/assunções | Alta |
| FR-006 | Gerar plano de tarefas ordenado e rastreável | Alta |
| FR-007 | Produzir proposta arquitetural | Alta |
| FR-008 | Gerar ou alterar arquivos em workspace controlado | Alta |
| FR-009 | Executar testes em ambiente isolado | Alta |
| FR-010 | Produzir revisão de qualidade e segurança | Alta |
| FR-011 | Consolidar relatório e artefatos da execução | Alta |
| FR-012 | Solicitar aprovação ou rejeição humana | Alta |
| FR-013 | Consultar histórico de execuções | Alta |
| FR-014 | Registrar eventos, erros e consumo de modelo | Média |
| FR-015 | Integrar com GitHub para branch/PR | Posterior |
| FR-016 | Permitir seleção de provedor/modelo por política | Posterior |
| FR-017 | Recuperar workflow de checkpoints após falha | Posterior |

## 2. Requisitos não funcionais

| ID | Categoria | Requisito |
|---|---|---|
| NFR-001 | Segurança | Código gerado deve executar fora do processo da API e em ambiente isolado. |
| NFR-002 | Segurança | Credenciais não devem ser incluídas em prompts, logs ou workspaces. |
| NFR-003 | Segurança | Ferramentas devem aplicar autorização e princípio do menor privilégio. |
| NFR-004 | Segurança | Acesso de rede do sandbox deve ser negado por padrão. |
| NFR-005 | Rastreabilidade | Cada execução deve possuir identificador e histórico de etapas. |
| NFR-006 | Rastreabilidade | Registrar versões de prompt, modelo, ferramentas e artefatos relevantes. |
| NFR-007 | Confiabilidade | Falhas transitórias devem ter política explícita de retry e timeout. |
| NFR-008 | Confiabilidade | Operações repetidas devem ser seguras ou protegidas por idempotência. |
| NFR-009 | Qualidade | Resultados de QA devem conter comandos, status e evidências. |
| NFR-010 | Performance | Medir latência por etapa, duração total e tempo de chamadas LLM. |
| NFR-011 | Custo | Medir tokens de entrada/saída e custo estimado por execução. |
| NFR-012 | Escalabilidade | Permitir separar API, runtime e workers conforme a carga justificar. |
| NFR-013 | Manutenibilidade | Contratos entre serviços devem ser versionados e testados. |
| NFR-014 | Observabilidade | Logs estruturados, métricas e tracing distribuído. |
| NFR-015 | Portabilidade | Execução local deve ser reproduzível com Docker Compose. |
| NFR-016 | Privacidade | Minimizar dados enviados a provedores externos e documentar retenção. |

## 3. Regras de negócio iniciais

- Uma execução pertence a um projeto e a uma demanda.
- Uma execução possui estado global e etapas individuais.
- Uma etapa só pode iniciar quando suas dependências forem satisfeitas.
- O workflow deve poder pausar aguardando informação ou aprovação humana.
- Uma execução não deve ser considerada concluída apenas porque o LLM respondeu; critérios de validação precisam ser avaliados.
- Falhas devem ser classificadas, persistidas e expostas ao usuário.
- Ações externas de alto impacto devem exigir aprovação explícita.

## 4. Estados iniciais sugeridos

Execução: `CREATED`, `QUEUED`, `RUNNING`, `WAITING_FOR_INPUT`, `WAITING_FOR_APPROVAL`, `SUCCEEDED`, `FAILED`, `CANCELLED`.

Etapa: `PENDING`, `RUNNING`, `SUCCEEDED`, `FAILED`, `SKIPPED`, `WAITING`.

Os enums são uma proposta inicial. A implementação deverá definir transições válidas e testar cada transição.
