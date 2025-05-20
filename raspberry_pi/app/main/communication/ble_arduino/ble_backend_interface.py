"""
This module provides an interface for all non ble classes that need to communicate with the Arduino device via Bluetooth Low Energy (BLE).
It includes a update funcion for all characteristics.
Once called, all new data from the database is written to the arduino. 
For ensuring async operations, the function creates a task that will be executed by the ble_connection_manager.py module.
"""

from main.communication.ble_arduino.ble_notification_handler import action_queue
from main.communication.ble_arduino.ble_connection_manager import update_device_data, clients, ble_start_playback, ble_stop_playback, ble_skip_track
import asyncio

class BleManager:
    """
    This class manages the Bluetooth Low Energy (BLE) communication with Arduino devices.
    It provides methods to update device data, start playback, stop playback, and skip tracks.
    """

    def __init__(self):
        pass

    @staticmethod
    def ble_update_data():
        for client, device in clients:
            if client.is_connected:
                asyncio.create_task(action_queue.put(lambda: update_device_data(client, device)))
        return

    @staticmethod
    def ble_play():
        asyncio.create_task(action_queue.put(lambda: ble_start_playback()))
        return

    @staticmethod
    def ble_stop():
        asyncio.create_task(action_queue.put(lambda: ble_stop_playback()))
        return

    @staticmethod
    def ble_skip_track():
        for client, device in clients:
            if client.is_connected:
                asyncio.create_task(action_queue.put(lambda: ble_skip_track()))
        return
