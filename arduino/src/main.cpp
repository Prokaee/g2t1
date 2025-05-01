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


//BLE Setting for Night/Eco/Timed playback Modes 
const char* MODE_SERVICE_UUID = "c5bfa5a2-c16b-4bae-813d-13c323e0eff0"; // Mode Service UUID
const char* NIGHT_MODE_STATUS_UUID = "c4adea7b-98b7-4e40-9de9-aea8b736b6e5"; // Night Mode Characteristic UUID - indicates if night mode is toggled locally or not
const char* NIGHT_MODE_IS_NIGHTTIME_UUID = "544a8bab-0ea9-4ba5-885d-f1904b078b70"; // Nightmode istime Characteristic UUID - indicates if night mode is actually active or not (current time is in the night mode time range)
const char* NIGHT_MODE_START_UUID = "b06d21c7-26c7-4928-8e0a-d5885d195b3c"; // Nightmode starttime Characteristic UUID
const char* NIGHT_MODE_END_UUID = "d9110425-306b-4477-bd9a-2d4e9c7511a1"; // Nightmode endtime Characteristic UUID
const char* ECO_MODE_STATUS_UUID = "5629efbe-aacb-442a-a109-2228cc56cb5c"; // Eco Mode Characteristic UUID - indicates if eco mode is toggled locally or not
const char* ECO_MODE_SENSOR_TIMEOUT_UUID = "d731605c-3388-41b4-83a3-f7e83a78099a"; // Eco Mode Sensor Interval Characteristic UUID - indicates the interval for the sensor to check for motion in eco mode
const char* ECO_MODE_SENSOR_VALUE_UUID = "cb157d91-dd70-4a4b-8603-fe96a27bb927"; // Eco Mode Sensor Value Characteristic UUID - indicates the value of the sensor in eco mode

BLEService modeService(MODE_SERVICE_UUID); // Create the Mode Service
BLECharacteristic nightModeStatusChar(NIGHT_MODE_STATUS_UUID, BLERead | BLEWrite | BLENotify, 1); // Night Mode Status Characteristic - Type: Boolean
BLECharacteristic nightModeIsNighttimeChar(NIGHT_MODE_IS_NIGHTTIME_UUID, BLERead | BLEWrite, 1); // Night Mode Is Nighttime Characteristic - Type: Boolean
BLECharacteristic nightModeStartChar(NIGHT_MODE_START_UUID, BLERead | BLEWrite, 4); // Night Mode Start Time Characteristic - Type: signed Integer - Displaytime in minutes
BLECharacteristic nightModeEndChar(NIGHT_MODE_END_UUID, BLERead | BLEWrite, 4); // Night Mode End Time Characteristic - Type: signed Integer - Displaytime in minutes
BLECharacteristic ecoModeStatusChar(ECO_MODE_STATUS_UUID, BLERead | BLEWrite, 1); // Eco Mode Status Characteristic - Type: Boolean
BLEUnsignedIntCharacteristic ecoModeSensorTimeoutChar(ECO_MODE_SENSOR_TIMEOUT_UUID, BLERead | BLEWrite); // Eco Mode Sensor Timeout Characteristic - Type: signed Integer - Displaytime in ms
BLECharacteristic ecoModeSensorValueChar(ECO_MODE_SENSOR_VALUE_UUID, BLERead | BLENotify, 1); // Eco Mode Sensor Value Characteristic - Type: signed Integer - Displaytime in ms
BLEDescriptor nightModeStatusDescriptor("2901", "Night Mode Status"); // Night Mode Status Descriptor - Type: String
BLEDescriptor nightModeIsNighttimeDescriptor("2901", "Night Mode Is Nighttime"); // Night Mode Is Nighttime Descriptor - Type: String
BLEDescriptor nightModeStartDescriptor("2901", "Night Mode Start Time"); // Night Mode Start Time Descriptor - Type: String
BLEDescriptor nightModeEndDescriptor("2901", "Night Mode End Time"); // Night Mode End Time Descriptor - Type: String
BLEDescriptor ecoModeStatusDescriptor("2901", "Eco Mode Status"); // Eco Mode Status Descriptor - Type: String
BLEDescriptor ecoModeSensorTimeoutDescriptor("2901", "Eco Mode Sensor Timeout"); // Eco Mode Sensor Timeout Descriptor - Type: String
BLEDescriptor ecoModeSensorValueDescriptor("2901", "Eco Mode Sensor Value"); // Eco Mode Sensor Value Descriptor - Type: String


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


// Global variables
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


