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
BLECharacteristic playerNameChar(PLAYER_NAME_UUID, BLERead, 20); // Media Player Name Characteristic - Type: String
BLECharacteristic trackChangedChar(TRACK_CHANGED_UUID, BLENotify, 1); // Track Changed Characteristic - Type: Boolean
BLECharacteristic trackTitleChar(TRACK_TITLE_UUID, BLERead | BLEWrite, 20); // Track Title Characteristic - Type: String
BLECharacteristic trackDurationChar(TRACK_DURATION_UUID, BLERead | BLEWrite, 4); // Track Duration Characteristic - Type: signed Integer 
BLECharacteristic trackPositionChar(TRACK_POSITION_UUID, BLERead | BLEWrite | BLEWriteWithoutResponse, 4); // Track Position in Playlist Characteristic - Type: signed Integer
BLECharacteristic mediaStateChar(MEDIA_STATE_UUID, BLERead | BLEWrite | BLENotify, 1); // Media State Characteristic - Type: 8-bit unsigned integer
BLECharacteristic contentControlIdChar(CONTENT_CONTROL_ID_UUID, BLERead | BLENotify, 1); // Content Control ID Characteristic - 
// Media Control Point Characteristic - Type: 8-bit unsigned integer
BLECharacteristic mediaControlPointChar(MEDIA_CONTROL_POINT_UUID, BLERead | BLEWrite | BLEWriteWithoutResponse, 1); 
// Media Control Point Opcodes Supported Characteristic - 32 bits where the nth bit indicates if the opcode is supported
BLECharacteristic mediaControlPointOpcodesSupportedChar(MEDIA_CONTROL_POINT_OPCODES_SUPPORTED_UUID, BLERead, 4); 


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
#define MOTION_REFRESH_INTERVAL 200


// Global variables

rgb_lcd lcd;
bool lastMotionState = false;
unsigned long lastDebounceTime[5] = {0, 0, 0, 0, 0};
unsigned long lastMotionUpdate = 0;
bool isEcoMode = false; // Flag for Eco Mode
bool isNightMode = false; // Flag for Night Mode

// initial values for characteristics
char *playerName = "GrooveTrail Sensorstation"; // Player name
char *currentTrackTitle = "Waiting...";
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


// Button indexes
enum ButtonIndex {
  PLAY = 0,
  STOP = 1,
  SKIP = 2,
  NIGHT_MODE = 3,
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


  // Start advertising
  Serial.println("BLE device is now advertising...");
  lcd.println("BLE device is now advertising...");
  BLE.advertise();

  //initial values for characteristics
  playerNameChar.setValue(playerName);
  trackTitleChar.setValue(currentTrackTitle);
  trackDurationChar.setValue((uint8_t*)&trackDuration, sizeof(trackDuration));
  trackPositionChar.setValue((uint8_t*)&trackPosition, sizeof(trackPosition));
  mediaStateChar.setValue(&mediaState, sizeof(mediaState));
  contentControlIdChar.setValue(&contentControlId, sizeof(contentControlId));
  mediaControlPointOpcodesSupportedChar.setValue(supportedOpcodes, sizeof(supportedOpcodes));

  delay(1000); // Reduced delay
  lcd.clear();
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

      // checks if raspberry pi has sent a command to the device
      if(mediaControlPointChar.written()) {
        // Read the value of the media control point characteristic
        Serial.print("Media Control Point written: ");
        Serial.println(mediaControlPointChar.value()[0], HEX);
        
        handleMediaControl(); // Handle the media control command
      }

      // Button handling with edge detection
      checkButtons();

      // Motion detection with refresh interval to avoid LCD flicker
      bool currentMotionState = digitalRead(MOTION_PIN);
      unsigned long currentTime = millis();
      

      /*
      if (currentMotionState != lastMotionState && 
          currentTime - lastMotionUpdate > MOTION_REFRESH_INTERVAL) {
            
          mediaState = 0x01;
          mediaStateChar.setValue(&mediaState, sizeof(mediaState));

        lastMotionState = currentMotionState;
        lastMotionUpdate = currentTime;
      }*/

      // Update the LCD display with the current track title
      currentTrackTitle = (char *) trackTitleChar.value();
      lcd.setCursor(0, 0);
      lcd.print("Song Name: ");
      lcd.setCursor(0, 1);
      lcd.print(currentTrackTitle);
    }

    // Central device disconnected
    Serial.println("Central disconnected");
    lcd.clear();
    lcd.setCursor(0, 0);
    lcd.print("Waiting for Bluetooth connection...");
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
      mediaState = 0x01; // Playing
      mediaStateChar.setValue(&mediaState, sizeof(mediaState));
      break;
    case STOP:
      mediaState = 0x02; // Paused
      mediaStateChar.setValue(&mediaState, sizeof(mediaState));
      break;
    case SKIP: {
      // Skip to next track by sending a notification to the raspberry pi
      uint8_t trackChangedFlag = 1;
      trackChangedChar.setValue(&trackChangedFlag, 1); // Track Changed
      trackChangedFlag = 0;
      trackChangedChar.setValue(&trackChangedFlag, 1); //reset flag to 0
      break;
    }
    case NIGHT_MODE:
      //TODO Toggle Nachtmodus (z.B. als Flag)
      break;
    case CHANGE_DISPLAY:
      //TODO LCD-Infos durchrotieren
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
      break;
    case 0x02: // Pause (as Stop)
      mediaState = 0x02; // Paused
      Serial.println("BLE CMD: Pause");
      break;
    default:
      Serial.print("Unknown opcode: ");
      Serial.println(opcode);
  }
}