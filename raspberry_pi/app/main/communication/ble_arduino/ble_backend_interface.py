"""
This module provides an interface for all non ble classes that need to communicate with the Arduino device via Bluetooth Low Energy (BLE).
It includes a update funcion for all characteristics.
Once called, all new data from the database is written to the arduino. 
For ensuring async operations, the function creates a task that will be executed by the ble_connection_manager.py module.
"""

from main.communication.ble_arduino.ble_notification_handler import action_queue
from main.communication.ble_arduino.ble_connection_manager import update_device_data, clients, ble_start_playback, ble_stop_playback
import asyncio


def ble_update_data():
    for client, device in clients:
        if client.is_connected:
            asyncio.create_task(action_queue.put(lambda: update_device_data(client, device)))
    return

def ble_play():
    asyncio.create_task(action_queue.put(lambda: ble_start_playback()))
    return

def ble_stop():
    asyncio.create_task(action_queue.put(lambda: ble_stop_playback()))
    return

def ble_skip_track():
    for client, device in clients:
        if client.is_connected:
            asyncio.create_task(action_queue.put(lambda: update_device_data(client, device)))
    return
