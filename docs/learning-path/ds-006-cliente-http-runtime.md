# DS-006 — Cliente HTTP Java → Agent Runtime

## Objetivo e resultado

Criar a primeira comunicação entre o control plane Java e o Agent Runtime Python.
O backend oferece `GET /api/v1/runtime/health`, que consulta o `GET /health`
existente no runtime. Isso demonstra uma chamada entre processos distintos;
**não** inicia workflow, chama modelos ou executa código gerado.

## Conceitos fundamentais

**Cliente e servidor HTTP:** o backend atua como cliente ao enviar uma
requisição ao runtime; o runtime é o servidor dessa chamada. Para o usuário,
o backend é o servidor que recebe a requisição inicial.

**Contrato:** os dois serviços precisam concordar sobre rota, método e resposta.
Nesta etapa, o cliente aceita HTTP 200, conteúdo JSON de até 4096 bytes e
`{"status":"UP"}`. Também rejeita JSON inválido, dados adicionais após o JSON
e redirecionamentos. O limite reduz consumo de memória ao ler uma resposta
inesperada; não transforma a rede em uma fronteira de segurança completa.
O fluxo é fechado antes da limpeza do cliente Spring para evitar que ele esvazie
uma resposta rejeitada que continue enviando dados. Esse comportamento foi
testado com o transporte e a versão do Java usados pelo projeto; o limite não
impede todo buffering interno da implementação HTTP.

**Timeout:** o limite de conexão controla quanto se espera pela conexão; o de
leitura limita a espera em operações de leitura. São configurações diferentes:
uma rede pode conectar rapidamente e o serviço responder lentamente. O timeout
de leitura não é um prazo total da requisição: um servidor que envie dados
lentamente pode manter a conexão ativa. Um prazo global é uma evolução futura.

**Correlação:** `X-Correlation-Id` identifica uma chamada entre componentes.
O backend aceita um UUID canônico fornecido pelo cliente ou cria outro, envia-o
ao runtime e o devolve na resposta. Valores inválidos são rejeitados sem chamar
o runtime. O runtime ainda não registra esse cabeçalho; não há tracing
distribuído completo nem propagação de `traceparent` nesta entrega.

## Fluxo passo a passo

```text
Cliente -> Backend: GET /api/v1/runtime/health [+ X-Correlation-Id]
Backend -> Runtime: GET /health + X-Correlation-Id
Runtime -> Backend: HTTP 200, {"status":"UP"}
Backend -> Cliente: HTTP 200, {"status":"UP"} + X-Correlation-Id
```

1. O controller valida ou cria o identificador de correlação.
2. O cliente HTTP usa uma URL configurada pelo operador, nunca uma URL recebida
   na requisição do usuário. A URL deve ser HTTP(S), sem credenciais, caminho,
   query ou fragmento. A rota chamada é fixa.
3. O cliente aplica timeouts de conexão e leitura e não segue redirecionamentos.
4. A resposta é limitada, interpretada como JSON e validada antes de uso.
5. Se ocorrer erro, o backend devolve código e mensagem controlados, sem
   repassar detalhes internos recebidos do runtime. O log registra a categoria
   da falha e o identificador, não o corpo da resposta.

## Falhas e decisões

| Situação | HTTP do backend | Código | `retryable` |
|---|---:|---|---|
| UUID fornecido inválido | 400 | `INVALID_CORRELATION_ID` | `false` |
| Conexão falhou ou runtime respondeu 5xx | 502 | `AGENT_RUNTIME_UNAVAILABLE` | `true` |
| Runtime respondeu 4xx | 502 | `AGENT_RUNTIME_REJECTED` | `false` |
| Resposta inválida, grande demais ou redirecionamento | 502 | `AGENT_RUNTIME_INVALID_RESPONSE` | `false` |
| Timeout de conexão ou leitura | 504 | `AGENT_RUNTIME_TIMEOUT` | `true` |

