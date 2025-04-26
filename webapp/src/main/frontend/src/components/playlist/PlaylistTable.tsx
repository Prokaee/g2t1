import React, {useEffect, useState} from 'react';
import DataTable from "../widgets/DataTable";
import {PlaylistControllerApi, PlaylistDTO, UserxControllerApi, UserxDTO} from "../../generated-skeleton-api";
import EditButton from "../user-management/EditButton";
import PlaylistDialog from "./PlaylistDialog";
import GroovyButton from "../widgets/GroovyButton";
import {Button} from "primereact/button";

interface PlaylistTableProps {
}

const PlaylistTable: React.FC<PlaylistTableProps> = (props) => {
    const [loading, setLoading] = useState<boolean>(false);
    const [playlists, setPlaylists] = useState<PlaylistDTO[]>([]);
    const [isNewPlaylist, setIsNewPlaylist] = useState<boolean>(false);
    const [selectedPlaylist, setSelectedPlaylist] = useState<PlaylistDTO | null>(null);
    const [dialogVisibility, setDialogVisibility] = useState<boolean>(false);
    const [favoritePlaylists, setFavoritePlaylists] = useState<PlaylistDTO[]>([]);

    /**
     * Effect hook to fetch the playlists and favorite playlists when the component mounts
     */
    useEffect(() => {
        const fetchPlaylists = async () => {
            try {
                setLoading(true);
                const playlistController = new PlaylistControllerApi();
                // fetch all playlists
                const playlistData = await playlistController.getAllPlaylists({withCredentials: true}).then(response => response.data);
                // fetch all favoured playlists
                const favoritePlaylistsData = await playlistController.favorPlaylists({withCredentials: true}).then(response => response.data);
                setPlaylists(playlistData);
                setFavoritePlaylists(favoritePlaylistsData);
            } catch (err) {
                console.error(err);
            } finally {
                setLoading(false);
            }
        };

        fetchPlaylists();
    }, []);

    /**
     * Function to toggle a playlist between being marked as a favorite or not
     * @param playlistId - The ID of the playlist to be toggled as favorite
     */
    const updateFavorite = async (playlistId: number) => {
        const playlistController = new PlaylistControllerApi();

        // Check if the playlist is already a favorite
        const isFavorite = favoritePlaylists.some(fav => fav.id === playlistId);

        if (isFavorite) {  // If it's already a favorite, unmark it (delete from favorites)
            try {
                await playlistController.disfavourPlaylist({id: playlistId}, { withCredentials: true });
                setFavoritePlaylists((prevFavorites) => prevFavorites.filter(fav => fav.id !== playlistId));
            } catch (err) {
                console.error('Error removing from favorites:', err);
            }
        } else {  // If it's not a favorite, mark it as favorite (add to favorites)
            try {
                await playlistController.favorPlaylist({id: playlistId})
                const playlist = playlists.find(p => p.id === playlistId);
                if (playlist) {
                   setFavoritePlaylists((prevFavorites) => [...prevFavorites, playlist]);
                }
            } catch (err) {
                console.error('Error adding to favorites:', err);
            }
        }
    };

    return (
        <div className="playlist-table-wrapper">
            {/* DataTable to display the playlists */}
            <DataTable
                header={[
                    { node: 'Paylist Title', hideWhenSmall: null},
                    { node: 'Amount Tracks', hideWhenSmall: 800},
                    { node: 'Visibility', hideWhenSmall: 800},
                    { node: 'Action', hideWhenSmall: null},
                    {node: 'Favorite', hideWhenSmall: null},
                ]}
                data={playlists.map((playlist) => [
                    playlist.title,
                    playlist.Songs?.length || 0,
                    playlist.playlistVisibility,
                    <EditButton key={playlist.id} onClick={() => {
                        setSelectedPlaylist(playlist);
                        setIsNewPlaylist(false);
                        setDialogVisibility(true);
                    }}/>,
                    <Button
                        key={`fav-${playlist.id}`}
                        icon={favoritePlaylists.some(fav => fav.id === playlist.id) ? "pi pi-star-fill" : "pi pi-star"}
                        className="p-button-link no-focus-outline"
                        onClick={() => updateFavorite(playlist.id!)}
                        style={{ color: 'gold', fontSize: '1.5rem', textDecoration: 'none' }}
                    />
                ])}
                topLeft={
                    <GroovyButton
                        inner="+"
                        onClick={() => {
                            setSelectedPlaylist(null);
                            setIsNewPlaylist(true);
                            setDialogVisibility(true);
                        }}
                        style={{height: '25px'}}
                    />
                }
                filterable={true}
            />
            {/* Playlist Dialog for creating or editing playlists */}
            <PlaylistDialog
                dialogVisibility={dialogVisibility}
                setDialogVisibility={setDialogVisibility}
                playlists={playlists}
                setPlaylists={setPlaylists}
                isNewPlaylist={isNewPlaylist}
                selectedPlaylist={selectedPlaylist}
            />
        </div>
    );
};

export default PlaylistTable;