"""
app/routers/tenders.py — HTTP-слой эндпоинтов тендеров.

REST-ДИЗАЙН (раздел 2.4 ПЗ):
GET /api/v1/tenders        — коллекция (лента: фильтры + пагинация)
GET /api/v1/tenders/{id}   — элемент (карточка)
Версия /v1 — страховка обратной совместимости для установленных APK.
Router не содержит бизнес-логики: разбор параметров -> сервис -> DTO.
response_model валидирует ответ и документирует схему в /docs.
"""

from fastapi import APIRouter, Depends, HTTPException, Query, status
from sqlalchemy.ext.asyncio import AsyncSession

from app.database import get_db
from app.schemas.tender import TenderListResponse, TenderRead
from app.services import tender_service

router = APIRouter(prefix="/api/v1/tenders", tags=["tenders"])


@router.get("", response_model=TenderListResponse)
async def list_tenders(
    db: AsyncSession = Depends(get_db),
    # ge/le защищают от абсурдных limit=100000 (DoS через ленту)
    search: str | None = Query(default=None, min_length=2, max_length=120),
    region: str | None = Query(default=None, max_length=80),
    industry: str | None = Query(default=None, max_length=60),
    max_amount: float | None = Query(default=None, ge=0),
    only_active: bool = Query(default=True),
    limit: int = Query(default=20, ge=1, le=100),
    offset: int = Query(default=0, ge=0),
) -> TenderListResponse:
    """Лента тендеров: фильтры + пагинация (требование: «список с фильтрацией»)."""
    items, total = await tender_service.get_tenders_page(
        db, search=search, region=region, industry=industry,
        max_amount=max_amount, only_active=only_active, limit=limit, offset=offset,
    )
    return TenderListResponse(
        items=[TenderRead.model_validate(t) for t in items],
        total=total, limit=limit, offset=offset,
    )


@router.get("/{tender_id}", response_model=TenderRead)
async def get_tender(tender_id: int, db: AsyncSession = Depends(get_db)) -> TenderRead:
    """Карточка тендера. Явный 404 — часть контракта API."""
    tender = await tender_service.get_tender_by_id(db, tender_id)
    if tender is None:
        raise HTTPException(status.HTTP_404_NOT_FOUND, f"Тендер {tender_id} не найден")
    return TenderRead.model_validate(tender)