O corpo de erro contém `code`, `message`, `retryable` e `correlationId`.
`retryable` é uma informação para o chamador, não uma tentativa automática:
não há política de retry implementada nesta etapa.

## Alternativas, decisão e trade-offs

- **REST síncrono:** simples de desenvolver e depurar para este health check;
  foi escolhido conforme a proposta do ADR-007.
- **Mensageria ou execução assíncrona:** apropriada para workflows longos ou
  recuperação durável, mas adicionaria infraestrutura antes de ser necessária.
- **gRPC:** oferece contratos tipados, mas traz outra stack para uma integração
  inicial pequena.

Usamos `RestClient` e o cliente HTTP já disponíveis no Spring/Java, sem nova
dependência. O chamador aguarda a resposta, portanto esse padrão não é uma
solução para executar workflows longos. A URL é configurável pelo operador;
sem política de rede/egress ela não deve ser tratada como uma allowlist.

Ainda não há autenticação entre serviços, TLS configurado, tracing distribuído
ou limite global de duração. O padrão é local; antes de exposição externa,
essas proteções e políticas precisam ser projetadas e aplicadas. Este endpoint
não substitui o health check próprio `/actuator/health` do backend.

## Configuração e arquivos

Defina estas variáveis no **terminal que inicia o backend**:

| Variável | Padrão | Uso |
|---|---|---|
| `AGENT_RUNTIME_BASE_URL` | `http://127.0.0.1:8000` | Origem do runtime |
| `AGENT_RUNTIME_CONNECT_TIMEOUT_MS` | `2000` | Tempo de conexão em milissegundos |
| `AGENT_RUNTIME_READ_TIMEOUT_MS` | `3000` | Tempo de leitura em milissegundos |

Os timeouts devem ser positivos. Valores inválidos impedem a inicialização.
O `.env.example` documenta os nomes, mas iniciar Java diretamente não carrega
o `.env` automaticamente. Consulte `docs/operations/local-environment.md`.

- `AgentRuntimeClient`: chamada HTTP, timeout e validação da resposta.
- `AgentRuntimeHealthController`: rota do backend, correlação e resposta de erro.
- `AgentRuntimeException`: categorias internas de falha.
- `AgentRuntimeIntegrationTests`: servidor HTTP local controlado para testar
  o cliente e a resposta do controller sem depender de um runtime externo.
- `docs/architecture/contracts.md`: contrato HTTP e limites atuais.

## Como reproduzir

Com as dependências já instaladas, abra terminais separados na raiz do projeto:

```powershell
cd agent-orchestrator
.\.venv\Scripts\python.exe -m uvicorn app.main:app
```

```powershell
cd backend
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Em um terceiro terminal:

```powershell
$id = [guid]::NewGuid().ToString()
$resposta = Invoke-WebRequest -Uri 'http://127.0.0.1:8080/api/v1/runtime/health' -Headers @{'X-Correlation-Id' = $id} -UseBasicParsing
$resposta.Content
$resposta.Headers['X-Correlation-Id']
```

O corpo esperado é `{"status":"UP"}` e o cabeçalho deve conter o mesmo UUID.
Se o runtime estiver desligado, a consulta pelo backend retorna HTTP 502 com
`AGENT_RUNTIME_UNAVAILABLE`. Ajuste as portas se houver conflito.

Na implementação, os testes cobriram sucesso, correlação, timeout antes e
durante leitura, indisponibilidade, respostas inválidas e redirecionamento.
Também verificaram que respostas rejeitadas que continuam transmitindo não
prendem a chamada enquanto seus dados restantes são enviados.
Também foram executados os dois processos reais: a chamada retornou HTTP 200;
ao parar somente o runtime, o backend retornou o erro HTTP 502 esperado.

## Relação com as disciplinas

Esta entrega exercita **AI Platform Engineering** ao criar comunicação
observável e limitada entre serviços. Ela também prepara a fronteira para
**Agentic AI Engineering**, mas ainda não implementa agentes ou um workflow.
