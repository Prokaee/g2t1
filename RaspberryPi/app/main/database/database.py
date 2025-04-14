from sqlalchemy.ext.asyncio import AsyncSession, create_async_engine
from sqlalchemy.orm import sessionmaker
from contextlib import asynccontextmanager
from models import Base  # funktioniert nur, wenn models/__init__.py Base exportiert

# 1. Datenbankverbindung (SQLite + aiosqlite)
DATABASE_URL = "sqlite+aiosqlite:///./groovetrail.db"

# 2. Async Engine & Session erstellen
engine = create_async_engine(DATABASE_URL, echo=True)
AsyncSessionLocal = sessionmaker(
    bind=engine,
    class_=AsyncSession,
    expire_on_commit=False
)

# 3. Initialisierung der Datenbank Tabellen erzeugen
async def init_db():
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)

# 4. Context Manager für Session-Nutzung
@asynccontextmanager
async def get_session():
    async with AsyncSessionLocal() as session:
        yield session