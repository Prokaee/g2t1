#include <rgb_lcd.h> // Grove LCD library
#include <ArduinoBLE.h> // Arduino Low Energy Bluetooth library

const char* DEVICE_NAME = "GroveTrail Sensorstation"; // Device name for BLE

// BLE Settings for the Medial Control Service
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

//BLE Setting for Night/Eco/Timed playback Modes 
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


// Pin definitions
#define MOTION_PIN D2
#define PLAY_PIN D3
#define STOP_PIN D4
#define SKIP_PIN D5
#define NIGHT_MODE_PIN D6
#define CHANGE_DISPLAY_PIN D7

// LCD dimensions
#define LCD_COLS 16
#define LCD_ROWS 2

// Timing constants
#define DEBOUNCE_DELAY 50
#define MOTION_REFRESH_INTERVAL 750
#define SCROLLING_INTERVAL 750 // Interval for scrolling the display


//Global Constants
const char *ARDUINO_ID = "1234"; // Arduino ID for the device
String INIT_TRACK_TITLE = "Waiting...  "; // Default track title
String INIT_NEXT_TRACK_TITLE = "None selected...  "; // Default next track title
String INIT_PLAYLIST_NAME = "No playlist selected...  "; // Default playlist name
int INIT_NIGHT_TIME = 0; // Default night time in minutes

// Global variables
String raspberryPiAddress = ""; // MAC address of the Raspberry Pi
rgb_lcd lcd;
String padding  = "                "; // Padding for LCD display
bool lastMotionState = false;
unsigned long lastDebounceTime[5] = {0, 0, 0, 0, 0};
unsigned long lastMotionUpdate = 0;
unsigned long sensorTimeoutTimer = 0; // Sensor timeout for eco mode
bool isMotionTimout = false; // Flag for motion timeout
bool isEcoMode = false; // Flag for Eco Mode
bool isNightMode = false; // Flag for Night Mode
bool isNightTime = false; // Flag for Night Time
bool isPlaylistActive = false; // Flag for Playlist Active
unsigned int infoButtonCounter = 0; // Button state for the info button regarding the display
unsigned int scrollingTimer = 0;
int scrollPos = 0; // Scrolling position for the display
String scrollText = ""; // Text to be scrolled on the display


// Display state tracking
enum DisplayStates {
  TRACK_TITLE,
  START_PLAYING,
  STOP_PLAYING,
  SKIP_TRACK,
  NIGHT_MODE,
  PLAY_DURING_NIGHT_MODE,
  NEXT_TRACK_TITLE,
  PLAYLIST_NAME,
  STATUS_ECO_MODE,
  NEXT_TIMED_PLAYBACK
};

int displayState = TRACK_TITLE; // Initial display state
unsigned int displayStateChangeTime = 0; // Time when the display state was last changed
unsigned int DISPLAY_STATE_DURATION = 5000; // Duration for each display state in milliseconds
bool isDisplayStateChanged = false; // Flag to check if the display state has changed


// initial values for characteristics
String playerName = "GrooveTrail Sensorstation"; // Player name
int32_t trackDuration = 18000; // 3 minutes in 0.01s steps
int32_t trackPosition = 0;
uint8_t mediaState = 0x00; // 0 = Inactive
uint8_t contentControlId = 1;
uint8_t supportedOpcodes[] = { 0b00000011, 0, 0, 0 }; // Play, Pause

// Button state tracking
bool lastButtonState[5] = {HIGH, HIGH, HIGH, HIGH, HIGH}; // Initialize to HIGH (not pressed) for INPUT_PULLUP

// Local Function Prototypes
void checkButtons();
void handleButtonAction(int buttonIndex);
void handleMediaControl();
void printNightmodeTimeOnLCD(uint8_t lcdCol, uint8_t lcdRow);
void checkForWrites();
void handleSensor();
void updateDisplay(); 
void setDisplayState(int state);
void handleDisplayButton();

// Button indexes
enum ButtonIndex {
  PLAY = 0,
  STOP = 1,
  SKIP = 2,
  NIGHT_MODE_BUTTON = 3,
  CHANGE_DISPLAY = 4
};

// Button pins array for easier iteration
const uint8_t BUTTON_PINS[] = {PLAY_PIN, STOP_PIN, SKIP_PIN, NIGHT_MODE_PIN, CHANGE_DISPLAY_PIN};
const char* BUTTON_NAMES[] = {"Play", "Stop", "Skip", "Night Mode", "Change Display"};

