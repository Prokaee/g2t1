// Project: GrooveTrail
// File: main.cpp

#include <rgb_lcd.h> // Grove LCD library
#include <ArduinoBLE.h> // Arduino Low Energy Bluetooth library

#include "ble_helper.h" // UUIDs for BLE characteristics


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


// Global variables
String raspberryPiAddress = ""; // MAC address of the Raspberry Pi
rgb_lcd lcd;
String padding  = "                "; // Padding for LCD display
bool lastMotionState = false;
unsigned long lastDebounceTime[5] = {0, 0, 0, 0, 0};
unsigned long lastMotionUpdate = 0;
unsigned long sensorTimeoutTimer = 0; // Sensor timeout for eco mode
bool isMotionTimout = false; // Flag for motion timeout
//bool isEcoMode = false; // Flag for Eco Mode
//bool isNightMode = false; // Flag for Night Mode
//bool isNightTime = false; // Flag for Night Time
//bool isPlaylistActive = false; // Flag for Playlist Active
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
  setup_advertising(); // Setup advertising with the defined characteristics
  

  // Start advertising
  Serial.println("BLE device is now advertising...");
  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.println("Groovetrail rdy ");
  lcd.setCursor(0, 1);
  lcd.print("Advertising...");  
  BLE.advertise();



  delay(1000); // Reduced delay
}

void loop() {
  // Check for a central device connection
  BLEDevice central = BLE.central();

  if (central) {
    // A central device is connected
    Serial.print("Connected to central: ");
    Serial.println(central.address());
    
    initialize_char_values(); // Initialize characteristic values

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

      if(ecoModeStatusChar.value()) {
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
  /*
  // Check if the night mode status characteristic has been written to
  if (nightModeStatusChar.written()) {
    // Read the value of the night mode status characteristic
    Serial.print("Night Mode Status written: ");
    Serial.println(nightModeStatusChar.value()[0], HEX);   
    nightModeStatusChar.value() = nightModeStatusChar.value()[0]; // Update the night mode status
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
    */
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
    if(nightModeStartChar.value() && nightModeIsNighttimeChar.value()) {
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
    case NIGHT_MODE_BUTTON: {
      uint8_t isNightMode = nightModeStartChar.value(); 
      isNightMode = !isNightMode; // Toggle night mode status
      nightModeStatusChar.setValue((uint8_t *) &isNightMode, sizeof(isNightMode)); // Update the characteristic value    
      setDisplayState(NIGHT_MODE); // Set display state to NIGHT_MODE
      lcd.clear(); // Clear the LCD display
      break;
    }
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
      nightModeStartChar.value() ? lcd.print("ON  ") : lcd.print("OFF ");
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
      ecoModeStatusChar.value()[0] ? lcd.print("ON ") : lcd.print("OFF");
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
  if(isPlaylistActiveChar.value()) {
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