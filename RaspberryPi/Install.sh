#!/bin/bash
# install.sh – Setup-Skript für Python-Projekt auf dem Raspberry Pi

# Fehlerbehandlung: Bei Fehler abbrechen
set -e

# Farben für bessere Lesbarkeit
GREEN="\033[0;32m"
NC="\033[0m" # No Color

echo -e "${GREEN}>>> Überprüfe virtuelle Umgebung...${NC}"
if [ -d ".venv" ]; then
    read -p "Eine virtuelle Umgebung (.venv) wurde gefunden. Möchtest du sie löschen? (j/n) " answer
    if [ "$answer" != "j" ]; then
        echo "Alte virtuelle Umgebung bleibt bestehen. Skript wird abgebrochen."
        exit 0
    fi
    echo " Lösche alte virtuelle Umgebung..."
    rm -rf .venv
fi

echo -e "${GREEN}>>> Erstelle neue virtuelle Umgebung...${NC}"
python3 -m venv .venv

echo -e "${GREEN}>>> Aktiviere virtuelle Umgebung...${NC}"
# Nur temporär für diesen Lauf
source .venv/bin/activate

echo -e "${GREEN}>>> Aktualisiere pip...${NC}"
pip install --upgrade pip

if [ -f "requirements.txt" ]; then
    echo -e "${GREEN}>>> Installiere Pakete aus requirements.txt...${NC}"
    pip install -r requirements.txt
else
    echo " Keine requirements.txt gefunden überspringe Paketinstallation."
fi

echo -e "${GREEN}Setup abgeschlossen!${NC}"
echo "Um die virtuelle Umgebung später wieder zu aktivieren, verwende:"
echo ">> source .venv/bin/activate <<"
