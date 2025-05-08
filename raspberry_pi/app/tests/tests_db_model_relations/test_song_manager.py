# app/tests/test_song_manager.py
import pytest
from sqlalchemy.exc import IntegrityError
from main.models.Song import Song
from main.database.song_crud import SongManager

@pytest.mark.asyncio
async def test_song_crud(db_session):
    """
    Test basic CRUD operations for Songs using SongManager.

    Steps:
    1. Verify song with test ID does not exist initially.
    2. Create a new song using SongManager.create and commit.
    3. Check if the returned object is a Song instance with the correct ID.
    4. Fetch the song by ID and verify it matches.
    5. Expunge session to simulate detached objects.
    6. Attempt to create a song with the same ID, expecting an IntegrityError
    due to primary key constraint upon commit.
    7. Rollback the session after the expected error.
    """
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
