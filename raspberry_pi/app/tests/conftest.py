import os
import sys
import pytest
import shutil

from sqlalchemy.ext.asyncio import create_async_engine, AsyncSession
from sqlalchemy.orm import sessionmaker

# ─────────────────────────────────────────────────────────────
# Füge das Verzeichnis unter app/ dem PYTHONPATH hinzu
proj_root = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
if proj_root not in sys.path:
    sys.path.insert(0, proj_root)
# ─────────────────────────────────────────────────────────────

from main.models.Base import Base
import main.database.database as db_module
import main.communication.backend.file_utils as file_utils

# In-Memory-SQLite-URL
TEST_DATABASE_URL = "sqlite+aiosqlite:///:memory:"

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
    """AsyncSession für jeden Test."""
    SessionLocal = sessionmaker(
        db_engine, class_=AsyncSession, expire_on_commit=False
    )
    async with SessionLocal() as session:
        yield session

@pytest.fixture
async def session(db_session):
    """Alias für Tests, die 'session' erwarten."""
    yield db_session

@pytest.fixture(autouse=True)
def override_get_session(monkeypatch, db_session):
    """
    Patch get_session für FastAPI-Depends, damit Routes im Test
    die In-Memory-Session verwenden.
    """
    async def _get_session():
        yield db_session
    monkeypatch.setattr(db_module, "get_session", _get_session)

@pytest.fixture(autouse=True)
def temp_song_dir(tmp_path, monkeypatch):
    """
    Leitet SONG_DIRECTORY auf tmp_path/songs um und räumt danach auf.
    """
    tmp_songs = tmp_path / "songs"
    tmp_songs.mkdir()
    monkeypatch.setattr(file_utils, "SONG_DIRECTORY", str(tmp_songs))
    yield
    shutil.rmtree(str(tmp_songs), ignore_errors=True)
