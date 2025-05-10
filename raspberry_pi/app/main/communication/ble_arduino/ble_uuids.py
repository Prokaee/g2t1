"""
This module contains the UUIDs for the BLE services and characteristics used in the Arduino communication.
The UUIDs are defined as constants for easy reference throughout the application.
"""


# BLE Settings for the Medial Control Service
MCS_SERVICE_UUID = "00001848-0000-1000-8000-00805F9B34FB" # Media Control Service UUID
PLAYER_NAME_UUID = "00002B93-0000-1000-8000-00805F9B34FB" # Media Player Name Characteristic UUID
TRACK_CHANGED_UUID = "00002B96-0000-1000-8000-00805F9B34FB" # Track Changed Characteristic UUID
TRACK_TITLE_UUID = "00002B97-0000-1000-8000-00805F9B34FB" # Track Title Characteristic UUID
TRACK_DURATION_UUID = "00002B98-0000-1000-8000-00805F9B34FB" # Track Duration Characteristic UUID
TRACK_POSITION_UUID = "00002B99-0000-1000-8000-00805F9B34FB" # Track Position Characteristic UUID
MEDIA_STATE_UUID = "00002BA3-0000-1000-8000-00805F9B34FB" # Media State Characteristic UUID
CONTENT_CONTROL_ID_UUID = "00002BBA-0000-1000-8000-00805F9B34FB" # Content Control ID Characteristic UUID
MEDIA_CONTROL_POINT_UUID = "00002BA4-0000-1000-8000-00805F9B34FB" # Media Control Point Characteristic UUID
MEDIA_CONTROL_POINT_OPCODES_SUPPORTED_UUID = "00002BA5-0000-1000-8000-00805F9B34FB"; # Media Control Point Opcodes Supported Characteristic UUID
NEXT_TRACK_TITLE_UUID = "9e0e7978-d9f1-4758-afe2-13d61dcbbb75" # Next Track Title Characteristic UUID
PLAYLIST_NAME_UUID = "b83edba1-1630-42f9-8a81-52ab2133fdf7" # Playlist Name Characteristic UUID
IS_PLAYLIST_ACTIVE_UUID = "c8e40012-198d-4a0a-9556-e8f732005bd6" # Playlist Active Characteristic UUID



# BLE Setting for Night/Eco/Timed playback Modes 
MODE_SERVICE_UUID = "c5bfa5a2-c16b-4bae-813d-13c323e0eff0" # Mode Service UUID
NIGHT_MODE_STATUS_UUID = "c4adea7b-98b7-4e40-9de9-aea8b736b6e5" # Night Mode Characteristic UUID - indicates if night mode is toggled locally or not
NIGHT_MODE_IS_NIGHTTIME_UUID = "544a8bab-0ea9-4ba5-885d-f1904b078b70" # Nightmode istime Characteristic UUID - indicates if night mode is actually active or not (current time is in the night mode time range)
NIGHT_MODE_START_UUID = "b06d21c7-26c7-4928-8e0a-d5885d195b3c" # Nightmode starttime Characteristic UUID
NIGHT_MODE_END_UUID = "d9110425-306b-4477-bd9a-2d4e9c7511a1" # Nightmode endtime Characteristic UUID
ECO_MODE_STATUS_UUID = "5629efbe-aacb-442a-a109-2228cc56cb5c" # Eco Mode Characteristic UUID - indicates if eco mode is toggled locally or not
ECO_MODE_SENSOR_TIMEOUT_UUID = "d731605c-3388-41b4-83a3-f7e83a78099a" # Eco Mode Sensor Interval Characteristic UUID - indicates the interval for the sensor to check for motion in eco mode
ECO_MODE_SENSOR_VALUE_UUID = "cb157d91-dd70-4a4b-8603-fe96a27bb927" # Eco Mode Sensor Value Characteristic UUID - indicates the value of the sensor in eco mode
NEXT_TIMED_PLAYBACK_UUID = "8630d5ae-5cae-4a9f-8123-1489066f8c78" # Next Timed Playback Characteristic UUID - indicates the next timed playback time