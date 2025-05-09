import bleak
import asyncio
from main.logger import setup_logger


logger = setup_logger(__name__, level="INFO")


async def initiate_ble_connection(device: bleak.BLEDevice):
    """
    Initiate a Bluetooth connection to a device with the given address.

    Args:
        address (str): The Bluetooth address of the device to connect to.

    Returns:
        None
    """
    address = device.address
    name = device.name

    logger.info(f"Attempting to connect to {address}, {name}")
    try:
        async with bleak.BleakClient(address) as client:
            logger.info(f"Connected to {name} at {address}")
            # Perform operations with the connected client here
            await asyncio.sleep(20)  # Simulate some operations
            logger.info(f"Disconnecting from {name} at {address}")
    except Exception as e:
        print(f"Failed to connect to {address}: {e}")