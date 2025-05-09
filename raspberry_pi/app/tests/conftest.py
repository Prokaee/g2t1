import pytest
import asyncio
import shutil
import os
import sys

from sqlalchemy.ext.asyncio import create_async_engine, AsyncSession
from sqlalchemy.orm import sessionmaker
from typing import AsyncGenerator

proj_root = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
if proj_root not in sys.path:
    sys.path.insert(0, proj_root)

from main.models.Base import Base
from main.models import StateFile
import main.models.Playlist
import main.models.Song

# Import modules to be patched
import main.database.database as app_db_module
import main.core_logic.song_service as app_song_service
from contextlib import asynccontextmanager

# --- Test Database Configuration ---
TEST_DATABASE_URL = "sqlite+aiosqlite:///:memory:"


# --- Fixtures ---

@pytest.fixture(scope="function", autouse=True)
async def setup_test_statefile(db_session: AsyncSession):
    """Auto-create a default StateFile (ID=1) in the test DB for each test."""
    existing_state = await db_session.get(StateFile, 1)
    if not existing_state:
        test_state = StateFile(
            id=1,
            web_server_address="127.0.0.1",
            web_server_port=8000,
            webapp_assigned_device_id="test-pi-fixture-123",
            # Add other required fields with defaults if needed
        )
        db_session.add(test_state)
        try:
            await db_session.flush()
        except Exception as e:
            print(f"ERROR creating/flushing test StateFile: {e}")


@pytest.fixture(scope="session")
def event_loop():
    """Provide a session-scoped asyncio event loop."""
    policy = asyncio.get_event_loop_policy()
    loop = policy.new_event_loop()
    yield loop
    loop.close()

@pytest.fixture(scope="session")
async def db_engine(event_loop):
    """Provide a session-scoped async engine and initialize the DB schema."""
    engine = create_async_engine(TEST_DATABASE_URL, echo=False)
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)
    yield engine
    await engine.dispose()

@pytest.fixture(scope="function")
async def db_session(db_engine) -> AsyncGenerator[AsyncSession, None]:
    """Provide a function-scoped, transaction-managed async session with rollback."""
    async with db_engine.connect() as connection:
        await connection.begin()
        async_session_factory = sessionmaker(
            bind=connection,
            class_=AsyncSession,
            expire_on_commit=False
        )
        async with async_session_factory() as session:
            yield session
            await session.rollback() 

        if connection.in_transaction(): 
            await connection.rollback()


@pytest.fixture(autouse=True)
def override_get_session(monkeypatch, db_session: AsyncSession):
    print("DEBUG_CONFTEST: override_get_session called") 

    @asynccontextmanager
    async def _mock_get_session_ctx() -> AsyncGenerator[AsyncSession, None]:
        print(f"DEBUG_CONFTEST: _mock_get_session_ctx CALLED. Yielding db_session type: {type(db_session)}") 
        try:
            yield db_session
        finally:
            print("DEBUG_CONFTEST: _mock_get_session_ctx FINISHING")
    
    monkeypatch.setattr(app_db_module, "get_session", _mock_get_session_ctx)


@pytest.fixture(autouse=True)
def temp_song_dir(tmp_path, monkeypatch):
    """Auto-create a temp dir for song files and patch SONG_DIRECTORY."""
    tmp_songs_path = tmp_path / "songs_test_data"
    tmp_songs_path.mkdir()
    monkeypatch.setattr(app_song_service, "SONG_DIRECTORY", str(tmp_songs_path))
    yield str(tmp_songs_path)
    shutil.rmtree(str(tmp_songs_path), ignore_errors=True)