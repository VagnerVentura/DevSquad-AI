# DS-005 — Configuração externa dos serviços

## Objetivo

Permitir alterar endereços e portas locais sem editar o código, mantendo valores
de exemplo separados de segredos. A entrega cobre as configurações que já existem:
backend, servidor do Agent Runtime e PostgreSQL local. Ela não cria conexão entre
os serviços nem implementa um gerenciador de segredos.

## Conceitos

Uma **variável de ambiente** é um par nome-valor disponibilizado a um processo.
O processo filho normalmente recebe uma cópia das variáveis de seu terminal.
Alterar a variável em outro terminal não altera um servidor já iniciado: é
necessário iniciá-lo novamente.

O arquivo `.env` é um arquivo local de configuração, não um recurso universal
do sistema operacional. Nesta entrega:

- o Docker Compose lê o `.env` da raiz para configurar PostgreSQL;
- Spring Boot e Uvicorn iniciados diretamente **não carregam esse arquivo**.
  Suas variáveis devem ser definidas no ambiente do respectivo processo;
- `.env.example` documenta os nomes e valores fictícios; copiar o exemplo não
  exporta automaticamente as variáveis para os processos Java ou Python.

## Como funciona

| Componente | Variáveis | Padrão |
|---|---|---|
| Backend Spring Boot | `SERVER_ADDRESS`, `SERVER_PORT` | `127.0.0.1`, `8080` |
| Servidor Uvicorn | `UVICORN_HOST`, `UVICORN_PORT` | `127.0.0.1`, `8000` |
| PostgreSQL via Compose | `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_DB`, `POSTGRES_PORT` | Valores fictícios em `.env.example`; porta `5432` |

No backend, `server.address=${SERVER_ADDRESS:127.0.0.1}` significa: use
`SERVER_ADDRESS` se definida; caso contrário, use `127.0.0.1`. A porta usa o
mesmo mecanismo. Antes desta entrega, o backend não limitava explicitamente a
interface de escuta; agora o padrão é local por segurança. Para uma implantação
que precise de outra interface, configure-a explicitamente após avaliar a
exposição e os controles de acesso.

O Uvicorn já entende `UVICORN_HOST` e `UVICORN_PORT`, portanto não precisamos
criar um leitor de configurações no Agent Runtime. Argumentos explícitos
`--host` e `--port` prevalecem sobre essas variáveis. A opção `--env-file` do
Uvicorn é para configuração da aplicação ASGI, não para suas próprias opções
`UVICORN_*`.

O Compose usa as variáveis PostgreSQL na inicialização; não as transfere ao
backend ou runtime executados fora dele. As credenciais do exemplo são
deliberadamente fictícias e adequadas apenas para desenvolvimento sem dados reais.

## Alternativas, decisão e trade-offs

- **Valores fixos no código:** são simples, mas exigem edição e novo build para
  mudar o ambiente.
- **Configuração nativa via ambiente:** foi escolhida porque Spring Boot,
  Uvicorn e Compose já oferecem suporte, sem dependências nem camada própria.
- **Biblioteca central ou serviço de secrets:** pode ser útil em ambientes
  compartilhados, mas seria prematuro para a fundação local.

Variáveis de ambiente podem ser expostas a processos ou ferramentas com acesso
ao ambiente. `.env` está ignorado pelo Git, mas isso não o torna um cofre:
não use credenciais reais no exemplo, em logs ou no repositório. Para produção,
defina uma estratégia de segredos e acesso mínimo apropriada ao ambiente.

## Arquivos

- `.env.example`: nomes e valores locais exemplificativos.
- `backend/src/main/resources/application.properties`: endereço e porta do
  backend, com padrões locais.
- `backend/src/test/java/com/devsquad/backend/ExternalConfigurationTests.java`:
  testa a resolução das propriedades do backend.
- `agent-orchestrator/tests/test_server_configuration.py`: testa a leitura das
  variáveis pela interface de linha de comando do Uvicorn.
- `docs/operations/local-environment.md`: instruções de operação e segurança.

## Como executar e validar

Em um terminal PowerShell, na raiz do repositório, para mudar a porta do backend:

```powershell
cd backend
$env:SERVER_ADDRESS = '127.0.0.1'
$env:SERVER_PORT = '18080'
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Em outro terminal, execute
`Invoke-RestMethod http://127.0.0.1:18080/actuator/health`.
Após encerrar o backend, em um terminal separado para o runtime:

```powershell
cd agent-orchestrator
$env:UVICORN_HOST = '127.0.0.1'
$env:UVICORN_PORT = '18000'
.\.venv\Scripts\python.exe -m pytest
.\.venv\Scripts\python.exe -m uvicorn app.main:app
```

Em outro terminal, execute `Invoke-RestMethod http://127.0.0.1:18000/health`.
As duas respostas devem incluir `status: UP`. Os comandos pressupõem as
dependências locais já instaladas; veja o guia de ambiente local para o setup.
As variáveis permanecem no terminal em que foram definidas até serem removidas
ou o terminal ser fechado.

Na implementação, os testes Java e Python passaram, a configuração do Compose
continuou válida e ambos os serviços responderam nas portas alternativas acima.

## Relação com as disciplinas

Esta entrega exercita **AI Platform Engineering**: configuração por ambiente,
portabilidade, menor exposição de rede e tratamento de segredos. Essas práticas
serão necessárias quando o runtime receber provedores de IA, mas nenhum
provedor ou agente foi implementado nesta tarefa.
