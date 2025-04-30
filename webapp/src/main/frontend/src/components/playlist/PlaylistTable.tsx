import React, {useEffect, useRef, useState} from 'react';
import DataTable from "../widgets/DataTable";
import {PlaylistControllerApi, PlaylistCreateDTO, PlaylistDTO} from "../../generated-skeleton-api";
import PlaylistDialog from "./PlaylistDialog";
import {Button} from "primereact/button";
import {useUser} from "../../Contexts/AuthenticatedUserContext";
import {Menu} from "primereact/menu";

interface PlaylistTableProps {
}

const PlaylistTable: React.FC<PlaylistTableProps> = (props) => {
    const [loading, setLoading] = useState<boolean>(false);
    const [playlists, setPlaylists] = useState<PlaylistDTO[]>([]);
    const [isNewPlaylist, setIsNewPlaylist] = useState<boolean>(false);
    const [selectedPlaylist, setSelectedPlaylist] = useState<PlaylistDTO | null>(null);
    const [dialogVisibility, setDialogVisibility] = useState<boolean>(false);
    const [favoritePlaylists, setFavoritePlaylists] = useState<PlaylistDTO[]>([]);
    const [showOnlyMine, setShowOnlyMine] = useState<boolean>(false);
    const [showOnlyFavorites, setShowOnlyFavorites] = useState<boolean>(false);

    const menuRef = useRef<Menu>(null);

    // Get the current user from the context
    const { getCurrentUser } = useUser();
    const user = getCurrentUser();


    /**
     * Effect hook to fetch the playlists and favorite playlists when the component mounts
     */
    useEffect(() => {
        const fetchPlaylists = async () => {
            try {
                setLoading(true);
                const playlistController = new PlaylistControllerApi();
                // fetch all playlists
                const playlistData = await playlistController.getVisiblePlaylists({withCredentials: true}).then(response => response.data);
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

    /**
     * Saves a copy of a playlist as a new PRIVATE playlist.
     *
     * @param playlist - The playlist to be copied and saved as a new playlist.
     */
    const handleSavingPlaylist = async (playlist: PlaylistDTO) => {
        if (!playlist) return;

        try {
            const playlistController = new PlaylistControllerApi();
            const newPlaylist : PlaylistCreateDTO = {
                songs: playlist.Songs,
                title : `${playlist.title}-copy`,
                playlistVisibility: "PRIVATE"
            }
            const playlistData = await playlistController.createPlaylist({playlistCreateDTO: newPlaylist}, {withCredentials: true}).then((result) => result.data);

            // update local state
            setPlaylists([...playlists, playlistData]);
        } catch (error : any) {
            console.error("Error saving playlist" + error);
        }
    };

    /**
     * Apply filters to playlists based on ownership and favorites
     */
    const filteredPlaylists = playlists
        .filter(playlist => !showOnlyMine || playlist.createdBy === user.id)
        .filter(playlist => !showOnlyFavorites || favoritePlaylists.some(fav => fav.id === playlist.id));

    /**
     * Menu items for creating a new playlist and filtering them to only show own playlists.
     */
    const items = [
        {
            label: 'New Playlist',
            icon: 'pi pi-plus',
            command: () => {
                setSelectedPlaylist(null);
                setIsNewPlaylist(true);
                setDialogVisibility(true);
            }
        },
        {
            label: showOnlyMine ? "Show form all users" : "Show mine only",
            icon: showOnlyMine ? "pi pi-users" : "pi pi-user",
            command: () => {
                setShowOnlyMine(!showOnlyMine);
            }
        },
        {
            label: showOnlyFavorites ? "Show all playlists" : "Show favorites only",
            icon: showOnlyFavorites ? "pi pi-list" : "pi pi-star",
            command: () => {
                setShowOnlyFavorites(!showOnlyFavorites);
            }
        }
    ];


    return (
        <div className="playlist-table-wrapper">
            {/* DataTable to display the playlists */}
            <DataTable
                header={[
                    { node: 'Paylist Title', hideWhenSmall: null},
                    { node: 'Amount Tracks', hideWhenSmall: 800},
                    { node: 'Visibility', hideWhenSmall: 800},
                    { node: 'Action(s)', hideWhenSmall: null},
                    {node: 'Favorite', hideWhenSmall: null},
                ]}
                data={filteredPlaylists.map((playlist) => [
                    playlist.title,
                    playlist.Songs?.length || 0,
                    playlist.playlistVisibility,
                    <>
                        <Button
                            key={`edit${playlist.id}`}
                            icon="pi pi-pencil"
                            onClick={() => {
                                setSelectedPlaylist(playlist);
                                setIsNewPlaylist(false);
                                setDialogVisibility(true);
                            }}
                            className="custom-button"
                            tooltip="Edit playlist"
                        />
                        {playlist.createdBy !== user.id && (
                            <Button
                                key={`save-${playlist.id}`}
                                icon="pi pi-save"
                                onClick={() => handleSavingPlaylist(playlist)}
                                className="custom-button"
                                tooltip="Save playlist"
                            />
                        )}
                    </>,
                    <Button
                        key={`fav-${playlist.id}`}
                        icon={favoritePlaylists.some(fav => fav.id === playlist.id) ? "pi pi-star-fill" : "pi pi-star"}
                        className="p-button-link no-focus-outline"
                        onClick={() => updateFavorite(playlist.id!)}
                        style={{ color: 'gold', fontSize: '1.5rem', textDecoration: 'none' }}
                        tooltip="Favorize playlist"
                    />
                ])}
                topLeft={
                    <>
                        <Menu model={items} popup ref={menuRef} />
                        <Button
                            icon="pi pi-ellipsis-v"
                            className="custom-button"
                            onClick={(event) => menuRef.current?.toggle(event)}
                            style={{
                                backgroundColor: 'white',
                                borderColor: '#ddd',
                                color: '#333',
                                padding: '8px',
                                width: '40px',
                                height: '40px',
                                borderRadius: '4px',
                            }}
                        />
                    </>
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