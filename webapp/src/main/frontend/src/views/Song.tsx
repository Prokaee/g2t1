import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React, { useState, useEffect } from "react";
import SidebarComponent from "../components/sidebar/SideBar";
import BottomBar from "../components/bottombar/BottomBar";
import UploadSong from "../components/song/UploadSong";
import SongTable from "../components/song/SongTable";
import { SongControllerApi, SongDTO } from "../generated-skeleton-api";

/**
 * Component / View for managing songs.
 */
const Song = () => {
    const [songs, setSongs] = useState<SongDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);

    /**
     * useEffect hook to fetch all songs when the component mounts
     */
    useEffect(() => {
        fetchSongs();
    }, []);

    /**
     * Fetches all songs from the backend and updates state.
     * Also handles loading and error states.
     */
    const fetchSongs = async () => {
        setLoading(true);
        try {
            const songController = new SongControllerApi();
            const response = await songController.getAllSongs({withCredentials: true});
            const songData = Array.from(response.data);
            setSongs(songData);
            console.log("Songs:", songData);
        } catch (error: any) {
            console.error("Failed to fetch songs", error);
        } finally {
            setLoading(false);
        }
    };

    /**
     * Adds a new song to the local state (used after successful upload)
     * @param newSong The new song to be added
     */
    const addSong = (newSong: SongDTO) => {
        setSongs(prevSongs => [...prevSongs, newSong]);
    };

    /**
     * Deletes a song via the API and updates local state
     * @param songId ID of the song to delete
     * @returns true if successful, false otherwise
     */
    const deleteSong = async (songId: number) => {
        try {
            const songController = new SongControllerApi();
            await songController.deleteSong({id: songId}, {withCredentials: true});

            // Remove the song from the state
            setSongs(prevSongs => prevSongs.filter(song => song.id !== songId));

            return true;
        } catch (error: any) {
            console.error("Failed to delete song", error);
            return false;
        }
    };

    /**
     * Renders the layout including sidebar, upload form, song table, and bottom bar
     */
    return (
        <div className="page-with-bottombar">
            <div className="page-with-sidebar">
                <SidebarComponent/>
                <div className="w-full flex flex-col overflow-y-auto">
                    <div className="w-full">
                        <UploadSong onSongUploaded={addSong} />
                    </div>
                    <div className="w-full">
                        <SongTable songs={songs} onDeleteSong={deleteSong} />
                    </div>
                </div>
            </div>
            <BottomBar/>
        </div>
    );
};

export default Song;