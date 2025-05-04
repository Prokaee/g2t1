# app/tests/conftest.py
import os
import sys

# ─────────────────────────────────────────────────────────────
# 1) Sys.path so erweitern, dass "import app.main..." funktioniert.
#    Wir gehen davon aus, dass dieser conftest in app/tests/ liegt,
#    also eine Ebene tiefer als der app-Ordner.
proj_root = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
# proj_root = .../raspberry_pi/app — das muss im sys.path sein
if proj_root not in sys.path:
    sys.path.insert(0, proj_root)
# ─────────────────────────────────────────────────────────────

import asyncio
import pytest
import shutil

from sqlalchemy.ext.asyncio import create_async_engine, AsyncSession
from sqlalchemy.orm import sessionmaker

# 2) Jetzt kommen die Importe exakt so, wie du sie in deinem Code nutzt:
from main.models.Base import Base
import main.database.database as db_module
import main.communication.backend.file_utils as file_utils

# 3) In-Memory-Datenbank-URL
TEST_DATABASE_URL = "sqlite+aiosqlite:///:memory:"

@pytest.fixture(scope="session")
def event_loop():
    """Gibt pytest-asyncio einen eigenen Event Loop."""
    loop = asyncio.get_event_loop_policy().new_event_loop()
    yield loop
    loop.close()

@pytest.fixture(scope="session")
async def db_engine():
    """Einmalige Initialisierung der Tabellen in der In-Memory-DB."""
    engine = create_async_engine(TEST_DATABASE_URL, future=True, echo=False)
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)
    yield engine
    await engine.dispose()

@pytest.fixture
async def db_session(db_engine):
    """Pro Test eine frische AsyncSession."""
    AsyncSessionLocal = sessionmaker(
        db_engine, class_=AsyncSession, expire_on_commit=False
    )
    async with AsyncSessionLocal() as session:
        yield session

@pytest.fixture
async def session(db_session):
    """Alias, falls deine Tests weiterhin 'session' erwarten."""
    yield db_session

@pytest.fixture(autouse=True)
def override_get_session(monkeypatch, db_session):
    """
    Patch für FastAPI-Depends:
    Jede Route, die Depends(get_session) nutzt, bekommt unsere Test-Session.
    """
    async def _get_session():
        yield db_session
    monkeypatch.setattr(db_module, "get_session", _get_session)

@pytest.fixture(autouse=True)
def temp_song_dir(tmp_path, monkeypatch):
    """
    Leitet alle Dateizugriffe auf SONG_DIRECTORY
    in ein temporäres Verzeichnis um.
    """
    tmp_songs = tmp_path / "songs"
    tmp_songs.mkdir()
    monkeypatch.setattr(file_utils, "SONG_DIRECTORY", str(tmp_songs))
    yield
    shutil.rmtree(str(tmp_songs), ignore_errors=True)
