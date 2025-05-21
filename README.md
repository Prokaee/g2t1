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

## How to Run/Develop

To set up and run the GrooveTrail project locally for development:

1.  **Prerequisites**:
    *   Ensure Docker and Docker Compose are installed on your system.
    *   For Linux (systemd distros like Fedora, Ubuntu):
        ```bash
        sudo systemctl enable docker && sudo systemctl start docker
        ```
    *   (Optional) Install PostgreSQL 17 and pgAdmin4 if you wish to inspect the database directly.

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

3.  **Build and Run Webapp with Docker Compose**:
    *   Navigate to the project's root directory (where `docker-compose.yml` is located).
    *   Run the build command:
        ```bash
        sudo docker-compose up --build
        ```
    *   This will build the backend, frontend, and set up the PostgreSQL database.
    *   The database setup is further managed by `project-setup/groovetraildb-setup.sh`, which ensures the `groovetraildb` database is created with user `groovetrailuser` and password `passwd`, and appropriate privileges are granted. This script is typically orchestrated by the Docker setup or can be run manually if needed after the container starts.

4.  **Accessing the Application**:
    *   **Webapp Backend**: `http://<YOUR_IP>:8080` (or `http://localhost:8080`)
    *   **Webapp Frontend (Development Server)**: If you run the frontend separately for development:
        *   Navigate to `webapp/src/main/frontend`.
        *   Run `npm install` (if you haven't already).
        *   Run `npm start`.
        *   Access at `http://localhost:3000`.
    *   **Swagger API Documentation**: `http://<YOUR_IP>:8080/swagger-ui.html`

5.  **Raspberry Pi Setup**:
    *   The `raspberry_pi` directory contains scripts for setup:
        *   `install.sh`: Sets up the Python virtual environment (`.venv`) and installs dependencies from `requirements.txt`. Run this first.
        *   `configure.sh`:
            *   Reads global variables (Device ID, Room ID, Server Address, etc.) from `config.yaml`.
            *   Initializes the local SQLite database (`groovetrail.db`) for the Raspberry Pi.
            *   Saves the configurations from `config.yaml` into the local database's `statefile` table.
            *   This script should be run after `install.sh` and after `config.yaml` has been properly configured for the specific Raspberry Pi device.

6.  **Arduino (Sensorstation) Setup**:
    *   The Arduino code is located in `arduino/src/main.cpp`.
    *   Develop and flash using VSCode with the PlatformIO extension (recommended).
    *   Each Sensorstation needs a unique ID hardcoded, which is generated and managed via the Webapp.

7.  **Frontend API Generation**:
    *   The frontend API client is generated from the OpenAPI specification.
    *   The `webapp/src/main/frontend/src/generated-skeleton-api/git_push.sh` script is a utility for pushing changes related to the generated API client to a Git repository. It's generally not part of the regular run/develop workflow unless you are modifying the API generation process itself.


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

## Contributors:

- Christian Sillaber
- Michael Brunner
- Clemens Sauerwein
- Andrea Mussmann
- Alexander Blaas
- Zoe Pfister
- Lorenz Brehme
