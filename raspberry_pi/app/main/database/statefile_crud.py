from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Any, Optional, Tuple

from main.models import StateFile, Song, Cluster
from main.models.Playlist import playlist_songs

async def get_statefile(session: AsyncSession) -> Optional[StateFile]:
    return await session.get(StateFile, 1)

async def get_cluster_playlist_id(session: AsyncSession, playlist_number: int) -> Optional[int]:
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
    statefile = await get_statefile(session)
    return getattr(statefile, field, None) if statefile else None

async def get_webapp_port_generated_id(session: AsyncSession) -> Tuple[Optional[str], Optional[int], Optional[int]]:
    state = await get_statefile(session)
    if not state:
        return None, None, None
    return state.web_server_address, state.web_server_port, state.webapp_assigned_device_id

async def set_statefile_field(session: AsyncSession, field: str, value: Any) -> bool:
    state = await get_statefile(session)
    if not state or not hasattr(state, field):
        return False
    setattr(state, field, value)
    return True
