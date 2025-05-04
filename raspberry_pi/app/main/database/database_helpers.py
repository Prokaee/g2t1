from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession
from main.models import SensorStation
from main.models import StateFile, Song
from typing import Any



async def get_statefile(session: AsyncSession) -> StateFile | None:
    """
    Fetches the StateFile object with ID 1.

    Args:
        session (AsyncSession): Active database session.

    Returns:
        StateFile | None: The StateFile or None if not found.
    """
    return await session.get(StateFile, 1)


async def get_statefile_field(session: AsyncSession, field: str) -> Any:
    """
    Retrieves a specific field from the StateFile.

    Args:
        session (AsyncSession): Active session.
        field (str): Name of the field.

    Returns:
        Any: The value of the field or None.
    """
    statefile = await get_statefile(session)
    return getattr(statefile, field) if statefile else None


async def set_statefile_field(session: AsyncSession, field: str, value: Any) -> bool:
    """
    Sets a field in the StateFile.

    Args:
        session (AsyncSession): Active session.
        field (str): Field name.
        value (Any): New value.

    Returns:
        bool: Success state.
    """
    statefile = await get_statefile(session)
    if not statefile:
        return False
    setattr(statefile, field, value)
    await session.commit()
    return True

#TODO WRITE TESTS
async def update_nightmode_for_all_stations(session: AsyncSession, state: bool, starttime: str, endtime: str) -> bool:
    """
    Updates nightmode settings for all sensory stations.

    Args:
        session (AsyncSession): Active session.
        state (bool): Nightmode active.
        starttime (str): ISO start.
        endtime (str): ISO end.

    Returns:
        bool: True if stations were updated.
    """
    result = await session.execute(select(SensorStation))
    stations = result.scalars().all()

    if not stations:
        return False

    for station in stations:
        station.nightmode_state = state
        station.nightmode_start_time = starttime
        station.nightmode_end_time = endtime

    await session.commit()
    return True


async def get_next_song_in_playlist(session: AsyncSession) -> Song | None:
    """
    Returns the next song in the currently running playlist.
    Also updates 'currently_running_song_id'.

    Args:
        session (AsyncSession): Active database session.

    Returns:
        Song | None: The next Song object or None.
    """
    current_song_id = await get_statefile_field(session, 'currently_running_song_id')
    current_playlist_id = await get_statefile_field(session, 'currently_running_playlist_id')

    if not current_song_id or not current_playlist_id:
        return None

    result = await session.execute(
        select(Song.playlist_position).where(Song.song_id == current_song_id)
    )
    current_position = result.scalar_one_or_none()
    if current_position is None:
        return None

    result = await session.execute(
        select(Song)
        .where(Song.playlist_id == current_playlist_id, Song.playlist_position > current_position)
        .order_by(Song.playlist_position)
        .limit(1)
    )
    next_song = result.scalar_one_or_none()

    if not next_song:
        result = await session.execute(
            select(Song)
            .where(Song.playlist_id == current_playlist_id)
            .order_by(Song.playlist_position)
            .limit(1)
        )
        next_song = result.scalar_one_or_none()

    if next_song:
        await set_statefile_field(session, 'currently_running_song_id', next_song.song_id)

    return next_song
