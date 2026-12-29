# Ambiente local — plano inicial

**Status:** backend, Agent Runtime e PostgreSQL local possuem implementações mínimas. O backend já consulta o health check do runtime; ainda não há integração com o banco.

## Ferramentas de desenvolvimento

- Git.
- Java 21.
- Maven 3.9+ ou wrapper Maven do projeto.
- Python 3.12+.
- Docker Desktop.
- IntelliJ IDEA ou editor equivalente para Java.
- VS Code ou editor equivalente para Python e documentação.

As versões implementadas estão nos arquivos de build e no Compose. As demais
continuam propostas até sua implementação.

## Serviços locais previstos

| Serviço | Porta sugerida | Observação |
|---|---:|---|
| Backend Spring Boot | 8080 | API principal |
| Agent Runtime FastAPI | 8000 | API interna de agentes |
| PostgreSQL | 5432 | Persistência local |

As portas são propostas e podem ser alteradas para evitar conflitos.

## PostgreSQL via Docker Compose

O `compose.yaml` inicia `postgres:17.7` com volume nomeado, health check e porta
local `127.0.0.1:5432` por padrão. Na raiz do projeto:

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
docker compose config --quiet
docker compose up -d
docker compose ps
docker compose exec -T postgres pg_isready -U devsquad -d devsquad
```

Se Docker estiver no Ubuntu/WSL, execute os comandos da raiz do projeto
substituindo `docker compose` por `wsl -- docker compose`. O `ps` deve mostrar
`healthy`; ajuste usuário e banco no comando `pg_isready` se alterar o exemplo.

O `.env.example` contém apenas valores fictícios para desenvolvimento local sem
dados reais. Altere `POSTGRES_PORT` no `.env` se a porta estiver ocupada. As
variáveis de inicialização só criam usuário, senha e banco em um volume vazio;
alterá-las depois não modifica o banco já inicializado.

Para parar e remover o container sem excluir dados, execute `docker compose down`
(ou `wsl -- docker compose down`). O volume persiste; removê-lo apaga os dados.
Em etapas posteriores, o Compose pode incluir backend e runtime.

## Configuração

O `.env.example` documenta valores fictícios. O Compose lê `.env` na raiz para o
PostgreSQL; backend e runtime iniciados diretamente **não carregam esse arquivo**.
Para eles, defina as variáveis no terminal que inicia cada processo:

| Serviço | Variáveis | Padrões |
|---|---|---|
| Backend | `SERVER_ADDRESS`, `SERVER_PORT` | `127.0.0.1`, `8080` |
| Cliente do runtime no backend | `AGENT_RUNTIME_BASE_URL`, `AGENT_RUNTIME_CONNECT_TIMEOUT_MS`, `AGENT_RUNTIME_READ_TIMEOUT_MS` | `http://127.0.0.1:8000`, `2000`, `3000` |
| Runtime | `UVICORN_HOST`, `UVICORN_PORT` | `127.0.0.1`, `8000` |
| PostgreSQL | `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_DB`, `POSTGRES_PORT` | Exemplo local no `.env.example` |

Exemplo de porta alternativa para o backend, no terminal que o inicia:

```powershell
$env:SERVER_ADDRESS = '127.0.0.1'
$env:SERVER_PORT = '18080'
```

Para o runtime, em seu próprio terminal:

```powershell
$env:UVICORN_HOST = '127.0.0.1'
$env:UVICORN_PORT = '18000'
```

Os comandos de inicialização abaixo usam esses valores quando definidos. Ajuste
as URLs de verificação para as portas escolhidas. No Uvicorn, opções explícitas
`--host` e `--port` têm precedência sobre as variáveis de ambiente.

O `.env` é ignorado pelo Git, mas não é um cofre: nunca versione credenciais
reais nem as registre em logs. Separe configurações e segredos de desenvolvimento,
teste e produção. Só exponha serviços fora do localhost após avaliar autorização
e controles de rede. Consulte o [guia didático da DS-005](../learning-path/ds-005-configuracao-externa.md).

## Comandos de validação

### Backend implementado

```powershell
cd backend
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Em outro terminal:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/actuator/health"
```

A resposta esperada inclui `status = UP`.

### Agent Runtime implementado

```powershell
cd agent-orchestrator
.\.venv\Scripts\python.exe -m pytest
.\.venv\Scripts\python.exe -m uvicorn app.main:app
```

Em outro terminal:

```powershell
Invoke-RestMethod -Uri "http://127.0.0.1:8000/health"
```

A resposta esperada é `status = UP`.

### Integração backend → runtime

Inicie o runtime e o backend em terminais separados conforme os comandos acima.
No terminal do backend, se o runtime usar outra porta, defina antes de iniciar:

```powershell
$env:AGENT_RUNTIME_BASE_URL = 'http://127.0.0.1:18000'
```

Em outro terminal, consulte:

```powershell
Invoke-WebRequest -Uri 'http://127.0.0.1:8080/api/v1/runtime/health' -UseBasicParsing
```

Com o runtime disponível, a resposta é HTTP 200 e contém `{"status":"UP"}`.
O cabeçalho `X-Correlation-Id` identifica a chamada; é possível fornecer um
UUID nesse cabeçalho ou deixar o backend criá-lo. Se o runtime estiver desligado,
o backend retorna HTTP 502 e erro estruturado. Os timeouts em milissegundos
devem ser positivos. A integração ainda não tem autenticação serviço-a-serviço;
não a exponha fora de ambiente local.

### Próximas integrações

- conectar o backend ao PostgreSQL e testar a integração;
- adicionar autenticação entre serviços e tracing distribuído antes de exposição externa.

## Limites

O ambiente local é para desenvolvimento e testes controlados. Não executar código de terceiros ou gerado sem isolamento adequado, e não expor portas internas publicamente.
