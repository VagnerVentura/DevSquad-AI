import importlib

from click.testing import CliRunner
import pytest


@pytest.mark.parametrize(
    ("extra_args", "expected_port"),
    [([], 18000), (["--port", "19000"], 19000)],
)
def test_uvicorn_configuration_precedence(monkeypatch, extra_args, expected_port) -> None:
    uvicorn_main = importlib.import_module("uvicorn.main")
    captured = {}

    def fake_run(app, **kwargs):
        captured.update(app=app, host=kwargs["host"], port=kwargs["port"])

    monkeypatch.setattr(uvicorn_main, "run", fake_run)
    result = CliRunner().invoke(
        uvicorn_main.main,
        [*extra_args, "app.main:app"],
        env={"UVICORN_HOST": "127.0.0.2", "UVICORN_PORT": "18000"},
    )

    assert result.exit_code == 0, result.output
    assert captured == {"app": "app.main:app", "host": "127.0.0.2", "port": expected_port}


def test_uvicorn_rejects_invalid_port(monkeypatch) -> None:
    uvicorn_main = importlib.import_module("uvicorn.main")

    def unexpected_run(*args, **kwargs):
        pytest.fail("Uvicorn must not start with an invalid port")

    monkeypatch.setattr(uvicorn_main, "run", unexpected_run)
    result = CliRunner().invoke(
        uvicorn_main.main,
        ["app.main:app"],
        env={"UVICORN_PORT": "invalid"},
    )

    assert result.exit_code == 2
    assert "Invalid value" in result.output