void setup() {
  Serial.begin(9600);
  
  // Configure pins
  pinMode(MOTION_PIN, INPUT);
  for (int i = 0; i < 5; i++) {
    pinMode(BUTTON_PINS[i], INPUT_PULLUP);
  }
  
  // Initialize LCD
  lcd.begin(LCD_COLS, LCD_ROWS);


  // Wait for serial if needed but don't block indefinitely
  unsigned long startTime = millis();
  while (!Serial && (millis() - startTime < 3000));
  
  Serial.println("Serial Ready");

  // Initialize BLE
  if (!BLE.begin()) {
    Serial.println("- Starting Bluetooth Low Energy module failed!");
    while (1);
  }

  BLE.setDeviceName(ARDUINO_ID); // Set the device name
  BLE.setLocalName(ARDUINO_ID); // Set the local name of the BLE device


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

  // Start advertising
  Serial.println("BLE device is now advertising...");
  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.println("Groovetrail rdy ");
  lcd.setCursor(0, 1);
  lcd.print("Advertising...");  
  BLE.advertise();

  //initial values for characteristics
  playerNameChar.writeValue(playerName);
  trackTitleChar.writeValue(INIT_TRACK_TITLE); // Set the initial track title
  trackDurationChar.setValue((uint8_t*)&trackDuration, sizeof(trackDuration));
  trackPositionChar.setValue((uint8_t*)&trackPosition, sizeof(trackPosition));
  mediaStateChar.setValue(&mediaState, sizeof(mediaState));
  contentControlIdChar.setValue(&contentControlId, sizeof(contentControlId));
  mediaControlPointOpcodesSupportedChar.setValue(supportedOpcodes, sizeof(supportedOpcodes));
  playlistNameChar.writeValue(INIT_PLAYLIST_NAME); // Set the initial playlist name
  nextTrackTitleChar.writeValue(INIT_NEXT_TRACK_TITLE); // Set the initial next track title
  nightModeStartChar.writeValue(INIT_NIGHT_TIME); // Set the initial night mode start time
  nightModeEndChar.writeValue(INIT_NIGHT_TIME); // Set the initial night mode end time

  delay(1000); // Reduced delay
}

void loop() {
  // Check for a central device connection
  BLEDevice central = BLE.central();

  if (central) {
    // A central device is connected
    Serial.print("Connected to central: ");
    Serial.println(central.address());

    lcd.clear();
    lcd.setCursor(0, 0);

    if (raspberryPiAddress == "") {
      // First-time connection — store MAC address
      raspberryPiAddress = central.address();
      Serial.println("First device authorized!");
    } else if (central.address() != raspberryPiAddress) {
      Serial.println("Unauthorized device, disconnecting...");
      central.disconnect();
      return;
    }

    // Perform actions while connected
    while (central.connected()) {

      // Check for writes to the characteristics from raspberrpi and handle them
      checkForWrites();

      // Button handling with edge detection
      checkButtons();

      if(isEcoMode) {
        handleSensor(); // Handle the motion sensor in eco mode
      }

      updateDisplay(); // Update the LCD display 
      
    }

    // Central device disconnected
    Serial.println("Central disconnected");
    lcd.clear();
    lcd.setCursor(0, 0);
    lcd.print("Waiting for BLE");
    lcd.setCursor(0, 1);
    lcd.print("Connection...  ");
  }
}

