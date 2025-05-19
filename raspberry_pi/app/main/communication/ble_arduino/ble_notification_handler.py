import asyncio
import bleak 
from bleak.backends.device import BLEDevice
from main.communication.ble_arduino.ble_uuids import * # type: ignore
from main.logger import setup_logger
from main.services.playback_control_service import PlaybackControlService
from main.database.database import get_provided_session, get_session
from main.services.mode_service import ModeService

from main.communication.bluetooth_speaker.music_player import player, MusicPlayer

logger = setup_logger(__name__)
action_queue = asyncio.Queue()



# === Async Handlers ===
async def handle_media_state(sender, data, sensor_station_id):
    logger.info(f"[Notification] Media state changed: {data[0]}")
    async with get_provided_session() as session:
        if data[0] == 1:
            await PlaybackControlService.start_arduino(session)

        elif data[0] == 2:
            await PlaybackControlService.stop_playback(session)
            
            logger.error(f"[Error] Invalid media state: {data[0]}")
            return

async def handle_skip_button(sender, data, sensor_station_id):
    """
    Handle the skip button notification.
    This function is called when the skip button is pressed on the Arduino device.
    """
    logger.info(f"[Notification] Skip button pressed: {data[0]}")
    async with get_provided_session() as session:
        await PlaybackControlService.skip_song(session)

    
async def handle_night_mode(sender, data, sensor_station_id):
    """
    Handle the night mode notification.
    This function is called when the night mode status changes on the Arduino device.
    """
    logger.info(f"[Notification] Night mode status changed: {data[0]}")
    try:
        # convert sensor_station_id to int
        sensor_station_id = int(sensor_station_id)
    except ValueError:
        logger.error(f"[Error] Invalid sensor station ID: {sensor_station_id}")
        return


    async with get_provided_session() as session:
        await ModeService.handle_night_mode_button(session, sensor_station_id, data[0])

async def handle_motion_sensor(sender, data, sensor_station_id):
    """
    Handle the motion sensor notification.
    This function is called when the motion sensor status changes on the Arduino device.
    """
    logger.info(f"[Notification] Motion sensor status changed: {data[0]}")
    try:
        # convert sensor_station_id to int
        sensor_station_id = int(sensor_station_id)
    except ValueError:
        logger.error(f"[Error] Invalid sensor station ID: {sensor_station_id}")
        return
    
    async with get_session() as session:
        await ModeService.handle_eco_mode_sensor(session, sensor_station_id, data[0])


# === Dispatcher Map ===
notification_handlers = {
    MEDIA_STATE_UUID: handle_media_state,
    TRACK_CHANGED_UUID: handle_skip_button,
    NIGHT_MODE_STATUS_UUID: handle_night_mode,
    ECO_MODE_SENSOR_VALUE_UUID: handle_motion_sensor
}


async def subscribe_to_notifications(client, device):
    """
    Subscribe to notifications for a given UUID.
    This function sets up a notification handler for the specified UUID.
    """

    try:
        media_state_handler = make_notification_handler(client, device, MEDIA_STATE_UUID)
        await client.start_notify(MEDIA_STATE_UUID, media_state_handler)

        trach_changed_handler = make_notification_handler(client, device, TRACK_CHANGED_UUID)
        await client.start_notify(TRACK_CHANGED_UUID, trach_changed_handler)

        night_mode_handler = make_notification_handler(client, device, NIGHT_MODE_STATUS_UUID)
        await client.start_notify(NIGHT_MODE_STATUS_UUID, night_mode_handler)

        motion_sensor_handler = make_notification_handler(client, device, ECO_MODE_SENSOR_VALUE_UUID)
        await client.start_notify(ECO_MODE_SENSOR_VALUE_UUID, motion_sensor_handler)
    except Exception as e:
        logger.error(f"[Error] Failed to subscribe: {e}")

# === Modified Notification Handler ===
def make_notification_handler(client, device, char_uuid):
    async def handler(sender, data):
        device_name = device.name
        print(f"[Notification] From {device_name} ({char_uuid}): {data}")

        handler_func = notification_handlers.get(char_uuid)
        if handler_func:
            await action_queue.put(lambda: handler_func(sender, data, device_name))
        else:
            print(f"[Warning] No handler for {device_name} / {char_uuid}")

    return handler