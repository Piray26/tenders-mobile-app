"""
app/services/tender_service.py — бизнес-логика чтения витрины.

ЧИСТАЯ АРХИТЕКТУРА В МИНИАТЮРЕ (раздел 2.3 ПЗ): router (HTTP) -> service -> БД.
Обработчик не пишет SQL: логику фильтров можно покрыть юнит-тестами без HTTP.
ETL-взгляд: эндпоинт отдаёт ТОЛЬКО Gold-слой; Bronze/Silver — внутренняя
кухня конвейера, клиент получает нормализованные данные (single point of truth).
"""

from sqlalchemy import func, select
from sqlalchemy.ext.asyncio import AsyncSession

from app.models.tender import MartTender


async def get_tenders_page(
    db: AsyncSession,
    *,
    search: str | None = None,
    region: str | None = None,
    industry: str | None = None,
    max_amount: float | None = None,
    only_active: bool = True,
    limit: int = 20,
    offset: int = 0,
) -> tuple[list[MartTender], int]:
    """Страница ленты с фильтрами + общее число подходящих записей."""
    conditions = []

    if only_active:
        conditions.append(MartTender.status == "active")
    if region:
        conditions.append(MartTender.region.ilike(region))
    if industry:
        conditions.append(MartTender.industry.ilike(industry))
    if max_amount is not None:
        conditions.append(MartTender.amount <= max_amount)
    if search:
        # ILIKE опирается на gin-индекс idx_mart_title_trgm (pg_trgm из DDL):
        # без него поиск по подстроке сканировал бы всю таблицу.
        conditions.append(MartTender.title.ilike(f"%{search}%"))

    where = None
    if conditions:
        where = conditions[0] if len(conditions) == 1 else func.and_(*conditions)

    stmt = select(MartTender)
    if where is not None:
        stmt = stmt.where(where)
    stmt = stmt.order_by(MartTender.deadline_at.asc()).limit(limit).offset(offset)

    result = await db.execute(stmt)
    items = list(result.scalars().all())

    count_stmt = select(func.count()).select_from(MartTender)
    if where is not None:
        count_stmt = count_stmt.where(where)
    total = (await db.execute(count_stmt)).scalar_one()

    return items, total


async def get_tender_by_id(db: AsyncSession, tender_id: int) -> MartTender | None:
    """Карточка по PK. None -> роутер превратит в HTTP 404."""
    return await db.get(MartTender, tender_id)