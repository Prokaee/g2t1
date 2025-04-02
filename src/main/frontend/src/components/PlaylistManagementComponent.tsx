import React from 'react';
import { Card } from 'primereact/card';
import { Button } from 'primereact/button';
import { Avatar } from 'primereact/avatar';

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
    }
]


const PlaylistManagementComponent = () => {
    return (
        <Card title="Playlist Overview" className="m-4">
            {/* Loop over playlists to create cards */}
            {playlists.map((playlist) => (
                <div key={playlist.id} className="p-col-12 p-md-4 p-lg-3">
                    <Card
                        title={playlist.title}
                        subTitle={`Visibility: ${playlist.visibility}`}
                        style={{ width: '100%', marginBottom: '2rem' }}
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
                        <Button label="Play" icon="pi pi-play" className="p-button-success" style={{ marginRight: "10px"}} />
                        <Button label="Delete" icon="pi pi-trash" className="p-button-danger" />
                    </Card>
                </div>
            ))}
        </Card>

    );
};

export default PlaylistManagementComponent;