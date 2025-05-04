#!/bin/bash
set -e

GREEN="\033[0;32m"
NC="\033[0m" # No Color

bash "./install.sh"

source .venv/bin/activate

echo -e "${GREEN}>>> Initialisiere Datenbank...${NC}"

cd app/
python -m main.configuration.init_database

echo -e "${GREEN}>>> Lese Konfiguration aus config.yaml und speichere sie in die Datenbank...${NC}"
python -m main.configuration.configure_state_file

echo -e "${GREEN}>>> Konfiguration abgeschlossen...${NC}"
