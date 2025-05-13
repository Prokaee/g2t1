import pytest
from sqlalchemy.exc import IntegrityError
from main.models.Song import Song
from main.database.song_crud import SongManager

@pytest.mark.asyncio
async def test_song_crud(db_session):
    """
    Test basic CRUD operations for Songs using SongManager.

    """
    assert await SongManager.get_by_id(db_session, 123) is None

    data = {
        "song_id": 123,
        "song_name": "TestSong",
        "artist": "Tester",
        "seconds": 99,
        "song_path": "/tmp/test.mp3",
        "playlist_id": 7,
    }

    new_song = await SongManager.create(db_session, **data)
    await db_session.commit()

    assert isinstance(new_song, Song)
    assert new_song.song_id == 123

    fetched = await SongManager.get_by_id(db_session, 123)
    assert fetched.song_id == 123

    db_session.expunge_all()
    with pytest.raises(IntegrityError):
        await SongManager.create(db_session, **data)
        await db_session.commit()
    await db_session.rollback()
