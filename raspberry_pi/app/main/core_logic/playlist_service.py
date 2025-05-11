from sqlalchemy.ext.asyncio import AsyncSession
from typing import List, Optional 
from main.database.playlist_crud import PlaylistManager
from main.core_logic.song_service import fetch_or_create_song
from main.models import Playlist, Song
from main.communication.schemas import PlaylistDTO 
from main.logger import setup_logger
from main.models.Playlist import playlist_songs
from sqlalchemy import insert, delete

logger = setup_logger(__name__)

class PlaylistService:
    """Handles business logic related to Playlists."""

    @staticmethod
    async def process_playlist_update_from_backend(
        session: AsyncSession, 
        playlist_dto: PlaylistDTO
    ) -> Optional[Playlist]:
        """
        Processes a validated PlaylistDTO to synchronize a local playlist.

        Uses the data from the provided `playlist_dto` to get or create a local
        Playlist entity. Then, synchronizes its songs using the "Replace All"
        strategy by calling `fetch_or_create_song` for each song item in the DTO.
        All database changes are staged on the session; commit is handled by the caller.

        Args:
            session: The SQLAlchemy async session.
            playlist_dto: A validated Pydantic PlaylistDTO object containing
                        the playlist data from the backend.

        Returns:
            The ORM Playlist object that was processed (created or updated),
            or None if a critical error occurred (e.g., failed to get/create playlist).
        """
        logger.info(f"PlaylistService: Processing update for Playlist ID: {playlist_dto.id}, Title: '{playlist_dto.title}'")

        if not playlist_dto:
            logger.info("PlaylistService: No playlist DTO found.")
            return None

        playlist_db_obj = await PlaylistManager.get_or_create(
            session,
            playlist_id=playlist_dto.id,
            defaults={
                "title": playlist_dto.title, 
                "visibility": playlist_dto.visibility.value 
            }
        )
        
        if not playlist_db_obj:
            logger.error(f"PlaylistService: Failed to get or create playlist with ID {playlist_dto.id} via PlaylistManager.")
            return None 

        new_song_list_for_this_playlist: List[Song] = []
        if playlist_dto.songs:
            logger.debug(f"PlaylistService: Processing {len(playlist_dto.songs)} song items for Playlist ID {playlist_dto.id}.")
            for song_id in playlist_dto.songs:
                song_object = await fetch_or_create_song(session, song_id)
                if song_object:
                    new_song_list_for_this_playlist.append(song_object)
                else:
                    logger.warning(f"PlaylistService: Could not fetch/create Song ID {song_id} for Playlist {playlist_dto.id}.")
        else:
            logger.info(f"PlaylistService: PlaylistDTO for ID {playlist_dto.id} contains no songs.")
        
        song_ids = [song.song_id for song in new_song_list_for_this_playlist]
        await PlaylistManager.replace_songs(session, playlist_db_obj.id, song_ids)


        logger.info(f"Playlist ID {playlist_db_obj.id} songs updated with {len(new_song_list_for_this_playlist)} items. Changes staged.")
        return playlist_db_obj