// Display state tracking
enum DisplayStates {
  TRACK_TITLE,
  START_PLAYING,
  STOP_PLAYING,
  SKIP_TRACK,
  NIGHT_MODE,
  PLAY_DURING_NIGHT_MODE
};

int displayState = TRACK_TITLE; // Initial display state
unsigned int displayStateChangeTime = 0; // Time when the display state was last changed
unsigned int DISPLAY_STATE_DURATION = 5000; // Duration for each display state in milliseconds
bool isDisplayStateChanged = false; // Flag to check if the display state has changed


// initial values for characteristics
String playerName = "GrooveTrail Sensorstation"; // Player name
String currentTrackTitle = "Waiting...";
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
  lcd.setCursor(0, 0);
  lcd.print("PIR Sensor Ready");
  
  
  // Wait for serial if needed but don't block indefinitely
  unsigned long startTime = millis();
  while (!Serial && (millis() - startTime < 3000));
  
  Serial.println("Serial Ready");

  // Initialize BLE
  if (!BLE.begin()) {
    Serial.println("- Starting Bluetooth Low Energy module failed!");
    while (1);
  }

  BLE.setDeviceName(DEVICE_NAME); // Set the device name
  BLE.setLocalName(DEVICE_NAME); // Set the local name of the BLE device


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
 
  BLE.addService(mscService); // Add the service to the BLE stack


  BLE.setAdvertisedService(modeService); // Set the advertised service
  modeService.addCharacteristic(nightModeStatusChar); // Add the night mode status characteristic
  modeService.addCharacteristic(nightModeStartChar); // Add the night mode start time characteristic
  modeService.addCharacteristic(nightModeEndChar); // Add the night mode end time characteristic
  modeService.addCharacteristic(nightModeIsNighttimeChar); // Add the night mode is nighttime characteristic
  modeService.addCharacteristic(ecoModeStatusChar); // Add the eco mode status characteristic
  modeService.addCharacteristic(ecoModeSensorTimeoutChar); // Add the eco mode sensor timeout characteristic
  modeService.addCharacteristic(ecoModeSensorValueChar); // Add the eco mode sensor value characteristic

  nightModeStatusChar.addDescriptor(nightModeStatusDescriptor); // Add the night mode status descriptor
  nightModeStartChar.addDescriptor(nightModeStartDescriptor); // Add the night mode start time descriptor
  nightModeEndChar.addDescriptor(nightModeEndDescriptor); // Add the night mode end time descriptor
  nightModeIsNighttimeChar.addDescriptor(nightModeIsNighttimeDescriptor); // Add the night mode is nighttime descriptor
  ecoModeStatusChar.addDescriptor(ecoModeStatusDescriptor); // Add the eco mode status descriptor
  ecoModeSensorTimeoutChar.addDescriptor(ecoModeSensorTimeoutDescriptor); // Add the eco mode sensor timeout descriptor
  ecoModeSensorValueChar.addDescriptor(ecoModeSensorValueDescriptor); // Add the eco mode sensor value descriptor

  BLE.addService(modeService); // Add the service to the BLE stack

  // Start advertising
  Serial.println("BLE device is now advertising...");
  lcd.println("BLE device is now advertising...");
  BLE.advertise();

  //initial values for characteristics
  playerNameChar.writeValue(playerName);
  trackTitleChar.writeValue(currentTrackTitle);
  trackDurationChar.setValue((uint8_t*)&trackDuration, sizeof(trackDuration));
  trackPositionChar.setValue((uint8_t*)&trackPosition, sizeof(trackPosition));
  mediaStateChar.setValue(&mediaState, sizeof(mediaState));
  contentControlIdChar.setValue(&contentControlId, sizeof(contentControlId));
  mediaControlPointOpcodesSupportedChar.setValue(supportedOpcodes, sizeof(supportedOpcodes));

  delay(1000); // Reduced delay
}

