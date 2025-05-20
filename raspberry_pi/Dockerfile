FROM python:3.11-slim-bullseye

# 1) System-Deps für C-Extensions, SQLite, Bluetooth, Audio-Playback
RUN apt-get update && \
    apt-get install -y --no-install-recommends \
      build-essential \
      python3-venv \
      libffi-dev \
      libasound2-dev \
      alsa-utils \
      portaudio19-dev \
      libsqlite3-dev \
      bluetooth \
      bluez \
      mpg123 \
    && rm -rf /var/lib/apt/lists/*

# 2) Arbeitsverzeichnis
WORKDIR /usr/src/app

# 3) Copy aller Dateien (inkl. app/main/communication/speaker)
COPY . .

# 4) Scripts ausführbar machen
RUN chmod +x configure.sh install.sh

# 5) Port freigeben
EXPOSE 8001

# 6) Entrypoint + Default-Cmd
ENTRYPOINT ["./configure.sh"]
CMD ["bash", "-lc", ".venv/bin/python3 -m main.main"]
