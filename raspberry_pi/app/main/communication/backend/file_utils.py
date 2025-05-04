import os

SONG_DIRECTORY = "media/songs"

def ensure_song_dir():
    os.makedirs(SONG_DIRECTORY, exist_ok=True)

def save_file(path: str, data: bytes):
    with open(path, "wb") as f:
        f.write(data)

def parse_metadata_from_filename(filename: str):
    title = filename[:-4]
    artist = "Unknown"; seconds = None
    if " - " in title:
        parts = title.split(" - ")
        if len(parts)==3:
            title, artist, sec = parts; artist=artist.strip()
            try: seconds=int(sec.strip())
            except: pass
    return title, artist, seconds
