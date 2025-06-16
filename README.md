# GrooveTrail - Distributed Smart Audio System

## Introduction

GrooveTrail is an innovative distributed smart audio system designed to provide a seamless, hands-free, and headphone-free music experience across multiple rooms and locations. This project is developed as part of the **PS Software Engineering SS2025** course at the University of Innsbruck. It aims to deliver a smart, configurable, and user-friendly audio solution, managed centrally via a web application and locally through sensor stations.

## Wiki

For detailed documentation, project progress, and team collaboration, please visit our official project Wiki:
[GrooveTrail Project Wiki](https://git.uibk.ac.at/informatik/qe/swa_swe/swe/swess25/group2/g2t1/-/wikis/home)

## Key Features

GrooveTrail offers a range of features designed for a modern audio experience:

*   **Distributed Audio Playback**: Enjoy synchronized music across multiple rooms, managed by a central system.
*   **Smart Sensor Stations**: Arduino-based stations in each room allow local playback control (play, stop, skip), display current track information, and feature motion detection.
*   **EcoMode**: Automatically starts/stops music playback based on room occupancy detected by motion sensors, saving energy.
*   **NightMode**: Deactivates motion sensors and playback during predefined night hours for an undisturbed environment.
*   **Timed Playback**: Schedule music to play at specific times, perfect for wake-up alarms or setting ambiance for business hours.
*   **Central Web Application**:
    *   Manage playlists (create, edit, share, favorite).
    *   Control playback across different "GrooveTrail Nets" (logical groupings of rooms/buildings) and "GrooveTrail Clusters" (sub-units within a Net).
    *   Configure system settings, including EcoMode, NightMode, and Timed Playback for Nets or Clusters.
    *   Visualize and manage the physical and logical topology of the audio system.
*   **User Role Management**:
    *   **System Admin**: Manages users, buildings, and GrooveTrail Nets.
    *   **Net Admin**: Manages users within their assigned Net(s), configures rooms, Raspberry Pis, sensor stations, and Net/Cluster-wide settings.
    *   **Net User**: Creates and manages personal playlists, controls playback in their assigned Nets/Clusters, and can configure NightMode/Timed Playback.
*   **Notifications**: Users receive relevant notifications for system events and changes affecting them.
*   **Logging & Fault Tolerance**: Comprehensive logging for system events and designed to handle potential failures in communication or power.

## System Architecture

GrooveTrail consists of three main components:

1.  **GrooveTrail Sensorstation**:
    *   **Hardware**: Arduino Nano 33 BLE, 5 physical buttons, LCD display, Infrared PIR motion sensor.
    *   **Functionality**: Provides local user interaction for playback control (play, stop, skip song). Displays current track title and system status. Detects motion to trigger EcoMode functionalities. Communicates with a Raspberry Pi via Bluetooth Low Energy (BLE).

2.  **GrooveTrail Raspberry Pi**:
    *   **Hardware**: Raspberry Pi 3B or 4.
    *   **Software**: Raspberry Pi OS, Python (>= 3.12), `bleak` library.
    *   **Functionality**: Acts as an access point. Manages playback for one or more rooms/speakers within its assigned Cluster. Receives commands from the Webapp and data from Sensorstations. Streams audio to Bluetooth speakers. Stores a local cache of playlists and songs.

3.  **GrooveTrail Webapp**:
    *   **Backend**: Java 21, Spring Boot.
    *   **Frontend**: React with TypeScript, PrimeReact.
    *   **Database**: PostgreSQL.
    *   **Functionality**: Serves as the central control hub. Users can manage their accounts, create and curate playlists, define GrooveTrail Nets and Clusters, assign devices (Raspberry Pis, Sensorstations) to rooms, and control playback settings across the system.

These components work together to create a distributed system where music playback can follow users, adapt to their presence, and be configured to their preferences.

## Technology Stack

*   **Sensorstation (Arduino)**:
    *   Language: C/C++
    *   IDE: VSCode with PlatformIO (recommended)
    *   Communication: Bluetooth Low Energy (BLE) using GATT services.
*   **Raspberry Pi (Accesspoint)**:
    *   Language: Python (>= 3.12)
    *   Libraries: `bleak` (for BLE communication with Sensorstations), `SQLAlchemy` (for local DB), `aiohttp` (for REST communication with Webapp).
*   **Webapp (Backend)**:
    *   Language: Java 21
    *   Framework: Spring Boot (including Spring Security, Spring Data JPA)
    *   Database: PostgreSQL
    *   API: OpenAPI 3 for REST API documentation.
*   **Webapp (Frontend)**:
    *   Language: TypeScript
    *   Framework/Library: React
    *   UI Components: PrimeReact
*   **General**:
    *   Version Control: GitLab
    *   Containerization: Docker, Docker Compose
    *   Build Tool (Backend): Maven
    *   Build Tool (Frontend): npm
    *   Code Quality: SonarQube

## How to Run/Develop the Webapp

To set up and run the GrooveTrail project locally for development:

1.  **Prerequisites**:
    *   Ensure Docker and Docker Compose are installed on your system.
    *   For Linux (systemd distros like Fedora, Ubuntu):
        ```bash
        sudo systemctl enable docker && sudo systemctl start docker
        ```
    *   Ensure PostgreSQL 17 is installed and configured correctly (Read your OS Docs)
    *   (Optional) Install pgAdmin4 if you wish to inspect the database directly.

2.  **IP Configuration**:
    *   Before building, you need to configure your local IP address in the project files to ensure the frontend can communicate with the backend.
    *   Find your server's IP address (e.g., on Linux: `ip a | grep inet`).
    *   Update `<YOUR_IP>` in the following files:
        *   `webapp/src/main/resources/application.properties`:
            ```properties
            cors.allowed-origins=http://localhost:3000,http://<YOUR_IP>:3000
            ```
        *   `webapp/src/main/frontend/.env`:
            ```env
            REACT_APP_BACKEND_SERVER_URL=http://<YOUR_IP>:8080
            ```
        *   `webapp/src/main/frontend/package.json`:
            ```json
            "proxy": "http://<YOUR_IP>:8080"
            ```
    * For each RaspberryPi you are using make sure to add its IP address to this field as well:
            ```properties
            cors.allowed-origins=http://localhost:3000,http://<YOUR_IP>:3000, [http://<RASPBERRYPI_IP>, ...]
            ```
3.  **Build and Run Webapp with Docker Compose**:
    * Make sure you have maven installed
    * Make sure you have npm installed
    *   Navigate to the project's root directory (where `docker-compose.yml` is located).
    *   Run the build command:
        ```bash
        sudo docker-compose up --build
        ```
    *   This will build the backend, frontend, and set up the PostgreSQL database.
    *   If you have problems with your database (e.g. user priviledge issues) try the following step:  
        Run the script in `project-setup/groovetraildb-setup.sh`, which ensures the `groovetraildb` database is created with user `groovetrailuser` and password `passwd`, and appropriate privileges are granted. This script is typically orchestrated by the Docker setup or can be run manually if needed after the container starts.

    
    > ⚠️ **Important:** Please also read the setup instructions to get further tips for your first groovetrail setup in documentation/setup/groovetrail-first-setup.md
    


4.  **Accessing the Application outside Docker**:
    *   **Webapp Backend**: `http://<YOUR_IP>:8080` (or `http://localhost:8080`)
        * Navigate to `webapp`.
        * Run `mvn spring-boot:run`
    *   **Webapp Frontend (Development Server)**: If you run the frontend separately for development:
        *   Navigate to `webapp/src/main/frontend`.
        *   Run `npm install` (if you haven't already).
        *   Run `npm start`.
        *   Access at `http://localhost:3000`.
    *   **Swagger API Documentation**: `http://<YOUR_IP>:8080/swagger-ui.html`

## How to Run/Develop the Raspberry Pi & Arduino Components

This section outlines the setup and development process (more detailed) for the Raspberry Pi (Accesspoint) and Arduino (Sensorstation) components of GrooveTrail.

### Raspberry Pi (Accesspoint)

The Raspberry Pi runs an `asyncio`-based Python application responsible for communicating with Sensorstations via BLE, interacting with the central Webapp via REST, managing local playback, and potentially serving local API endpoints. It's designed to be deployed and managed using Docker for consistency.

#### Setup & Management Scripts

These scripts are located in the `raspberryPi` directory and help automate the setup and configuration process.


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






**Default Users**:
You can log in with the following credentials:
*   Username: `admin`, Password: `passwd` (SYSTEM_ADMIN)
*   Username: `user1`, Password: `passwd` (NET_ADMIN)
*   Username: `user2`, Password: `passwd` (NET_USER)
*   Username: `elvis`, Password: `passwd` (SYSTEM_ADMIN)

## Testing

Quality assurance is a key aspect of the GrooveTrail project.

*   **Test Coverage**:
    *   **Webapp (Backend)**: A minimum test coverage of 65% is targeted, verified using JUnit tests and SonarQube.
    *   **Raspberry Pi (Accesspoint)**: Sufficient unit test coverage is required.
*   **Testing Approach**:
    *   Unit tests are written for individual components and services.
    *   Integration tests will be developed to ensure components interact correctly.
    *   End-to-end testing scenarios will be defined and executed manually or with automation tools where feasible.
*   **SonarQube**:
    *   SonarQube is integrated into the development workflow to continuously monitor code quality, identify bugs, vulnerabilities, and code smells in the Webapp's backend (Java code).

## Dev Team

- Aaron Groß
- Alexander Heim
- Elias Kogler
- Gregor Holzer
- Leon Kiss
- Michael Prokop

## AI Tool Usage

The following AI-based tools were used as support during the development of this project:

- **Google AI Studio (Gemini 2.5 Pro)**: Code refinement, bug fixing and code suggestions. Creative writing.
- **Jetbrains AI Assistant**: Used for live inline suggestions.
- **ChatGPT o3 and o4-mini-high**: Problem finding and bug analysis.
- **ChatGPT 4o**: Suggesting solutions to fix git nuisances.

# Derived from Skeleton Project

This project is derived from the "swe-skeleton" project provided by the University of Innsbruck for the Software Engineering course. The skeleton provided a foundational structure for a Spring Boot and React application, including JWT authentication, basic user management, and OpenAPI integration.

**Original skeleton project readme:**

## swe-skeleton

SKEL: Skeleton Project
This project provides a starting point for development of projects during the
course "Software Engineering". It is a simple web application offering nearly
no "real" functionality. Its main purpose is to help you getting started quickly
by providing a suitable starting point.
It utilizes Spring Boot and is configured as a Maven web application project with:

This project works with Java 21.
Execute "mvn spring-boot:run" to start the skeleton project and install
required js libraries.
Change .env.example to .env (can be found in src/main/frontend) and check
that the URL is set to "localhost:8080" before starting the frontend.
Execute "npm start" in the folder src/main/frontend to start the frontend,
which you can access at http://localhost:3000/ ([see also frontend README](./src/main/frontend/))

This project integrates Springdoc OpenAPI with Swagger UI. You can access the generated API documentation
at: http://localhost:8080/swagger-ui.html.

Further, this project automatically generates the frontend API based on the OpenAPI specification. Generation is done
during `mvn clean install` or through `mvn generate-sources`. The generated API is placed at
`src/main/frontend/src/generated-skeleton-api` folder. The generated API is based on the OpenAPI specification located
in `src/main/resources/openapi.json`. Make sure to update this file to reflect the current API specification or modify
the `pom.xml` file to pull the latest one from the skeleton project via HTTP.

You can log in with:

- "admin" and "passwd"
- "user1" and "passwd"
- "user2" and "passwd"
- "elvis" and "passwd"

Feel free to use this skeleton project as you see fit - but keep in mind that
this project is primarily provided to be used for educational purposes. Don't
use it for production!

## Debugging React

This project contains run configurations to debug the frontend for both IntelliJ/WebStorm and Visual
Studio Code (see `.run` and `.vscode/launch.json` respectively). By default, it will launch the
`chrome` browser and start npm using `npm start`, but you can change this in the run configuration
if necessary (
see https://www.jetbrains.com/help/idea/run-debug-configuration-javascript-debug.html
and https://code.visualstudio.com/docs/typescript/typescript-debugging). After that, you can set
breakpoints in your React code and debug it as you would with Java code.
Further, we recommend installing the React Developer tools, available for firefox and chromium based
browsers (https://react.dev/learn/react-developer-tools).

## GrooveTrail-Developers:
- Elias Kogler (Frontend Development)
- Alexander Heim (Frontend Development)
- Gregor Holzer (Backend Development)
- Leon Kiss (Backend Development)
- Michael Prokop (Hardware Development RPI)
- Aaron Groß (Hardware Development RPI & Arduino)

## Other Contributors (Skeleton Project):
- Christian Sillaber
- Michael Brunner
- Clemens Sauerwein
- Andrea Mussmann
- Alexander Blaas
- Zoe Pfister
- Lorenz Brehme
