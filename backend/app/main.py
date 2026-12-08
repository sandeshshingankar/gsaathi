import logging

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.api.v1.routes import router as v1_router
from app.core.config import Settings, get_settings
from app.db.session import DatabaseManager
from app.services.gemini_service import GeminiChatService


def create_app(
    settings: Settings | None = None,
    db_manager: DatabaseManager | None = None,
    gemini_service: GeminiChatService | None = None,
) -> FastAPI:
    cfg = settings or get_settings()
    logging.basicConfig(level=getattr(logging, cfg.log_level.upper(), logging.INFO))

    app = FastAPI(
        title=cfg.app_name,
        version=cfg.app_version,
        docs_url="/docs" if cfg.app_env != "production" else None,
        redoc_url="/redoc" if cfg.app_env != "production" else None,
    )

    app.add_middleware(
        CORSMiddleware,
        allow_origins=cfg.allowed_origins,
        allow_credentials=False,
        allow_methods=["GET", "POST", "OPTIONS"],
        allow_headers=["*"],
    )

    app.state.settings = cfg
    app.state.db_manager = db_manager or DatabaseManager(cfg)
    app.state.gemini_service = gemini_service or GeminiChatService(cfg)

    app.include_router(v1_router)
    return app


app = create_app()
