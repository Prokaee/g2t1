import asyncio
import bleak 
from main.communication.ble_arduino.ble_uuids import * # type: ignore
from main.logger import setup_logger

logger = setup_logger(__name__)
action_queue = asyncio.Queue()


# TODO: Asynch Handlers should write to the database
# === Async Handlers ===
async def handle_media_state(sender, data):
    logger.info(f"[Notification] Media state changed: {data[0]}")

async def handle_skip_button(sender, data):
    """
    Handle the skip button notification.
    This function is called when the skip button is pressed on the Arduino device.
    """
    logger.info(f"[Notification] Skip button pressed: {data[0]}")
    
async def handle_night_mode(sender, data):
    """
    Handle the night mode notification.
    This function is called when the night mode status changes on the Arduino device.
    """
    logger.info(f"[Notification] Night mode status changed: {data[0]}")

async def handle_motion_sensor(sender, data):
    """
    Handle the motion sensor notification.
    This function is called when the motion sensor status changes on the Arduino device.
    """
    logger.info(f"[Notification] Motion sensor status changed: {data[0]}")


# === Dispatcher Map ===
notification_handlers = {
    MEDIA_STATE_UUID: handle_media_state,
    TRACK_CHANGED_UUID: handle_skip_button,
    NIGHT_MODE_STATUS_UUID: handle_night_mode,
    ECO_MODE_SENSOR_VALUE_UUID: handle_motion_sensor
}


async def subscribe_to_notifications(client):
    """
    Subscribe to notifications for a given UUID.
    This function sets up a notification handler for the specified UUID.
    """
    try:
        await client.start_notify(MEDIA_STATE_UUID, notification_handler)
        await client.start_notify(TRACK_CHANGED_UUID, notification_handler)
        await client.start_notify(NIGHT_MODE_STATUS_UUID, notification_handler)
        await client.start_notify(ECO_MODE_SENSOR_VALUE_UUID, notification_handler)
    except Exception as e:
        logger.error(f"[Error] Failed to subscribe: {e}")

# === Notification Receiver ===
def notification_handler(sender, data):
    sender_uuid = sender
    if hasattr(sender, 'uuid'):
        sender_uuid = sender.uuid
        
    
    print(f"[Notification] Received data from {sender_uuid}: {data}")
    
    handler = notification_handlers.get(sender_uuid)
    if handler:
        asyncio.create_task(action_queue.put(lambda: handler(sender, data)))
    else:
        print(f"[Warning] No handler for sender: {sender}")