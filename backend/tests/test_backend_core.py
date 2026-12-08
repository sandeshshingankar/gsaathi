import os
from pathlib import Path
import py_compile
import tempfile
import unittest
from types import SimpleNamespace

from app.core.config import Settings
from app.core.language import detect_query_language
from app.services.gemini_service import (
    CitizenContext,
    GeminiChatService,
    GeminiCredentialsUnavailableError,
    GeminiTimeoutError,
    HistoryTurn,
    build_prompt_with_history,
    build_system_instruction,
)


class FakeGeminiModels:
    def __init__(self, reply_text: str = "Verify on https://pmkisan.gov.in", chunks: list[str] | None = None, raise_exc: Exception | None = None):
        self.reply_text = reply_text
        self.chunks = chunks or ["Verify ", "on https://pmkisan.gov.in"]
        self.raise_exc = raise_exc
        self.calls: list[dict] = []

    def generate_content(self, model: str, contents: str, config: object):
        self.calls.append({"model": model, "contents": contents, "config": config})
        if self.raise_exc is not None:
            raise self.raise_exc
        return SimpleNamespace(text=self.reply_text)

    def generate_content_stream(self, model: str, contents: str, config: object):
        self.calls.append({"model": model, "contents": contents, "config": config})
        if self.raise_exc is not None:
            raise self.raise_exc
        for c in self.chunks:
            yield SimpleNamespace(text=c)


class FakeGeminiClient:
    def __init__(self, models: FakeGeminiModels):
        self.models = models


class BackendCoreTestSuite(unittest.TestCase):
    def test_all_backend_python_files_compile(self) -> None:
        backend_root = Path(__file__).resolve().parents[1]
        py_files = list(backend_root.rglob("*.py"))
        self.assertGreaterEqual(len(py_files), 10)
        for path in py_files:
            py_compile.compile(str(path), doraise=True)

    def test_no_hardcoded_api_keys_in_source(self) -> None:
        backend_app = Path(__file__).resolve().parents[1] / "app"
        for path in backend_app.rglob("*.py"):
            content = path.read_text(encoding="utf-8")
            self.assertNotIn("AIzaSy", content, f"Hardcoded Google API key pattern found in {path}")

    def test_settings_loads_from_env_without_key_by_default(self) -> None:
        with tempfile.TemporaryDirectory() as tmpdir:
            env_file = Path(tmpdir) / ".env"
            env_file.write_text("APP_ENV=test\nGEMINI_API_KEY=\nPORT=8010\n", encoding="utf-8")
            old_key = os.environ.pop("GEMINI_API_KEY", None)
            old_port = os.environ.pop("PORT", None)
            try:
                settings = Settings.from_env(env_file=env_file)
                self.assertEqual(settings.app_env, "test")
                self.assertEqual(settings.port, 8010)
                self.assertFalse(settings.is_gemini_configured)
            finally:
                if old_key is not None:
                    os.environ["GEMINI_API_KEY"] = old_key
                if old_port is not None:
                    os.environ["PORT"] = old_port

    def test_multilingual_detection_supports_all_five_modes(self) -> None:
        self.assertEqual(detect_query_language("Find scholarships for B.Sc. students").code, "english")
        self.assertEqual(detect_query_language("माझ्यासाठी शेतकरी योजना सांगा").code, "marathi")
        self.assertEqual(detect_query_language("किसानों के लिए सरकारी योजनाएँ बताएं").code, "hindi")
        self.assertEqual(detect_query_language("mala shetkari yojana pahije").code, "roman_marathi")
        self.assertEqual(detect_query_language("mujhe chhatravritti yojana bataiye").code, "roman_hindi")
        self.assertEqual(detect_query_language("hello", preferred_language="mr").code, "marathi")

    def test_gemini_service_refuses_fake_response_when_credentials_missing(self) -> None:
        settings = Settings(gemini_api_key="")
        service = GeminiChatService(settings)
        lang = detect_query_language("Government schemes for farmers")
        with self.assertRaises(GeminiCredentialsUnavailableError):
            service.generate_reply(
                user_message="Government schemes for farmers",
                language_spec=lang,
                citizen=CitizenContext(full_name="Sandesh"),
                history=[],
            )

    def test_gemini_service_passes_conversation_context_and_extracts_metadata(self) -> None:
        fake_models = FakeGeminiModels(
            reply_text="PM-KISAN provides Rs. 6,000/yr. Official portal: https://pmkisan.gov.in"
        )
        settings = Settings(gemini_api_key="test-key-not-real")
        service = GeminiChatService(settings, client_factory=lambda _k: FakeGeminiClient(fake_models))
        lang = detect_query_language("mala shetkari yojana pahije")
        result = service.generate_reply(
            user_message="What documents are required?",
            language_spec=lang,
            citizen=CitizenContext(full_name="Sandesh", location="Pune, Maharashtra"),
            history=[HistoryTurn(role="user", content="Tell me about farmer schemes")],
            attachment_name="7_12_extract.pdf",
        )
        self.assertIn("PM-KISAN", result.reply)
        self.assertEqual(result.scheme_name, "PM-KISAN & Namo Shetkari Nidhi")
        self.assertEqual(result.portal_url, "https://pmkisan.gov.in")
        self.assertEqual(result.detected_language, "roman_marathi")
        sent_prompt = fake_models.calls[0]["contents"]
        self.assertIn("Tell me about farmer schemes", sent_prompt)
        self.assertIn("7_12_extract.pdf", sent_prompt)

    def test_gemini_service_streaming_emits_chunks_then_done(self) -> None:
        fake_models = FakeGeminiModels(chunks=["Hello ", "Sandesh! ", "Visit https://mahadbt.maharashtra.gov.in"])
        settings = Settings(gemini_api_key="test-key-not-real")
        service = GeminiChatService(settings, client_factory=lambda _k: FakeGeminiClient(fake_models))
        events = list(
            service.stream_reply_events(
                user_message="Find scholarships for me",
                language_spec=detect_query_language("Find scholarships for me"),
                citizen=CitizenContext(full_name="Sandesh"),
                history=[],
            )
        )
        chunk_events = [e for e in events if e["type"] == "chunk"]
        done_events = [e for e in events if e["type"] == "done"]
        self.assertEqual(len(chunk_events), 3)
        self.assertEqual(len(done_events), 1)
        self.assertIn("MahaDBT", done_events[0]["scheme_name"])

    def test_gemini_service_maps_timeouts(self) -> None:
        fake_models = FakeGeminiModels(raise_exc=TimeoutError("upstream deadline exceeded"))
        settings = Settings(gemini_api_key="test-key-not-real")
        service = GeminiChatService(settings, client_factory=lambda _k: FakeGeminiClient(fake_models))
        with self.assertRaises(GeminiTimeoutError):
            service.generate_reply(
                user_message="Check pension",
                language_spec=detect_query_language("Check pension"),
                citizen=CitizenContext(),
                history=[],
            )

    def test_prompt_builders_include_profile_and_history(self) -> None:
        lang = detect_query_language("mujhe yojana bataiye")
        sys_inst = build_system_instruction(lang, CitizenContext(full_name="Sandesh", location="Pune"))
        self.assertIn("Roman Hindi", sys_inst)
        self.assertIn("Sandesh", sys_inst)
        prompt = build_prompt_with_history("Next step?", [HistoryTurn("user", "Hi"), HistoryTurn("assistant", "Hello")])
        self.assertIn("CONVERSATION HISTORY", prompt)
        self.assertIn("CURRENT USER QUESTION", prompt)


if __name__ == "__main__":
    unittest.main()
