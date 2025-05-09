import bleak
import asyncio
from main.main import setup_logger

logger = setup_logger(__name__)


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
                await scanner.start()
                await asyncio.sleep(5)
                await scanner.stop()
            
            devices = scanner.discovered_devices
            
            logger.info(f"Found {len(devices)} devices:")
            for device in devices:
                logger.info(f"BLE Device found: {device.address}, Name: {device.name}")
                
        except Exception as e:
            logger.error(f"Error during Bluetooth scanning: {e}", exc_info=True)
            await asyncio.sleep(5)
        