import asyncio
from main.configuration.config_loader import load_config
from main.database.database import get_session
from main.models import StateFile

async def configure_statefile():
    config = load_config()
    try:
        async with get_session() as session:
            existing = await session.get(StateFile, 1)
            if existing:
                await session.delete(existing)
                await session.commit()

            statefile = StateFile(
                id=1,
                webapp_assigned_device_id=config["webapp_assigned_device_id"],
                device_room_id=config["device_room_id"],
                cluster_id=config["cluster_id"],
                web_server_address=config["web_server_address"],
                web_server_port=config["web_server_port"],
                echomode_timeout=config["echomode_timeout"],
                cluster_play=False
            )
            session.add(statefile)
            await session.commit()
            print("StateFile gespeichert")
            return 0
    except Exception as e:
        print(f"Fehler: {e}")
        return 1

if __name__ == "__main__":
    exit_code = asyncio.run(configure_statefile())
    print(f"Programm beendet mit Code {exit_code}")
