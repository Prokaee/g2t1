from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Any, Optional, Tuple

from main.models import StateFile, Song, Cluster
from main.models.Playlist import playlist_songs # Assuming playlist_songs is the association table object

async def get_statefile(session: AsyncSession) -> Optional[StateFile]:
    """
    Retrieves the StateFile entity.

    It assumes there is a single StateFile record with a primary key of 1.

    Args:
        session: The SQLAlchemy async session.

    Returns:
        The StateFile ORM object if found, otherwise None.
    """
    return await session.get(StateFile, 1)

async def get_cluster_playlist_id(session: AsyncSession, playlist_number: int) -> Optional[int]:
    """
    Retrieves the ID of a specific playlist (1 for default, 2 for alternative)
    associated with the cluster currently configured in the StateFile.

    Args:
        session: The SQLAlchemy async session.
        playlist_number: An integer indicating which playlist ID to retrieve
                         (1 for playlist1_id, 2 for playlist2_id).

    Returns:
        The playlist ID (int) if found and configured, otherwise None.
    """
    state = await get_statefile(session)
    if not state or state.cluster_id is None:
        return None

    cluster = await session.get(Cluster, state.cluster_id)
    if not cluster:
        return None

    if playlist_number == 1:
        return cluster.playlist1_id
    if playlist_number == 2:
        return cluster.playlist2_id
    return None

async def get_statefile_field(session: AsyncSession, field: str) -> Any:
    """
    Retrieves the value of a specific field from the StateFile.

    Args:
        session: The SQLAlchemy async session.
        field: The name of the attribute (field) to retrieve from the StateFile.

    Returns:
        The value of the field if the StateFile and the field exist,
        otherwise None.
    """
    statefile = await get_statefile(session)
    return getattr(statefile, field, None) if statefile else None

async def get_webapp_port_generated_id(session: AsyncSession) -> Tuple[Optional[str], Optional[int], Optional[int]]:
    """
    Retrieves the web server address, port, and the webapp-assigned device ID
    from the StateFile.

    Args:
        session: The SQLAlchemy async session.

    Returns:
        A tuple containing (web_server_address, web_server_port, webapp_assigned_device_id).
        Values can be None if the StateFile is not found or fields are not set.
    """
    state = await get_statefile(session)
    if not state:
        return None, None, None
    return state.web_server_address, state.web_server_port, state.webapp_assigned_device_id

async def set_statefile_field(session: AsyncSession, field: str, value: Any) -> bool:
    """
    Sets the value of a specific field in the StateFile.

    The StateFile is assumed to have a primary key of 1. If the StateFile
    or the specified field does not exist, the operation will fail.
    This function does not commit the session; changes are staged.

    Args:
        session: The SQLAlchemy async session.
        field: The name of the attribute (field) to set in the StateFile.
        value: The new value for the field.

    Returns:
        True if the field was successfully set, False otherwise (e.g., StateFile
        not found or field does not exist).
    """
    state = await get_statefile(session)
    if not state or not hasattr(state, field):
        return False
    setattr(state, field, value)
    session.add(state)
    return True