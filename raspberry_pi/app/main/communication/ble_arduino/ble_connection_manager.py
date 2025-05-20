from bleak import BleakClient
from bleak.backends.device import BLEDevice
import asyncio
from main.logger import setup_logger
from main.communication.ble_arduino.ble_uuids import * # type: ignore
from main.communication.ble_arduino.ble_notification_handler import * # type: ignore
from main.database.database_ble_helpers import get_device_state
from main.database.database import get_session


logger = setup_logger(__name__)
clients = []


async def initiate_ble_connection(device: bleak.BLEDevice): # type: ignore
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

    # safe convertion from str to in
    try:
        name = int(name) if name is not None else None
    except ValueError:
        logger.error(f"BLE: Devide ID is not a int: {name}")

    logger.info(f"Attempting to connect to {address}, {name}")
    try:
        client = bleak.BleakClient(device)
        clients.append((client, device))

        await client.connect()
        await client.get_services()
        await update_device_data(client, device)
        await subscribe_to_notifications(client, device)        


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
            logger.error(f"Exception in BLE Manager: {e}")
        finally:
            action_queue.task_done()

       
        

async def disconnect_all_clients():
    """
    Disconnect all connected Bluetooth clients.

    Returns:
        None
    """
    for client in clients:
        await client.disconnect()
        logger.info(f"Disconnected from {client.address}")



async def update_device_data (client: BleakClient, device: BLEDevice):
    """
    Initialize the device data with current database values.
    This function writes the values to the device's characteristics.
    Args:
        client (BleakClient): The BleakClient instance for the connected device.
    Returns:
        None
    """
    # dummy data for testing, replaced with actual data from the database
    data_dummy = {
        "track_title": "Dancing Queen - ABBA",
        "next_track_title": "Mamma Mia - ABBA  ",
        "playlist_name": "ABBAs Greatest Hits",
        "track_duration": "3:45",

        "media_state": 0,
        "is_playlist_active": True,
        
        "night_mode_is_active": False,
        "night_mode_is_nighttime": False,
        "night_mode_start": 600,
        "night_mode_end": 1200,
        
        "eco_mode_status": False,
        "eco_mode_sensor_timeout": 5000,

        "next_timed_playback": 60
    }

    data = {
        "track_title": None,
        "next_track_title":None,
        "playlist_name": None,
        "track_duration": None,

        "media_state": None,
        "is_playlist_active": None,
        
        "night_mode_is_active": None,
        "night_mode_is_nighttime": None,
        "night_mode_start": None,
        "night_mode_end": None,
        
        "eco_mode_status": None,
        "eco_mode_sensor_timeout": None,

        "next_timed_playback": None
    }

    async with get_session() as session:
        try:
            data = await get_device_state(session, device.name, data)
            logger.debug(f"Data from Database: {data}")

            if data is None:
                logger.error("No allowed devices found in the database.")
                return
        except Exception as e:
            logger.error(f"Exception in BLE Manager: {e}")
    

    # Initialize characteristic values of the device
    if data["track_title"] is None:
        data["track_title"] = "No track title"
    if data["next_track_title"] is None:
        data["next_track_title"] = "No next track title"
    if data["playlist_name"] is None:
        data["playlist_name"] = "No playlist name"
    if data["track_duration"] is None:
        data["track_duration"] = 0

    if data["media_state"] is None:
        data["media_state"] = 0x00
    if data["is_playlist_active"] is None:
        data["is_playlist_active"] = False




    if data["night_mode_is_active"] is None:
        data["night_mode_is_active"] = False
    if data["night_mode_is_nighttime"] is None:
        data["night_mode_is_nighttime"] = False
    if data["night_mode_start"] is None:
        data["night_mode_start"] = "00:00"
    if data["night_mode_end"] is None:
        data["night_mode_end"] = "00:00"
    if data["eco_mode_sensor_timeout"] is None:
        data["eco_mode_sensor_timeout"] = 0
    if data["eco_mode_status"] is None:
        data["eco_mode_status"] = False
    if data["next_timed_playback"] is None:
        data["next_timed_playback"] = "00:00"


    await client.write_gatt_char(TRACK_TITLE_UUID, data["track_title"].encode('utf-8'))  
    await client.write_gatt_char(NEXT_TRACK_TITLE_UUID, data["next_track_title"].encode('utf-8'))
    await client.write_gatt_char(PLAYLIST_NAME_UUID, data["playlist_name"].encode('utf-8'))
    await client.write_gatt_char(TRACK_DURATION_UUID, data["track_duration"].to_bytes(8, byteorder='little'))

    await client.write_gatt_char(MEDIA_STATE_UUID, data["media_state"].to_bytes(1, byteorder='little'))
    await client.write_gatt_char(IS_PLAYLIST_ACTIVE_UUID, b'\x01' if data["is_playlist_active"]  else b'\x00')


    await client.write_gatt_char(NIGHT_MODE_STATUS_UUID, b'\x01' if data["night_mode_is_active"]  else b'\x00') 
    await client.write_gatt_char(NIGHT_MODE_START_UUID, data["night_mode_start"].encode('utf-8'))
    await client.write_gatt_char(NIGHT_MODE_END_UUID, data["night_mode_end"].encode('utf-8'))
    await client.write_gatt_char(NIGHT_MODE_IS_NIGHTTIME_UUID, b'\x01' if data["night_mode_is_nighttime"]  else b'\x00')


    await client.write_gatt_char(ECO_MODE_STATUS_UUID,  b'\x01' if data["eco_mode_status"]  else b'\x00')
    await client.write_gatt_char(ECO_MODE_SENSOR_TIMEOUT_UUID, data["eco_mode_sensor_timeout"].to_bytes(8, byteorder='little'))

    await client.write_gatt_char(NEXT_TIMED_PLAYBACK_UUID, data["next_timed_playback"].encode('utf-8'))
    



