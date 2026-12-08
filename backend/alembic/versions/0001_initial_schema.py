"""Initial GSaathi PostgreSQL schema for citizens, conversations, and messages."""

from typing import Sequence, Union
from alembic import op
import sqlalchemy as sa

revision: str = "0001_initial_schema"
down_revision: Union[str, None] = None
branch_labels: Union[str, Sequence[str], None] = None
depends_on: Union[str, Sequence[str], None] = None


def upgrade() -> None:
    op.create_table(
        "citizens",
        sa.Column("id", sa.String(length=64), primary_key=True),
        sa.Column("full_name", sa.String(length=160), nullable=False),
        sa.Column("location", sa.String(length=160), nullable=False, server_default="Maharashtra"),
        sa.Column("occupation", sa.String(length=120), nullable=False, server_default="Citizen"),
        sa.Column("annual_income", sa.String(length=80), nullable=False, server_default=""),
        sa.Column("category", sa.String(length=80), nullable=False, server_default="General"),
        sa.Column("created_at", sa.DateTime(timezone=True), server_default=sa.func.now(), nullable=False),
        sa.Column("updated_at", sa.DateTime(timezone=True), server_default=sa.func.now(), nullable=False),
    )

    op.create_table(
        "conversations",
        sa.Column("id", sa.String(length=64), primary_key=True),
        sa.Column("citizen_id", sa.String(length=64), sa.ForeignKey("citizens.id", ondelete="CASCADE"), nullable=False),
        sa.Column("client_conversation_key", sa.String(length=128), nullable=False),
        sa.Column("title", sa.String(length=200), nullable=False),
        sa.Column("category_tag", sa.String(length=64), nullable=False, server_default="Schemes"),
        sa.Column("created_at", sa.DateTime(timezone=True), server_default=sa.func.now(), nullable=False),
        sa.Column("updated_at", sa.DateTime(timezone=True), server_default=sa.func.now(), nullable=False),
    )
    op.create_index("ix_conversations_citizen_id", "conversations", ["citizen_id"])
    op.create_index(
        "uq_conversations_citizen_client_key",
        "conversations",
        ["citizen_id", "client_conversation_key"],
        unique=True,
    )

    op.create_table(
        "messages",
        sa.Column("id", sa.String(length=64), primary_key=True),
        sa.Column("conversation_id", sa.String(length=64), sa.ForeignKey("conversations.id", ondelete="CASCADE"), nullable=False),
        sa.Column("role", sa.String(length=20), nullable=False),
        sa.Column("content", sa.Text(), nullable=False),
        sa.Column("detected_language", sa.String(length=32), nullable=False, server_default="english"),
        sa.Column("attachment_name", sa.String(length=255), nullable=True),
        sa.Column("scheme_name", sa.String(length=255), nullable=True),
        sa.Column("portal_url", sa.String(length=512), nullable=True),
        sa.Column("follow_ups_json", sa.Text(), nullable=False, server_default="[]"),
        sa.Column("model_name", sa.String(length=80), nullable=True),
        sa.Column("created_at", sa.DateTime(timezone=True), server_default=sa.func.now(), nullable=False),
    )
    op.create_index("ix_messages_conversation_created", "messages", ["conversation_id", "created_at"])


def downgrade() -> None:
    op.drop_index("ix_messages_conversation_created", table_name="messages")
    op.drop_table("messages")
    op.drop_index("uq_conversations_citizen_client_key", table_name="conversations")
    op.drop_index("ix_conversations_citizen_id", table_name="conversations")
    op.drop_table("conversations")
    op.drop_table("citizens")
