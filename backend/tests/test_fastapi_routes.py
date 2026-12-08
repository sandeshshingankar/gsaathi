import importlib.util
import json
from types import SimpleNamespace
import unittest

FASTAPI_AVAILABLE = (
    importlib.util.find_spec("fastapi") is not None
    and importlib.util.find_spec("sqlalchemy") is not None
    and importlib.util.find_spec("httpx") is not None
)


@unittest.skipUnless(FASTAPI_AVAILABLE, "fastapi/sqlalchemy/httpx not installed in current container")
class FastApiIntegrationTests(unittest.TestCase):
    def setUp(self) -> None:
        from fastapi.testclient import TestClient
        from sqlalchemy import create_engine
        from sqlalchemy.orm import sessionmaker
        from sqlalchemy.pool import StaticPool

        from app.core.config import Settings
        from app.db.models import Base
        from app.db.session import DatabaseManager
        from app.main import create_app
        from app.services.gemini_service import GeminiChatService

        class MockModels:
            def generate_content(self, model: str, contents: str, config: object):
                return SimpleNamespace(text="MahaDBT Scholarship info at https://mahadbt.maharashtra.gov.in")

            def generate_content_stream(self, model: str, contents: str, config: object):
                for part in ["MahaDBT ", "Scholarship at https://mahadbt.maharashtra.gov.in"]:
                    yield SimpleNamespace(text=part)

        class MockClient:
            def __init__(self):
                self.models = MockModels()

        self.settings = Settings(app_env="test", gemini_api_key="test-gemini-key")
        engine = create_engine(
            "sqlite://",
            connect_args={"check_same_thread": False},
            poolclass=StaticPool,
        )
        Base.metadata.create_all(engine)

        db_manager = DatabaseManager.__new__(DatabaseManager)
        db_manager.settings = self.settings
        db_manager.engine = engine
        db_manager.session_factory = sessionmaker(bind=engine, autoflush=False, autocommit=False, expire_on_commit=False)

        gemini_service = GeminiChatService(self.settings, client_factory=lambda _k: MockClient())
        self.app = create_app(settings=self.settings, db_manager=db_manager, gemini_service=gemini_service)
        self.client = TestClient(self.app)

    def test_health_and_readiness(self) -> None:
        r_health = self.client.get("/health")
        self.assertEqual(r_health.status_code, 200)
        self.assertEqual(r_health.json()["status"], "ok")

        r_ready = self.client.get("/ready")
        self.assertEqual(r_ready.status_code, 200)
        self.assertTrue(r_ready.json()["database_ready"])
        self.assertTrue(r_ready.json()["gemini_configured"])

    def test_chat_persists_context_and_streams_sse(self) -> None:
        res = self.client.post(
            "/api/v1/chat",
            json={
                "conversation_key": "thread-42",
                "message": "mala shishyavritti pahije",
                "preferred_language": "auto",
                "profile": {"citizen_id": "sandesh-1", "full_name": "Sandesh"},
            },
        )
        self.assertEqual(res.status_code, 200)
        data = res.json()
        self.assertEqual(data["detected_language"], "roman_marathi")
        self.assertIn("MahaDBT", data["reply"])

        history = self.client.get("/api/v1/conversations/thread-42/messages?citizen_id=sandesh-1")
        self.assertEqual(history.status_code, 200)
        self.assertEqual(len(history.json()), 2)

        stream_res = self.client.post(
            "/api/v1/chat/stream",
            json={
                "conversation_key": "thread-42",
                "message": "What documents?",
                "profile": {"citizen_id": "sandesh-1", "full_name": "Sandesh"},
            },
        )
        self.assertEqual(stream_res.status_code, 200)
        events = [
            json.loads(line.removeprefix("data: "))
            for line in stream_res.text.splitlines()
            if line.startswith("data: ")
        ]
        self.assertEqual(events[-1]["type"], "done")

    def test_missing_gemini_key_returns_503_no_fake_reply(self) -> None:
        from app.core.config import Settings, get_settings

        self.app.dependency_overrides[get_settings] = lambda: Settings(gemini_api_key="")
        res = self.client.post("/api/v1/chat", json={"message": "hello"})
        self.assertEqual(res.status_code, 503)
        self.assertIn("AI_CREDENTIALS_UNAVAILABLE", res.json()["detail"])


if __name__ == "__main__":
    unittest.main()
