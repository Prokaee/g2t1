## How to Run/Develop the Raspberry Pi & Arduino Components

This section outlines the setup and development process (more detailed) for the Raspberry Pi (Accesspoint) and Arduino (Sensorstation) components of GrooveTrail.

### Raspberry Pi (Accesspoint)

The Raspberry Pi runs an `asyncio`-based Python application responsible for communicating with Sensorstations via BLE, interacting with the central Webapp via REST, managing local playback, and potentially serving local API endpoints. It's designed to be deployed and managed using Docker for consistency.

#### Setup & Management Scripts

These scripts are located in the `RaspberryPi` directory (or a similar path within your project structure, e.g., `g2t1/RaspberryPi`) and help automate the setup and configuration process.

**1. `full_deploy.sh` - Automated Full System Deployment**

*   **Purpose:** This script automates the entire Raspberry Pi setup, transforming a bare system (or updating an existing one) to run the GrooveTrail Python application within Docker containers.
    **Disclaimer: This script can take a while**
*   **Key Operations:**
    1.  **System Prerequisites:** Ensures essential tools like Docker, Docker Compose, and Python 3 are installed and up-to-date.
    2.  **Repository Management:** Clones your private GrooveTrail GitLab repository. If it already exists, it fetches the latest changes and checks out the specified branch.
    3.  **Python Environment:** Executes `install.sh` (see below) to set up the Python virtual environment and install necessary dependencies *for scripts or tools run outside Docker*. The main application's dependencies are managed within its Docker image.
    4.  **Configuration:** Copies your `config.yaml` file into the application directory. This file is crucial for device-specific settings.
    5.  **Container Orchestration:** Builds the Docker image for the Python application and starts all required services (e.g., `rpi_app`) using `docker compose up --build -d`.
*   **Prerequisites & Setup for `full_deploy.sh`:**
    A fresh Raspberry pi Installation with the operatingsystem Raspberry OS Light is strongly recommended for Performance reasons.
    1.  **SSH Access to GitLab:**
        *   Place your **SSH private key** (e.g., `~/.ssh/id_ed25519`) on the Raspberry Pi.
        *   Ensure your corresponding **SSH public key** is registered in your GitLab account.
    2.  **Configuration File (`config.yaml`):**
        *   Create or obtain a valid `config.yaml` containing device-specific settings (Device ID, Room ID, Server Address, etc.).
        *   Place this `config.yaml` in the same directory as `full_deploy.sh` the directory name can have any name except g2t1 otherwise problems with git can occure.
    3.  **Script Permissions:**
        *   Make the deployment script executable and secure your configuration file:
            ```bash
            chmod +x full_deploy.sh
            chmod 600 config.yaml 
            ```
            *(Note: `chmod 755` or `+x` is generally sufficient and safer than `chmod 777` for executables.)*
*   **How to Use `full_deploy.sh`:**
    1.  Navigate to the directory containing `full_deploy.sh` and `config.yaml`.
    2.  Execute the script:
        ```bash
        ./full_deploy.sh
        ```
    After successful execution, the GrooveTrail Python application should be running inside a Docker container.

**2. `install.sh` - Python Environment & Dependency Setup (Host/Scripts)**

*   **Purpose:** This script primarily sets up a Python virtual environment (`.venv`) on the Raspberry Pi host system. This environment is used for running local Python scripts (like parts of `configure.sh` or other utility scripts) that might not run inside the main application's Docker container. The main application's Python dependencies are managed by its `Dockerfile` and `requirements.txt`.
*   **Key Operations:**
    1.  **Environment Check:** Verifies if a `.venv` directory already exists and prompts for recreation if needed.
    2.  **Environment Creation & Activation.**
    3.  **Dependency Installation:** Updates `pip` and installs packages from a `requirements.txt` (this `requirements.txt` might be specific to host-run scripts, distinct from the one used for the Dockerized application).
