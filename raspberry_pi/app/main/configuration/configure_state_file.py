import os
import asyncio
from   main.database.database import get_session
from   main.models import StateFile

async def init_state_file() -> int:
    try:
        device_id = os.getenv("DEVICE_ID")
        room_id = os.getenv("DEVICE_ROOM_ID")
        cluster_id = os.getenv("CLUSTER_ID")
        server_address = os.getenv("WEB_SERVER_ADDRESS")
        server_port = os.getenv("WEB_SERVER_PORT")
        echo_timeout = os.getenv("ECHO_MODE_TIMEOUT")


        if not all([device_id, room_id, cluster_id, server_address, server_port, echo_timeout]):
            print("One or more environment variables are missing or empty.")
            return 1

        async with get_session() as session:
            existing = await session.get(StateFile, 1)
            if existing:
                await session.delete(existing)
                await session.commit()

            statefile = StateFile(
                stateFile_id=1,
                webapp_assigned_device_id=int(device_id),
                device_room_id=int(room_id),
                cluster_id=int(cluster_id),
                web_server_address=server_address,
                web_server_port=int(server_port),
                echo_mode_timeout=echo_timeout,
                cluster_play=False,
                echo_mode_settings=False,
                echo_mode_end="00:00",
                timed_playback_settings=False,
                timed_playback_start="00:00",
            )
            session.add(statefile)
            await session.commit()
            print("StateFile has been successfully saved.")
            return 0

    except Exception as e:
        print(f"Error during initialization: {e}")
        return 1

if __name__ == "__main__":
    exit_code = asyncio.run(init_state_file())
    print(f"Program exited with code {exit_code}")
