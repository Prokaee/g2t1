#!/bin/bash
# install.sh - Ein Setup-Skript für die virtuelle Umgebung und alle Dependencies

# Fehlerbehandlung: Bei Fehler sofort abbrechen
set -e


if [ -d ".venv" ]; then
    read -p "Eine virtuelle Umgebung (.venv) wurde gefunden. Möchtest du sie löschen? (j/n) " answer
    if [ "$answer" != "j" ]; then
        echo "Alte virtuelle Umgebung bleibt bestehen. Skript wird abgebrochen."
        exit 0
    fi
    echo "Lösche alte virtuelle Umgebung..."
    rm -rf .venv
fi

echo "Erstelle eine neue virtuelle Umgebung..."
python3 -m venv .venv

echo "Aktiviere die virtuelle Umgebung..."
# for venv
source .venv/bin/activate

echo "Aktualisiere pip..."
pip install --upgrade pip

echo "Setup abgeschlossen!"
echo "Um die virtuelle Umgebung zu aktivieren, führe in deiner Shell aus:"
echo "source .venv/bin/activate"
