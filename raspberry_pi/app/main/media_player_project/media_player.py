import asyncio
from typing import Optional, Any, Dict

from enum import Enum, auto

from just_playback import Playback  # Importiere die Player-Bibliothek
from main.logger import setup_logger

logger = setup_logger(__name__)


class PlayerEventType(Enum):
    SONG_STARTED = auto()
    SONG_ENDED = auto()
    PLAYER_PAUSED = auto()
    PLAYER_RESUMED = auto()
    PLAYER_SKIPPED = auto()
    PLAYER_STOPPED = auto()
    PLAYER_ERROR = auto()


class PlayerEvent:
    def __init__(
        self,
        type: PlayerEventType,
        song_id: Optional[int] = None,
        error_message: Optional[str] = None,
    ):
        self.type = type
        self.song_id = song_id
        self.error_message = error_message

    def __repr__(self):
        return f"<PlayerEvent type={self.type.name} song_id={self.song_id} err='{self.error_message}'>"


class JustPlaybackPlayer:
    def __init__(
        self,
        event_queue: asyncio.Queue,
        loop: asyncio.AbstractEventLoop,
    ):
        self._player = Playback()
        self._event_queue = event_queue
        self._loop = loop

        self._current_song_path: Optional[str] = None
        self._current_song_id: Optional[int] = None

        self._monitor_task: Optional[asyncio.Task] = None
        self._stop_monitor_event = asyncio.Event()
        self._last_known_playing_state = False

        logger.info("JustPlaybackPlayer: Initialized.")

    def _emit(
        self,
        event_type: PlayerEventType,
        song_id: Optional[int] = None,
        error_message: Optional[str] = None,
    ) -> None:
        event = PlayerEvent(type=event_type, song_id=song_id, error_message=error_message)
        if not self._loop.is_closed():
            self._loop.call_soon_threadsafe(self._event_queue.put_nowait, event)

    async def _monitor_status_async(self) -> None:
        logger.debug("JustPlaybackPlayer: Async status monitor started.")
        song_started_flag = False

        try:
            while not self._stop_monitor_event.is_set():
                if self._player.active and self._current_song_id is not None:
                    playing = self._player.playing
                    # Song start detection
                    if playing and not self._last_known_playing_state:
                        logger.info(
                            f"JustPlaybackPlayer: Song playback started for ID {self._current_song_id}.")
                        self._emit(PlayerEventType.SONG_STARTED, song_id=self._current_song_id)
                        self._last_known_playing_state = True
                        song_started_flag = True

                    # Song end detection
                    elif not playing and self._last_known_playing_state:
                        if song_started_flag and self._player.duration > 0 and \
                            self._player.curr_pos >= (self._player.duration - 0.5):
                            logger.info(
                                f"JustPlaybackPlayer: Song playback naturally ended for ID {self._current_song_id}.")
                            ended_id = self._current_song_id
                            self._current_song_id = None
                            self._current_song_path = None
                            self._last_known_playing_state = False
                            song_started_flag = False
                            self._emit(PlayerEventType.SONG_ENDED, song_id=ended_id)
                await asyncio.sleep(0.2)
        except asyncio.CancelledError:
            pass
        except Exception as e:
            logger.error(f"JustPlaybackPlayer: Error in status monitor: {e}", exc_info=True)
            self._emit(PlayerEventType.PLAYER_ERROR, song_id=self._current_song_id, error_message=str(e))
        finally:
            logger.debug("JustPlaybackPlayer: Async status monitor stopped.")

    def play_song(self, filepath: str, song_id: int) -> None:
        """Lädt und startet einen Song (oder skippt vom aktuellen)."""
        async def _runner():
            logger.info(f"PlayerAction: Loading song_id {song_id} from {filepath}")
            # Stop previous if aktiv
            if self._player.active:
                await asyncio.to_thread(self._player.stop)
                self._emit(PlayerEventType.PLAYER_SKIPPED, song_id=self._current_song_id)

            self._current_song_path = filepath
            self._current_song_id = song_id
            self._last_known_playing_state = False

            try:
                await asyncio.to_thread(self._player.load_file, filepath)
                await asyncio.to_thread(self._player.play)
                logger.debug(f"PlayerAction: Play command issued for {filepath}")
                if not self._monitor_task or self._monitor_task.done():
                    self._stop_monitor_event.clear()
                    self._monitor_task = asyncio.create_task(self._monitor_status_async())
            except Exception as e:
                logger.error(f"PlayerAction: Failed to load/play {filepath}: {e}", exc_info=True)
                self._emit(
                    PlayerEventType.PLAYER_ERROR,
                    song_id=self._current_song_id,
                    error_message=f"Failed to load/play: {e}",
                )
                self._current_song_path = None
                self._current_song_id = None
                self._last_known_playing_state = False

        asyncio.create_task(_runner())

    def stop_song(self) -> None:
        """Stoppt die Wiedergabe."""
        async def _runner():
            logger.info("PlayerAction: Stopping playback.")
            if self._player.active:
                await asyncio.to_thread(self._player.stop)
                logger.debug("PlayerAction: Stop command issued.")
                self._emit(PlayerEventType.PLAYER_STOPPED, song_id=self._current_song_id)

            self._current_song_path = None
            self._current_song_id = None
            self._last_known_playing_state = False

        asyncio.create_task(_runner())

    def pause_song(self) -> None:
        """Pausiert die Wiedergabe."""
        async def _runner():
            if self._player.active and self._player.playing:
                await asyncio.to_thread(self._player.pause)
                logger.debug("PlayerAction: Pause command issued.")
                self._emit(PlayerEventType.PLAYER_PAUSED, song_id=self._current_song_id)
                self._last_known_playing_state = False

        asyncio.create_task(_runner())

    def resume_song(self) -> None:
        """Setzt die Wiedergabe fort."""
        async def _runner():
            if self._player.active and not self._player.playing:
                await asyncio.to_thread(self._player.play)
                logger.debug("PlayerAction: Resume command issued.")
                self._emit(PlayerEventType.PLAYER_RESUMED, song_id=self._current_song_id)
                self._last_known_playing_state = True

        asyncio.create_task(_runner())

    def skip_song(self, filepath: str, song_id: int) -> None:
        """Skippt aktuellen Song und spielt den nächsten."""
        # Alias auf play_song
        self.play_song(filepath, song_id)

    def get_status(self) -> Dict[str, Any]:
        status = "STOPPED"
        if self._player.active:
            if self._player.playing:
                status = "PLAYING"
            elif getattr(self._player, "paused", False):
                status = "PAUSED"
            else:
                status = "STOPPED"

        return {
            "status": status,
            "song_id": self._current_song_id,
            "filepath": self._current_song_path,
            "position_seconds": self._player.curr_pos if self._player.active else 0.0,
            "duration_seconds": self._player.duration if self._player.active else 0.0,
        }

    async def shutdown(self) -> None:
        logger.info("JustPlaybackPlayer: Shutdown initiated.")
        self._stop_monitor_event.set()

        if self._monitor_task and not self._monitor_task.done():
            self._monitor_task.cancel()
            try:
                await self._monitor_task
            except asyncio.CancelledError:
                pass

        if self._player.active:
            await asyncio.to_thread(self._player.stop)

        logger.info("JustPlaybackPlayer: Shutdown complete.")
