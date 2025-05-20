import React, {useEffect, useRef, useState} from 'react';
import DataTable from "../widgets/DataTable";
import {PlaylistControllerApi, PlaylistCreateDTO, PlaylistDTO} from "../../generated-skeleton-api";
import PlaylistDialog from "./PlaylistDialog";
import {Button} from "primereact/button";
import {useUser} from "../../Contexts/AuthenticatedUserContext";
import {Menu} from "primereact/menu";
import {Toast} from "primereact/toast";
import "../../styles/Button.css"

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
    const [savedPlaylists, setSavedPlaylists] = useState<PlaylistDTO[]>([]);

    // Refs for toast and menu
    const toastRef = useRef<Toast>(null);
    const menuRef = useRef<Menu>(null);

    // Get the current user from the context
    const { getCurrentUser } = useUser();
    const user = getCurrentUser();

    /**
     * Fetch all necessary playlist data on component mount:
     * - All visible playlists
     * - Favorite playlists
     * - Saved playlists (by the current user)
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
                // fetch all saved playlists
                const savedPlaylistsData = await playlistController.getSavedPlaylistCollection({withCredentials: true}).then(response => response.data);
                setPlaylists(playlistData);
                setFavoritePlaylists(favoritePlaylistsData);
                setSavedPlaylists(savedPlaylistsData);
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
     * Save a playlist to the user's collection
     */
    const handleSavingPlaylist = async (playlist: PlaylistDTO) => {
        if (!playlist) return;

        try {
            const playlistController = new PlaylistControllerApi();

            await playlistController.addPlaylistToCollection({id: playlist.id!}, {withCredentials: true});

            // update local state
            setSavedPlaylists([...savedPlaylists, playlist]);

            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'success',
                    summary: 'Playlist Saved',
                    detail: `Playlist "${playlist.title}" has been created successfully.`,
                    life: 3000
                });
            }

        } catch (error : any) {
            console.error("Error saving playlist" + error);
            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Playlist Saving Failed',
                    detail: 'There was an error while saving the playlist.',
                    life: 3000
                });
            }
        }
    };

    /**
     * Remove a playlist from the user's saved collection
     */
    const handleUnSavingPlaylist = async (playlist : PlaylistDTO) => {
        if (!playlist) return;

        try {
            const playlistController = new PlaylistControllerApi();
            await playlistController.removePlaylistFromCollection({id: playlist.id!}, {withCredentials: true});

            // update local state
            setSavedPlaylists(savedPlaylists.filter(saved => saved.id !== playlist.id));

            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'success',
                    summary: 'Playlist Unsaved',
                    detail: `Playlist "${playlist.title}" has been removed from your saved playlists.`,
                    life: 3000
                });
            }
        } catch (error : any) {
            console.error("Error unsaving playlist " + error);

            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Playlist Saving Failed',
                    detail: 'There was an error while unsaving the playlist.',
                    life: 3000
                });
            }
        }
    }

    /**
     * Helper to determine if the user owns or has saved the playlist
     */
    const isOwnedOrSavedByUser = (playlist: PlaylistDTO) => {
        const isOwned = playlist.createdBy === user.id;
        const isSaved = savedPlaylists.some(saved => saved.id === playlist.id);
        return isOwned || isSaved;
    };

    /**
     * Apply filters for "mine only" and "favorites only"
     */
    const filteredPlaylists = playlists
        .filter(playlist => !showOnlyMine || isOwnedOrSavedByUser(playlist))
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
                    { node: 'Paylist Title', hideWhenSmall: null, sortable: true},
                    { node: 'Amount Tracks', hideWhenSmall: 800, sortable: true},
                    { node: 'Visibility', hideWhenSmall: 800, sortable: true},
                    { node: 'Action(s)', hideWhenSmall: null, disableFilter: true},
                ]}
                data={filteredPlaylists.map((playlist) => [
                    playlist.title,
                    playlist.Songs?.length || 0,
                    playlist.playlistVisibility,
                    <>
                        <Button
                            key={`fav-${playlist.id}`}
                            icon={favoritePlaylists.some(fav => fav.id === playlist.id) ? "pi pi-star-fill" : "pi pi-star"}
                            className="p-button-link no-focus-outline"
                            onClick={() => updateFavorite(playlist.id!)}
                            style={{ color: 'gold', fontSize: '1.5rem', textDecoration: 'none' }}
                            tooltip="Favorize playlist"
                        />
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
                                icon={savedPlaylists.some(saved => saved.id === playlist.id) ? "pi pi-times" : "pi pi-save"}
                                onClick={() => {
                                    if (savedPlaylists.some(saved => saved.id === playlist.id)) {
                                        handleUnSavingPlaylist(playlist);
                                    } else {
                                        handleSavingPlaylist(playlist);
                                    }
                                }}
                                className="custom-button"
                                tooltip={savedPlaylists.some(saved => saved.id === playlist.id) ? "Unsave playlist" : "Save playlist"}
                            />
                        )}
                    </>,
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
                currentUser={user}
            />

            <Toast ref={toastRef} />
        </div>
    );
};

export default PlaylistTable;