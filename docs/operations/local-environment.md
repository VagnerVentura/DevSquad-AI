# Ambiente local — plano inicial

**Status:** especificação de ambiente local; o backend Spring Boot já possui uma validação executável, mas PostgreSQL e Compose ainda não foram implementados.

## Ferramentas de desenvolvimento

- Git.
- Java 21.
- Maven 3.9+ ou wrapper Maven do projeto.
- Python 3.12+.
- Docker Desktop.
- IntelliJ IDEA ou editor equivalente para Java.
- VS Code ou editor equivalente para Python e documentação.

As versões finais devem ser fixadas nos arquivos de build e documentadas quando a Sprint 1 começar.

## Serviços locais previstos

| Serviço | Porta sugerida | Observação |
|---|---:|---|
| Backend Spring Boot | 8080 | API principal |
| Agent Runtime FastAPI | 8000 | API interna de agentes |
| PostgreSQL | 5432 | Persistência local |

As portas são propostas e podem ser alteradas para evitar conflitos.

## Docker Compose

O Compose inicial deverá subir PostgreSQL com:
- imagem versionada;
- volume nomeado para persistência;
- health check;
- usuário e senha fornecidos por variáveis de ambiente;
- banco de desenvolvimento sem dados reais;
- nenhuma credencial real commitada.

Em etapas posteriores, pode incluir backend e runtime como serviços containerizados.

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

### Próximos serviços

- verificar conectividade com PostgreSQL quando o Compose existir;
- executar teste de integração Java → Python;
- verificar logs e correlation ID.

## Limites

O ambiente local é para desenvolvimento e testes controlados. Não executar código de terceiros ou gerado sem isolamento adequado, e não expor portas internas publicamente.
