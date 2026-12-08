from typing import Literal
from pydantic import BaseModel, Field


class HistoryTurnDto(BaseModel):
    role: Literal["user", "assistant"]
    content: str = Field(..., min_length=1, max_length=8000)


class CitizenProfileDto(BaseModel):
    citizen_id: str = Field(default="android-local-citizen", min_length=1, max_length=64)
    full_name: str = Field(default="Citizen", max_length=160)
    location: str = Field(default="Maharashtra", max_length=160)
    occupation: str = Field(default="Citizen", max_length=120)
    annual_income: str = Field(default="", max_length=80)
    category: str = Field(default="General", max_length=80)


class ChatRequest(BaseModel):
    conversation_key: str = Field(default="default-thread", min_length=1, max_length=128)
    message: str = Field(..., min_length=1, max_length=8000)
    preferred_language: str = Field(default="auto", max_length=32)
    attachment_name: str | None = Field(default=None, max_length=255)
    profile: CitizenProfileDto = Field(default_factory=CitizenProfileDto)
    history: list[HistoryTurnDto] = Field(default_factory=list)


class ChatResponse(BaseModel):
    conversation_id: str
    reply: str
    detected_language: str
    scheme_name: str | None = None
    portal_url: str | None = None
    suggested_follow_ups: list[str] = Field(default_factory=list)
    model_name: str


class HealthResponse(BaseModel):
    status: str
    service: str
    version: str
    environment: str


class ReadinessResponse(BaseModel):
    status: str
    database_ready: bool
    database_error: str | None = None
    gemini_configured: bool
    gemini_model: str


class ConversationMessageDto(BaseModel):
    id: str
    role: str
    content: str
    detected_language: str
    scheme_name: str | None = None
    portal_url: str | None = None
    suggested_follow_ups: list[str] = Field(default_factory=list)
    created_at: str


class ErrorResponse(BaseModel):
    error_code: str
    detail: str
