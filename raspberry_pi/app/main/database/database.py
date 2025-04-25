from sqlalchemy.ext.asyncio import AsyncSession, create_async_engine
from sqlalchemy.orm import sessionmaker
from contextlib import asynccontextmanager
from pathlib import Path
from main.models import Base

# Datenbankpfad relativ zur Datei selbst
db_path = Path(__file__).parent / "groovetrail.db"
DATABASE_URL = f"sqlite+aiosqlite:///{db_path.resolve()}"

# Engine & Session
engine = create_async_engine(DATABASE_URL, echo=False)
AsyncSessionLocal = sessionmaker(bind=engine, class_=AsyncSession, expire_on_commit=False)

# DB initialisieren
async def init_db():
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)

# Context Manager für Nutzung
@asynccontextmanager
async def get_session():
    async with AsyncSessionLocal() as session:
        yield session
