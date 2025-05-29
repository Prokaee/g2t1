# --- Stage 1: Build-Image mit vorgefertigter virtueller Umgebung ---
FROM python:3.11-slim-bullseye AS builder

# System-Deps für C-Extensions, SQLite, Bluetooth, Audio-Playback (Build-Phase)
RUN apt-get update && \
    apt-get install -y --no-install-recommends \
      build-essential \
      python3-venv \
      libffi-dev \
      libasound2-dev \
      portaudio19-dev \
      libsqlite3-dev \
      bluetooth \
      bluez \
      mpg123 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /usr/src/app

# 1) Metadata + Scripts kopieren
COPY install.sh requirements.txt pyproject.toml ./

# 2) Deinen Code kopieren, damit pip install -e . funktioniert
COPY app ./app

# 3) Virtuelle Umgebung anlegen & pip install … einmal beim Build
RUN chmod +x install.sh \
 && bash ./install.sh

# 4) Fertige venv für Stage 2 vorhalten
RUN mkdir -p /output \
 && cp -a .venv /output/.venv

# --- Stage 2: Runtime-Image ---
FROM python:3.11-slim-bullseye

# Laufzeit-Deps (nur das Nötigste)
RUN apt-get update && \
    apt-get install -y --no-install-recommends \
      libasound2 \
      libportaudio2 \
      bluetooth \
      bluez \
      alsa-utils \
      mpg123 \
      libsqlite3-0 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /usr/src/app

# Vorgebaute venv übernehmen
COPY --from=builder /output/.venv .venv

# Deinen kompletten Quellcode kopieren (inkl. configure.sh)
COPY . .

# Entrypoint-Script ausführbar machen
RUN chmod +x configure.sh

# venv-Python in den PATH bringen
ENV PATH="/usr/src/app/.venv/bin:$PATH"

# expose Port für deine App
EXPOSE 8001

# Beim Start nur noch DB-Init + App-Start
ENTRYPOINT ["bash", "configure.sh"]
CMD ["python3", "-m", "main.main"]
