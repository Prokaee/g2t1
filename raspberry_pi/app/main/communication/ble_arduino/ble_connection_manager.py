import bleak
import asyncio
from main.logger import setup_logger


logger = setup_logger(__name__, level="INFO")

clients = []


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
        client = bleak.BleakClient(address)
        await client.connect()
        clients.append(client)

        logger.info(f"Connected to {name} at {address}")
        # Perform operations with the connected client here
        await asyncio.sleep(5)  # Simulate some operations
        logger.info(f"Disconnecting from {name} at {address}")
    except Exception as e:
        print(f"Failed to connect to {address}: {e}")


async def handle_clients():
    """
    Handle connected Bluetooth clients.

    This function listens for incoming data from connected clients and processes it.
    It runs in an infinite loop, checking for data from each client.

    Returns:
        None
    """
    while True:
        if clients:
            for client in clients:
                # Perform operations with each client
                pass
        await asyncio.sleep(1)  



async def disconnect_all_clients():
    """
    Disconnect all connected Bluetooth clients.

    Returns:
        None
    """
    for client in clients:
        await client.disconnect()
        logger.info(f"Disconnected from {client.address}")