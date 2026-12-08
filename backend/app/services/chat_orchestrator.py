import json
from typing import Any, Iterator

from app.core.config import Settings
from app.core.language import detect_query_language
from app.db.repository import ConversationRepository
from app.services.gemini_service import (
    CitizenContext,
    GeminiChatService,
    GeminiReplyResult,
    HistoryTurn,
)


class ChatOrchestrator:
    def __init__(
        self,
        settings: Settings,
        repository: ConversationRepository,
        gemini_service: GeminiChatService,
    ):
        self.settings = settings
        self.repository = repository
        self.gemini_service = gemini_service

    def process_chat(
        self,
        citizen_id: str,
        conversation_key: str,
        message: str,
        preferred_language: str,
        citizen_context: CitizenContext,
        attachment_name: str | None = None,
        fallback_history: list[HistoryTurn] | None = None,
    ) -> tuple[str, GeminiReplyResult]:
        language_spec = detect_query_language(message, preferred_language)
        self.repository.upsert_citizen(
            citizen_id=citizen_id,
            full_name=citizen_context.full_name,
            location=citizen_context.location,
            occupation=citizen_context.occupation,
            annual_income=citizen_context.annual_income,
            category=citizen_context.category,
        )
        conversation = self.repository.get_or_create_conversation(
            citizen_id=citizen_id,
            client_conversation_key=conversation_key,
            title=message,
        )

        db_recent = self.repository.get_recent_messages(
            conversation.id,
            limit=self.settings.max_history_turns,
        )
        history_turns = [HistoryTurn(role=m.role, content=m.content) for m in db_recent]
        if not history_turns and fallback_history:
            history_turns = fallback_history[-self.settings.max_history_turns :]

        self.repository.append_message(
            conversation_id=conversation.id,
            role="user",
            content=message,
            detected_language=language_spec.code,
            attachment_name=attachment_name,
        )

        # Call real Gemini API on server; raises explicit error if unconfigured or failing
        result = self.gemini_service.generate_reply(
            user_message=message,
            language_spec=language_spec,
            citizen=citizen_context,
            history=history_turns,
            attachment_name=attachment_name,
        )

        self.repository.append_message(
            conversation_id=conversation.id,
            role="assistant",
            content=result.reply,
            detected_language=result.detected_language,
            scheme_name=result.scheme_name,
            portal_url=result.portal_url,
            follow_ups=result.suggested_follow_ups,
            model_name=result.model_name,
        )
        return conversation.id, result

    def stream_chat(
        self,
        citizen_id: str,
        conversation_key: str,
        message: str,
        preferred_language: str,
        citizen_context: CitizenContext,
        attachment_name: str | None = None,
        fallback_history: list[HistoryTurn] | None = None,
    ) -> Iterator[dict[str, Any]]:
        language_spec = detect_query_language(message, preferred_language)
        self.repository.upsert_citizen(
            citizen_id=citizen_id,
            full_name=citizen_context.full_name,
            location=citizen_context.location,
            occupation=citizen_context.occupation,
            annual_income=citizen_context.annual_income,
            category=citizen_context.category,
        )
        conversation = self.repository.get_or_create_conversation(
            citizen_id=citizen_id,
            client_conversation_key=conversation_key,
            title=message,
        )
        db_recent = self.repository.get_recent_messages(
            conversation.id,
            limit=self.settings.max_history_turns,
        )
        history_turns = [HistoryTurn(role=m.role, content=m.content) for m in db_recent]
        if not history_turns and fallback_history:
            history_turns = fallback_history[-self.settings.max_history_turns :]

        self.repository.append_message(
            conversation_id=conversation.id,
            role="user",
            content=message,
            detected_language=language_spec.code,
            attachment_name=attachment_name,
        )

        for event in self.gemini_service.stream_reply_events(
            user_message=message,
            language_spec=language_spec,
            citizen=citizen_context,
            history=history_turns,
            attachment_name=attachment_name,
        ):
            if event.get("type") == "done":
                self.repository.append_message(
                    conversation_id=conversation.id,
                    role="assistant",
                    content=event["reply"],
                    detected_language=event["detected_language"],
                    scheme_name=event.get("scheme_name"),
                    portal_url=event.get("portal_url"),
                    follow_ups=event.get("suggested_follow_ups"),
                    model_name=event.get("model_name"),
                )
                event["conversation_id"] = conversation.id
            yield event

    def load_conversation_messages(
        self,
        citizen_id: str,
        conversation_key: str,
    ) -> list[dict[str, Any]]:
        conv = self.repository.get_conversation_by_client_key(citizen_id, conversation_key)
        if conv is None:
            return []
        rows = self.repository.get_recent_messages(conv.id, limit=100)
        return [
            {
                "id": row.id,
                "role": row.role,
                "content": row.content,
                "detected_language": row.detected_language,
                "scheme_name": row.scheme_name,
                "portal_url": row.portal_url,
                "suggested_follow_ups": json.loads(row.follow_ups_json or "[]"),
                "created_at": row.created_at.isoformat(),
            }
            for row in rows
        ]
