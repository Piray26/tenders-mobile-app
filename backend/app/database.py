"""
app/database.py — подключение к PostgreSQL (SQLAlchemy 2.x, async).

ОБОСНОВАНИЕ ДЛЯ ПЗ (раздел 2.1):
1. asyncpg: синхронный psycopg2 блокирует event loop FastAPI на время запроса.
   Асинхронный драйвер отдаёт управление циклу, пока база думает (тот же
   мотив, что httpx вместо requests).
2. pool_pre_ping=True — защита от «server closed the connection» после
   idle-пауз мобильного клиента и перезапусков Postgres в Docker.
3. expire_on_commit=False — объекты пригодны для чтения после commit, иначе
   сериализация ответа упала бы с DetachedInstanceError.
"""

from collections.abc import AsyncGenerator

from sqlalchemy.ext.asyncio import (
    AsyncSession,
    async_sessionmaker,
    create_async_engine,
)
from sqlalchemy.orm import DeclarativeBase

from app.config import get_settings

settings = get_settings()

# Движок ОДИН на процесс: владеет пулом соединений.
engine = create_async_engine(
    settings.database_url,
    echo=settings.db_echo,
    pool_pre_ping=True,
    pool_size=5,
    max_overflow=10,
)

# Фабрика сессий — паттерн Unit of Work: каждый HTTP-запрос получает свою
# короткоживущую сессию (см. get_db).
SessionLocal = async_sessionmaker(
    bind=engine, class_=AsyncSession, expire_on_commit=False, autoflush=False
)


class Base(DeclarativeBase):
    """Базовый класс ORM-моделей (стиль SQLAlchemy 2.0)."""


async def get_db() -> AsyncGenerator[AsyncSession, None]:
    """Dependency-инъекция FastAPI: сессия на время запроса.

    yield вместо return гарантирует close() даже при исключении (аналог
    try-with-resources); rollback при ошибке — транзакционная целостность.
    """
    async with SessionLocal() as session:
        try:
            yield session
        except Exception:
            await session.rollback()
            raise