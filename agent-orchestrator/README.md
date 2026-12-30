# DevSquad Agent Runtime

Agent Runtime mínimo em Python/FastAPI.

## Executar

```powershell
cd agent-orchestrator
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
uvicorn app.main:app
```

## Validar

```powershell
python -m pytest
Invoke-RestMethod -Uri "http://127.0.0.1:8000/health"
```

A implementação atual expõe somente o health check. LangGraph, provedores LLM, tools e sandbox serão adicionados em tarefas posteriores.

Para alterar endereço ou porta, defina `UVICORN_HOST` e `UVICORN_PORT` no
terminal antes de executar o Uvicorn. O `.env` da raiz não é carregado
automaticamente por esse comando. Detalhes no
[guia de ambiente local](../docs/operations/local-environment.md#configuração).
