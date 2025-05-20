import asyncio
import signal
import socket
import httpx
import main.communication.backend.register as register
from main.database.database import get_session
from main.database.statefile_crud import set_statefile_field
from main.logger import setup_logger
from fastapi import FastAPI
from main.communication.backend.start_server import create_uvicorn_server
from main.communication.ble_arduino.ble_scanner import scan_for_devices
from main.services.sync_service import SyncService
from main.communication.ble_arduino.ble_connection_manager import handle_clients
from main.services.mode_service import ModeService

from main.communication.speaker.music_player import MusicPlayer, player


shutdown_event = asyncio.Event()
background_tasks = []
logger = setup_logger()
app = FastAPI(title="RaspberryPiBackendListener")
app_server = None


async def run_with_session(task_func):
    """
    Executes a given asynchronous function, providing it with a database session.

    This function acquires a database session using `get_session()` and passes
    it as an argument to the `task_func`. It then awaits the execution of
    `task_func`.

    Args:
        task_func: The asynchronous function to execute. This function is
                   expected to accept an `AsyncSession` object as its first
                   argument.

    Returns:
        The result returned by the execution of `task_func`.
    """
    async with get_session() as session:
        return await task_func(session)

async def setup():
    """
    Initializes and starts the core components of the application.

    This involves:
    1. Creating the Uvicorn server instance for the FastAPI application.
    2. Starting the Uvicorn server as an asyncio background task.
    3. Starting background tasks for BLE device scanning and BLE client handling.
    4. Attempting to register this device with the backend.
    5. Performing an initial data synchronization with the backend.

    If critical errors (ConnectionError, httpx.RequestError, OSError, or other
    unexpected exceptions) occur during the server start or registration,
    the global `shutdown_event` is set to signal the application to terminate.
    If the setup itself is cancelled, it also sets the shutdown_event.
    Failures during the initial synchronization are logged but do not
    necessarily trigger an immediate shutdown at this stage.
    """
    global app_server
    app_server = create_uvicorn_server(app)


    try:
        rest_task = asyncio.create_task(app_server.serve(), name="RaspberryPiBackendListener")
        background_tasks.append(rest_task)

        ble_scanner_task = asyncio.create_task(scan_for_devices())
        background_tasks.append(ble_scanner_task)

        ble_manager_task = asyncio.create_task(handle_clients())
        background_tasks.append(ble_manager_task)

        # Initialize the MusicPlayer instance
        global player
        player = MusicPlayer()
        if player is None:
            logger.error("Failed to initialize MusicPlayer instance.")
            shutdown_event.set()
            return
        
        await player.play("/home/swerasp/swe_project/g2t1/raspberry_pi/app/main/communication/bluetooth_speaker/track1.mp3")  # Example usage, replace with actual file path

        #await run_with_session(register.register)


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
        await run_with_session(SyncService.perform_initial_synchronization)
        logger.info("Initial synchronization completed successfully.")
    except Exception as e:
        logger.error(f"Initial synchronization failed: {e}", exc_info=True)



async def shutdown():
    """
    Initiates a graceful shutdown of the application and its background tasks.

    It signals the Uvicorn server to exit and then attempts to cancel all
    tracked asyncio background tasks. It waits for these tasks to complete
    their cancellation or processing.
    """
    logger.info("Shutdown initiated. Cancelling tasks...")
    if app_server:
        app_server.should_exit = True

    for task in background_tasks:
        task.cancel()  

    if player is not None:
        await player.stop()
        logger.info("Player stopped successfully.")      


    results = await asyncio.gather(*background_tasks, return_exceptions=True)


async def main_loop():
    """
    The main operational loop of the application..

    This loop runs indefinitely, pausing for 1-second intervals, checking
    the `shutdown_event`. If the event is set, the loop terminates.
    If the `main_loop` task itself is cancelled, it ensures the
    `shutdown_event` is set and calls the `shutdown()` coroutine to
    clean up other application components.
    """
    logger.info("Starting main loop")
    try:
        while not shutdown_event.is_set():
            #logger.info("Main loop iteration")

            #logger.info(f"is player none {player is None}")
            await asyncio.sleep(5)
            await run_with_session(ModeService.check_night_time)
            await asyncio.sleep(5)
            """
            if player is not None:
                logger.info(f"Is player paused? {player._is_paused}")
            
            if player is not None and not player._is_paused:
                await player.pause()
                await asyncio.sleep(5)
                await player.resume()
            """

    except asyncio.CancelledError:
        shutdown_event.set()
        await shutdown()

    except Exception as e:
        logger.error(f"Unexpected error in main loop: {e}", exc_info=True)
        shutdown_event.set()
        await shutdown()


def setup_signal_handlers():
    """
    Configures OS signal handlers for SIGINT (Ctrl+C) and SIGTERM.

    When either of these signals is received, a handler function is invoked
    which sets the global `shutdown_event`. This event then triggers the
    graceful shutdown sequence in other parts of the application, such as
    the `main_loop`. The signal handlers are registered with the current
    asyncio event loop.
    """
    def signal_handler():
        logger.info("Signal received, setting shutdown_event")
        shutdown_event.set()
        loop = asyncio.get_event_loop()
        loop.add_signal_handler(signal.SIGINT, signal_handler)
        loop.add_signal_handler(signal.SIGTERM, signal_handler)


async def async_main():
    """
    The primary asynchronous function that orchestrates the application's lifecycle.

    It performs the initial setup, runs the main operational loop, and then
    executes the shutdown procedure once the main loop or setup signals termination.
    """
    await setup()
    if not shutdown_event.is_set(): 
        logger.info("Setup completed successfully, starting main loop")
        await main_loop()
    await shutdown()

def main():
    """
    The main synchronous entry point for the GrooveTrail service application.

    This function initializes logging, sets up OS signal handlers for graceful
    termination, and then runs the main asynchronous logic of the application
    using `asyncio.run()`. It includes top-level exception handling for
    `KeyboardInterrupt` (Ctrl+C), `asyncio.CancelledError`, and any other
    unexpected exceptions to ensure the application terminates with appropriate logging.
    """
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