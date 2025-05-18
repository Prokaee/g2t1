# full deploy - Brief Description

**Purpose**  
Automates the entire Raspberry Pi setup from zero to a running GrooveTrail container, what is does:

1. Ensures system prerequisites are installed (Docker, Docker Compose, Python3, etc.)  
2. Clones (or updates) the private GitLab repo and checks out the correct branch  
3. Runs `install.sh` to set up Python dependencies  
4. Copies your `config.yaml` into the app directory  
5. Builds and starts all Docker containers via `docker compose`

**How to use**  
1. Place your **SSH private key** (`~/.ssh/id_ed25519`) on the Pi and ensure your **public key** is registered in GitLab.  
2. Download or create a valid `config.yaml` next to `full_deploy.sh`.  
3. Might have to Make the script executable:  
   ```bash
   chmod 777 full_deploy.sh
   chmod 600 config.yaml

# how to just let it run in docker

1. docker compose up --build -d rpi_app to build the docker
2. docker compose logs -f rpi_app to get live logs


# install.sh – Brief Description

This install Script installs the `.venv` environment and the necessary dependencies for Python. 

Information about the install script:
- Checks if a virtual environment (.venv) exists and prompts asks you if it should be deleted.
- Creates a new virtual environment and activates it.
- Updates pip and installs all dependencies from requirements.txt (Everything we need for the Project).

How to use the Install script:
- go to: my/path/to/g2t1/RaspberryPi
- execute the script with: `sudo ./install.sh`


# configure.sh - Brief Desciption

## USESES THE INSTALL.SH SCRIPT TO INSTALL AND UPDATE DEPENDICIYS ##

The configure.sh let you set the Webseveradress, room_id and the uniqe ID for the device.

Information about the configure.sh script:
- sets up Database with corrisponding Tables
- start a Python Program that Reads the conf.yaml into the Database -> stateFile.

How to use the configure.sh:
- go to: my/path/to/g2t1/RaspberryPi if you arent there alreddy.
- execute the script with: `./conf.sh`