*   **How to Use `install.sh`:**
    1.  Navigate to the directory containing `install.sh` (e.g., `g2t1/RaspberryPi`).
    2.  Execute: `./install.sh` (Typically does not require `sudo` for user-level virtual environments).

**3. `configure.sh` - Device Configuration & Database Setup**

*   **Purpose:** Facilitates initial device-specific configuration, reading from `config.yaml` and populating a local persistent store (e.g., an SQLite database) that the main Python application will use.
*   **Key Operations:**
    1.  **Configuration Loading:** Reads `config.yaml` for settings like Webserver Address, `room_id`, and Device ID.
    2.  **Database/State Initialization:** Executes a Python program (using the venv set up by `install.sh`) to:
        *   Initialize the local SQLite database (e.g., `groovetrail.db`) if it doesn't exist.
        *   Create necessary tables (e.g., a `statefile` table).
        *   Store the configurations from `config.yaml` into this database. The main application (running in Docker) will then read its configuration from this persistent store.
*   **How to Use `configure.sh`:**
    1.  Ensure `config.yaml` is present and correctly configured.
    2.  Navigate to the directory containing `configure.sh`.
    3.  Execute: `./configure.sh`

#### Running & Managing the Python Application with Docker Compose

Once the initial setup is done (e.g., via `full_deploy.sh` or manual steps), the Python application runs inside a Docker container, managed by Docker Compose.

*   **Service Name:** Assume the service in `docker-compose.yaml` is named `rpi_app`. Adjust commands if your service name differs.

*   **Starting the Application:**
    *   If not already running (e.g., after a reboot or manual stop):
        ```bash
        docker compose up -d rpi_app 
        ```
    *   To rebuild the image (e.g., after code changes) and then start:
        ```bash
        docker compose up --build -d rpi_app
        ```

*   **Viewing Live Logs:**
    *   To monitor the application's output:
        ```bash
        docker compose logs -f rpi_app
        ```

*   **Stopping the Application (Graceful Shutdown):**
    *   The Python application is designed to handle `SIGTERM` (sent by Docker on stop/down) and `SIGINT` (Ctrl+C if attached) for a graceful shutdown. This ensures that connections are closed properly, state is saved if necessary, and background tasks are cleaned up.
    *   To stop the application container(s):
        ```bash
        docker compose down 
        ```
        or
        ```bash
        docker stop <container_id_or_name_of_rpi_app>
        ```

### Development Workflow

1. **Pull the latest changes** from your Git repository.
2. **Reset the database**

   * If you’ve previously run the app in Docker, delete the Docker volume:

     ```bash
     docker compose down -v
     ```
   * If you ran it without Docker, remove the local database file:

     ```bash
     rm path/to/app/main/database/groovetrail.db
     ```
3. **Install system-wide dependencies** (if not already present):

   ```bash
   sudo apt update
   sudo apt install mpg123 python3-venv sqlite3
   ```
4. **Run the host setup script**:

   ```bash
   ./install.sh
   ```
5. **Run the configuration script** (re-runnable if needed):

   ```bash
   ./configure.sh
   ```
6. **Start the application**:

   ```bash
   python3 -m main.main
   ```


### Arduino (Sensorstation) Setup

*   The Arduino code is located in the `arduino/src/main.cpp` directory (or a similar path within your project, e.g., `g2t1/arduino_sensorstation/src/main.cpp`).
*   **Development Environment:** VSCode with the PlatformIO extension is highly recommended for ease of development, library management, and flashing the firmware.
*   **Flashing:** Use PlatformIO's "Upload" functionality to flash the compiled code to the Arduino Nano 33 BLE.
*   **Unique ID:** Each Sensorstation requires a unique identifier the variables name is `ARDUINO_ID`. This ID is typically hardcoded into the Arduino firmware. The Webapp should provide a way to generate or assign these IDs, which then need to be manually updated in the `main.cpp` file before flashing each respective Sensorstation.


### Bluetooth Low Energy

*   For all Information regard BLE refer to the README on the Arduino project
