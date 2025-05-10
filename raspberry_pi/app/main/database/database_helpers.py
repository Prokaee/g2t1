from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession
from main.models import StateFile, Song, SensorStation
from typing import Any, Optional, Tuple
from main.logger import setup_logger
from main.models import Cluster

logger = setup_logger(__name__)


async def get_statefile(session: AsyncSession) -> StateFile | None:
    """
    Fetches the StateFile object with ID 1.

    Args:
        session (AsyncSession): Active database session.

    Returns:
        StateFile | None: The StateFile or None if not found.
    """
    return await session.get(StateFile, 1)

async def get_cluster_playlist_id(session: AsyncSession, playlist_number: int) -> Optional[int]:
    """
    Retrieves playlist1_id or playlist2_id from the device's assigned cluster.
    Args:
        session: The SQLAlchemy async session.
        playlist_number: 1 for default (playlist1), 2 for alternative (playlist2).
    Returns:
        The ID of the specified playlist from the cluster, or None if not found.
    """
    logger.debug(f"Attempting to get cluster's playlist ID for number: {playlist_number}")
    state = await get_statefile(session)
    if not state or state.cluster_id is None:
        logger.warning("No StateFile or cluster_id found to retrieve cluster playlists.")
        return None

    cluster = await session.get(Cluster, state.cluster_id)
    if not cluster:
        logger.warning(f"Cluster with ID {state.cluster_id} not found.")
        return None

    if playlist_number == 1:
        logger.debug(f"Returning cluster.playlist1_id: {cluster.playlist1_id}")
        return cluster.playlist1_id # Annahme: Cluster-Modell hat playlist1_id
    elif playlist_number == 2:
        logger.debug(f"Returning cluster.playlist2_id: {cluster.playlist2_id}")
        return cluster.playlist2_id # Annahme: Cluster-Modell hat playlist2_id
    else:
        logger.error(f"Invalid playlist_number {playlist_number} requested from cluster.")
        return None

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

async def get_webapp_port_generated_id(session: AsyncSession):
    logger.debug("Attempting to get StateFile in get_webapp_port_generated_id")
    statefile = await get_statefile(session)
    if not statefile:
        logger.warning("StateFile not found in get_webapp_port_generated_id! Returning Nones.")
        return None, None, None
    logger.debug(f"StateFile found: addr={statefile.web_server_address}, port={statefile.web_server_port}, id={statefile.webapp_assigned_device_id}")
    return statefile.web_server_address, statefile.web_server_port, statefile.webapp_assigned_device_id


async def set_statefile_field(session: AsyncSession, field: str, value: Any) -> bool:
    """
    Sets a field in the StateFile. Does NOT commit the session.

    Args:
        session: Active database session.
        field: Field name.
        value: New value.

    Returns:
        True if successful in setting attribute, False if StateFile not found or field is invalid.
    """
    statefile = await get_statefile(session)
    if not statefile:
        logger.warning(f"set_statefile_field: StateFile not found, cannot set field '{field}'.")
        return False
    
    if not hasattr(statefile, field):
        logger.error(f"set_statefile_field: Field '{field}' does not exist on StateFile model.")
        return False 

    try:
        setattr(statefile, field, value)
        logger.debug(f"set_statefile_field: Staged update for field '{field}' to '{value}'.")
        return True
    except Exception as e: # Fange andere mögliche Fehler bei setattr ab
        logger.error(f"set_statefile_field: Error setting field '{field}' to '{value}': {e}", exc_info=True)
        return False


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
        select(Song.song_id).where(Song.song_id == current_song_id)
    )
    current_position = result.scalar_one_or_none()
    if current_position is None:
        return None

    result = await session.execute(
        select(Song)
        .where(Song.playlist_id == current_playlist_id, Song.song_id > current_position)
        .order_by(Song.song_id)
        .limit(1)
    )
    next_song = result.scalar_one_or_none()

    if not next_song:
        result = await session.execute(
            select(Song)
            .where(Song.playlist_id == current_playlist_id)
            .order_by(Song.song_id)
            .limit(1)
        )
        next_song = result.scalar_one_or_none()

    if next_song:
        await set_statefile_field(session, 'currently_running_song_id', next_song.song_id)

    return next_song
