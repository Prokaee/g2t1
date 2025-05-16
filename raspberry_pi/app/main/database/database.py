# main/database/database.py

from sqlalchemy.ext.asyncio import AsyncSession, create_async_engine
from sqlalchemy.orm import sessionmaker
from contextlib import asynccontextmanager
from pathlib import Path
from main.models import Base
from typing import AsyncGenerator

db_path = Path(__file__).parent / "groovetrail.db"
DATABASE_URL = f"sqlite+aiosqlite:///{db_path.resolve()}"

engine = create_async_engine(DATABASE_URL, echo=False)
AsyncSessionLocal = sessionmaker(bind=engine, class_=AsyncSession, expire_on_commit=False)

async def init_db():
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)

@asynccontextmanager
async def get_session() -> AsyncGenerator[AsyncSession, None]:
    """Provide a bare AsyncSession (kein automatisches Commit)."""
    async with AsyncSessionLocal() as session:
        yield session


@asynccontextmanager
async def get_provided_session() -> AsyncGenerator[AsyncSession, None]:
    """
    Provide an AsyncSession wrapped in a transaction context.
    Commit or rollback happens automatically at exit.
    """
    async with AsyncSessionLocal() as session:
        async with session.begin():
            yield session
