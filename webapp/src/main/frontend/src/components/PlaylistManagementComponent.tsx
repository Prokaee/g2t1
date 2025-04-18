import React, {useEffect, useState} from 'react';
import { Card } from 'primereact/card';
import { Button } from 'primereact/button';
import { Tooltip } from 'primereact/tooltip';
import 'primeflex/primeflex.css';
import CreatePlaylistDialog from "./CreatePlaylistDialog";
import {
    PlaylistControllerApi,
    PlaylistDTO, PlaylistDTOPlaylistVisibilityEnum
} from "../generated-skeleton-api";
import playlist from "../views/Playlist";
import EditPlaylistDialog from "./EditPlaylistDialog";


const PlaylistManagementComponent = () => {

    const [createDialogVisibility, setCreateDialogVisibility] = useState<boolean>(false);
    const [loading, setLoading] = useState<boolean>(false);
    const [playlists, setPlaylists] = useState<PlaylistDTO[]>([]);
    const [editDialogVisibility, setEditDialogVisibility] = useState<boolean>(false);


    /*
    returns appropriate icon for different playlist visibilities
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
            <Button
                icon="pi pi-plus"
                style={{ marginBottom: '10px' }}
                tooltip="Create new Playlist"
                onClick={() => setCreateDialogVisibility(true)}
            />

            <CreatePlaylistDialog
                createDialogVisibility={createDialogVisibility}
                setCreateDialogVisibility={setCreateDialogVisibility}
                playlists={playlists}
                setPlaylists={setPlaylists}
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
                                Created by: {playlist.createdBy}
                            </p>
                        </div>
                        {/* TODO: might need to change buttons and hide delete button in settings and maybe delete play button */}
                        <Button icon="pi pi-play" className="p-button-success" style={{ marginRight: "10px"}} />
                        <Button icon="pi pi-pencil" className="p-button-secondary" tooltip="Edit Playlist" onClick={() => setEditDialogVisibility(true)}/>
                    </Card>

                    <EditPlaylistDialog
                        editDialogVisibility={editDialogVisibility}
                        setEditDialogVisibility={setEditDialogVisibility}
                        selectedPlaylist={playlist}
                        playlists={playlists}
                        setPlaylists={setPlaylists}
                    />

                    <Tooltip target={`.p-tooltip-target-${playlist.id}`} content={playlist.playlistVisibility} autoHide />
                </div>

            ))}
        </Card>

    );
};

export default PlaylistManagementComponent;