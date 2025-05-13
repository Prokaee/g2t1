import bleak
import asyncio
from main.logger import setup_logger
from main.communication.ble_arduino.ble_connection_manager import initiate_ble_connection

logger = setup_logger(__name__, level="INFO")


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
                await asyncio.sleep(10)
                await scanner.stop()
            
            devices = scanner.discovered_devices
            
            logger.debug(f"Found {len(devices)} devices:")
            for device in devices:
                logger.debug(f"BLE Device found: {device.address}, Name: {device.name}")
                #TODO: Datenbankzugriff aud die Gesuchte GrooveTrail ID
                if device.name == "GrooveTrail":
                    await initiate_ble_connection(device)
                
        except Exception as e:
            logger.error(f"Error during Bluetooth scanning: {e}", exc_info=True)
            await asyncio.sleep(5)
        