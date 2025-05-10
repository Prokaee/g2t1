import asyncio
import bleak 
from main.communication.ble_arduino.ble_uuids import *
from main.logger import setup_logger

logger = setup_logger(__name__, level="DEBUG")
action_queue = asyncio.Queue()

# === Async Handlers ===
async def handle_media_state(sender, data):
    logger.debug(f"[Notification] Media state changed: {data[0]}")

async def handle_skip_button(sender, data):
    """
    Handle the skip button notification.
    This function is called when the skip button is pressed on the Arduino device.
    """
    logger.debug(f"[Notification] Skip button pressed: {data[0]}")
    

# === Dispatcher Map ===
notification_handlers = {
    MEDIA_STATE_UUID: handle_media_state,
    TRACK_CHANGED_UUID: handle_skip_button
,
}


async def subscribe_to_notifications(client):
    """
    Subscribe to notifications for a given UUID.
    This function sets up a notification handler for the specified UUID.
    """
    try:
        await client.start_notify(MEDIA_STATE_UUID, notification_handler)
        await client.start_notify(TRACK_CHANGED_UUID, notification_handler)
    except Exception as e:
        logger.error(f"[Error] Failed to subscribe: {e}")

# === Notification Receiver ===
def notification_handler(sender, data):
    # sender` is usually the characteristic UUID (on Windows/macOS)
    print(f"[Notification] Received data from {sender}: {data}")
    handler = notification_handlers.get(sender)
    if handler:
        asyncio.create_task(action_queue.put(lambda: handler(sender, data)))
    else:
        print(f"[Warning] No handler for sender: {sender}")