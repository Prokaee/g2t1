"""
Script to configure the initial StateFile entry in the database.

Reads configuration from a file, deletes any existing StateFile entry with ID 1,
and creates a new StateFile entry with ID 1 based on the loaded configuration.
This is typically run once during initial setup.
"""

import asyncio
from main.configuration.config_loader import load_config
from main.database.database import get_session
from main.models import StateFile
from sqlalchemy.ext.asyncio import AsyncSession 

async def configure_statefile():
    """
    Load configuration and initialize/overwrite the StateFile entry (ID=1).

    Connects to the database, deletes any existing StateFile with ID 1,
    creates a new StateFile with ID 1 using values from the loaded configuration,
    and commits the changes. Prints status messages and returns an exit code.

    Returns:
        0 on success, 1 on failure.
    """
    config = load_config()
    try:
        async with get_session() as session: 
            existing = await session.get(StateFile, 1)
            if existing:
                print("Found existing StateFile(id=1), deleting...")
                await session.delete(existing)
                await session.commit() 
                print("Existing StateFile deleted.")

            print("Creating new StateFile(id=1) from configuration...")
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
            print("StateFile saved successfully.")
            return 0
    except Exception as e:
        print(f"Error configuring StateFile: {e}")
        return 1

if __name__ == "__main__":
    print("Running StateFile configuration...")
    exit_code = asyncio.run(configure_statefile())
    print(f"Configuration script finished with exit code {exit_code}")