void loop() {
  // Check for a central device connection
  BLEDevice central = BLE.central();

  if (central) {
    // A central device is connected
    Serial.print("Connected to central: ");
    Serial.println(central.address());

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
    lcd.print("Waiting for Bluetooth connection...");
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
      displayState = PLAY_DURING_NIGHT_MODE; // Set display state to PLAY_DURING_NIGHT_MODE
     }
     else {
      // Play music by sending a notification to the raspberry pi
      mediaState = 0x01; // Playing
      mediaStateChar.setValue(&mediaState, sizeof(mediaState));
      displayState = START_PLAYING; // Set display state to START_PLAYING     
     }

      break;
    case STOP:
      mediaState = 0x02; // Paused
      mediaStateChar.setValue(&mediaState, sizeof(mediaState));
      displayState = STOP_PLAYING; // Set display state to STOP_PLAYING

      break;
    case SKIP: {
      // Skip to next track by sending a notification to the raspberry pi
      uint8_t trackChangedFlag = 1;
      trackChangedChar.setValue(&trackChangedFlag, 1); // Track Changed
      trackChangedFlag = 0;
      trackChangedChar.setValue(&trackChangedFlag, 1); //reset flag to 0

      displayState = SKIP_TRACK; // Set display state to SKIP_TRACK
      break;
    }
    case NIGHT_MODE_BUTTON:
      isNightMode = !isNightMode; // Toggle night mode
      nightModeStatusChar.setValue((uint8_t *) &isNightMode, sizeof(isNightMode)); // Update the characteristic value    
      displayState = NIGHT_MODE; // Set display state to NIGHT_MODE

      break;
    case CHANGE_DISPLAY:
      //TODO LCD-Infos durchrotieren
      break;
  }

  // Update the display state change time
  displayStateChangeTime = millis(); // Set the time when the display state was changed
  isDisplayStateChanged = false; // Reset the flag
}


void handleMediaControl() {
  // Read the operation code send from the raspberry pi
  // and set the media state accordingly
  uint8_t opcode = mediaControlPointChar.value()[0];

  switch (opcode) {
    case 0x01: // Play
      mediaState = 0x01; // Playing
      Serial.println("BLE CMD: Play");

      displayState = START_PLAYING; // Set display state to START_PLAYING
      displayStateChangeTime = millis(); // Set the time when the display state was changed
      isDisplayStateChanged = false; // Reset the flag      
      break;
    case 0x02: // Pause (as Stop)
      mediaState = 0x02; // Paused
      Serial.println("BLE CMD: Pause");

      displayState = STOP_PLAYING; // Set display state to STOP_PLAYING
      displayStateChangeTime = millis(); // Set the time when the display state was changed
      isDisplayStateChanged = false; // Reset the flag
      break;
    default:
      Serial.print("Unknown opcode: ");
      Serial.println(opcode);
  }
}

void printNightmodeTimeOnLCD(uint8_t lcdCol, uint8_t lcdRow) {
  // Read the start and end time from the characteristics
  int32_t startTime = nightModeStartChar.value()[0]; // Start time in minutes
  int32_t endTime = nightModeEndChar.value()[0]; // End time in minutes

  // Convert time in minutes to hours:minutes
  int hoursStart = startTime / 60;
  int minutesStart = endTime % 60;
  int hoursEnd = endTime / 60;
  int minutesEnd = endTime % 60;
  String timeString = "From " + String(hoursStart) + ":" + String(minutesStart) + " to " + String(hoursEnd) + ":" + String(minutesEnd);
  lcd.setCursor(lcdCol, lcdRow);
  lcd.print(timeString);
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
      lcd.print(currentTrackTitle);
      lcd.print(padding); // Clear the rest of the line
      break;

    case START_PLAYING:
      lcd.setCursor(0, 0);
      lcd.print("Playback:      ");
      lcd.setCursor(0, 1);
      lcd.print("Starting...    ");
      break;

    case STOP_PLAYING:
      lcd.setCursor(0, 0);
      lcd.print("Playback:      ");
      lcd.setCursor(0, 1);
      lcd.print("Stoping...     ");
      break;

    case SKIP_TRACK:
      lcd.setCursor(0, 0);
      lcd.print("Skipping Song  ");
      lcd.setCursor(0, 1);
      lcd.print(padding); // Clear the rest of the line
      break;

    case NIGHT_MODE:
      lcd.setCursor(0, 0);
      lcd.print("Night Mode: ");
      isNightMode ? lcd.print("ON ") : lcd.print("OFF");
      printNightmodeTimeOnLCD(0, 1); // Display the night mode time on the second row
      break;

    case PLAY_DURING_NIGHT_MODE:
      lcd.setCursor(0, 0);
      lcd.print("Nightmode ON   ");
      lcd.setCursor(0, 1);
      lcd.print("Cannot play music");
      break;
  }

  // Check if the display state duration has passed
  if (!isDisplayStateChanged &&  millis() - displayStateChangeTime > DISPLAY_STATE_DURATION) {
    // Change to the next display state
    displayState = TRACK_TITLE; // Reset to the default state
    isDisplayStateChanged = true; // Reset the flag
  }
}



