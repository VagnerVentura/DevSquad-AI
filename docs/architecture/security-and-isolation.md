# Segurança e isolamento de execução

## Objetivo

Impedir que código gerado, comandos sugeridos por agentes ou conteúdo malicioso acessem recursos além do necessário.

## Modelo de ameaças inicial

- Prompt injection em requisitos, README, issues ou arquivos do repositório.
- Código gerado malicioso ou acidentalmente destrutivo.
- Exfiltração de segredos por logs, rede ou artefatos.
- Abuso de ferramentas autorizadas.
- Consumo excessivo de CPU, memória, disco, tokens ou tempo.
- Dependências comprometidas.
- Acesso cruzado entre workspaces ou projetos.

## Controles obrigatórios antes de uso não local

1. Executar código fora do processo da API e do Agent Runtime.
2. Criar workspace descartável por execução.
3. Executar como usuário não privilegiado.
4. Limitar CPU, memória, PIDs, disco e duração.
5. Negar rede por padrão; permitir destinos somente por política explícita.
6. Montar apenas diretórios necessários, sem montar o socket Docker do host.
7. Não disponibilizar credenciais de produção ao sandbox.
8. Limpar workspace e recursos mesmo após falha ou timeout.
9. Validar argumentos de ferramentas no servidor, não confiar no LLM.
10. Registrar comandos, resultados e decisões de autorização.
11. Aplicar limites de tamanho a arquivos, logs e artefatos.
12. Considerar runtime de sandbox mais forte que containers Docker comuns antes de produção.

## Human-in-the-loop

Exigir aprovação humana para ações como:
- Alterar branch protegida ou criar PR com mudanças relevantes.
- Executar migrações ou comandos destrutivos.
- Acessar recursos externos não previstos.
- Modificar infraestrutura ou pipelines.
- Publicar/deployar artefatos.

## Observação importante

Docker Compose é adequado para desenvolvimento e prototipação, mas não constitui por si só uma fronteira de segurança suficiente para executar código não confiável em produção. A escolha do isolamento de produção deverá passar por avaliação específica de ameaças.
