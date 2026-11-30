"""app/models — пакет ORM-моделей. Импорт здесь нужен для Alembic-autogenerate:
миграции «видят» таблицы только когда классы зарегистрированы в Base.metadata."""

from app.models.tender import MartTender

__all__ = ["MartTender"]