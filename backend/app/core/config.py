from dataclasses import dataclass, field
from functools import lru_cache
import os
from pathlib import Path
from typing import List


def _load_dotenv_if_present(env_path: Path) -> None:
    if not env_path.is_file():
        return
    for raw_line in env_path.read_text(encoding="utf-8").splitlines():
        line = raw_line.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, value = line.split("=", 1)
        key = key.strip()
        value = value.strip().strip('"').strip("'")
        if key and key not in os.environ:
            os.environ[key] = value


@dataclass(frozen=True)
class Settings:
    app_name: str = "GSaathi API"
    app_version: str = "1.0.0"
    app_env: str = "development"
    host: str = "0.0.0.0"
    port: int = 8000
    log_level: str = "INFO"
    database_url: str = "postgresql+psycopg://gsaathi:gsaathi_dev_password@localhost:5432/gsaathi"
    gemini_api_key: str = ""
    gemini_model: str = "gemini-2.5-flash"
    gemini_timeout_seconds: int = 30
    allowed_origins: List[str] = field(default_factory=lambda: ["*"])
    max_history_turns: int = 12

    @property
    def is_gemini_configured(self) -> bool:
        key = self.gemini_api_key.strip()
        return bool(key) and key != "your_api_key_here"

    @classmethod
    def from_env(cls, env_file: Path | None = None) -> "Settings":
        target_env = env_file or (Path(__file__).resolve().parents[2] / ".env")
        _load_dotenv_if_present(target_env)

        raw_origins = os.getenv("ALLOWED_ORIGINS", "*").strip()
        origins = [item.strip() for item in raw_origins.split(",") if item.strip()] or ["*"]

        def _parse_int(name: str, default: int) -> int:
            raw = os.getenv(name, "").strip()
            try:
                return int(raw) if raw else default
            except ValueError:
                return default

        return cls(
            app_env=os.getenv("APP_ENV", "development").strip() or "development",
            host=os.getenv("HOST", "0.0.0.0").strip() or "0.0.0.0",
            port=_parse_int("PORT", 8000),
            log_level=os.getenv("LOG_LEVEL", "INFO").strip() or "INFO",
            database_url=os.getenv(
                "DATABASE_URL",
                "postgresql+psycopg://gsaathi:gsaathi_dev_password@localhost:5432/gsaathi",
            ).strip(),
            gemini_api_key=os.getenv("GEMINI_API_KEY", "").strip(),
            gemini_model=os.getenv("GEMINI_MODEL", "gemini-2.5-flash").strip() or "gemini-2.5-flash",
            gemini_timeout_seconds=max(5, _parse_int("GEMINI_TIMEOUT_SECONDS", 30)),
            allowed_origins=origins,
            max_history_turns=max(2, _parse_int("MAX_HISTORY_TURNS", 12)),
        )


@lru_cache(maxsize=1)
def get_settings() -> Settings:
    return Settings.from_env()
