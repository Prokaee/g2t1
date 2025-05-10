#include <ArduinoBLE.h> // Arduino Low Energy Bluetooth library

// Function prototypes
void setup_advertising();
void initialize_char_values();


// initial values of characteristics before the raspberry pi overwrites them
String PLAYER_NAME = "GrooveTrail Sensorstation"; // Player name
String INIT_TRACK_TITLE = "Waiting...  "; // Default track title
int32_t INIT_TRACK_DURATION = 180000; // 3 minutes in 0.01s steps
int32_t INIT_TRACK_POSITION = 0; // Track position in playlist
uint8_t INIT_MEDIA_STATE = 0x00; // 0 = Inactive
String INIT_NEXT_TRACK_TITLE = "None selected...  "; // Default next track title
String INIT_PLAYLIST_NAME = "No playlist selected...  "; // Default playlist name
uint8_t INIT_CONTENT_CONTROL_ID = 1; // Content Control ID
int INIT_NIGHT_TIME = 0; // Default night time in minutes
uint8_t SUPPORTED_OPCODES[] = { 0b00000011, 0, 0, 0 }; // Play, Pause

//ble varaibles which change during runtime
uint8_t mediaState = 0x00; // 0 = Inactive



// BLE constants regarding all the UUIDs 
const char *ADVERTISING_ID = "GrooveTrail"; // Arduino ID for the device

// BLE Services/Characteristcs for the Medial Control Service
const char* MCS_SERVICE_UUID = "00001848-0000-1000-8000-00805F9B34FB"; // Media Control Service UUID
const char* PLAYER_NAME_UUID = "00002B93-0000-1000-8000-00805F9B34FB"; // Media Player Name Characteristic UUID
const char* TRACK_CHANGED_UUID = "00002B96-0000-1000-8000-00805F9B34FB"; // Track Changed Characteristic UUID
const char* TRACK_TITLE_UUID = "00002B97-0000-1000-8000-00805F9B34FB"; // Track Title Characteristic UUID
const char* TRACK_DURATION_UUID = "00002B98-0000-1000-8000-00805F9B34FB"; // Track Duration Characteristic UUID
const char* TRACK_POSITION_UUID = "00002B99-0000-1000-8000-00805F9B34FB"; // Track Position Characteristic UUID
const char* MEDIA_STATE_UUID = "00002BA3-0000-1000-8000-00805F9B34FB"; // Media State Characteristic UUID
const char* CONTENT_CONTROL_ID_UUID = "00002BBA-0000-1000-8000-00805F9B34FB"; // Content Control ID Characteristic UUID
const char* MEDIA_CONTROL_POINT_UUID = "00002BA4-0000-1000-8000-00805F9B34FB"; // Media Control Point Characteristic UUID
const char* MEDIA_CONTROL_POINT_OPCODES_SUPPORTED_UUID = "00002BA5-0000-1000-8000-00805F9B34FB"; // Media Control Point Opcodes Supported Characteristic UUID
const char* NEXT_TRACK_TITLE_UUID = "9e0e7978-d9f1-4758-afe2-13d61dcbbb75"; // Next Track Title Characteristic UUID
const char* PLAYLIST_NAME_UUID = "b83edba1-1630-42f9-8a81-52ab2133fdf7"; // Playlist Name Characteristic UUID
const char* IS_PLAYLIST_ACTIVE_UUID = "c8e40012-198d-4a0a-9556-e8f732005bd6"; // Playlist Active Characteristic UUID

BLEService mscService(MCS_SERVICE_UUID); // Create the Media Control Service
BLEStringCharacteristic playerNameChar(PLAYER_NAME_UUID, BLERead, 20); // Media Player Name Characteristic - Type: String
BLECharacteristic trackChangedChar(TRACK_CHANGED_UUID, BLENotify, 1); // Track Changed Characteristic - Type: Boolean
BLEStringCharacteristic trackTitleChar(TRACK_TITLE_UUID, BLERead | BLEWrite, 20); // Track Title Characteristic - Type: String
BLECharacteristic trackDurationChar(TRACK_DURATION_UUID, BLERead | BLEWrite, 4); // Track Duration Characteristic - Type: signed Integer 
BLECharacteristic trackPositionChar(TRACK_POSITION_UUID, BLERead | BLEWrite | BLEWriteWithoutResponse, 4); // Track Position in Playlist Characteristic - Type: signed Integer
BLECharacteristic mediaStateChar(MEDIA_STATE_UUID, BLERead | BLEWrite | BLENotify, 1); // Media State Characteristic - Type: 8-bit unsigned integer
BLECharacteristic contentControlIdChar(CONTENT_CONTROL_ID_UUID, BLERead | BLENotify, 1); // Content Control ID Characteristic - 
// Media Control Point Characteristic - Type: 8-bit unsigned integer
BLECharacteristic mediaControlPointChar(MEDIA_CONTROL_POINT_UUID, BLERead | BLEWrite | BLEWriteWithoutResponse, 1); 
// Media Control Point Opcodes Supported Characteristic - 32 bits where the nth bit indicates if the opcode is supported
BLECharacteristic mediaControlPointOpcodesSupportedChar(MEDIA_CONTROL_POINT_OPCODES_SUPPORTED_UUID, BLERead, 4); 
BLEStringCharacteristic nextTrackTitleChar(NEXT_TRACK_TITLE_UUID, BLERead | BLEWrite, 20); // Next Track Title Characteristic - Type: String
BLEStringCharacteristic playlistNameChar(PLAYLIST_NAME_UUID, BLERead | BLEWrite, 20); // Playlist Name Characteristic - Type: String
BLECharacteristic isPlaylistActiveChar(IS_PLAYLIST_ACTIVE_UUID, BLERead | BLEWrite, 1); // Playlist Active Characteristic - Type: Boolean
BLEDescriptor isPlaylistActiveDescriptor("2901", "Playlist Active"); // Playlist Active Descriptor - Type: String
BLEDescriptor nextTrackTitleDescriptor("2901", "Next Track Title"); // Next Track Title Descriptor - Type: String
BLEDescriptor playlistNameDescriptor("2901", "Playlist Name"); // Playlist Name Descriptor - Type: String




