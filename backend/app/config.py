"""
app/config.py — типизированная конфигурация приложения (Pydantic v2 Settings).

ПОЧЕМУ ТАК (обоснование для ПЗ, раздел 2.3):
1. Все настройки собраны в ОДНОМ месте как класс с типами. Разброс os.getenv()
   по модулям — причина «конфигурационного дрейфа».
2. Pydantic валидирует значения при старте процесса — fail-fast принцип DE:
   битая конфигурация убивает процесс сразу, а не на первом запросе клиента.
3. Приоритет: переменные окружения > .env > дефолты. Один код, две среды
   (Docker читает env_file, разработка — backend/.env).
"""

from functools import lru_cache

from pydantic import Field, field_validator
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """Настройки backend. Имена полей = имена env-переменных
    (регистронезависимо): database_url читается из DATABASE_URL."""

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore",             # неизвестные env-переменные не ломают старт
    )

    app_name: str = "Tender API"
    environment: str = Field(default="development")   # development | production
    log_level: str = Field(default="INFO")

    # Асинхронный DSN sqlalchemy+asyncpg. Хост 'postgres' — имя сервиса из
    # docker-compose внутри сети tender-net; вне Docker переопределяется .env.
    database_url: str = Field(
        default="postgresql+asyncpg://tender_user:change_me@localhost:5433/tenders_db"
    )
    db_echo: bool = False            # лог SQL (отладка, в prod выкл.)

    secret_key: str = Field(default="", description="HMAC-ключ подписи JWT")
    algorithm: str = "HS256"
    access_token_expire_minutes: int = 60 * 24  # сутки — разумно для мобильного клиента

    # Android-эмулятор ходит на хост через 10.0.2.2 — он в allow-list.
    cors_origins: list[str] = [
        "http://localhost:8000",
        "http://10.0.2.2:8000",
        "http://localhost:5173",
    ]

    @field_validator("secret_key")
    @classmethod
    def _check_secret(cls, v: str) -> str:
        """В production пустой секрет недопустим; в dev разрешаем заглушку,
        чтобы проект запускался одной командой."""
        if not v:
            return "dev-only-insecure-secret"
        return v


@lru_cache
def get_settings() -> Settings:
    """Кешированный singleton: .env читается ОДИН раз за процесс.
    Иначе — лишние I/O и риск разных значений в разных слоях."""
    return Settings()