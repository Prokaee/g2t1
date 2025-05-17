#!/bin/bash
set -e

GREEN="\033[0;32m"
NC="\033[0m"

# Pfade innerhalb des Containers
DB_FILE="app/main/database/groovetrail.db"
STATE_FILE="app/main/database/state.json"

if [ ! -f "$DB_FILE" ] || [ ! -f "$STATE_FILE" ]; then
  echo -e "${GREEN}>>> Erster Start: Installation & Initialisierung${NC}"

  # 1) install.sh ausführen (venv anlegen + requirements)
  bash ./install.sh

  # 2) virtualenv aktivieren
  source .venv/bin/activate

  # 3) Datenbank initialisieren
  echo -e "${GREEN}>>> Initialisiere Datenbank…${NC}"
  cd app
  python -m main.configuration.init_database
  cd ..

  # 4) StateFile aus config.yaml schreiben
  echo -e "${GREEN}>>> Schreibe config.yaml in State DB…${NC}"
  cd app
  python -m main.configuration.configure_state_file
  cd ..

  echo -e "${GREEN}>>> Ersts­konfiguration abgeschlossen${NC}"
else
  echo -e "${GREEN}>>> DB & StateFile vorhanden – Setup übersprungen${NC}"
fi

# 5) Haupt-CMD aufrufen (python3 -m main.main)
exec "$@"
