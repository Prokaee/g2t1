import asyncio
import signal
import socket
import httpx
import main.communication.backend.register as register
from main.database.database import get_session
from main.database.database_helpers import set_statefile_field
from main.logger import setup_logger
from fastapi import FastAPI
from main.communication.backend.start_server import create_uvicorn_server
from main.communication.ble_arduino.ble_scanner import scan_for_devices
from main.core_logic.sync_service import SyncService
from main.communication.ble_arduino.ble_connection_manager import handle_clients



shutdown_event = asyncio.Event()
background_tasks = []
logger = setup_logger()
app = FastAPI(title="RaspberryPiBackendListener")
app_server = None



async def statefile_dummy_setup():
    """ 
    this function is only used for debugging. It initializes the statefile with dummy values.
    """
    async with get_session() as session:
        async with session.begin():
            try:
                logger.info("seting up statefile")
                await set_statefile_field(session, "cluster_play", False)
                await set_statefile_field(session, "currently_running_playlist_id", 1)
                await set_statefile_field(session, "currently_running_song_id", 1)
                await session.commit()

            except Exception as e:
                logger.error(f"Exception durring Statefile Dummy setup: {e}")

# -------------------------------------------
# Helfer für DB
# -------------------------------------------
async def run_with_session(task_func):
    async with get_session() as session:
        return await task_func(session)

# -------------------------------------------
# Setup: Server und Registrierung
# -------------------------------------------
async def setup():
    global app_server
    #app_server = create_uvicorn_server(app)

    #await statefile_dummy_setup()

    try:
        #rest_task = asyncio.create_task(app_server.serve(), name="RaspberryPiBackendListener")
        #background_tasks.append(rest_task)

        ble_scanner_task = asyncio.create_task(scan_for_devices())
        background_tasks.append(ble_scanner_task)

        ble_manager_task = asyncio.create_task(handle_clients())
        background_tasks.append(ble_manager_task)


        await run_with_session(register.register)

    except (ConnectionError, httpx.RequestError, OSError) as e:
        logger.error(f"Expected setup failure: {e}", exc_info=True)
        shutdown_event.set()

    except asyncio.CancelledError:
        logger.warning("Setup cancelled via shutdown_event")
        shutdown_event.set()
        return

    except Exception as e:
        logger.critical(f"Unexpected setup error: {e}", exc_info=True)
        shutdown_event.set()
    
    try:
        #await run_with_session(SyncService.perform_initial_synchronization)
        logger.info("Initial synchronization completed successfully.")
    except Exception as e:
        logger.error(f"Initial synchronization failed: {e}", exc_info=True)

async def shutdown():
    logger.info("Shutdown initiated. Cancelling tasks...")
    if app_server:
        app_server.should_exit = True

    for task in background_tasks:
        task.cancel()  
    results = await asyncio.gather(*background_tasks, return_exceptions=True)


# -------------------------------------------
# Main loop
# -------------------------------------------
async def main_loop():
    logger.info("Starting main loop")
    try:
        while not shutdown_event.is_set():
            await asyncio.sleep(1)
    except asyncio.CancelledError:
        shutdown_event.set()
        await shutdown()



# -------------------------------------------
# Signal handling
# -------------------------------------------
def setup_signal_handlers():
    def signal_handler():
        logger.info("Signal received, setting shutdown_event")
        shutdown_event.set()
        loop = asyncio.get_event_loop()
        loop.add_signal_handler(signal.SIGINT, signal_handler)
        loop.add_signal_handler(signal.SIGTERM, signal_handler)


# -------------------------------------------
# Startpoint
# -------------------------------------------
async def async_main():
    await setup()
    await main_loop()
    await shutdown()

def main():
    logger.info("Starting GrooveTrail main service")
    setup_signal_handlers()
    try:
        asyncio.run(async_main())
    except KeyboardInterrupt:
        logger.warning("KeyboardInterrupt received  triggering shutdown")
        shutdown_event.set()
    except asyncio.CancelledError:
        logger.info("CancelledError during shutdown  expected and handled cleanly.")
    except Exception as e:
        logger.critical(f"Unhandled Exception: {e}", exc_info=True)
    finally:
        logger.info("Main function terminated")


if __name__ == "__main__":
    main()