void checkForWrites() {
  // Check if the media control point characteristic has been written to
  if (mediaControlPointChar.written()) {
    // Read the value of the media control point characteristic
    Serial.print("Media Control Point written: ");
    Serial.println(mediaControlPointChar.value()[0], HEX);
    
    handleMediaControl(); // Handle the media control command
  }

  // Check if the night mode status characteristic has been written to
  if (nightModeStatusChar.written()) {
    // Read the value of the night mode status characteristic
    Serial.print("Night Mode Status written: ");
    Serial.println(nightModeStatusChar.value()[0], HEX);   
    isNightMode = nightModeStatusChar.value()[0]; // Update the night mode status
  }

  if (nightModeIsNighttimeChar.written()) {
    // Read the value of the night mode is nighttime characteristic
    Serial.print("Night Mode Is Nighttime written: ");
    Serial.println(nightModeIsNighttimeChar.value()[0], HEX);   
    isNightTime = nightModeIsNighttimeChar.value()[0]; // Update the night time status
  }

  if(ecoModeStatusChar.written()) {
    // Read the value of the eco mode status characteristic
    Serial.print("Eco Mode Status written: ");
    Serial.println(ecoModeStatusChar.value()[0], HEX);   
    isEcoMode = ecoModeStatusChar.value()[0]; // Update the eco mode status
  }

  if(isPlaylistActiveChar.written()) {
    // Read the value of the playlist active characteristic
    Serial.print("Playlist Active written: ");
    Serial.println(isPlaylistActiveChar.value()[0], HEX);   
    isPlaylistActive = isPlaylistActiveChar.value()[0]; // Update the playlist active status
  }
}

void checkButtons() {
  unsigned long currentTime = millis();
  
  for (int i = 0; i < 5; i++) {
    // Read current button state (LOW when pressed due to INPUT_PULLUP)
    bool currentButtonState = digitalRead(BUTTON_PINS[i]);
    
    // Check for button state change (falling edge detection)
    // When using INPUT_PULLUP, the falling edge is HIGH to LOW (not pressed to pressed)
    if (lastButtonState[i] == HIGH && currentButtonState == LOW) {
      // Check if debounce time has passed
      if (currentTime - lastDebounceTime[i] > DEBOUNCE_DELAY) {
        lastDebounceTime[i] = currentTime;
        
        // Button action only triggered on initial press
        Serial.print(BUTTON_NAMES[i]);
        Serial.println(" Button pressed");
        
        // Handle the button action
        handleButtonAction(i);
      }
    }
    
    // Update the last button state
    lastButtonState[i] = currentButtonState;
  }
}

void handleButtonAction(int buttonIndex) {
  switch (buttonIndex) {
    case PLAY:
    if(isNightMode && isNightTime) {
      setDisplayState(PLAY_DURING_NIGHT_MODE); // Set display state to PLAY_DURING_NIGHT_MODE
      Serial.println("Night Mode is active, cannot play music.");
     }
     else {
      // Play music by sending a notification to the raspberry pi
      mediaState = 0x01; // Playing
      mediaStateChar.setValue(&mediaState, sizeof(mediaState));
      setDisplayState(START_PLAYING); // Set display state to START_PLAYING   
      lcd.clear(); // Clear the LCD display  
     }

      break;
    case STOP:
      mediaState = 0x02; // Paused
      mediaStateChar.setValue(&mediaState, sizeof(mediaState));
      setDisplayState(STOP_PLAYING); // Set display state to STOP_PLAYING
      lcd.clear(); // Clear the LCD display
      break;
    case SKIP: {
      // Skip to next track by sending a notification to the raspberry pi
      uint8_t trackChangedFlag = 1;
      trackChangedChar.setValue(&trackChangedFlag, 1); // Track Changed
      trackChangedFlag = 0;
      trackChangedChar.setValue(&trackChangedFlag, 1); //reset flag to 0
      setDisplayState(SKIP_TRACK); // Set display state to SKIP_TRACK
      lcd.clear(); // Clear the LCD display
      break;
    }
    case NIGHT_MODE_BUTTON:
      isNightMode = !isNightMode; // Toggle night mode
      nightModeStatusChar.setValue((uint8_t *) &isNightMode, sizeof(isNightMode)); // Update the characteristic value    
      setDisplayState(NIGHT_MODE); // Set display state to NIGHT_MODE
      lcd.clear(); // Clear the LCD display
      break;
    case CHANGE_DISPLAY:
      handleDisplayButton(); // Handle the display button action
      break;
  }
}


void handleMediaControl() {
  // Read the operation code send from the raspberry pi
  // and set the media state accordingly
  uint8_t opcode = mediaControlPointChar.value()[0];

  switch (opcode) {
    case 0x01: // Play
      mediaState = 0x01; // Playing
      Serial.println("BLE CMD: Play");

      setDisplayState(START_PLAYING); // Set display state to START_PLAYING  
      lcd.clear(); // Clear the LCD display
      break;

    case 0x02: // Pause (as Stop)
      mediaState = 0x02; // Paused
      Serial.println("BLE CMD: Pause");

      setDisplayState(STOP_PLAYING); // Set display state to STOP_PLAYING
      lcd.clear(); // Clear the LCD display
      break;

    default:
      Serial.print("Unknown opcode: ");
      Serial.println(opcode);
  }
}

