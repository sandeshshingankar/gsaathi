import json
from typing import Generator

from fastapi import APIRouter, Depends, HTTPException, Request, status
from fastapi.responses import JSONResponse, StreamingResponse

from app.api.v1.schemas import (
    ChatRequest,
    ChatResponse,
    ConversationMessageDto,
    HealthResponse,
    ReadinessResponse,
)
from app.core.config import Settings, get_settings
from app.db.repository import ConversationRepository
from app.db.session import DatabaseManager
from app.services.chat_orchestrator import ChatOrchestrator
from app.services.gemini_service import (
    CitizenContext,
    GeminiChatService,
    GeminiCredentialsUnavailableError,
    GeminiTimeoutError,
    GeminiUpstreamError,
    HistoryTurn,
)

router = APIRouter()


def get_db_manager(request: Request) -> DatabaseManager:
    return request.app.state.db_manager


def get_gemini_service(request: Request) -> GeminiChatService:
    return request.app.state.gemini_service


def _to_citizen_context(req: ChatRequest) -> CitizenContext:
    return CitizenContext(
        full_name=req.profile.full_name,
        location=req.profile.location,
        occupation=req.profile.occupation,
        annual_income=req.profile.annual_income,
        category=req.profile.category,
    )


def _to_history_turns(req: ChatRequest) -> list[HistoryTurn]:
    return [HistoryTurn(role=item.role, content=item.content) for item in req.history]


@router.get("/health", response_model=HealthResponse, tags=["health"])
@router.get("/api/v1/health", response_model=HealthResponse, tags=["health"])
def health(settings: Settings = Depends(get_settings)) -> HealthResponse:
    return HealthResponse(
        status="ok",
        service=settings.app_name,
        version=settings.app_version,
        environment=settings.app_env,
    )


@router.get("/ready", response_model=ReadinessResponse, tags=["health"])
@router.get("/api/v1/ready", response_model=ReadinessResponse, tags=["health"])
def readiness(
    settings: Settings = Depends(get_settings),
    db_manager: DatabaseManager = Depends(get_db_manager),
) -> JSONResponse:
    db_ok, db_error = db_manager.check_connection()
    gemini_ok = settings.is_gemini_configured
    all_ready = db_ok and gemini_ok
    payload = ReadinessResponse(
        status="ready" if all_ready else "degraded",
        database_ready=db_ok,
        database_error=db_error,
        gemini_configured=gemini_ok,
        gemini_model=settings.gemini_model,
    )
    return JSONResponse(
        status_code=status.HTTP_200_OK if all_ready else status.HTTP_503_SERVICE_UNAVAILABLE,
        content=payload.model_dump(),
    )


@router.post("/api/v1/chat", response_model=ChatResponse, tags=["chat"])
def chat_endpoint(
    payload: ChatRequest,
    settings: Settings = Depends(get_settings),
    db_manager: DatabaseManager = Depends(get_db_manager),
    gemini_service: GeminiChatService = Depends(get_gemini_service),
) -> ChatResponse:
    if not settings.is_gemini_configured:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="AI_CREDENTIALS_UNAVAILABLE: GEMINI_API_KEY is not configured on the backend server.",
        )
    try:
        with db_manager.session() as db:
            orchestrator = ChatOrchestrator(settings, ConversationRepository(db), gemini_service)
            conversation_id, result = orchestrator.process_chat(
                citizen_id=payload.profile.citizen_id,
                conversation_key=payload.conversation_key,
                message=payload.message,
                preferred_language=payload.preferred_language,
                citizen_context=_to_citizen_context(payload),
                attachment_name=payload.attachment_name,
                fallback_history=_to_history_turns(payload),
            )
        return ChatResponse(
            conversation_id=conversation_id,
            reply=result.reply,
            detected_language=result.detected_language,
            scheme_name=result.scheme_name,
            portal_url=result.portal_url,
            suggested_follow_ups=result.suggested_follow_ups,
            model_name=result.model_name,
        )
    except GeminiCredentialsUnavailableError as exc:
        raise HTTPException(status_code=status.HTTP_503_SERVICE_UNAVAILABLE, detail=str(exc)) from exc
    except GeminiTimeoutError as exc:
        raise HTTPException(status_code=status.HTTP_504_GATEWAY_TIMEOUT, detail=str(exc)) from exc
    except GeminiUpstreamError as exc:
        raise HTTPException(status_code=status.HTTP_502_BAD_GATEWAY, detail=str(exc)) from exc


@router.post("/api/v1/chat/stream", tags=["chat"])
def chat_stream_endpoint(
    payload: ChatRequest,
    settings: Settings = Depends(get_settings),
    db_manager: DatabaseManager = Depends(get_db_manager),
    gemini_service: GeminiChatService = Depends(get_gemini_service),
) -> StreamingResponse:
    if not settings.is_gemini_configured:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="AI_CREDENTIALS_UNAVAILABLE: GEMINI_API_KEY is not configured on the backend server.",
        )

    def event_generator() -> Generator[str, None, None]:
        try:
            with db_manager.session() as db:
                orchestrator = ChatOrchestrator(settings, ConversationRepository(db), gemini_service)
                for evt in orchestrator.stream_chat(
                    citizen_id=payload.profile.citizen_id,
                    conversation_key=payload.conversation_key,
                    message=payload.message,
                    preferred_language=payload.preferred_language,
                    citizen_context=_to_citizen_context(payload),
                    attachment_name=payload.attachment_name,
                    fallback_history=_to_history_turns(payload),
                ):
                    yield f"data: {json.dumps(evt, ensure_ascii=False)}\n\n"
        except GeminiCredentialsUnavailableError as exc:
            err = {"type": "error", "error_code": "AI_CREDENTIALS_UNAVAILABLE", "detail": str(exc)}
            yield f"data: {json.dumps(err, ensure_ascii=False)}\n\n"
        except GeminiTimeoutError as exc:
            err = {"type": "error", "error_code": "AI_TIMEOUT", "detail": str(exc)}
            yield f"data: {json.dumps(err, ensure_ascii=False)}\n\n"
        except Exception as exc:
            err = {"type": "error", "error_code": "AI_UPSTREAM_ERROR", "detail": str(exc)}
            yield f"data: {json.dumps(err, ensure_ascii=False)}\n\n"

    return StreamingResponse(
        event_generator(),
        media_type="text/event-stream",
        headers={
            "Cache-Control": "no-cache",
            "X-Accel-Buffering": "no",
        },
    )


@router.get(
    "/api/v1/conversations/{conversation_key}/messages",
    response_model=list[ConversationMessageDto],
    tags=["conversations"],
)
def get_conversation_history(
    conversation_key: str,
    citizen_id: str = "android-local-citizen",
    settings: Settings = Depends(get_settings),
    db_manager: DatabaseManager = Depends(get_db_manager),
    gemini_service: GeminiChatService = Depends(get_gemini_service),
) -> list[ConversationMessageDto]:
    with db_manager.session() as db:
        orchestrator = ChatOrchestrator(settings, ConversationRepository(db), gemini_service)
        items = orchestrator.load_conversation_messages(citizen_id, conversation_key)
    return [ConversationMessageDto(**item) for item in items]
