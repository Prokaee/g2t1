import bleak
import asyncio
from main.logger import setup_logger
from main.communication.ble_arduino.ble_uuids import *
from main.communication.ble_arduino.ble_notification_handler import *


logger = setup_logger(__name__, level="DEBUG")
clients = []


async def initiate_ble_connection(device: bleak.BLEDevice):
    """
    Initiate a Bluetooth connection to a device with the given address.
    This function also initialiozes the Characteristic values for the device.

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
        clients.append(client)

        await client.connect()
        await client.get_services()
        await initialize_devide_data(client)
        await subscribe_to_notifications(client)        


        logger.info(f"Connected to {name} at {address}")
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
        action = await action_queue.get()
        try:
            await action()
        except Exception as e:
            logger.debug(f"[Error] Exception in handler: {e}")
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



async def initialize_devide_data (client):
    """
    Initialize the device data with dummy values.
    This function writes dummy values to the device's characteristics.
    Args:
        client (BleakClient): The BleakClient instance for the connected device.
    Returns:
        None
    """
    data = {
        "track_title": b"Dancing Queen - ABBA",
        "track_duration": b"3:45",
        "track_position": b"0:00",
        "media_state": 0,
        "next_track_title": b"Mamma Mia - ABBA  ",
        "playlist_name": b"ABBAs Greatest Hits",
        "is_playlist_active": 1,
        "night_mode_start": 600,
        "night_mode_end": 1200,
        "night_mode_is_nighttime": 0,
        "night_mode_is_active": 0,
        "eco_mode_status": 0,
        "eco_mode_sensor_timeout": 5000,
        "next_timed_playback": 60
    }


    # Initialize characteristic values of the device
    # TODO: Initialize the actual values from the database instead of these dummy values
    await client.write_gatt_char(TRACK_TITLE_UUID, data["track_title"]) 
    await client.write_gatt_char(TRACK_DURATION_UUID, data["track_duration"])
    await client.write_gatt_char(TRACK_POSITION_UUID, data["track_position"])
    await client.write_gatt_char(MEDIA_STATE_UUID, data["media_state"].to_bytes(1, byteorder='little'))
    await client.write_gatt_char(NEXT_TRACK_TITLE_UUID, data["next_track_title"])
    await client.write_gatt_char(PLAYLIST_NAME_UUID, data["playlist_name"])
    await client.write_gatt_char(IS_PLAYLIST_ACTIVE_UUID, data["is_playlist_active"].to_bytes(1, byteorder='little'))
    await client.write_gatt_char(NIGHT_MODE_START_UUID, data["night_mode_start"].to_bytes(2, byteorder='little'))
    await client.write_gatt_char(NIGHT_MODE_END_UUID, data["night_mode_end"].to_bytes(2, byteorder='little'))
    await client.write_gatt_char(NIGHT_MODE_IS_NIGHTTIME_UUID, data["night_mode_is_nighttime"].to_bytes(1, byteorder='little'))
    await client.write_gatt_char(NIGHT_MODE_STATUS_UUID, data["night_mode_is_active"].to_bytes(1, byteorder='little'))
    await client.write_gatt_char(ECO_MODE_STATUS_UUID, data["eco_mode_status"].to_bytes(1, byteorder='little'))
    await client.write_gatt_char(ECO_MODE_SENSOR_TIMEOUT_UUID, data["eco_mode_sensor_timeout"].to_bytes(8, byteorder='little'))
    await client.write_gatt_char(NEXT_TIMED_PLAYBACK_UUID, data["next_timed_playback"].to_bytes(2, byteorder='little'))
