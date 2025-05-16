# main/core_logic/room_service.py
from sqlalchemy.ext.asyncio import AsyncSession
from typing import List, Set
from main.database.room_crud import RoomManager
from main.models import Room
from main.communication.backend.schemas import RoomDTO
from main.logger import setup_logger

logger = setup_logger(__name__)

class RoomService:
    @staticmethod
    async def process_rooms_update_for_cluster(
        session: AsyncSession,
        cluster_id: int,
        rooms_dto_list: List[RoomDTO],
    ) -> bool:
        upserted: List[RoomDTO] = []

        #log the DTO list
        
        logger.info(f"Processing {len(rooms_dto_list)} rooms for cluster {cluster_id} ")

        for dto in rooms_dto_list:
            data = {
                "id":                     dto.id,
                "name":                   dto.name,
                "cluster_id":             dto.cluster,           # <— weil dto.cluster jetzt das JSON-“cluster” liefert
                "nightModeEnabled":       dto.nightModeEnabled,  
                "startTime":              dto.startTime,
                "endTime":                dto.endTime,
                "ecoModeEnabled":         dto.ecoModeEnabled,
                "ecoModeCooldown":        dto.ecoModeCooldown,
                "timedPlaybackEnabled":   dto.timedPlaybackEnabled,
                "timedPlaybackStart":     dto.timedPlaybackStart,
                }
            room = await RoomManager.upsert(session, data)
            if room:
                session.add(room)
                upserted.append(room)
            else:
                logger.error(f"Failed to upsert Room {dto.id}")

        processed_ids: Set[int] = { r.id for r in upserted }
        await RoomManager.delete_not_in(session, cluster_id, processed_ids)

        logger.info(f"Processed {len(upserted)} rooms for cluster {cluster_id}")
        return True
