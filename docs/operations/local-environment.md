# Ambiente local — plano inicial

**Status:** backend, Agent Runtime e PostgreSQL local possuem implementações mínimas independentes; as integrações entre eles ainda não foram implementadas.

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

- Manter `.env.example` com nomes de variáveis e valores fictícios.
- Ignorar `.env` no Git.
- Nunca commitar chaves de API, tokens do GitHub ou credenciais.
- Separar configuração local, teste e produção.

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
.\.venv\Scripts\python.exe -m uvicorn app.main:app --host 127.0.0.1 --port 8000
```

Em outro terminal:

```powershell
Invoke-RestMethod -Uri "http://127.0.0.1:8000/health"
```

A resposta esperada é `status = UP`.

### Próximas integrações

- conectar o backend ao PostgreSQL e testar a integração;
- executar teste de integração Java → Python;
- verificar logs e correlation ID.

## Limites

O ambiente local é para desenvolvimento e testes controlados. Não executar código de terceiros ou gerado sem isolamento adequado, e não expor portas internas publicamente.
