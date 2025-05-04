import os
from sqlalchemy.ext.asyncio import AsyncSession
from main.communication.backend.http_client import build_base_url, download_song_bytes
from main.communication.backend.file_utils import ensure_song_dir, save_file, parse_metadata_from_filename, SONG_DIRECTORY
from main.database.song_crud import SongManager

async def download_if_missing_and_fetch(session: AsyncSession, song_id: int, playlist_id: int, position: int) -> dict:
    # 1) DB-Check
    existing = await SongManager.get_by_id(session, song_id)
    if existing:
        return {
            "song_id": existing.song_id,
            "song_name": existing.song_name,
            "artist": existing.artist,
            "seconds": existing.seconds,
            "song_path": existing.song_path,
            "playlist_id": playlist_id,
            "playlist_position": position
        }

    # 2) HTTP-Download
    base_url, _ = await build_base_url(session)
    url = f"{base_url}/download/song/{song_id}"
    data, filename = await download_song_bytes(url)

    # 3) File-IO
    ensure_song_dir()
    local_path = os.path.join(SONG_DIRECTORY, filename)
    if not os.path.exists(local_path):
        save_file(local_path, data)

    # 4) Metadata
    title, artist, seconds = parse_metadata_from_filename(filename)

    # 5) Persist in DB
    song = await SongManager.create(
        session,
        song_id=song_id,
        song_name=title,
        artist=artist,
        seconds=seconds,
        song_path=local_path,
        playlist_id=playlist_id,
        playlist_position=position
    )

    return {
        "song_id": song.song_id,
        "song_name": song.song_name,
        "artist": song.artist,
        "seconds": song.seconds,
        "song_path": song.song_path,
        "playlist_id": playlist_id,
        "playlist_position": position
    }
