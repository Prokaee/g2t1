import asyncio
import sys
import os
import signal # Needed for sending signals

from main.database.cluster_crud import ClusterManager
from main.database.database import get_provided_session



class MusicPlayer:
    """
    An asyncio-based music player using external command-line tools.
    Supports mpg123 (for MP3) or vlc (for various formats).
    Implements play, pause, resume, and stop using process signals.
    """
    def __init__(self):
        self._process = None
        self._is_paused = False
        self._player_command = None # To store the chosen player command
        self._current_file = None # To store the file currently being played
        self._player_command = "mpg123"
        self._song_loaded = False # To check if a song was loaded
        print("Using mpg123 for playback.")


    async def start_or_resume(self):
        if player._song_loaded is False:
            
            async with get_provided_session() as session:
                song = await ClusterManager.get_current_song_file_path(session)
                print(f"Current song file path: {song}")

            if song is None:
                print("No song loaded. Cannot start playback.")
                return
            await player.play(song)
        else:
            await player.resume()


    async def play(self, file_path: str):
        """
        Starts playback of the given audio file.
        If playback is already active (playing or paused), it will be stopped first.
        """
        if not self._player_command:
            print("Cannot play: No suitable player found.")
            return

        # Stop any existing playback or paused state
        if self._process is not None:
            print("Playback or pause active. Stopping current track before starting new one.")
            await self.stop() # Use the true stop method

        if not os.path.exists(file_path):
            print(f"Error: File not found at {file_path}")
            return

        print(f"Attempting to play: {file_path}")
        self._current_file = file_path
        self._is_paused = False # Ensure state is not paused when starting new track

        try:
            if self._player_command == "mpg123":
                # -q: quiet mode, less output
                command = [self._player_command, "-q", file_path]
            elif self._player_command == "vlc":
                 # -I dummy: no interface (headless)
                 # --novideo: disable video output
                 # --no-audio-visual: disable visualisations
                 # --quiet: suppress messages
                 # file_path: the file to play
                 # vlc://quit: exit after playback finishes (important!)
                 command = [self._player_command, "-I", "dummy", "--novideo", "--no-audio-visual", "--quiet", file_path, "vlc://quit"]

            print(f"Executing: {' '.join(command)}")
            self._process = await asyncio.create_subprocess_exec(
                *command,
                # Optional: capture stdout/stderr for debugging
                # stdout=asyncio.subprocess.PIPE,
                # stderr=asyncio.subprocess.PIPE
            )
            print(f"Playback process started (PID: {self._process.pid}).")
            self._song_loaded = True # Set to true when a song is loaded

            # Optional: Create a task to monitor when the playback finishes naturally
            # asyncio.create_task(self._monitor_playback())

        except FileNotFoundError:
            print(f"Error: Player '{self._player_command}' not found. Is it installed?")
            self._process = None
            self._current_file = None
            self._is_paused = False
        except Exception as e:
            print(f"Error starting playback process: {e}")
            self._process = None
            self._current_file = None
            self._is_paused = False

    async def pause(self):
        """
        Pauses the current playback if active and not already paused.
        """
        if self._process is not None and self._process.returncode is None:
            if not self._is_paused:
                print(f"Pausing playback (PID: {self._process.pid})...")
                try:
                    # Send SIGSTOP signal
                    os.kill(self._process.pid, signal.SIGSTOP)
                    self._is_paused = True
                    print("Playback paused.")
                except ProcessLookupError:
                    print("Cannot pause: Process not found (likely finished or stopped unexpectedly).")
                    await self.stop() # Clean up state
                except Exception as e:
                    print(f"Error pausing process: {e}")
            else:
                print("Playback is already paused.")
        elif self._process is not None and self._process.returncode is not None:
             print("Cannot pause: Playback has already finished.")
             await self.stop() # Clean up state
        else:
            print("No playback to pause.")

    async def resume(self):
        """
        Resumes the current playback if paused.
        """
        if self._process is not None and self._process.returncode is None:
            if self._is_paused:
                print(f"Resuming playback (PID: {self._process.pid})...")
                try:
                    # Send SIGCONT signal
                    os.kill(self._process.pid, signal.SIGCONT)
                    self._is_paused = False
                    print("Playback resumed.")
                except ProcessLookupError:
                     print("Cannot resume: Process not found (likely finished or stopped unexpectedly).")
                     await self.stop() # Clean up state
                except Exception as e:
                    print(f"Error resuming process: {e}")
            else:
                print("Playback is not paused.")
        elif self._process is not None and self._process.returncode is not None:
             print("Cannot resume: Playback has already finished.")
             await self.stop() # Clean up state
        else:
            print("No playback to resume.")

    async def stop(self):
        """
        Stops (terminates) the current playback if active or paused.
        """
        if self._process is not None and self._process.returncode is None:
            print(f"Stopping playback (PID: {self._process.pid})...")
            try:
                # Ensure it's not paused before terminating
                if self._is_paused:
                    os.kill(self._process.pid, signal.SIGCONT)
                    # Brief pause might help some players receive terminate cleanly after cont
                    await asyncio.sleep(0.05)

                # Use terminate() for a graceful stop (sends SIGTERM)
                self._process.terminate()
                # Wait a short time for it to terminate gracefully
                await asyncio.wait_for(self._process.wait(), timeout=3)
                print("Playback stopped.")
            except asyncio.TimeoutError:
                print("Process did not terminate gracefully, killing...")
                # Use kill() if terminate() doesn't work (sends SIGKILL)
                self._process.kill()
                await self._process.wait() # Wait for the process to exit after kill
                print("Process killed.")
            except ProcessLookupError:
                 print("Process already gone.") # Handle case where process finished on its own just now
            except Exception as e:
                print(f"Error while stopping process: {e}")
            finally:
                self._process = None # Clear the process reference
                self._current_file = None
                self._is_paused = False # Ensure state is clean
                self._song_loaded = False # Reset song loaded state
        elif self._process is not None and self._process.returncode is not None:
             print("Playback already finished.")
             # Ensure state is clean if it finished on its own
             self._process = None
             self._current_file = None
             self._is_paused = False
        else:
            print("No playback to stop.")

    def is_playing(self) -> bool:
        """
        Checks if the player process is currently running and not paused.
        """
        # Note: This relies on _is_paused state. If process finishes naturally
        # without the monitor task cleaning up _process, this might be wrong
        # until the next play/pause/resume/stop call cleans it up.
        # A more robust check would involve checking self._process.returncode
        return self._process is not None and self._process.returncode is None and not self._is_paused

    def is_paused(self) -> bool:
        """
        Checks if the player process is running and currently paused.
        """
        return self._process is not None and self._process.returncode is None and self._is_paused

    # Optional: Monitor task to clean up state when playback finishes naturally
    # This helps keep is_playing/is_paused state accurate.
    async def _monitor_playback(self):
        if self._process:
            await self._process.wait()
            print(f"Playback finished naturally (PID: {self._process.pid}, Return Code: {self._process.returncode}).")
            # Clean up state when process exits
            self._process = None
            self._current_file = None
            self._is_paused = False
            self._song_loaded = False # Reset song loaded state


player = MusicPlayer()