//BLE  Services/Characteristcs for Night/Eco/Timed playback Modes 
const char* MODE_SERVICE_UUID = "c5bfa5a2-c16b-4bae-813d-13c323e0eff0"; // Mode Service UUID
const char* NIGHT_MODE_STATUS_UUID = "c4adea7b-98b7-4e40-9de9-aea8b736b6e5"; // Night Mode Characteristic UUID - indicates if night mode is toggled locally or not
const char* NIGHT_MODE_IS_NIGHTTIME_UUID = "544a8bab-0ea9-4ba5-885d-f1904b078b70"; // Nightmode istime Characteristic UUID - indicates if night mode is actually active or not (current time is in the night mode time range)
const char* NIGHT_MODE_START_UUID = "b06d21c7-26c7-4928-8e0a-d5885d195b3c"; // Nightmode starttime Characteristic UUID
const char* NIGHT_MODE_END_UUID = "d9110425-306b-4477-bd9a-2d4e9c7511a1"; // Nightmode endtime Characteristic UUID
const char* ECO_MODE_STATUS_UUID = "5629efbe-aacb-442a-a109-2228cc56cb5c"; // Eco Mode Characteristic UUID - indicates if eco mode is toggled locally or not
const char* ECO_MODE_SENSOR_TIMEOUT_UUID = "d731605c-3388-41b4-83a3-f7e83a78099a"; // Eco Mode Sensor Interval Characteristic UUID - indicates the interval for the sensor to check for motion in eco mode
const char* ECO_MODE_SENSOR_VALUE_UUID = "cb157d91-dd70-4a4b-8603-fe96a27bb927"; // Eco Mode Sensor Value Characteristic UUID - indicates the value of the sensor in eco mode
const char* NEXT_TIMED_PLAYBACK_UUID = "8630d5ae-5cae-4a9f-8123-1489066f8c78"; // Next Timed Playback Characteristic UUID - indicates the next timed playback time



BLEService modeService(MODE_SERVICE_UUID); // Create the Mode Service
BLECharacteristic nightModeStatusChar(NIGHT_MODE_STATUS_UUID, BLERead | BLEWrite | BLENotify, 1); // Night Mode Status Characteristic - Type: Boolean
BLECharacteristic nightModeIsNighttimeChar(NIGHT_MODE_IS_NIGHTTIME_UUID, BLERead | BLEWrite, 1); // Night Mode Is Nighttime Characteristic - Type: Boolean
BLEUnsignedIntCharacteristic nightModeStartChar(NIGHT_MODE_START_UUID, BLERead | BLEWrite); // Night Mode Start Time Characteristic - Type: signed Integer - Displaytime in minutes
BLEUnsignedIntCharacteristic nightModeEndChar(NIGHT_MODE_END_UUID, BLERead | BLEWrite); // Night Mode End Time Characteristic - Type: signed Integer - Displaytime in minutes
BLECharacteristic ecoModeStatusChar(ECO_MODE_STATUS_UUID, BLERead | BLEWrite, 1); // Eco Mode Status Characteristic - Type: Boolean
BLEUnsignedIntCharacteristic ecoModeSensorTimeoutChar(ECO_MODE_SENSOR_TIMEOUT_UUID, BLERead | BLEWrite); // Eco Mode Sensor Timeout Characteristic - Type: signed Integer - Displaytime in ms
BLECharacteristic ecoModeSensorValueChar(ECO_MODE_SENSOR_VALUE_UUID, BLERead | BLENotify, 1); // Eco Mode Sensor Value Characteristic - Type: signed Integer - Displaytime in ms
BLEUnsignedCharCharacteristic nextTimedPlaybackChar(NEXT_TIMED_PLAYBACK_UUID, BLERead | BLEWrite); // Next Timed Playback Characteristic - Type: signed Integer - Displaytime in ms
BLEDescriptor nightModeStatusDescriptor("2901", "Night Mode Status"); // Night Mode Status Descriptor - Type: String
BLEDescriptor nightModeIsNighttimeDescriptor("2901", "Night Mode Is Nighttime"); // Night Mode Is Nighttime Descriptor - Type: String
BLEDescriptor nightModeStartDescriptor("2901", "Night Mode Start Time"); // Night Mode Start Time Descriptor - Type: String
BLEDescriptor nightModeEndDescriptor("2901", "Night Mode End Time"); // Night Mode End Time Descriptor - Type: String
BLEDescriptor ecoModeStatusDescriptor("2901", "Eco Mode Status"); // Eco Mode Status Descriptor - Type: String
BLEDescriptor ecoModeSensorTimeoutDescriptor("2901", "Eco Mode Sensor Timeout"); // Eco Mode Sensor Timeout Descriptor - Type: String
BLEDescriptor ecoModeSensorValueDescriptor("2901", "Eco Mode Sensor Value"); // Eco Mode Sensor Value Descriptor - Type: String
BLEDescriptor nextTimedPlaybackDescriptor("2901", "Next Timed Playback"); // Next Timed Playback Descriptor - Type: String
