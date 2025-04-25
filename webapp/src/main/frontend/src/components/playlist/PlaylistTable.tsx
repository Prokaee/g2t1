import React, {useEffect, useState} from 'react';
import DataTable from "../widgets/DataTable";
import {PlaylistControllerApi, PlaylistDTO} from "../../generated-skeleton-api";
import EditButton from "../user-management/EditButton";
import PlaylistDialog from "./PlaylistDialog";
import GroovyButton from "../widgets/GroovyButton";

interface PlaylistTableProps {
}

const PlaylistTable: React.FC<PlaylistTableProps> = (props) => {
    const [loading, setLoading] = useState<boolean>(false);
    const [playlists, setPlaylists] = useState<PlaylistDTO[]>([]);
    const [isNewPlaylist, setIsNewPlaylist] = useState<boolean>(false);
    const [selectedPlaylist, setSelectedPlaylist] = useState<PlaylistDTO | null>(null);
    const [dialogVisibility, setDialogVisibility] = useState<boolean>(false);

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
        <div className="playlist-table-wrapper">
            <DataTable
                header={[
                    { node: 'Paylist Title', hideWhenSmall: null},
                    { node: 'Amount Tracks', hideWhenSmall: null},
                    { node: 'Visibility', hideWhenSmall: 800},
                    { node: 'Action', hideWhenSmall: null},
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