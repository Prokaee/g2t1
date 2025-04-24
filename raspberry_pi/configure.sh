#!/bin/bash
set -e


GREEN="\033[0;32m"
NC="\033[0m" # No Color

sudo python -m venv .venv

sudo bash "./install.sh"

source .venv/bin/activate

echo -e "${GREEN}>>> Lese Globale Variabeln aus Config.yaml...${NC}"

# Globale Vars 
export DEVICE_ID=$(grep "^webapp_assigned_device_id:" config.yaml | cut -d ":" -f2- | xargs)
export DEVICE_ROOM_ID=$(grep "^device_room_id:" config.yaml | cut -d ":" -f2- | xargs)
export CLUSTER_ID=$(grep "^cluster_id:" config.yaml | cut -d ":" -f2- | xargs)
export ECHO_MODE_TIMEOUT=$(grep "^echo_mode_timeout:" config.yaml | cut -d ":" -f2- | xargs)
export WEB_SERVER_ADDRESS=$(grep "^web_server_address:" config.yaml | cut -d ":" -f2- | xargs)
export WEB_SERVER_PORT=$(grep "^web_server_port:" config.yaml | cut -d ":" -f2- | xargs)

echo -e "${GREEN}>>> Initialisiere Datenbank...${NC}"

cd app/
python -m main.configuration.init_database

echo -e "${GREEN}>>> Speichere Konfigurationen in Datenbank...${NC}"
python -m main.configuration.configure_state_file

echo -e "${GREEN}>>> Konfiguration abgeschlossen...${NC}"