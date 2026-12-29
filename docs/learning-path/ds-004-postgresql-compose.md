# DS-004 — PostgreSQL local com Docker Compose

## Objetivo

Disponibilizar um banco relacional local, persistente e verificável para as
próximas etapas do control plane. Esta tarefa prepara a infraestrutura; ela
**não conecta** o backend ao banco nem cria tabelas do produto.

## Conceitos

**PostgreSQL** é um banco relacional que organiza dados em tabelas e suporta
transações e integridade referencial. Ele foi proposto no ADR-004 para dados
como projetos e execuções; a decisão arquitetural ainda está marcada como proposta.

**Container** é um processo executado a partir de uma imagem com dependências
empacotadas. **Docker Compose** descreve esse serviço e seus recursos em YAML
para que o mesmo ambiente seja reproduzível por outros desenvolvedores.

Um **volume nomeado** guarda os arquivos do banco fora do ciclo de vida do
container. Remover e recriar o container não apaga o volume; remover o volume,
porém, apaga os dados. Volume local não é backup.

Um **health check** é uma verificação periódica executada pelo Docker.
`pg_isready` informa se o servidor PostgreSQL está aceitando conexões; isso não
prova que a aplicação consegue autenticar, que existem tabelas ou que o sistema
inteiro está pronto.

## Como funciona

1. O Compose lê `compose.yaml` e substitui as variáveis definidas em `.env`.
   O arquivo `.env.example` contém somente valores fictícios de desenvolvimento.
2. O serviço inicia a imagem `postgres:17.7` e fornece usuário, senha e nome do
   banco ao processo de inicialização da imagem.
3. Na primeira inicialização de um volume vazio, a imagem cria o usuário e o
   banco informados. Em inicializações posteriores, reutiliza os dados do volume.
4. A porta é publicada em `127.0.0.1`, não em todas as interfaces do host.
5. O Docker executa periodicamente `pg_isready` e apresenta o estado `healthy`
   quando a verificação é bem-sucedida.

Os cifrões duplicados em `$$` impedem que o Compose substitua essas variáveis
no health check: a expansão acontece dentro do container.

## Alternativas, decisão e trade-offs

- **Instalar PostgreSQL diretamente:** evita containers, mas exige administrar
  instalação e versão em cada máquina.
- **Compose e volume nomeado:** reduz diferenças de setup e mantém o banco
  separado do código. Foi escolhido por simplicidade local, em linha com o ADR.
- **Banco gerenciado:** útil em outros ambientes, mas desnecessário nesta fase.

A versão da imagem está explícita, mas uma tag não garante imutabilidade como um
digest. Um volume oferece persistência local, não alta disponibilidade ou backup.
O usuário criado pela imagem é administrador do banco: use-o somente localmente,
sem dados reais; papéis de menor privilégio serão necessários em outros ambientes.
Compose não é sandbox de execução de código gerado.

## Arquivos

- `compose.yaml`: serviço PostgreSQL, porta, volume e health check.
- `.env.example`: nomes de variáveis e valores fictícios para desenvolvimento.
- `docs/operations/local-environment.md`: instruções de operação local.
- `docs/backlog/initial-backlog.md`: acompanhamento do item DS-004.

## Como executar e validar

Na raiz do repositório, com Docker e Compose funcionais, crie `.env` a partir
do exemplo apenas se ele ainda não existir:

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
docker compose config --quiet
docker compose up -d
docker compose ps
docker compose exec -T postgres pg_isready -U devsquad -d devsquad
```

Se Docker estiver instalado dentro do WSL, na mesma pasta do projeto, use
`wsl -- docker compose` no lugar de `docker compose`. O health check deve
aparecer como `healthy`; o `pg_isready` deve indicar que o servidor aceita
conexões. O comando acima usa os nomes do exemplo: ajuste-os se mudar `.env`.

Para parar os serviços sem apagar o volume, execute `docker compose down`.
Não use `down --volumes` se quiser preservar dados. Alterar usuário, senha ou
nome do banco no `.env` não recria automaticamente dados de um volume existente.

Na implementação, a validação foi realizada com Docker e Compose no WSL, em um
projeto temporário e porta alternativa: o serviço ficou `healthy`, uma consulta
TCP autenticada retornou `1` e o valor `42` permaneceu após remover e recriar
o container. Os recursos temporários dessa validação foram removidos ao final.

## Relação com as disciplinas

Esta entrega exercita **AI Platform Engineering**: provisionamento local,
configuração, persistência, health checks e limites de segurança. Ela fornece a
base para rastreabilidade futura, mas ainda não implementa agentes nem IA.
