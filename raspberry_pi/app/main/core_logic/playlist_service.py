import asyncio
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Dict, List
from main.database.playlist_crud import PlaylistManager
from main.core_logic.song_service import fetch_or_create_song 
from main.models import Playlist, Song
from main.logger import logger

class PlaylistService:
    @staticmethod
    async def process_playlist_update_from_backend(
        session: AsyncSession,
        playlist_notification_data: Dict
    ):
        """
        Processes a playlist update notification received from the backend.
        This entire method should be called within an 'async with session.begin():' block
        in the API route handler.
        """
        backend_playlist_id = playlist_notification_data.get("playlist_id")
        if not backend_playlist_id:
            raise ValueError("playlist_id missing from notification data")

        songs_in_notification = playlist_notification_data.get("songs", []) # List of {"song_id": int, "position": int}

        # 1. Get or create the Playlist database object
        # You'll need a PlaylistManager.get_or_create similar to SongManager
        playlist_db_obj = await PlaylistManager.get_or_create(
            session,
            playlist_id=backend_playlist_id,
            defaults={"title": playlist_notification_data.get("title", f"Playlist {backend_playlist_id}")}
        )
        # Ensure relationships are loaded if needed for diffing, or handle it carefully
        await session.refresh(playlist_db_obj, attribute_names=['songs'])


        # 2. Process songs from the notification
        current_song_ids_in_db_playlist = {song.song_id for song in playlist_db_obj.songs}
        song_ids_in_notification_set = set()
        newly_associated_songs = []

        for song_data_from_backend in songs_in_notification:
            song_id = song_data_from_backend["song_id"]
            # position = song_data_from_backend.get("position") # For later use with association table

            song_ids_in_notification_set.add(song_id)

            # This will download if new, save to DB (no commit), and stage association
            song_object = await fetch_or_create_song(session, song_id, playlist_db_obj)
            # The modified fetch_or_create_song now handles associating with playlist_db_obj
            
            # If using position_in_playlist on an association object/table, update it here.
            # Example (if playlist_songs is an association object):
            # assoc = next((item for item in playlist_db_obj.song_associations if item.song_id == song_id), None)
            # if assoc:
            #    assoc.position_in_playlist = position

        # 3. Synchronize: Remove songs from THIS playlist if they are no longer in the notification
        song_ids_to_remove_from_this_playlist = current_song_ids_in_db_playlist - song_ids_in_notification_set
        for song_id_to_remove in song_ids_to_remove_from_this_playlist:
            song_to_disassociate = await session.get(Song, song_id_to_remove) # Or get from playlist_db_obj.songs
            if song_to_disassociate and song_to_disassociate in playlist_db_obj.songs:
                playlist_db_obj.songs.remove(song_to_disassociate)
                logger.info(f"Disassociated song {song_id_to_remove} from playlist {playlist_db_obj.id}")

        logger.info(f"Playlist {playlist_db_obj.id} processed. Staged changes for commit.")
        # The actual commit happens in the API route handler's session.begin() block