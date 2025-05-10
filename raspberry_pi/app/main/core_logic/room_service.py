# main/core_logic/room_service.py

import asyncio
from sqlalchemy.ext.asyncio import AsyncSession
from typing import List
from main.communication.schemas import RoomDTO
from main.database.room_crud import RoomManager
from main.logger import setup_logger

logger = setup_logger(__name__)

class RoomService:
    @staticmethod
    async def process_rooms_update_for_cluster(
        session: AsyncSession,
        cluster_id: int,
        rooms: List[RoomDTO]
    ) -> bool:
        """
        Upserts all rooms for a cluster based on validated RoomDTOs,
        then deletes any local rooms not present in the incoming list.
        """

        room_dicts = []
        for dto in rooms:
            data = dto.dict(
                by_alias=True,
                exclude_unset=True,
                exclude={'id'}
            )
            data['id'] = dto.id
            data['cluster_id'] = cluster_id
            if not data.get('name'):
                data['name'] = f"Room {dto.id}"
            room_dicts.append(data)

        upsert_coros = [RoomManager.create_or_update(session, rd) for rd in room_dicts]
        upserted = await asyncio.gather(*upsert_coros)
        processed_ids = {room.id for room in upserted if room}

        await RoomManager.delete_rooms_not_in_list(session, cluster_id, processed_ids)

        logger.info(f"RoomService: Processed {len(processed_ids)} rooms for cluster {cluster_id}.")
        return True
