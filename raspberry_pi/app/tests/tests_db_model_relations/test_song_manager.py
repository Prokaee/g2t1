# app/tests/test_song_manager.py
import pytest
from sqlalchemy.exc import IntegrityError
from main.models.Song import Song
from main.database.song_crud import SongManager

@pytest.mark.asyncio
async def test_song_crud(db_session):
    # 1) Zu Beginn darf es keinen Song mit song_id=123 geben
    assert await SongManager.get_by_id(db_session, 123) is None

    data = {
        "song_id": 123,
        "song_name": "TestSong",
        "artist": "Tester",
        "seconds": 99,
        "song_path": "/tmp/test.mp3",
        "playlist_id": 7,
        "playlist_position": 1
    }

    # 2) Song anlegen und committen
    new_song = await SongManager.create(db_session, **data)
    await db_session.commit()

    # 3) Rückgabe überprüfen
    assert isinstance(new_song, Song)
    assert new_song.song_id == 123

    # 4) Fetch liefert dasselbe Objekt
    fetched = await SongManager.get_by_id(db_session, 123)
    assert fetched.song_id == 123

    # 5) Alle Instanzen aus Session entfernen, um Konflikte zu vermeiden
    db_session.expunge_all()

    # 6) Zweiten create-Versuch: muss jetzt einen PK-Konflikt auf DB-Ebene werfen
    with pytest.raises(IntegrityError):
        await SongManager.create(db_session, **data)
        await db_session.commit()
    # Cleanup: rollback, damit die Transaction nicht offen bleibt
    await db_session.rollback()
