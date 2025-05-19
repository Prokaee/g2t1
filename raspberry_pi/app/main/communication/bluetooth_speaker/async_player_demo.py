# You'll need a test audio file path
# Replace this with the actual path to an MP3 or other supported audio file
TEST_MUSIC_FILE = "track2.mp3"
# Make sure the file exists and is accessible by the user running the script.

import asyncio
import sys
import os
from main.communication.bluetooth_speaker.music_player import MusicPlayer

async def main():
    player = MusicPlayer()

    # IMPORTANT: Ensure mpg123 or vlc is installed on your Raspberry Pi
    # sudo apt update
    # sudo apt install mpg123   # or
    # sudo apt install vlc vlc-bin

    if not player._player_command:
         print("Exiting because no player was found.")
         sys.exit(1) # Exit if player is not installed

    print("Starting playback in 2 seconds...")
    await asyncio.sleep(2)

    await player.play(TEST_MUSIC_FILE)

    print(f"Is playing? {player.is_playing()}, Is paused? {player.is_paused()}")

    print("Allowing to play for 5 seconds...")
    await asyncio.sleep(5) # Your asyncio program continues running here

    print("Pausing playback...")
    await player.pause()

    print(f"Is playing? {player.is_playing()}, Is paused? {player.is_paused()}")

    print("Waiting in paused state for 5 seconds...")
    await asyncio.sleep(5) # Your asyncio program continues running here

    print("Resuming playback...")
    await player.resume()

    print(f"Is playing? {player.is_playing()}, Is paused? {player.is_paused()}")

    print("Allowing to play for another 5 seconds...")
    await asyncio.sleep(5) # Your asyncio program continues running here

    print("Pausing again...")
    await player.pause()

    print(f"Is playing? {player.is_playing()}, Is paused? {player.is_paused()}")

    print("Waiting 2 seconds before stopping...")
    await asyncio.sleep(2)

    print("Stopping playback entirely...")
    await player.stop()

    print(f"Is playing? {player.is_playing()}, Is paused? {player.is_paused()}")


    print("\nStarting the same song again...")
    await asyncio.sleep(2)
    await player.play(TEST_MUSIC_FILE)

    print("Playing for 3 seconds...")
    await asyncio.sleep(3)

    print("Stopping playback entirely...")
    await player.stop()

    print(f"Is playing? {player.is_playing()}, Is paused? {player.is_paused()}")

    print("Main task finished.")

if __name__ == "__main__":
    # Check for shutil first (part of standard library)
    import shutil
    # Then run the asyncio application
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        print("Program interrupted by user.")
        # In a real application, gracefully stopping the player on interrupt is important
        # This example doesn't do it automatically on Ctrl+C within asyncio.run.
        # A proper shutdown handler would be needed.