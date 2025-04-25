import React, {useEffect, useState} from 'react';
import { Card } from 'primereact/card';
import { Button } from 'primereact/button';
import { Tooltip } from 'primereact/tooltip';
import 'primeflex/primeflex.css';
import {
    PlaylistControllerApi,
    PlaylistDTO, PlaylistDTOPlaylistVisibilityEnum
} from "../generated-skeleton-api";
import PlaylistDialog from "./PlaylistDialog";


const PlaylistManagementComponent = () => {

    const [loading, setLoading] = useState<boolean>(false);
    const [playlists, setPlaylists] = useState<PlaylistDTO[]>([]);
    const [isNewPlaylist, setIsNewPlaylist] = useState<boolean>(false);
    const [selectedPlaylist, setSelectedPlaylist] = useState<PlaylistDTO | null>(null);
    const [dialogVisibility, setDialogVisibility] = useState<boolean>(false);


    /**
     * Returns the appropriate icon based on the playlist visibility status
     * @param status Visibility status of the playlist
     * @returns Icon element based on visibility type
     */
    const getStatusIcon = (status: PlaylistDTOPlaylistVisibilityEnum | undefined) => {
        switch (status) {
            case 'PUBLIC':
                return <i className="pi pi-globe" style={{ color: 'green' }} />;
            case 'PRIVATE':
                return <i className="pi pi-lock" style={{ color: 'red' }} />;
            case 'INTERN':
                return <i className="pi pi-users" style={{ color: 'blue' }} />;
            default:
                return null;
        }
    };

    /**
     * Effect hook to fetch the playlists when the component mounts
     */
    useEffect(() => {
        const fetchPlaylists = async () => {
            try {
                setLoading(true);
                const playlistController = new PlaylistControllerApi();
                const playlistData = await playlistController.getAllPlaylists({withCredentials: true}).then(response => response.data);
                console.log('Playlists:', playlistData);
                setPlaylists(playlistData)
            } catch (err) {
                console.error(err);
            } finally {
                setLoading(false);
            }
        };

        fetchPlaylists();
    }, []);


    return (
        <Card title="Playlist Overview" className="m-4" style={{ height: 'auto'}}>
            {/* Button to create a new playlist */}
            <Button
                icon="pi pi-plus"
                style={{ marginBottom: '10px' }}
                tooltip="Create new Playlist"
                onClick={() => {
                    setSelectedPlaylist(null);
                    setIsNewPlaylist(true);
                    setDialogVisibility(true);
                }}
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

            {/* Loop over playlists to create cards */}
            {playlists.map((playlist) => (
                <div key={playlist.id} className="p-col-12 p-md-4 p-lg-3">
                    <Card
                        title={
                            <div className="p-d-flex p-ai-center">
                                <span className="p-mr-2">{playlist.title}  </span>
                                <span className={`p-tooltip-target-${playlist.id}`}>
                                    {getStatusIcon(playlist.playlistVisibility)}
                                </span>
                            </div>
                        }
                        style={{ width: '100%', marginBottom: '2rem', height: 'auto' }}
                    >
                        <div className="playlist-info">
                            <p>
                                <strong>{playlist.Songs?.length || 0}</strong> songs
                            </p>
                        </div>
                        {/* Buttons to edit the playlist */}
                        <Button icon="pi pi-pencil" className="p-button-secondary" tooltip="Edit Playlist" onClick={() => {
                            setSelectedPlaylist(playlist);
                            setIsNewPlaylist(false);
                            setDialogVisibility(true);
                        }}/>
                    </Card>
                    <Tooltip target={`.p-tooltip-target-${playlist.id}`} content={playlist.playlistVisibility} autoHide />
                </div>

            ))}
        </Card>

    );
};

export default PlaylistManagementComponent;