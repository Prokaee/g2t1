
# import asyncio
# from sqlalchemy.ext.asyncio import AsyncSession
# from typing import Dict, List

# from main.database.song_crud import SongManager
# from main.core_logic.song_service import download_if_missing_and_fetch
# from main.database.playlist_crud import PlaylistManager
# from main.logger import logger

# class PlaylistService:

#     @staticmethod
#     async def process_playlist1_update(session: AsyncSession, data: Dict):
#         """
#         Erwartet in data mindestens:
#         - playlist_id: int
#         - songs: List[{"song_id": int, "position": int}]
#         Lädt fehlende Songs nach und synchronisiert die Playlist.
#         """
#         playlist_id = data["playlist_id"]
#         songs = data.get("songs", [])

#         # 1) Hole oder erstelle Playlist-Objekt
#         playlist = await PlaylistManager.get_by_id(session, playlist_id)
#         if not playlist:
#             logger.info(f"Playlist {playlist_id} nicht gefunden, lege neu an.")
#             playlist = await PlaylistManager.create(session, {"playlist_id": playlist_id})

#         # 2) Für jeden Eintrag prüfen, ob der Song schon in DB ist – sonst downloaden
#         for entry in songs:
#             song_id = entry["song_id"]
#             pos     = entry["position"]

#             # download_if_missing_and_fetch kümmert sich um DB-Inserts
#             await download_if_missing_and_fetch(
#                 session, song_id,
#                 playlist_id=playlist_id,
#                 playlist_position=pos
#             )

#         # 3) Playlist-Songs ggf. neu laden oder Reihenfolge anpassen
#         #    (je nach PlaylistManager-Implementierung)
#         await PlaylistManager.sync_songs(session, playlist, songs)

#         logger.info(f"Playlist1 {playlist_id} synchronisiert: {len(songs)} Songs.")

#     @staticmethod
#     async def process_playlist2_update(session: AsyncSession, data: Dict):
#         """
#         Wenn hier nur einzelne Song-Updates kommen (z. B. Änderungen an einem Song in Playlist),
#         kann man ähnlich vorgehen:
#         """
#         # Beispiel: data = {"playlist_id": 7, "song_id": 42, "position": 3}
#         playlist_id = data["playlist_id"]
#         song_id     = data["song_id"]
#         pos         = data.get("position", None)

#         # Download + DB-Insert falls nötig
#         await download_if_missing_and_fetch(
#             session, song_id,
#             playlist_id=playlist_id,
#             playlist_position=pos or 0
#         )

#         # Optional: PlaylistManager.update_position(session, playlist_id, song_id, pos)
#         logger.info(f"Playlist2-Update: Song {song_id} in Playlist {playlist_id}.")
