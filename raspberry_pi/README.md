# Raspberry Pi Setup & Management Scripts

This document provides an overview and usage instructions for the scripts designed to set up and manage the GrooveTrail application on a Raspberry Pi.

---

## `full_deploy.sh` - Automated Full System Deployment

**Purpose:**
This script automates the entire Raspberry Pi setup process, transforming a bare system into one running the GrooveTrail application within Docker containers.

**Key Operations:**

1.  **System Prerequisites:** Ensures essential tools like Docker, Docker Compose, and Python 3 are installed and up-to-date.
2.  **Repository Management:** Clones the private GrooveTrail GitLab repository. If the repository already exists, it fetches the latest changes and checks out the specified branch.
3.  **Python Environment:** Executes `install.sh` to set up the Python virtual environment and install necessary dependencies.
4.  **Configuration:** Copies your `config.yaml` file into the application directory.
5.  **Container Orchestration:** Builds and starts all required Docker containers using `docker-compose`.

**Prerequisites & Setup:**

1.  **SSH Access to GitLab:**
    *   Place your **SSH private key** (e.g., `~/.ssh/id_ed25519`) on the Raspberry Pi.
    *   Ensure your corresponding **SSH public key** is registered in your GitLab account to allow cloning the private repository.
2.  **Configuration File:**
    *   Download or create a valid `config.yaml` file.
    *   Place this `config.yaml` in the same directory as the `full_deploy.sh` script.
3.  **Script Permissions:**
    *   Make the deployment script executable and secure your configuration file:
      ```bash
      chmod +x full_deploy.sh
      chmod 600 config.yaml
      ```
      *Note: `chmod 777` is generally not recommended for security reasons. `+x` (or `755`) is usually sufficient for executables.*

**How to Use:**

1.  Navigate to the directory containing `full_deploy.sh` and `config.yaml`.
2.  Execute the script:
    ```bash
    ./full_deploy.sh
    ```

---

## Running the Application with Docker Compose (Manual Steps)

If you prefer to manage the Docker containers manually after the initial setup or for development purposes:

1.  **Build and Start Containers:**
    To build the Docker images (if they don't exist or need updating) and start the application in detached mode:
    ```bash
    docker compose up --build -d rpi_app
    ```
    *(Replace `rpi_app` with the actual service name defined in your `docker-compose.yaml` if different.)*

2.  **View Live Logs:**
    To monitor the live logs of the application container:
    ```bash
    docker compose logs -f rpi_app
    ```
    *(Again, replace `rpi_app` if your service name differs.)*

---

## `install.sh` - Python Environment & Dependency Setup

**Purpose:**
This script is responsible for creating a dedicated Python virtual environment (`.venv`) and installing all project-specific dependencies.

**Key Operations:**

1.  **Environment Check:** Verifies if a `.venv` directory already exists. If found, it prompts the user whether to delete and recreate it.
2.  **Environment Creation:** Creates a new Python virtual environment.
3.  **Activation & Updates:** Activates the newly created environment.
4.  **Dependency Installation:** Updates `pip` (the Python package installer) and then installs all packages listed in the `requirements.txt` file.

**How to Use:**

1.  Navigate to the application's root directory on the Raspberry Pi:
    ```bash
    cd /my/path/to/g2t1/RaspberryPi
    ```
    *(Adjust the path according to your project structure.)*
2.  Execute the script. Using `sudo` might be necessary depending on system configuration and permissions for global package installations if any were needed (though typically for venv it's not):
    ```bash
    ./install.sh
    ```
    *Note: Running `./install.sh` without `sudo` is generally preferred for managing user-level virtual environments unless specific global actions are intended and understood.*

---

## `configure.sh` - Device Configuration & Database Setup

**Purpose:**
The `configure.sh` script facilitates the initial configuration of the device, including setting essential parameters and preparing the database.
**Important: This script internally utilizes `install.sh` to ensure all Python dependencies are correctly installed and up-to-date before proceeding with configuration tasks.**

**Key Operations:**

1.  **User Configuration:** Prompts the user to input or confirm:
    *   Webserver Address
    *   `room_id`
    *   Unique Device ID
2.  **Database Initialization:** Sets up the local database and creates the necessary tables for the application.
3.  **State Persistence:** Executes a Python program that reads the `config.yaml` (and potentially other state information) and populates the database, effectively creating or updating the `stateFile` or its equivalent within the database.

**How to Use:**

1.  Ensure you are in the application's root directory:
    ```bash
    cd /my/path/to/g2t1/RaspberryPi
    ```
    *(Adjust path as needed.)*
2.  Execute the script:
    ```bash
    ./configure.sh
    ```
    *(Note: The original script was named `conf.sh` in one place. I've standardized to `configure.sh` for clarity, assuming this is the intended name. If it's indeed `conf.sh`, adjust accordingly.)*

