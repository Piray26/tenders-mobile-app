"""
app/main.py — точка входа FastAPI: сборка, middleware, роутеры.

main.py намеренно «тонкий»: компонурует слои (config -> database -> routers).
lifespan — современная замена deprecated on_event="startup": проверяем БД до
приёма трафика (fail-fast + наблюдаемость: healthcheck Docker увидит degraded).
"""

import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from sqlalchemy import text

from app.config import get_settings
from app.database import engine
from app.routers import tenders

settings = get_settings()

logging.basicConfig(
    level=settings.log_level.upper(),
    format="%(asctime)s | %(levelname)-8s | %(name)s | %(message)s",
)
logger = logging.getLogger("tender_api")


@asynccontextmanager
async def lifespan(app: FastAPI):
    try:
        async with engine.begin() as conn:
            await conn.execute(text("SELECT 1"))
        logger.info("PostgreSQL доступен — приложение готово к работе")
    except Exception as exc:
        logger.error("PostgreSQL недоступен на старте: %s", exc)
    yield
    await engine.dispose()   # корректное закрытие пула при shutdown контейнера
    logger.info("Пул соединений закрыт")


app = FastAPI(
    title=settings.app_name,
    version="0.1.0",
    description=(
        "API мобильного приложения учёта и поиска тендеров.\n\n"
        "Архитектура данных: Bronze (raw) -> Silver (stg) -> Gold (mart); "
        "клиенту отдаётся только Gold-слой."
    ),
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.cors_origins,
    allow_credentials=False,   # авторизация по Authorization: Bearer, не cookie
    allow_methods=["GET", "POST", "PUT", "DELETE"],
    allow_headers=["Authorization", "Content-Type"],
)

app.include_router(tenders.router)


@app.get("/health", tags=["ops"])
async def health():
    """Liveness/readiness для Docker и Render.com: 503 при недоступной БД."""
    try:
        async with engine.connect() as conn:
            await conn.execute(text("SELECT 1"))
        return {"status": "ok", "database": "up"}
    except Exception:
        return JSONResponse(503, {"status": "degraded", "database": "down"})