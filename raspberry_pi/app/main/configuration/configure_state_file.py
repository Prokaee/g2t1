import os
import asyncio
from ..database import get_session
from ..models import StateFile

async def init_state_file():
    async with get_session() as session:

        existing_statefile = await session.get(StateFile, 1)

        if existing_statefile:
            await session.delete(existing_statefile)
            await session.commit()

        statefile = StateFile(
            stateFile_id=1,
            webapp_assigned_device_id=os.getenv("DEVICE_ID"),
            device_room_id=int(os.getenv("DEVICE_ROOM_ID")),
            cluster_id=int(os.getenv("CLUSTER_ID")),
            web_server_address=os.getenv("WEB_SERVER_ADDRESS"),
            web_server_port=int(os.getenv("WEB_SERVER_PORT")),
            echo_mode_timeout=os.getenv("ECHO_MODE_TIMEOUT"),

            cluster_play=False,
            echo_mode_settings=False,
            echo_mode_start="00:00",
            echo_mode_end="00:00",
            timed_playback_settings=False,
            timed_playback_start="00:00",
            timed_playback_end="00:00",
        )
        session.add(statefile)
        await session.commit()

if __name__ == "__main__":
    asyncio.run(init_state_file())