void printNightmodeTimeOnLCD(uint8_t lcdCol, uint8_t lcdRow) {
  // Read the start and end time from the characteristics
  int32_t startTime = nightModeStartChar.value(); // Start time in minutes
  int32_t endTime = nightModeEndChar.value(); // End time in minutes

  // Convert time in minutes to hours:minutes
  int hoursStart = startTime / 60;
  int minutesStart = endTime % 60;
  int hoursEnd = endTime / 60;
  int minutesEnd = endTime % 60;
  String timeString = "From " + String(hoursStart) + ":" + String(minutesStart) + "-" + String(hoursEnd) + ":" + String(minutesEnd);
  lcd.setCursor(lcdCol, lcdRow);
  lcd.print(timeString);
  lcd.print(padding); // Clear the rest of the line
}

void handleSensor() {
  // Read the motion sensor value
  bool currentMotionState = digitalRead(MOTION_PIN);
  unsigned long currentTime = millis();

  // Check if the motion state has changed and if the refresh interval has passed
  if (currentMotionState != lastMotionState && 
      currentTime - lastMotionUpdate > MOTION_REFRESH_INTERVAL) {
    
    mediaState = 0x01; // Playing 
    mediaStateChar.setValue(&mediaState, sizeof(mediaState));
    lastMotionState = currentMotionState;
    lastMotionUpdate = currentTime;
    Serial.println("Motion detected, timout timer reset");
    Serial.println("mediaState: Playing");
 
    sensorTimeoutTimer = currentTime; // Reset the timeout timer
    isMotionTimout = false; // Reset the motion timeout flag
  }

  // Check if the timeout has passed
  if(!isMotionTimout && (currentTime - sensorTimeoutTimer) > ecoModeSensorTimeoutChar.value()) { 
    isMotionTimout = true; // Set the motion timeout flag
    mediaState = 0x02; // Paused
    mediaStateChar.setValue(&mediaState, sizeof(mediaState));
    Serial.println("No motion detected, pausing playback.");
    Serial.println("mediaState: Paused");
  }
}


void updateDisplay() {
  switch (displayState) {
    case TRACK_TITLE:
      lcd.setCursor(0, 0);
      lcd.print("Current Song:   ");
      lcd.setCursor(0, 1);
      scrollText = trackTitleChar.value(); // Get the current track title
      break;

    case START_PLAYING:
      lcd.setCursor(0, 0);
      lcd.print("Playback:       ");
      lcd.setCursor(0, 1);
      lcd.print("Starting...     ");
      break;

    case STOP_PLAYING:
      lcd.setCursor(0, 0);
      lcd.print("Playback:      ");
      lcd.setCursor(0, 1);
      lcd.print("Stoping...     ");
      break;

    case SKIP_TRACK:
      lcd.setCursor(0, 0);
      lcd.print("Skipping Song...  ");
      lcd.setCursor(0, 1);
      lcd.print(padding); // Clear the rest of the line
      break;

    case NIGHT_MODE:
      lcd.setCursor(0, 0);
      lcd.print("Night Mode: ");
      isNightMode ? lcd.print("ON  ") : lcd.print("OFF ");
      printNightmodeTimeOnLCD(0, 1); // Display the night mode time on the second row
      break;

    case PLAY_DURING_NIGHT_MODE:
      lcd.setCursor(0, 0);
      lcd.print("Nightmode ON    ");
      lcd.setCursor(0, 1);
      lcd.print("Cannot play music");
      break;

    case NEXT_TRACK_TITLE:
      lcd.setCursor(0, 0);
      lcd.print("Next Track:    ");
      lcd.setCursor(0, 1);
      scrollText = nextTrackTitleChar.value(); // Get the next track title
      break;
    
    case PLAYLIST_NAME:
      lcd.setCursor(0, 0);
      lcd.print("Playlist:       ");
      scrollText = playlistNameChar.value(); // Get the current playlist name
      break;
    
    case STATUS_ECO_MODE:
      lcd.setCursor(0, 0);
      lcd.print("Eco Mode: ");
      isEcoMode ? lcd.print("ON ") : lcd.print("OFF");
      lcd.print(padding); // Clear the rest of the line
      lcd.setCursor(0, 1);
      lcd.print("Timeout:");
      lcd.print(ecoModeSensorTimeoutChar.value() / 1000); // Convert to seconds
      lcd.print("s ");
      lcd.print(padding); // Clear the rest of the line
      break;

    case NEXT_TIMED_PLAYBACK:
      lcd.setCursor(0, 0);
      lcd.print("Next Playback:  ");
      lcd.setCursor(0, 1);
      int hours = nextTimedPlaybackChar.value() / 60; // Convert to hours
      int minutes = nextTimedPlaybackChar.value() % 60; // Get the remaining minutes
      lcd.print(hours);
      lcd.print(":");
      lcd.print(minutes);
      lcd.print(padding); // Clear the rest of the line
      break;

  }

  // Check if the display state duration has passed
  if (!isDisplayStateChanged &&  millis() - displayStateChangeTime > DISPLAY_STATE_DURATION) {
    // Change to the next display state
    displayState = TRACK_TITLE; // Reset to the default state
    isDisplayStateChanged = true; // Reset the flag 
    infoButtonCounter = 0; // Reset the info button counter
    scrollPos = 0; // Reset the scrolling position
    lcd.clear(); // Clear the LCD display
  }

  //creates display scrolling effect
  if (millis() -  scrollingTimer > SCROLLING_INTERVAL &&  (displayState == TRACK_TITLE || displayState == NEXT_TRACK_TITLE || displayState == PLAYLIST_NAME)) {
    scrollingTimer = millis(); // Reset the timer
    
    // Create a dynamic display string that wraps
    String display = "";
    for (int i = 0; i < 16; i++) {
      int index = (scrollPos + i) % scrollText.length();
      display += scrollText.charAt(index);
    }
    

    lcd.setCursor(0, 1);  // Second row
    lcd.print(display);

    scrollPos = (scrollPos + 1) % scrollText.length();  // Wrap position
  }
}


