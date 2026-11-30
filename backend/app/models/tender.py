"""
app/models/tender.py — ORM-модель витрины mart_tenders (GOLD-слой).

SQL ↔ ORM (для ПЗ, раздел 2.1): DDL 01_schema.sql — источник истины для ETL;
ORM описывает те же колонки для приложения. Имена snake_case один-к-одному.
Стиль Mapped[...]/mapped_column даёт типобезопасность (mypy видит, что
amount — Decimal, а не str).
"""

from datetime import datetime, timezone
from decimal import Decimal

from sqlalchemy import BigInteger, CheckConstraint, SmallInteger, Text, text
from sqlalchemy.dialects.postgresql import TIMESTAMP
from sqlalchemy.orm import Mapped, mapped_column

from app.database import Base


class MartTender(Base):
    """Строка витрины — очищенный, обогащённый тендер для клиента."""

    __tablename__ = "mart_tenders"

    __table_args__ = (
        # CheckConstraint из DDL переносим в модель, чтобы Alembic-autogenerate
        # его «увидел» и не удалил при первой миграции.
        CheckConstraint("complexity_ai BETWEEN 1 AND 5", name="ck_mart_complexity"),
    )

    tender_id: Mapped[int] = mapped_column(BigInteger, primary_key=True)

    # Бизнес-ключ источника; UNIQUE. На нём построен UPSERT ETL: повторный
    # запуск пайплайна обновляет запись, а не создаёт дубль (идемпотентность).
    tender_ext_id: Mapped[str] = mapped_column(Text, unique=True, index=True)

    title: Mapped[str] = mapped_column(Text, nullable=False)
    description: Mapped[str | None] = mapped_column(Text)

    # Поля обогащения LLM (этап AI-интеграции): резюме и сложность 1–5.
    summary_ai: Mapped[str | None] = mapped_column(Text)
    complexity_ai: Mapped[int | None] = mapped_column(SmallInteger)

    customer_inn: Mapped[str] = mapped_column(Text, nullable=False)
    customer_name: Mapped[str] = mapped_column(Text, nullable=False)

    # Decimal, НЕ float: деньги в float — классический баг (0.1+0.2 != 0.3).
    amount: Mapped[Decimal] = mapped_column(nullable=False)

    okpd2_code: Mapped[str | None] = mapped_column(Text)
    industry: Mapped[str | None] = mapped_column(Text, index=True)
    region: Mapped[str | None] = mapped_column(Text, index=True)

    published_at: Mapped[datetime] = mapped_column(TIMESTAMP(timezone=True), nullable=False)
    deadline_at: Mapped[datetime] = mapped_column(TIMESTAMP(timezone=True), nullable=False)

    status: Mapped[str] = mapped_column(Text, server_default=text("'active'"))
    updated_at: Mapped[datetime] = mapped_column(
        TIMESTAMP(timezone=True),
        default=lambda: datetime.now(timezone.utc),
        server_default=text("now()"),
    )