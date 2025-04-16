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

## FIRST USE THE INSTALL.SH SCRIPT TO INSTALL AND UPDATE DEPENDICIY ##

The configure.sh let you set the Webseveradress, room_id and the uniqe ID for the device.

Information about the configure.sh script:
- sets up Database with corrisponding Tables
- start a Python Program that Reads the conf.yaml into the Database -> stateFile.

How to use the configure.sh:
- go to: my/path/to/g2t1/RaspberryPi if you arent there alreddy.
- execute the script with: `./conf.sh`
