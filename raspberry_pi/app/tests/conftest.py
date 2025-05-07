import os
import sys

# 1) Projekt-Root ins sys.path einfügen, so dass `main.services.song_service` gefunden wird
proj_root = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
if proj_root not in sys.path:
    sys.path.insert(0, proj_root)

import asyncio
import pytest
import shutil
import main.core_logic.song_service as song_service

from sqlalchemy.ext.asyncio import create_async_engine, AsyncSession
from sqlalchemy.orm import sessionmaker
from main.models.Base import Base
import main.database.database as db_module

# In-Memory SQLite für alle Tests
TEST_DATABASE_URL = "sqlite+aiosqlite:///:memory:"


@pytest.fixture(scope="session")
async def db_engine():
    engine = create_async_engine(TEST_DATABASE_URL, future=True, echo=False)
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)
    yield engine
    await engine.dispose()

@pytest.fixture
async def db_session(db_engine):
    AsyncSessionLocal = sessionmaker(
        db_engine, class_=AsyncSession, expire_on_commit=False
    )
    async with AsyncSessionLocal() as session:
        yield session

@pytest.fixture
async def session(db_session):
    yield db_session

@pytest.fixture(autouse=True)
def override_get_session(monkeypatch, db_session):
    async def _get_session():
        yield db_session
    monkeypatch.setattr(db_module, "get_session", _get_session)

@pytest.fixture(autouse=True)
def temp_song_dir(tmp_path, monkeypatch):
    """
    Alle File-I/O Tests verwenden ein frisches tmp-Verzeichnis.
    """
    tmp_songs = tmp_path / "songs"
    tmp_songs.mkdir()
    # PATCHEN: SONG_DIRECTORY im song_service-Modul
    monkeypatch.setattr(song_service, "SONG_DIRECTORY", str(tmp_songs))
    yield
    shutil.rmtree(str(tmp_songs), ignore_errors=True)
