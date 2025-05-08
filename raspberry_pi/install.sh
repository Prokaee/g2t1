#!/bin/bash
# install.sh – Setup-Skript für Python-Projekt auf dem Raspberry Pi

# Fehlerbehandlung: Bei Fehler abbrechen
set -e

# Farben für bessere Lesbarkeit
GREEN="\033[0;32m"
NC="\033[0m" # No Color

echo -e "${GREEN}>>> Überprüfe virtuelle Umgebung...${NC}"
if [ ! -d ".venv" ]; then
    echo -e "${GREEN}>>> Erstelle neue virtuelle Umgebung...${NC}"
    python3 -m venv .venv
else
    echo "Virtuelle Umgebung bereits vorhanden. Überspringe Erstellung."
fi

echo -e "${GREEN}>>> Aktiviere virtuelle Umgebung...${NC}"
source .venv/bin/activate

echo -e "${GREEN}>>> Aktualisiere pip...${NC}"
pip install --upgrade pip

echo -e "${GREEN}>>> Installiere Pakete aus requirements.txt...${NC}"
pip install -r requirements.txt

echo -e "${GREEN}>>> Installiere dein Package im editable Modus...${NC}"
pip install -e .

echo -e "${GREEN}>>> Installation abgeschlossen!${NC}"
