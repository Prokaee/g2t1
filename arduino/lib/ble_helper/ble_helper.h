#ifndef BLE_GLOBALS_H
#define BLE_GLOBALS_H

// Function prototypes
void setup_advertising();
void initialize_char_values();


#include <ArduinoBLE.h>

// Initial values
extern String PLAYER_NAME;
extern String INIT_TRACK_TITLE;
extern uint16_t INIT_TRACK_DURATION;
extern String INIT_TRACK_POSITION;
extern uint8_t INIT_MEDIA_STATE;
extern String INIT_NEXT_TRACK_TITLE;
extern String INIT_PLAYLIST_NAME;
extern uint8_t INIT_CONTENT_CONTROL_ID;
extern String INIT_NIGHT_TIME;
extern uint8_t SUPPORTED_OPCODES[];

// Runtime variables
extern uint8_t mediaState;

// BLE Constants
extern const char* ADVERTISING_ID;

// MCS UUIDs
extern const char* MCS_SERVICE_UUID;
extern const char* PLAYER_NAME_UUID;
extern const char* TRACK_CHANGED_UUID;
extern const char* TRACK_TITLE_UUID;
extern const char* TRACK_DURATION_UUID;
extern const char* TRACK_POSITION_UUID;
extern const char* MEDIA_STATE_UUID;
extern const char* CONTENT_CONTROL_ID_UUID;
extern const char* MEDIA_CONTROL_POINT_UUID;
extern const char* MEDIA_CONTROL_POINT_OPCODES_SUPPORTED_UUID;
extern const char* NEXT_TRACK_TITLE_UUID;
extern const char* PLAYLIST_NAME_UUID;
extern const char* IS_PLAYLIST_ACTIVE_UUID;

// MCS Characteristics
extern BLEService mscService;
extern BLEStringCharacteristic playerNameChar;
extern BLEBoolCharacteristic trackChangedChar;
extern BLEStringCharacteristic trackTitleChar;
extern BLEUnsignedIntCharacteristic trackDurationChar;
extern BLEStringCharacteristic trackPositionChar;
extern BLEIntCharacteristic mediaStateChar;
extern BLECharacteristic contentControlIdChar;
extern BLEIntCharacteristic mediaControlPointChar;
extern BLECharacteristic mediaControlPointOpcodesSupportedChar;
extern BLEStringCharacteristic nextTrackTitleChar;
extern BLEStringCharacteristic playlistNameChar;
extern BLEBoolCharacteristic isPlaylistActiveChar;

// MCS Descriptors
extern BLEDescriptor isPlaylistActiveDescriptor;
extern BLEDescriptor nextTrackTitleDescriptor;
extern BLEDescriptor playlistNameDescriptor;

// Mode Service UUIDs
extern const char* MODE_SERVICE_UUID;
extern const char* NIGHT_MODE_STATUS_UUID;
extern const char* NIGHT_MODE_IS_NIGHTTIME_UUID;
extern const char* NIGHT_MODE_START_UUID;
extern const char* NIGHT_MODE_END_UUID;
extern const char* ECO_MODE_STATUS_UUID;
extern const char* ECO_MODE_SENSOR_TIMEOUT_UUID;
extern const char* ECO_MODE_SENSOR_VALUE_UUID;
extern const char* NEXT_TIMED_PLAYBACK_UUID;

// Mode Service Characteristics
extern BLEService modeService;
extern BLEBoolCharacteristic nightModeStatusChar;
extern BLEBoolCharacteristic nightModeIsNighttimeChar;
extern BLEStringCharacteristic nightModeStartChar;
extern BLEStringCharacteristic nightModeEndChar;
extern BLEBoolCharacteristic ecoModeStatusChar;
extern BLEUnsignedIntCharacteristic ecoModeSensorTimeoutChar;
extern BLEBoolCharacteristic ecoModeSensorValueChar;
extern BLEStringCharacteristic nextTimedPlaybackChar;

// Mode Service Descriptors
extern BLEDescriptor nightModeStatusDescriptor;
extern BLEDescriptor nightModeIsNighttimeDescriptor;
extern BLEDescriptor nightModeStartDescriptor;
extern BLEDescriptor nightModeEndDescriptor;
extern BLEDescriptor ecoModeStatusDescriptor;
extern BLEDescriptor ecoModeSensorTimeoutDescriptor;
extern BLEDescriptor ecoModeSensorValueDescriptor;
extern BLEDescriptor nextTimedPlaybackDescriptor;

#endif // BLE_GLOBALS_H