async def ble_start_playback():
    """
    Start playback on all connected devices.
    This function sends a command to the device to start playback.

    Returns:
        None
    """
    for client, device in clients:
        if client.is_connected:
            await client.write_gatt_char(MEDIA_STATE_UUID, b'\x01')
            logger.info(f"Started playback on {client}")
        else:
            logger.error(f"Client {client} is not connected.")
        
        async with get_session() as session:
                try:
                    data = create_empty_data()
                    data = await get_device_state(session, device.name, data)
                    logger.debug(f"Data from Database: {data}")

                    if data["track_title"] is None:
                        data["track_title"] = "No track title"
                    if data["next_track_title"] is None:
                        data["next_track_title"] = "No next track title"
                    if data["playlist_name"] is None:
                        data["playlist_name"] = "No playlist name"

                    logger.info(f"Skipping traac: {data['track_title']} to {data['next_track_title']}")
                    await client.write_gatt_char(TRACK_TITLE_UUID, data["track_title"].encode('utf-8'))  
                    await client.write_gatt_char(NEXT_TRACK_TITLE_UUID, data["next_track_title"].encode('utf-8'))
                    await client.write_gatt_char(PLAYLIST_NAME_UUID, data["playlist_name"].encode('utf-8'))
                except Exception as e:
                    logger.error(f"Exception in BLE During Skip: {e}")


async def ble_stop_playback():
    """
    Stop playback on all connected devices.
    This function sends a command to the device to stop playback.

    Returns:
        None
    """
    for client, device in clients:
        if client.is_connected:
            await client.write_gatt_char(MEDIA_STATE_UUID, b'\x02')
            logger.info(f"Stopped playback on {client}")
        else:
            logger.error(f"Client {client} is not connected.")

        async with get_session() as session:
                try:
                    data = create_empty_data()
                    data = await get_device_state(session, device.name, data)
                    logger.debug(f"Data from Database: {data}")

                    if data["track_title"] is None:
                        data["track_title"] = "No track title"
                    if data["next_track_title"] is None:
                        data["next_track_title"] = "No next track title"
                    if data["playlist_name"] is None:
                        data["playlist_name"] = "No playlist name"

                    logger.info(f"Skipping traac: {data['track_title']} to {data['next_track_title']}")
                    await client.write_gatt_char(TRACK_TITLE_UUID, data["track_title"].encode('utf-8'))  
                    await client.write_gatt_char(NEXT_TRACK_TITLE_UUID, data["next_track_title"].encode('utf-8'))
                    await client.write_gatt_char(PLAYLIST_NAME_UUID, data["playlist_name"].encode('utf-8'))
                except Exception as e:
                    logger.error(f"Exception in BLE During Skip: {e}")

async def ble_skip_track():
    """
    Skip the current track on all connected devices.
    This function sends a command to the device to skip the current track.

    Returns:
        None
    """
    for client, device in clients:
        if client.is_connected:
            
            async with get_session() as session:
                try:
                    data = create_empty_data()
                    data = await get_device_state(session, device.name, data)
                    logger.debug(f"Data from Database: {data}")

                    if data["track_title"] is None:
                        data["track_title"] = "No track title"
                    if data["next_track_title"] is None:
                        data["next_track_title"] = "No next track title"
                    if data["playlist_name"] is None:
                        data["playlist_name"] = "No playlist name"

                    logger.info(f"Skipping traac: {data['track_title']} to {data['next_track_title']}")
                    await client.write_gatt_char(TRACK_TITLE_UUID, data["track_title"].encode('utf-8'))  
                    await client.write_gatt_char(NEXT_TRACK_TITLE_UUID, data["next_track_title"].encode('utf-8'))
                    await client.write_gatt_char(PLAYLIST_NAME_UUID, data["playlist_name"].encode('utf-8'))
                except Exception as e:
                    logger.error(f"Exception in BLE During Skip: {e}")
            
        else:
            logger.error(f"Client {client} is not connected.")
        

def create_empty_data():
    """
    Create an empty data dictionary with default values.

    Returns:
        Dict[str, Optional[Union[str, int, bool]]]: A dictionary with default values.
    """
    return {
        "track_title": None,
        "next_track_title": None,
        "playlist_name": None,
        "track_duration": None,
        "media_state": None,
        "is_playlist_active": None,
        "night_mode_is_active": None,
        "night_mode_is_nighttime": None,
        "night_mode_start": None,
        "night_mode_end": None,
        "eco_mode_status": None,
        "eco_mode_sensor_timeout": None,
        "next_timed_playback": None
    }


