import bleak
import asyncio
from main.logger import setup_logger
from main.communication.ble_arduino.ble_connection_manager import initiate_ble_connection
from main.database.database_ble_helpers import *
from main.database.database import get_session

logger = setup_logger(__name__, level="DEBUG")


async def scan_for_devices():

    """
    Scan for nearby Bluetooth devices and print their addresses and names.

    This function uses the Bleak library to perform a Bluetooth scan. It collects
    the addresses and names of discovered devices and prints them to the console.

    Returns:
        None
    """
    while True:
        try:
            logger.info("Scanning for Bluetooth devices...")
            async with bleak.BleakScanner() as scanner:
                # TDOD: Set scan timout to 10 seconds
                await asyncio.sleep(5)
                await scanner.stop()
            
            devices = scanner.discovered_devices
            
            logger.debug(f"Found {len(devices)} devices:")


            async with get_session() as session:
                allowed_devices = await getSensorStationIds(session)
                logger.debug(f"Allowed devices: {allowed_devices}")

                if allowed_devices is None:
                    logger.error("No allowed devices found in the database.")
                    return
            
            for device in devices:
                #logger.debug(f"BLE Device found: {device.address}, Name: {device.name}")
                if device.name in [str(id) for id in allowed_devices]:
                    logger.debug(f"Found allowed device: {device.name} ({device.address})")
                    # Initiate connection to the device
                    await initiate_ble_connection(device)
                else:
                    logger.info(f"Found Device {device.name} ({device.address}) is not in the allowed list.")
                
                
        except Exception as e:
            logger.error(f"Error during Bluetooth scanning: {e}", exc_info=True)
            await asyncio.sleep(5)
        