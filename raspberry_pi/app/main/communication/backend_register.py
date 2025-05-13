import asyncio
import httpx
from main.database.database_helpers import get_webapp_port_generated_id
from sqlalchemy.ext.asyncio import AsyncSession
from main.logger import setup_logger

logger = setup_logger()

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
    delay_seconds = 5

    async with httpx.AsyncClient() as client:
        for attempt in range(1, max_attempts + 1):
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
