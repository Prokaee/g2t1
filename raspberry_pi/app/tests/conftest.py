# tests/conftest.py
import pytest
import asyncio
import shutil # Für shutil.rmtree
import os
import sys

from sqlalchemy.ext.asyncio import create_async_engine, AsyncSession
from sqlalchemy.orm import sessionmaker
from typing import AsyncGenerator

# 1) Projekt-Root ins sys.path einfügen, damit Module wie 'main.models.Base' gefunden werden
# Dies stellt sicher, dass die Tests die Anwendungsmodule korrekt importieren können.
proj_root = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
if proj_root not in sys.path:
    sys.path.insert(0, proj_root)

# Importiere deine SQLAlchemy Base und alle Modelle, damit die Tabellen erstellt werden können
from main.models.Base import Base
from main.models import StateFile 
import main.models.Playlist # Beispiel: Stelle sicher, dass alle Modelle importiert werden
import main.models.Song   # Beispiel
# ... importiere hier alle deine anderen SQLAlchemy Modelle ...

# Importiere das Modul, in dem 'get_session' definiert ist, um es zu patchen
import main.database.database as app_db_module # Ersetze dies mit dem tatsächlichen Pfad zu deinem db-Modul

# Importiere das Modul, in dem 'SONG_DIRECTORY' definiert ist, um es zu patchen
# Passe den Pfad an, wo SONG_DIRECTORY in deinem Code tatsächlich definiert und verwendet wird.
# Wenn es in mehreren Services verwendet wird, musst du es ggf. an mehreren Stellen patchen
# oder eine zentrale Konfigurationsstelle mocken.
# Annahme: Es ist hauptsächlich im song_service relevant.
import main.core_logic.song_service as app_song_service # Ersetze dies mit dem Pfad zu deinem song_service

# --- Test-Datenbank Konfiguration ---
# Verwende eine SQLite In-Memory-Datenbank für alle Tests
TEST_DATABASE_URL = "sqlite+aiosqlite:///:memory:"


# --- Fixtures ---


@pytest.fixture(scope="function", autouse=True) # Wird automatisch vor jeder Testfunktion ausgeführt
async def setup_test_statefile(db_session: AsyncSession):
    """
    Erstellt automatisch ein Standard-StateFile-Objekt mit ID 1 
    in der Test-Datenbank für jeden Testlauf.
    Benötigt die `db_session` Fixture.
    """
    # Überprüfe, ob nicht schon eins existiert (sollte durch Rollback nicht passieren, aber sicher ist sicher)
    existing_state = await db_session.get(StateFile, 1)
    if existing_state:
        # Sollte eigentlich nicht vorkommen bei function-scoped session mit Rollback
        # Hier könnte man es löschen oder einfach annehmen, dass es okay ist
        # print("WARNUNG: StateFile mit ID 1 existierte bereits zu Beginn des Tests.")
        pass 
    else:
         # Erstelle das StateFile-Objekt für den Test
        test_state = StateFile(
            id=1, # Die feste ID, die get_statefile verwendet
            web_server_address="127.0.0.1", # Valide Standard-Test-Adresse
            web_server_port=8000,           # Valide Standard-Test-Port
            webapp_assigned_device_id="test-pi-fixture-123", # Test-ID
            # Füge andere notwendige Felder mit sinnvollen Standardwerten hinzu, 
            # falls dein StateFile-Modell sie erfordert (NOT NULL constraints etc.)
            # z.B.: cluster_play=False, echomode_timeout=30
        )
        db_session.add(test_state)
        try:
            # Flush ist wichtig, damit das Objekt persistiert wird und von
            # get_statefile (das session.get verwendet) innerhalb desselben Tests gefunden wird.
            await db_session.flush() 
            # Optional: Refresh, wenn du das Objekt weiterverwenden willst (hier nicht nötig)
            # await db_session.refresh(test_state) 
        except Exception as e:
            # Wenn hier ein Fehler auftritt (z.B. wegen DB-Constraints), logge ihn.
            # Der Test wird wahrscheinlich sowieso fehlschlagen.
            print(f"FEHLER beim Erstellen/Flushen des Test-StateFile: {e}")
            # Hier könnte man optional re-raisen: raise


@pytest.fixture(scope="session")
def event_loop():
    """Stellt einen asyncio Event Loop für die gesamte Test-Session bereit."""
    policy = asyncio.get_event_loop_policy()
    loop = policy.new_event_loop()
    yield loop
    loop.close()

