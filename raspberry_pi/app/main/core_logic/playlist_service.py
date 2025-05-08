# main/core_logic/playlist_service.py
"""
Provides services for managing playlist synchronization with the backend data.

This module contains the core logic for processing playlist updates received
from the backend, ensuring local playlists reflect the state communicated
by the backend notifications.
"""

import asyncio
from sqlalchemy.ext.asyncio import AsyncSession
from typing import Dict, List, Optional
from main.database.playlist_crud import PlaylistManager
from main.core_logic.song_service import fetch_or_create_song
from main.models import Playlist, Song
from main.logger import setup_logger

logger = setup_logger(__name__) # Initialize logger for this module

class PlaylistService:
    """Encapsulates logic for handling playlist operations and synchronization."""

    @staticmethod
    async def process_playlist_update_from_backend(
        session: AsyncSession,
        playlist_notification_data: Dict
    ):
        """
        Process a playlist update notification received from the backend.

        This method synchronizes a single local playlist based on the data provided.
        It uses a "Replace All" strategy for the playlist's song list:
        1. Retrieves or creates the local Playlist object based on the ID.
        2. Fetches or creates Song objects for all song IDs listed in the notification data.
        3. Replaces the entire `songs` collection of the local Playlist object
           with the list of fetched/created Song objects. SQLAlchemy handles
           updating the underlying association table upon commit.

        Important: This method stages changes in the session but does NOT commit them.
        It should be called within an `async with session.begin():` block by the caller
        to ensure atomic updates.

        Args:
            session: The SQLAlchemy async session.
            playlist_notification_data: A dictionary containing the playlist details
                                        from the backend, including 'playlist_id'
                                        and a list of 'songs' (each with 'song_id').

        Raises:
            ValueError: If 'playlist_id' is missing in the notification data.
        """
        backend_playlist_id = playlist_notification_data.get("playlist_id")
        if not backend_playlist_id:
            logger.error("playlist_id missing from notification data.")
            raise ValueError("playlist_id missing from notification data")

        songs_data_from_backend = playlist_notification_data.get("songs", [])

        playlist_db_obj = await PlaylistManager.get_or_create(
            session,
            playlist_id=backend_playlist_id,
            defaults={"title": playlist_notification_data.get("title", f"Playlist {backend_playlist_id}")}
        )

        new_song_list_for_this_playlist: List[Song] = []
        if songs_data_from_backend:
            logger.info(f"Processing {len(songs_data_from_backend)} song entries for Playlist {backend_playlist_id}...")
            for song_data in songs_data_from_backend:
                song_id = song_data.get("song_id")
                if song_id is None:
                    logger.warning(f"song_id missing in song data for Playlist {backend_playlist_id}: {song_data}")
                    continue

                song_object = await fetch_or_create_song(session, song_id)

                if song_object:
                    new_song_list_for_this_playlist.append(song_object)
                else:
                    logger.warning(f"Could not fetch or create Song object for ID {song_id}. It will not be added to Playlist {backend_playlist_id}.")
        else:
            logger.info(f"No song entries in notification for Playlist {backend_playlist_id}. Playlist will be empty.")

        playlist_db_obj.songs = new_song_list_for_this_playlist

        logger.info(f"Playlist {playlist_db_obj.id} (Title: '{playlist_db_obj.title}') updated with {len(new_song_list_for_this_playlist)} songs. Changes staged for commit.")