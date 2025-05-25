import asyncio
import signal
import httpx
from main.database.database import get_session
from main.database.statefile_crud import set_statefile_field
from main.logger import setup_logger
from fastapi import FastAPI
from main.communication.backend.start_server import create_uvicorn_server
from main.communication.ble_arduino.ble_scanner import scan_for_devices
from main.services.sync_service import SyncService
from main.communication.ble_arduino.ble_connection_manager import handle_clients, disconnect_all_clients
from main.services.mode_service import ModeService

from main.communication.speaker.music_player import MusicPlayer, player
import asyncio
import httpx
from main.database.statefile_crud import get_webapp_port_generated_id
from sqlalchemy.ext.asyncio import AsyncSession
from main.logger import setup_logger



shutdown_event = asyncio.Event()
background_tasks = []
logger = setup_logger()
app = FastAPI(title="RaspberryPiBackendListener")
app_server = None

async def register(session: AsyncSession) -> httpx.Response | None:
    """
    Attempt to register this device with the backend API, retrying on failure.

    Fetches necessary connection details (backend URL, port, Pi ID) from the
    local StateFile. Constructs the registration URL and attempts to POST to it.
    Retries up to `max_attempts` times with a delay if the request fails or
    does not return a 200 OK status.

    Args:
        session: The SQLAlchemy async session, used to fetch configuration details.

    Returns:
        True if registration was successful (received 200 OK), False otherwise.

    Raises:
        ValueError: If essential configuration values (URL, port, ID) are missing.
        ConnectionError: If registration fails after all retry attempts.
    """

    logger.debug("Starting registration process...")
    BASE_URL, PORT, RASPBERRY_ID = await get_webapp_port_generated_id(session)
    logger.debug(f"Base URL: {BASE_URL}, Port: {PORT}, Raspberry ID: {RASPBERRY_ID}")
    if not BASE_URL or not PORT or not RASPBERRY_ID:
        logger.error("Missing config values for registration!")
        raise ValueError("Missing configuration for backend registration.")

    url = f"{BASE_URL}:{PORT}/device/raspberry-pi/{RASPBERRY_ID}/register"
    logger.debug(f"Registering at {url}")

    max_attempts = 100
    delay_seconds = 3

    async with httpx.AsyncClient() as client:
        for attempt in range(1, max_attempts + 1):
            if shutdown_event.is_set():
                logger.info("Shutdown event set, stopping registration attempts.")
                return None
            try:
                response = await client.post(url, json={})
                if response.status_code == 200:
                    logger.info(f"Successfully registered with backend on attempt {attempt}")
                    return response
                else:
                    logger.error(f"Attempt {attempt}: Failed with status code {response.status_code}")
            except httpx.RequestError as e:
                logger.error(f"Attempt {attempt} on address {url}: HTTP request failed: {e}")

            if attempt < max_attempts:
                logger.info(f"Retrying in {delay_seconds} seconds...")
                await asyncio.sleep(delay_seconds)

    logger.critical("Failed to register with backend after 100 attempts or interrupted.")
    raise ConnectionError("Unable to register Raspberry Pi after multiple attempts.")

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


        #await player.play("app/main/communication/speaker/track1.mp3")  # Example usage, replace with actual file path


        await run_with_session(register)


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
<<<<<<< HEAD

    try:
        await run_with_session(SyncService.perform_initial_synchronization)
        logger.info("Initial synchronization completed successfully.")
    except Exception as e:
        logger.error(f"Initial synchronization failed: {e}", exc_info=True)
=======
    if not shutdown_event.is_set():
        try:
            await run_with_session(SyncService.perform_initial_synchronization)
            logger.info("Initial synchronization completed successfully.")
        except Exception as e:
            logger.error(f"Initial synchronization failed: {e}", exc_info=True)
>>>>>>> d2d59a2c52d702ec63e8cd8f71abe312791e0f21



async def shutdown():
    """
    Initiates a graceful shutdown of the application and its background tasks.

    It signals the Uvicorn server to exit and then attempts to cancel all
    tracked asyncio background tasks. It waits for these tasks to complete
    their cancellation or processing.
    """
    logger.info("Shutdown initiated. Cancelling tasks...")
    if app_server:
        await app_server.shutdown()

    await disconnect_all_clients() # disconnect all BLE clients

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


def setup_signal_handlers(loop):
    def _handler():
        logger.warning(">>> SIGNAL HANDLER TRIGGERED <<<")
        shutdown_event.set()
    loop.add_signal_handler(signal.SIGINT, _handler)
    loop.add_signal_handler(signal.SIGTERM, _handler)



async def async_main():
    await setup()

    if not shutdown_event.is_set():
        mainloop_task = asyncio.create_task(main_loop(), name="MainLoop")
        await shutdown_event.wait()
        logger.info("Shutdown event triggered, cancelling main loop")
        mainloop_task.cancel()
        await asyncio.gather(mainloop_task, return_exceptions=True)

    await shutdown()



def main():
    logger.info("Starting GrooveTrail main service")
    loop = asyncio.new_event_loop()
    asyncio.set_event_loop(loop)
    setup_signal_handlers(loop) 

    try:
        loop.run_until_complete(async_main())
    except KeyboardInterrupt:
        logger.warning("KeyboardInterrupt received — triggering shutdown")
        loop.run_until_complete(shutdown())  # ← safe shutdown coroutine
    except Exception as e:
        logger.critical(f"Unhandled Exception: {e}", exc_info=True)
    finally:
        logger.info("Main function terminated")
        loop.close()

if __name__ == "__main__":
    main()