#include "ble_helper.h" // Include the BLE helper header file
#include <ArduinoBLE.h> // Arduino Low Energy Bluetooth library


void setup_advertising() {
  BLE.setDeviceName(ADVERTISING_ID); // Set the device name
  BLE.setLocalName(ADVERTISING_ID); // Set the local name of the BLE device


  BLE.setAdvertisedService(mscService); // Set the advertised service 
  mscService.addCharacteristic(playerNameChar); // Add the player name characteristic
  mscService.addCharacteristic(trackChangedChar); // Add the track changed characteristic
  mscService.addCharacteristic(trackTitleChar); // Add the track title characteristic
  mscService.addCharacteristic(trackDurationChar); // Add the track duration characteristic
  mscService.addCharacteristic(trackPositionChar); // Add the track position characteristic
  mscService.addCharacteristic(mediaStateChar); // Add the media state characteristic
  mscService.addCharacteristic(contentControlIdChar); // Add the content control ID characteristic
  mscService.addCharacteristic(mediaControlPointChar); // Add the media control point characteristic
  mscService.addCharacteristic(mediaControlPointOpcodesSupportedChar); // Add the media control point opcodes supported characteristic
  mscService.addCharacteristic(nextTrackTitleChar); // Add the next track title characteristic
  mscService.addCharacteristic(playlistNameChar); // Add the playlist name characteristic
  mscService.addCharacteristic(isPlaylistActiveChar); // Add the playlist active characteristic
  isPlaylistActiveChar.addDescriptor(isPlaylistActiveDescriptor); // Add the playlist active descriptor
  nextTrackTitleChar.addDescriptor(nextTrackTitleDescriptor); // Add the next track title descriptor
  playlistNameChar.addDescriptor(playlistNameDescriptor); // Add the playlist name descriptor
 
  BLE.addService(mscService); // Add the service to the BLE stack


  BLE.setAdvertisedService(modeService); // Set the advertised service
  modeService.addCharacteristic(nightModeStatusChar); // Add the night mode status characteristic
  modeService.addCharacteristic(nightModeStartChar); // Add the night mode start time characteristic
  modeService.addCharacteristic(nightModeEndChar); // Add the night mode end time characteristic
  modeService.addCharacteristic(nightModeIsNighttimeChar); // Add the night mode is nighttime characteristic
  modeService.addCharacteristic(ecoModeStatusChar); // Add the eco mode status characteristic
  modeService.addCharacteristic(ecoModeSensorTimeoutChar); // Add the eco mode sensor timeout characteristic
  modeService.addCharacteristic(ecoModeSensorValueChar); // Add the eco mode sensor value characteristic
  modeService.addCharacteristic(nextTimedPlaybackChar); // Add the next timed playback characteristic

  nightModeStatusChar.addDescriptor(nightModeStatusDescriptor); // Add the night mode status descriptor
  nightModeStartChar.addDescriptor(nightModeStartDescriptor); // Add the night mode start time descriptor
  nightModeEndChar.addDescriptor(nightModeEndDescriptor); // Add the night mode end time descriptor
  nightModeIsNighttimeChar.addDescriptor(nightModeIsNighttimeDescriptor); // Add the night mode is nighttime descriptor
  ecoModeStatusChar.addDescriptor(ecoModeStatusDescriptor); // Add the eco mode status descriptor
  ecoModeSensorTimeoutChar.addDescriptor(ecoModeSensorTimeoutDescriptor); // Add the eco mode sensor timeout descriptor
  ecoModeSensorValueChar.addDescriptor(ecoModeSensorValueDescriptor); // Add the eco mode sensor value descriptor
  nextTimedPlaybackChar.addDescriptor(nextTimedPlaybackDescriptor); // Add the next timed playback descriptor


  BLE.addService(modeService); // Add the service to the BLE stack
}

void initialize_char_values() {
      //initial values for characteristics
  playerNameChar.writeValue(PLAYER_NAME); // Set the initial player name
  trackTitleChar.writeValue(INIT_TRACK_TITLE); // Set the initial track title
  trackDurationChar.setValue((uint8_t*)&INIT_TRACK_DURATION, sizeof(INIT_TRACK_DURATION));
  trackPositionChar.setValue((uint8_t*)&INIT_TRACK_POSITION, sizeof(INIT_TRACK_POSITION));
  mediaStateChar.setValue(&INIT_MEDIA_STATE, sizeof(INIT_MEDIA_STATE));
  contentControlIdChar.setValue(&INIT_CONTENT_CONTROL_ID, sizeof(INIT_CONTENT_CONTROL_ID));
  mediaControlPointOpcodesSupportedChar.setValue(SUPPORTED_OPCODES, sizeof(SUPPORTED_OPCODES));
  playlistNameChar.writeValue(INIT_PLAYLIST_NAME); // Set the initial playlist name
  nextTrackTitleChar.writeValue(INIT_NEXT_TRACK_TITLE); // Set the initial next track title
  nightModeStartChar.writeValue(INIT_NIGHT_TIME); // Set the initial night mode start time
  nightModeEndChar.writeValue(INIT_NIGHT_TIME); // Set the initial night mode end time
}