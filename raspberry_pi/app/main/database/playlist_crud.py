# main/database/playlist_crud.py

from sqlalchemy.future import select
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Dict, Any, Optional

from main.models import Playlist 
from main.logger import setup_logger

logger = setup_logger()

class PlaylistManager:
    @staticmethod
    async def get_by_id(session: AsyncSession, playlist_id: int) -> Optional[Playlist]:
        """
        Ruft eine Playlist anhand ihrer ID ab.
        """
        try:
            result = await session.execute(
                select(Playlist).where(Playlist.id == playlist_id)
            )
            return result.scalar_one_or_none()
        except Exception as e:
            logger.error(f"Error fetching playlist by id {playlist_id}: {e}", exc_info=True)
            return None

    @staticmethod
    async def create(session: AsyncSession, playlist_data: Dict[str, Any]) -> Playlist:
        """
        Erstellt ein neues Playlist-Objekt und fügt es der Session hinzu (ohne Commit).
        playlist_data sollte die Attribute des Playlist-Modells enthalten.
        z.B. {"id": backend_playlist_id, "title": "Meine Playlist", "visibility": PlaylistVisibility.PRIVATE}
        """
        # Stelle sicher, dass die ID, falls sie vom Backend kommt, auch als 'id' übergeben wird
        # oder passe den Code entsprechend an, wenn der Key in playlist_data anders heißt.
        # Das 'id' Attribut in Playlist ist der Primary Key.
        new_playlist = Playlist(**playlist_data)
        session.add(new_playlist)
        logger.info(f"Staged new playlist for creation with data: {playlist_data}")
        # Kein session.commit() hier!
        # Kein session.refresh() hier, das geschieht nach dem Commit der Gesamttransaktion.
        return new_playlist

    @staticmethod
    async def get_or_create(
        session: AsyncSession,
        playlist_id: int, # Der Primary Key der Playlist
        defaults: Optional[Dict[str, Any]] = None
    ) -> Playlist:
        """
        Versucht, eine Playlist anhand ihrer ID abzurufen.
        Wenn sie nicht existiert, wird sie mit den `playlist_id` und den `defaults` erstellt.
        Macht keinen Commit.
        """
        playlist_instance = await PlaylistManager.get_by_id(session, playlist_id)
        if playlist_instance:
            logger.debug(f"Playlist with id {playlist_id} found in DB.")
            return playlist_instance
        else:
            logger.info(f"Playlist with id {playlist_id} not found, creating new one.")
            if defaults is None:
                defaults = {}
            
            # Stelle sicher, dass die playlist_id auch im create-Aufruf als 'id' für das Modell verwendet wird.
            # Wenn dein Playlist-Modell z.B. einen anderen Namen für die ID hat, die vom Backend kommt
            # (z.B. `backend_id`), müsstest du das hier mappen. Aber da Playlist.id der PK ist,
            # ist `id=playlist_id` korrekt.
            creation_data = defaults.copy()
            creation_data['id'] = playlist_id # Setze den Primärschlüssel explizit

            return await PlaylistManager.create(session, creation_data)