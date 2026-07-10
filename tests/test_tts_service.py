from pathlib import Path

import pytest
from fastapi.testclient import TestClient

import service


class FakeModel:
    def __init__(self, calls: list[dict]) -> None:
        self.calls = calls

    def to(self, device: str):
        return self

    def tts_to_file(self, **kwargs) -> None:
        self.calls.append(kwargs)
        Path(kwargs["file_path"]).write_bytes(b"RIFF" + b"x" * 100)


class FakeBackend(service.XTTSBackend):
    def __init__(self, *, fail_load: bool = False, fail_synthesis: bool = False) -> None:
        self.calls: list[dict] = []
        self.fail_load = fail_load
        self.fail_synthesis = fail_synthesis
        super().__init__(model_factory=self._factory)

    def _factory(self, _model_id: str):
        if self.fail_load:
            raise RuntimeError("load test failure")
        return FakeModel(self.calls)

    def synthesize(self, request, output_path):
        if self.fail_synthesis:
            raise service.TTSFailure("synthesis test failure")
        super().synthesize(request, output_path)


@pytest.fixture
def client(tmp_path, monkeypatch):
    reference = tmp_path / "reference.wav"
    reference.write_bytes(b"reference")
    monkeypatch.setattr(service, "CACHE_ROOT", tmp_path / "cache")
    monkeypatch.setattr(service, "reference_files", lambda _style: [reference])
    backend = FakeBackend()
    return TestClient(service.create_app(backend)), backend, reference


def test_health_and_voices(client):
    http, _, _ = client
    assert http.get("/health").json()["service_running"] is True
    assert http.get("/voices").json()["voices"]["jr"] == list(service.STYLES)


@pytest.mark.parametrize(
    "payload",
    [
        {"text": ""},
        {"text": "hello", "voice": "other"},
        {"text": "hello", "style": "unknown"},
        {"text": "hello", "language": "fr"},
        {"text": "x" * (service.MAX_TEXT_LENGTH + 1)},
    ],
)
def test_speak_rejects_invalid_requests(client, payload):
    http, _, _ = client
    assert http.post("/speak", json=payload).status_code == 422


def test_speak_returns_wav_and_caches(client):
    http, backend, _ = client
    payload = {"text": "hello", "voice": "jr", "style": "neutral", "language": "en"}
    first = http.post("/speak", json=payload)
    second = http.post("/speak", json=payload)
    assert first.status_code == second.status_code == 200
    assert first.headers["content-type"] == "audio/wav"
    assert first.content == second.content
    assert len(backend.calls) == 1


def test_cache_invalidates_when_reference_changes(client):
    http, backend, reference = client
    payload = {"text": "hello", "voice": "jr", "style": "neutral", "language": "en"}
    assert http.post("/speak", json=payload).status_code == 200
    reference.write_bytes(b"changed reference")
    assert http.post("/speak", json=payload).status_code == 200
    assert len(backend.calls) == 2


def test_model_loading_failure_returns_structured_error(client, monkeypatch):
    http, _, _ = client
    backend = FakeBackend(fail_load=True)
    http = TestClient(service.create_app(backend))
    response = http.post("/speak", json={"text": "hello"})
    assert response.status_code == 500
    assert response.json() == {"error": "XTTS-v2 model could not be loaded"}


def test_synthesis_failure_returns_structured_error(client):
    _, _, _ = client
    backend = FakeBackend(fail_synthesis=True)
    http = TestClient(service.create_app(backend))
    response = http.post("/speak", json={"text": "hello"})
    assert response.status_code == 500
    assert response.json() == {"error": "synthesis test failure"}
