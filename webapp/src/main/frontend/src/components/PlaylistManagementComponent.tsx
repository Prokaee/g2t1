import React, {useState} from 'react';
import { Card } from 'primereact/card';
import { Button } from 'primereact/button';
import { Tooltip } from 'primereact/tooltip';
import 'primeflex/primeflex.css';
import CreatePlaylistDialog from "./CreatePlaylistDialog";


// temporary mock data
const playlists = [
    {
        "id": 1,
        "title": "Chill Vibes",
        "visibility": "PUBLIC",
        "songs": [
            {
                "id": 101,
                "title": "Lofi Dreams",
                "artist": "DJ Chill",
                "duration": "3:45"
            }, {
                "id": 102,
                "title": "Hifi Dreams",
                "artist": "DJ Chill",
                "duration": "3:10"
            }
        ],
        "createdBy": {
            "id": 10,
            "username": "user123",
            "email": "user123@example.com"
        }
    },
    {
        "id": 2,
        "title": "Workout Pump",
        "visibility": "PRIVATE",
        "songs": [
            {
                "id": 103,
                "title": "Beast Mode",
                "artist": "Powerhouse",
                "duration": "3:20"
            }
        ],
        "createdBy": {
            "id": 11,
            "username": "fitness_fanatic",
            "email": "fitness@example.com"
        }
    }, {
        "id": 3,
        "title": "Rock Vibes",
        "visibility": "INTERN",
        "songs": [
            {
                "id": 104,
                "title": "Rock the House",
                "artist": "Powerhouse",
                "duration": "3:45"
            }
        ],
        "createdBy": {
            "id": 12,
            "username": "fitness_fanatic",
            "email": "fitness@example.com"
        }
    }, {
        "id": 4,
        "title": "Rock Vibes 2.0",
        "visibility": "PUBLIC",
        "songs": [
            {
                "id": 105,
                "title": "Rock me Amadeus",
                "artist": "Falco",
                "duration": "3:45"
            }
        ],
        "createdBy": {
            "id": 106,
            "username": "rocker",
            "email": "rocker@example.com"
        }
    }
]


const PlaylistManagementComponent = () => {

    const [createDialogVisibility, setCreateDialogVisibility] = useState<boolean>(false);


    /*
    returns appropriate icon for different playlist visibilities
     */
    const getStatusIcon = (status: string) => {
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
            />

            {/* Loop over playlists to create cards */}
            {playlists.map((playlist) => (
                <div key={playlist.id} className="p-col-12 p-md-4 p-lg-3">
                    <Card
                        title={
                            <div className="p-d-flex p-ai-center">
                                <span className="p-mr-2">{playlist.title}  </span>
                                <span className={`p-tooltip-target-${playlist.id}`}>
                                    {getStatusIcon(playlist.visibility)}
                                </span>
                            </div>
                        }
                        style={{ width: '100%', marginBottom: '2rem', height: 'auto' }}
                    >
                        <div className="playlist-info">
                            <p>
                                Created by: {playlist.createdBy.username}
                            </p>
                            <ul>
                                {playlist.songs.map((song) => (
                                    <li key={song.id}>
                                        {song.title} by {song.artist} - {song.duration}
                                    </li>
                                ))}
                            </ul>
                        </div>
                        {/* TODO: might need to change buttons and hide delete button in settings and maybe delete play button */}
                        <Button icon="pi pi-play" className="p-button-success" style={{ marginRight: "10px"}} />
                        <Button icon="pi pi-pencil" className="p-button-secondary" tooltip="Edit Playlist" />
                    </Card>

                    <Tooltip target={`.p-tooltip-target-${playlist.id}`} content={playlist.visibility} autoHide />
                </div>

            ))}
        </Card>

    );
};

export default PlaylistManagementComponent;