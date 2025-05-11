import os, sys, shutil
import pytest_asyncio
from sqlalchemy.ext.asyncio import create_async_engine, AsyncSession
from sqlalchemy.orm import sessionmaker
from main.models.Base import Base
from main.models import StateFile
import main.core_logic.song_service as song_svc

TEST_DATABASE_URL = "sqlite+aiosqlite:///:memory:"

@pytest_asyncio.fixture(scope="session")
async def db_engine():
    engine = create_async_engine(TEST_DATABASE_URL, echo=False)
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)
    yield engine
    await engine.dispose()

@pytest_asyncio.fixture
async def db_session(db_engine) -> AsyncSession:
    AsyncSessionLocal = sessionmaker(
        bind=db_engine,
        class_=AsyncSession,
        expire_on_commit=False
    )
    async with AsyncSessionLocal() as session:
        # Default-StateFile ID=1 anlegen, falls noch nicht da
        existing = await session.get(StateFile, 1)
        if not existing:
            sf = StateFile(
                id=1,
                web_server_address="127.0.0.1",
                web_server_port=8000,
                webapp_assigned_device_id="test-pi-fixture-123",
            )
            session.add(sf)
            await session.commit()
        yield session

# --- 3) Temp-Song-Verzeichnis für Song-Service ---
@pytest_asyncio.fixture(autouse=True)
def temp_song_dir(tmp_path, monkeypatch):
    tmp = tmp_path / "songs"
    tmp.mkdir()
    monkeypatch.setattr(song_svc, "SONG_DIRECTORY", str(tmp))
    yield
    shutil.rmtree(str(tmp), ignore_errors=True)
