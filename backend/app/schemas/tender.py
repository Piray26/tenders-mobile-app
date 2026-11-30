"""
app/schemas/tender.py — Pydantic v2 DTO контрактов API.

Зачем отдельные схемы, если есть ORM (раздел 2.4 ПЗ):
1. Контракт ответа ≠ хранилище: клиент не видит служебные поля БД; удаление
   колонки сломает валидацию предсказуемо, а не молча вернёт None.
2. from_attributes=True строит DTO прямо из ORM-объекта (read-model паттерн).
3. response_model в роутере = автовалидация ответов + живая документация /docs.
"""

from datetime import datetime
from decimal import Decimal

from pydantic import BaseModel, ConfigDict, Field


class TenderRead(BaseModel):
    """Карточка тендера (выходные данные задания: список и карточка)."""

    model_config = ConfigDict(from_attributes=True)

    tender_id: int
    tender_ext_id: str = Field(description="Бизнес-ключ источника")
    title: str
    description: str | None = None
    summary_ai: str | None = Field(default=None, description="LLM-резюме")
    complexity_ai: int | None = Field(default=None, ge=1, le=5)
    customer_inn: str
    customer_name: str
    amount: Decimal
    okpd2_code: str | None = None
    industry: str | None = None
    region: str | None = None
    published_at: datetime
    deadline_at: datetime
    status: str


class TenderListResponse(BaseModel):
    """Пагинированная обёртка ленты.

    Пагинация обязательна: мобильный клиент не скачивает весь реестр по
    мобильному интернету. limit/offset + total дают LazyColumn чистый
    «бесконечный скролл».
    """

    items: list[TenderRead]
    total: int = Field(description="Всего записей под фильтр")
    limit: int
    offset: int