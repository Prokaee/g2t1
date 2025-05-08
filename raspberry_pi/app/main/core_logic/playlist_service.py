# main/core_logic/playlist_service.py

import asyncio
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Dict, List, Optional # Optional hinzugefügt
from main.database.playlist_crud import PlaylistManager # Bleibt gleich
from main.core_logic.song_service import fetch_or_create_song # Verwendet die oben angepasste Version
from main.models import Playlist, Song
from main.logger import setup_logger

logger = setup_logger()

class PlaylistService:
    @staticmethod
    async def process_playlist_update_from_backend(
        session: AsyncSession,
        playlist_notification_data: Dict
    ):
        """
        Verarbeitet eine Playlist-Aktualisierungsbenachrichtigung vom Backend.
        Verwendet den "Replace All"-Ansatz für die Song-Liste.
        Diese Methode sollte innerhalb eines 'async with session.begin():'-Blocks aufgerufen werden.
        """
        backend_playlist_id = playlist_notification_data.get("playlist_id")
        if not backend_playlist_id:
            logger.error("playlist_id fehlt in den Benachrichtigungsdaten.")
            raise ValueError("playlist_id missing from notification data")

        songs_data_from_backend = playlist_notification_data.get("songs", [])

        # 1. Playlist-Objekt holen oder erstellen (PlaylistManager bleibt unverändert)
        playlist_db_obj = await PlaylistManager.get_or_create(
            session,
            playlist_id=backend_playlist_id, # Dies ist die ID für Playlist.id
            defaults={"title": playlist_notification_data.get("title", f"Playlist {backend_playlist_id}")}
        )

        # 2. Neue Song-Liste für die Playlist erstellen
        new_song_list_for_this_playlist: List[Song] = []
        if songs_data_from_backend:
            logger.info(f"Verarbeite {len(songs_data_from_backend)} Song-Einträge für Playlist {backend_playlist_id}...")
            for song_data in songs_data_from_backend:
                song_id = song_data.get("song_id")
                if song_id is None:
                    logger.warning(f"song_id fehlt in Song-Daten für Playlist {backend_playlist_id}: {song_data}")
                    continue

                # fetch_or_create_song (die angepasste Version) kümmert sich um Download/Erstellung,
                # aber NICHT mehr um die direkte Verknüpfung mit einer target_playlist.
                song_object = await fetch_or_create_song(session, song_id)
                
                if song_object:
                    new_song_list_for_this_playlist.append(song_object)
                else:
                    # Log ist schon in fetch_or_create_song, hier ggf. spezifischer für Playlist-Kontext
                    logger.warning(f"Konnte Song-Objekt für ID {song_id} nicht erstellen/abrufen. Wird nicht zur Playlist {backend_playlist_id} hinzugefügt.")
        else:
            logger.info(f"Keine Song-Einträge in Benachrichtigung für Playlist {backend_playlist_id}. Playlist wird leer sein.")
        
        # 3. Die Song-Liste der Playlist komplett mit der neuen Liste ersetzen.
        # SQLAlchemy handhabt die notwendigen Änderungen in der Assoziationstabelle (playlist_songs).
        # Bestehende Verknüpfungen werden entfernt, neue hinzugefügt.
        # Die Song-Objekte selbst werden nicht gelöscht (außer sie wären danach verwaist und
        # ein separater Cleanup-Prozess würde sie entfernen).
        playlist_db_obj.songs = new_song_list_for_this_playlist
        
        # session.add(playlist_db_obj) ist normalerweise nicht nötig, da die Zuweisung zu einer
        # Relationship von SQLAlchemy getrackt wird, wenn playlist_db_obj bereits Teil der Session ist
        # (was durch PlaylistManager.get_or_create sichergestellt wird).

        logger.info(f"Playlist {playlist_db_obj.id} (Titel: '{playlist_db_obj.title}') wurde mit {len(new_song_list_for_this_playlist)} Songs aktualisiert. Änderungen für Commit vorgemerkt.")