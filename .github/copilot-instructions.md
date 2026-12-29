# Instruções do DevSquad AI

- Para cada implementação, crie em `docs/learning-path/` um Markdown didático
  explicando objetivo, conceitos, funcionamento, alternativas, decisão,
  implementação, validação e trade-offs. Atualize também a documentação de uso.
- Para cada feature, trabalhe em uma branch própria e abra um PR para `main`
  contendo código, testes e o documento de aprendizado. Não faça merge automático.
- Após confirmar o merge do PR anterior, atualize `main` e crie a branch da
  próxima feature a partir dela. Preserve alterações preexistentes e peça
  orientação quando impedirem a separação segura das mudanças.
- O agente `.github/agents/mentor-engenharia.agent.md` detalha esse fluxo.
- Respeite as fronteiras de segurança de
  `docs/architecture/security-and-isolation.md`: código gerado não executa no
  processo do backend ou runtime; ferramentas exigem autorização no servidor;
  sandbox exige isolamento e limites; ações de alto impacto exigem aprovação.
