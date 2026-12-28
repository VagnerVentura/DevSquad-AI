# Visão e escopo do produto

**Status:** proposta para validação na Sprint 0.

## 1. Visão

O DevSquad AI será uma plataforma de engenharia de software assistida por IA que recebe uma demanda de desenvolvimento, organiza um fluxo de trabalho com agentes especializados e entrega artefatos verificáveis: análise, plano, decisões arquiteturais, código, testes, relatórios e, futuramente, Pull Requests.

A plataforma não pretende substituir a responsabilidade de engenharia humana. Seu objetivo é reduzir trabalho repetitivo, acelerar exploração e implementação e tornar o processo assistido por IA auditável e controlável.

## 2. Problema

Transformar uma necessidade de negócio em software exige várias atividades conectadas: entendimento do domínio, refinamento de requisitos, arquitetura, planejamento, implementação, testes, revisão, segurança e documentação. O uso isolado de um chatbot não garante continuidade de contexto, coordenação entre atividades, execução reproduzível nem evidências de qualidade.

O DevSquad AI organiza essas atividades como um workflow com estado, papéis especializados, ferramentas controladas e pontos de aprovação.

## 3. Usuários-alvo

- Desenvolvedores que desejam acelerar tarefas de engenharia.
- Tech leads e arquitetos que precisam revisar propostas e mudanças.
- Times pequenos que precisam de apoio em análise, implementação e testes.
- Estudantes e profissionais que desejam aprender engenharia de software com IA e sistemas multiagentes.

## 4. Proposta de valor

- Um fluxo estruturado do requisito ao resultado.
- Especialização de agentes por responsabilidade.
- Histórico de execução e rastreabilidade.
- Integração com ferramentas de desenvolvimento.
- Execução e validação em ambiente isolado.
- Controle humano sobre decisões e ações relevantes.

## 5. Escopo do MVP

1. Criar e consultar projetos.
2. Registrar uma demanda com descrição e critérios de aceite.
3. Iniciar uma execução de workflow.
4. Refinar requisito e apontar dúvidas.
5. Gerar plano de tarefas e proposta de arquitetura.
6. Gerar alterações em um workspace controlado.
7. Executar testes e coletar resultados em sandbox.
8. Produzir revisão técnica e relatório.
9. Permitir aprovação ou rejeição humana.
10. Consultar histórico e artefatos de execução.

O MVP pode começar sem interface gráfica completa: API, runtime e documentação serão suficientes para validar o fluxo técnico inicial.

## 6. Fora do escopo inicial

- Autonomia irrestrita para alterar sistemas de produção.
- Deploy automático em produção.
- Acesso livre à internet ou à máquina host pelo código gerado.
- Suporte a todas as linguagens e frameworks desde o primeiro release.
- Treinamento de modelos fundacionais próprios.
- Otimização multi-cloud e alta disponibilidade antes da validação do produto.
- Substituição integral de revisão e aprovação humanas.

## 7. Princípios de produto

- **Human-in-the-loop:** o usuário permanece responsável por aprovações.
- **Evidence-first:** conclusões de QA e revisão devem apontar evidências.
- **Reprodutibilidade:** entradas, versões, ferramentas e resultados devem ser rastreáveis.
- **Provider-agnostic:** modelos devem ser substituíveis sem reescrever o domínio.
- **Secure by default:** permissões mínimas, isolamento e limites de consumo.
- **Incremental delivery:** validar uma capacidade ponta a ponta antes de ampliar a complexidade.

## 8. Critérios de sucesso do MVP

- Uma demanda consegue percorrer o workflow básico até um relatório final.
- O sistema mantém estado e histórico da execução.
- O código gerado não é executado no processo da API ou do runtime.
- Testes são executados em ambiente isolado com limites configurados.
- O usuário consegue aprovar ou rejeitar a proposta.
- Falhas são classificadas e apresentadas sem perder rastreabilidade.
- Latência, tokens e custo podem ser medidos por execução.