void handleDisplayButton() {
  infoButtonCounter += 1; // Increment the button state
  lcd.clear(); // Clear the LCD display
  Serial.print("Info Button pressed, counter: ");
  Serial.println(infoButtonCounter);
  if(isPlaylistActive) {
    switch(infoButtonCounter) {
      case 1:
        setDisplayState(NEXT_TRACK_TITLE); // Set display state to PLAYLIST_NAME
        scrollPos = 0; // Reset the scrolling position
        break;
      case 2:
        setDisplayState(PLAYLIST_NAME); // Set display state to PLAYLIST_NAME
        scrollPos = 0; // Reset the scrolling position
        break;
      case 3:
        setDisplayState(STATUS_ECO_MODE); // Set display state to STATUS_ECO_MODE
        break;
      case 4:
        setDisplayState(NEXT_TIMED_PLAYBACK); // Set display state to NEXT_TIMED_PLAYBACK
        break;
      case 5:
        setDisplayState(NIGHT_MODE); // Set display state to TRACK_TITLE
        break;

      case 6:
        setDisplayState(TRACK_TITLE); // Set display state to TRACK_TITLE
        scrollPos = 0; // Reset the scrolling position
        infoButtonCounter = 0; // Reset the counter
        break;
    }
  }
  else {
    switch(infoButtonCounter) {
      case 1:
        setDisplayState(PLAYLIST_NAME); // Set display state to PLAYLIST_NAME
        scrollPos = 0; // Reset the scrolling position 
        break;
      case 2:
        setDisplayState(STATUS_ECO_MODE); // Set display state to STATUS_ECO_MODE
        break;
      case 3:
        setDisplayState(NEXT_TIMED_PLAYBACK); // Set display state to NEXT_TIMED_PLAYBACK
        break;
      case 4:
        setDisplayState(NIGHT_MODE); // Set display state to TRACK_TITLE
        break;

      case 5:
        setDisplayState(TRACK_TITLE); // Set display state to TRACK_TITLE
        scrollPos = 0; // Reset the scrolling position
        infoButtonCounter = 0; // Reset the counter
        break;
    }
  }
}

void setDisplayState(int state) {
  displayState = state; // Set the display state
  displayStateChangeTime = millis(); // Set the time when the display state was changed
  isDisplayStateChanged = false; // Reset the flag
}