@pytest.fixture(scope="session")
async def db_engine(event_loop): # Nimmt den event_loop entgegen
    """
    Erstellt die Datenbank-Engine einmal pro Test-Session und erstellt alle Tabellen.
    """
    engine = create_async_engine(TEST_DATABASE_URL, echo=False) # echo=True zum Debuggen von SQL

    # Erstelle alle Tabellen in der In-Memory-DB einmalig für die Session
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)
    
    yield engine # Stelle die Engine für Tests bereit
    
    # Optional: Tabellen am Ende der gesamten Test-Session löschen,
    # aber bei In-Memory ist das oft nicht nötig, da die DB beim dispose verschwindet.
    # async with engine.begin() as conn:
    #     await conn.run_sync(Base.metadata.drop_all)
    
    await engine.dispose() # Schließe die Engine-Verbindungen

@pytest.fixture(scope="function")
async def db_session(db_engine) -> AsyncGenerator[AsyncSession, None]:
    """
    Stellt eine saubere Datenbank-Session und eine Transaktion für jeden einzelnen Test bereit.
    Änderungen werden am Ende des Tests zurückgerollt.
    """
    # Hole eine Verbindung von der Engine. Jede Verbindung hat ihren eigenen Transaktionskontext.
    async with db_engine.connect() as connection:
        # Beginne eine Transaktion auf dieser Verbindung. Diese wird am Ende zurückgerollt.
        await connection.begin()
        
        # Erstelle eine Session-Factory, die an diese spezifische Verbindung gebunden ist.
        async_session_factory = sessionmaker(
            bind=connection, 
            class_=AsyncSession, 
            expire_on_commit=False # Wichtig für Tests
        )

        # Erstelle die eigentliche Session für den Test
        async with async_session_factory() as session:
            # Optional: Wenn du innerhalb eines Tests mehrere Commit/Rollback-Zyklen testen willst,
            # ohne die äußere Transaktion zu beeinflussen, könntest du hier session.begin_nested() verwenden.
            # Für die meisten Unit-Tests ist das aber nicht nötig.
            
            yield session # Die Session wird dem Test übergeben

            # Nach Ausführung des Tests:
            # Da wir keine Commits in der Session machen (oder die Commits Teil der zu testenden Logik sind
            # und innerhalb eines `session.begin()` in den Services passieren),
            # sorgt das Rollback der äußeren Verbindungstransaktion für Sauberkeit.
            # Ein expliziter Rollback der Session hier schadet aber nicht.
            await session.rollback() # Stellt sicher, dass alle Session-internen Änderungen verworfen werden

        # Rollback der Verbindungstransaktion, um die Datenbank für den nächsten Test zurückzusetzen.
        # Dies geschieht implizit, wenn der `await connection.begin()` Kontext ohne Commit verlassen wird,
        # aber ein expliziter Aufruf ist sicherer.
        if connection.in_transaction(): # Nur rollacken, wenn noch eine Transaktion aktiv ist
            await connection.rollback()


@pytest.fixture(autouse=True)
def override_get_session(monkeypatch, db_session: AsyncSession): # Nimmt die db_session Fixture entgegen
    """
    Überschreibt die `get_session`-Funktion der Anwendung global für alle Tests,
    sodass sie die Test-`db_session` zurückgibt.
    `autouse=True` bedeutet, dass diese Fixture für jeden Test automatisch verwendet wird.
    """
    # Definiere eine asynchrone Generatorfunktion, die die Test-Session liefert.
    # Dies ahmt das typische Verhalten von `Depends(get_session)` in FastAPI nach.
    async def _mock_get_session() -> AsyncGenerator[AsyncSession, None]:
        yield db_session # Gib die bereits erstellte und transaktionsgesicherte Test-Session zurück

    monkeypatch.setattr(app_db_module, "get_session", _mock_get_session)


@pytest.fixture(autouse=True)
def temp_song_dir(tmp_path, monkeypatch):
    """
    Erstellt ein temporäres Verzeichnis für Song-Dateien für jeden Test
    und patcht die `SONG_DIRECTORY`-Konstante im `song_service`-Modul.
    `autouse=True` bedeutet, dass diese Fixture für jeden Test automatisch verwendet wird.
    """
    # tmp_path ist eine eingebaute pytest-Fixture, die einen temporären Pfad bereitstellt
    tmp_songs_path = tmp_path / "songs_test_data"
    tmp_songs_path.mkdir()
    
    # Patche die SONG_DIRECTORY Konstante im relevanten Modul.
    # Stelle sicher, dass 'app_song_service' korrekt auf das Modul verweist,
    # in dem SONG_DIRECTORY für Dateioperationen verwendet wird.
    monkeypatch.setattr(app_song_service, "SONG_DIRECTORY", str(tmp_songs_path))
    
    yield str(tmp_songs_path) # Optional: Den Pfad an den Test übergeben, falls er ihn braucht
    
    # Aufräumen nach dem Test
    shutil.rmtree(str(tmp_songs_path), ignore_errors=True)