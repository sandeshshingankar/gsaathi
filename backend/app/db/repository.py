import json
from typing import Sequence

from sqlalchemy import select
from sqlalchemy.orm import Session

from app.db.models import Citizen, Conversation, Message


class ConversationRepository:
    def __init__(self, db: Session):
        self.db = db

    def upsert_citizen(
        self,
        citizen_id: str,
        full_name: str = "Citizen",
        location: str = "Maharashtra",
        occupation: str = "Citizen",
        annual_income: str = "",
        category: str = "General",
    ) -> Citizen:
        citizen = self.db.get(Citizen, citizen_id)
        if citizen is None:
            citizen = Citizen(
                id=citizen_id,
                full_name=full_name or "Citizen",
                location=location or "Maharashtra",
                occupation=occupation or "Citizen",
                annual_income=annual_income or "",
                category=category or "General",
            )
            self.db.add(citizen)
            self.db.flush()
        else:
            if full_name:
                citizen.full_name = full_name
            if location:
                citizen.location = location
            if occupation:
                citizen.occupation = occupation
            if annual_income:
                citizen.annual_income = annual_income
            if category:
                citizen.category = category
            self.db.flush()
        return citizen

    def get_or_create_conversation(
        self,
        citizen_id: str,
        client_conversation_key: str,
        title: str,
        category_tag: str = "Schemes",
    ) -> Conversation:
        stmt = select(Conversation).where(
            Conversation.citizen_id == citizen_id,
            Conversation.client_conversation_key == client_conversation_key,
        )
        conversation = self.db.execute(stmt).scalar_one_or_none()
        if conversation is None:
            conversation = Conversation(
                citizen_id=citizen_id,
                client_conversation_key=client_conversation_key,
                title=title[:180] or "Government Scheme Chat",
                category_tag=category_tag or "Schemes",
            )
            self.db.add(conversation)
            self.db.flush()
        return conversation

    def append_message(
        self,
        conversation_id: str,
        role: str,
        content: str,
        detected_language: str,
        attachment_name: str | None = None,
        scheme_name: str | None = None,
        portal_url: str | None = None,
        follow_ups: list[str] | None = None,
        model_name: str | None = None,
    ) -> Message:
        msg = Message(
            conversation_id=conversation_id,
            role=role,
            content=content,
            detected_language=detected_language,
            attachment_name=attachment_name,
            scheme_name=scheme_name,
            portal_url=portal_url,
            follow_ups_json=json.dumps(follow_ups or [], ensure_ascii=False),
            model_name=model_name,
        )
        self.db.add(msg)
        self.db.flush()
        return msg

    def get_recent_messages(
        self,
        conversation_id: str,
        limit: int = 12,
    ) -> Sequence[Message]:
        stmt = (
            select(Message)
            .where(Message.conversation_id == conversation_id)
            .order_by(Message.created_at.desc())
            .limit(max(1, limit))
        )
        rows = list(self.db.execute(stmt).scalars().all())
        rows.reverse()
        return rows

    def get_conversation_by_client_key(
        self,
        citizen_id: str,
        client_conversation_key: str,
    ) -> Conversation | None:
        stmt = select(Conversation).where(
            Conversation.citizen_id == citizen_id,
            Conversation.client_conversation_key == client_conversation_key,
        )
        return self.db.execute(stmt).scalar_one_or_none()
