# app/tests/test_song_manager.py
import pytest

from sqlalchemy.exc import IntegrityError
from main.models.Song import Song
from main.database.song_crud import SongManager

@pytest.mark.asyncio
async def test_song_crud(db_session):
    # 1) Zu Beginn darf es keinen Song mit song_id=123 geben
    assert await SongManager.get_by_id(db_session, 123) is None

    # 2) Lege einen neuen Song an
    data = {
        "song_id": 123,
        "song_name": "TestSong",
        "artist": "Tester",
        "seconds": 99,
        "song_path": "/tmp/test.mp3",
        "playlist_id": 7,
        "playlist_position": 1
    }
    new_song = await SongManager.create(db_session, **data)

    # 3) Überprüfe, dass das zurückgegebene Objekt die richtigen Werte hat
    assert isinstance(new_song, Song)
    assert new_song.song_id == 123
    assert new_song.song_name == "TestSong"
    assert new_song.artist == "Tester"
    assert new_song.seconds == 99
    assert new_song.song_path == "/tmp/test.mp3"
    assert new_song.playlist_id == 7
    assert new_song.playlist_position == 1

    # 4) Ein zweiter get_by_id(123) sollte dasselbe Objekt liefern
    fetched = await SongManager.get_by_id(db_session, 123)
    assert fetched is not None
    assert fetched.song_id == 123

    # 5) Versuche, denselben PK noch einmal anzulegen – sollte IntegrityError werfen
    with pytest.raises(IntegrityError):
        await SongManager.create(db_session, **data)
