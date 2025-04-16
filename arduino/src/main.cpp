#include <rgb_lcd.h> // Grove LCD library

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

// Button state tracking
bool lastButtonState[5] = {HIGH, HIGH, HIGH, HIGH, HIGH}; // Initialize to HIGH (not pressed) for INPUT_PULLUP


void checkButtons();
void handleButtonAction(int buttonIndex);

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
  Serial.println("Waiting for Motion!");
  
  delay(1000); // Reduced delay
  lcd.clear();
}

void loop() {
  // Motion detection with refresh interval to avoid LCD flicker
  bool currentMotionState = digitalRead(MOTION_PIN);
  unsigned long currentTime = millis();
  
  if (currentMotionState != lastMotionState && 
      currentTime - lastMotionUpdate > MOTION_REFRESH_INTERVAL) {
    
    lcd.setCursor(0, 0);
    if (currentMotionState) {
      lcd.print("Motion Detected!");
      Serial.println("Motion detected");
    } else {
      lcd.print("No Motion        ");
    }
    
    lastMotionState = currentMotionState;
    lastMotionUpdate = currentTime;
  }
  
  // Button handling with edge detection
  checkButtons();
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
  // Implement button-specific functionality here
  switch (buttonIndex) {
    case PLAY:
      // Add play functionality
      break;
    case STOP:
      // Add stop functionality
      break;
    case SKIP:
      // Add skip functionality
      break;
    case NIGHT_MODE:
      // Add night mode functionality
      break;
    case CHANGE_DISPLAY:
      // Add display change functionality
      break;
  }
}