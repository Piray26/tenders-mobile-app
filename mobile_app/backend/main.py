import os
from datetime import date, datetime, timedelta, timezone
from typing import Annotated, Literal

import jwt
import psycopg
from fastapi import Depends, FastAPI, HTTPException
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from psycopg.errors import UniqueViolation
from psycopg.rows import dict_row
from pwdlib import PasswordHash
from pydantic import BaseModel, EmailStr, Field, StringConstraints

app = FastAPI(title="Tenders API")
bearer = HTTPBearer(auto_error=False)
password_hasher = PasswordHash.recommended()
dummy_hash = password_hasher.hash("dummy-password-for-unknown-users")
jwt_secret = os.environ["TENDERS_JWT_SECRET"]

ShortText = Annotated[str, StringConstraints(strip_whitespace=True, min_length=1)]


class LoginRequest(BaseModel):
    email: EmailStr = Field(max_length=254)
    password: str = Field(min_length=1, max_length=128)


class RegisterRequest(LoginRequest):
    full_name: ShortText = Field(max_length=150)
    organization: ShortText = Field(max_length=150)
    industry: ShortText = Field(max_length=100)
    password: str = Field(min_length=8, max_length=128)


class UserProfile(BaseModel):
    id: int
    full_name: str
    email: EmailStr
    organization: str
    industry: str


class TokenResponse(BaseModel):
    access_token: str
    token_type: str = "bearer"


class ProcurementDocument(BaseModel):
    name: str
    size: str
    type: str


class ProcurementSummary(BaseModel):
    id: int
    kind: Literal["TENDER", "COMMERCIAL_PURCHASE"]
    title: str
    organization: str
    amount_rub: int
    deadline_date: date
    region: str
    city: str
    category: str
    status: Literal["ACTIVE", "SOON_DEADLINE"]


class ProcurementDetails(ProcurementSummary):
    description: str
    documents: list[ProcurementDocument]


def connect():
    return psycopg.connect(
        host=os.environ["TENDERS_DB_HOST"],
        port=os.environ["TENDERS_DB_PORT"],
        dbname=os.environ["TENDERS_DB_NAME"],
        user=os.environ["TENDERS_DB_USER"],
        password=os.environ["TENDERS_DB_PASSWORD"],
        row_factory=dict_row,
    )


@app.post("/auth/register", response_model=UserProfile, status_code=201)
def register(data: RegisterRequest):
    password_hash = password_hasher.hash(data.password)
    try:
        with connect() as db:
            return db.execute(
                """
                INSERT INTO users (
                    full_name, email, organization, industry, password_hash
                )
                VALUES (%s, %s, %s, %s, %s)
                RETURNING id, full_name, email, organization, industry
                """,
                (
                    data.full_name,
                    data.email.lower(),
                    data.organization,
                    data.industry,
                    password_hash,
                ),
            ).fetchone()
    except UniqueViolation:
        raise HTTPException(409, "Этот email уже зарегистрирован")


@app.post("/auth/login", response_model=TokenResponse)
def login(data: LoginRequest):
    with connect() as db:
        user = db.execute(
            "SELECT id, password_hash FROM users WHERE email = %s",
            (data.email.lower(),),
        ).fetchone()

    stored_hash = user["password_hash"] if user else dummy_hash
    password_valid = password_hasher.verify(data.password, stored_hash)
    if user is None or not password_valid:
        raise HTTPException(401, "Неверный email или пароль")

    token = jwt.encode(
        {
            "sub": str(user["id"]),
            "exp": datetime.now(timezone.utc) + timedelta(minutes=30),
        },
        jwt_secret,
        algorithm="HS256",
    )
    return TokenResponse(access_token=token)


@app.get("/me", response_model=UserProfile)
def get_profile(
    credentials: Annotated[HTTPAuthorizationCredentials | None, Depends(bearer)],
):
    unauthorized = HTTPException(
        401,
        "Войдите в аккаунт",
        headers={"WWW-Authenticate": "Bearer"},
    )
    if credentials is None:
        raise unauthorized

    try:
        claims = jwt.decode(
            credentials.credentials,
            jwt_secret,
            algorithms=["HS256"],
            options={"require": ["sub", "exp"]},
        )
        user_id = int(claims["sub"])
    except (jwt.InvalidTokenError, ValueError):
        raise unauthorized

    with connect() as db:
        user = db.execute(
            """
            SELECT id, full_name, email, organization, industry
            FROM users
            WHERE id = %s
            """,
            (user_id,),
        ).fetchone()

    if user is None:
        raise unauthorized
    return user


@app.get(
    "/procurements",
    response_model=list[ProcurementDetails],
    dependencies=[Depends(get_profile)],
)
def list_procurements():
    with connect() as db:
        return db.execute(
            """
            SELECT id, kind, title, organization, amount_rub,
                   deadline_date, region, city, category, status,
                   description, documents
            FROM procurements
            ORDER BY deadline_date, id
            """
        ).fetchall()


@app.get(
    "/procurements/{procurement_id}",
    response_model=ProcurementDetails,
    dependencies=[Depends(get_profile)],
)
def get_procurement(procurement_id: int):
    with connect() as db:
        procurement = db.execute(
            """
            SELECT id, kind, title, organization, amount_rub,
                   deadline_date, region, city, category, status,
                   description, documents
            FROM procurements
            WHERE id = %s
            """,
            (procurement_id,),
        ).fetchone()

    if procurement is None:
        raise HTTPException(404, "Запись реестра не найдена")

    return procurement
