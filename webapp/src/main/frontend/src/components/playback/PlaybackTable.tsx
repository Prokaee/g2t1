import React, { useEffect, useRef, useState } from "react";
import DataTable from "../widgets/DataTable";
import "../../styles/Playback.css";
import { useUser } from "../../Contexts/AuthenticatedUserContext";
import { Toast } from "primereact/toast";
import {
    ClusterControllerApi,
    ClusterDTO,
    PlaybackControllerApi,
    PlaylistControllerApi,
    PlaylistDTO,
    SongControllerApi,
    SongDTO,
} from "../../generated-skeleton-api";
import { Button } from "primereact/button";
import "../../styles/Button.css";
import {getDetailedErrorMessage} from "../../utilities/errorHelpers";

interface PlaybackTableProps {}

const PlaybackTable: React.FC<PlaybackTableProps> = ({}) => {
    // Get the current user from the context
    const { getCurrentUser } = useUser();
    const user = getCurrentUser();

    // Refs for toast
    const toastRef = useRef<Toast>(null);

    const [clusters, setClusters] = useState<ClusterDTO[]>([]);
    const [loadingClusterId, setLoadingClusterId] = useState<number | null>(null);
    const [playlistTitles, setPlaylistTitles] = useState<Record<number, string>>({});
    const [songTitles, setSongTitles] = useState<Record<number, string>>({});

    // Fetch all songs and map their IDs to titles
    const fetchSongTitles = async () => {
        try {
            const songApi = new SongControllerApi();
            const songsResp = await songApi.getAllSongs({ withCredentials: true });
            const songs: SongDTO[] = Array.from(songsResp.data as any); // Cast Set<SongDTO> to array
            const songMap: Record<number, string> = {};
            songs.forEach(song => {
                if (song.id !== undefined && song.title) {
                    songMap[song.id] = song.title;
                }
            });
            setSongTitles(songMap);
        } catch (error: any) {
            console.error("Failed to fetch songs. Full error:", error);
        }
    };

    // Fetch playlists by IDs and map their IDs to titles
    const fetchPlaylistTitles = async (playlistIds: number[]) => {
        const playlistApi = new PlaylistControllerApi();
        const newTitles: Record<number, string> = {};
        await Promise.all(
            playlistIds.map(async (id) => {
                if (id && !(id in playlistTitles)) {
                    try {
                        const resp = await playlistApi.getPlaylist({ id }, { withCredentials: true });
                        const playlist: PlaylistDTO = resp.data;
                        if (playlist && playlist.id !== undefined && playlist.title) {
                            newTitles[playlist.id] = playlist.title;
                        }
                    } catch (error) {
                        // fallback to ID if not found
                        newTitles[id] = `Playlist #${id}`;
                    }
                }
            })
        );
        setPlaylistTitles(prev => ({ ...prev, ...newTitles }));
    };

    const fetchData = async () => {
        try {
            const clusterController = new ClusterControllerApi();
            const clusterData = await clusterController
                .getClustersByUser({ id: user.id! }, { withCredentials: true })
                .then((response) => response.data);
            setClusters(clusterData);

            // Collect all unique playlist IDs from clusters
            const playlistIds = Array.from(
                new Set(
                    clusterData
                        .map((c: ClusterDTO) => c.currentPlaylistId)
                        .filter((id: number | undefined): id is number => !!id)
                )
            );
            await fetchPlaylistTitles(playlistIds);
        } catch (error: any) {
            console.error("Failed to fetch clusters. Full error:", error);
            const detailMessage = getDetailedErrorMessage(error, "Failed to fetch clusters.");
            toastRef.current?.show({
                severity: "error",
                summary: "Error Fetching Clusters",
                detail: detailMessage,
                life: 6000, // Keep toast longer for errors
            });
        }
    };

    useEffect(() => {
        fetchSongTitles();
    }, []);

    useEffect(() => {
        fetchData();
    }, []);

    // Helper to get playlist label
    const getPlaylistLabel = (playlistId: number | undefined) => {
        if (!playlistId) return "NO PLAYLIST";
        return playlistTitles[playlistId] || `Playlist #${playlistId}`;
    };

    // Helper to get song label
    const getSongLabel = (songId: number | undefined) => {
        if (!songId) return "NO SONG";
        return songTitles[songId] || `Song #${songId}`;
    };

    const handlePlayPause = async (cluster: ClusterDTO) => {
        setLoadingClusterId(cluster.id!);
        const playbackApi = new PlaybackControllerApi();
        try {
            if (cluster.isPlaying) {
                await playbackApi.stopPlayback(
                    { id: cluster.id! },
                    { withCredentials: true },
                );
                toastRef.current?.show({
                    severity: "info",
                    summary: "Paused",
                    detail: `Playback paused for ${cluster.name}`,
                });
            } else {
                // Default to starting the default playlist
                await playbackApi.startPlaybackDefault(
                    { id: cluster.id! },
                    { withCredentials: true },
                );
                toastRef.current?.show({
                    severity: "success",
                    summary: "Playing",
                    detail: `Playback started for ${cluster.name}`,
                });
            }
            await fetchData();
        } catch (error: any) {
            console.error("Playback action failed. Full error:", error);
            const detailMessage = getDetailedErrorMessage(error, `Playback action failed for ${cluster.name}.`);
            toastRef.current?.show({
                severity: "error",
                summary: "Playback Action Error",
                detail: detailMessage,
                life: 6000,
            });
        }
        setLoadingClusterId(null);
    };

    const handleSkip = async (cluster: ClusterDTO) => {
        setLoadingClusterId(cluster.id!);
        const playbackApi = new PlaybackControllerApi();
        try {
            await playbackApi.skipPlayback(
                { id: cluster.id! },
                { withCredentials: true },
            );
            toastRef.current?.show({
                severity: "info",
                summary: "Skipped",
                detail: `Skipped song for ${cluster.name}`,
            });
            await fetchData();
        } catch (error: any) {
            console.error("Skip action failed. Full error:", error);
            const detailMessage = getDetailedErrorMessage(error, `Skip action failed for ${cluster.name}.`);
            toastRef.current?.show({
                severity: "error",
                summary: "Skip Song Error",
                detail: detailMessage,
                life: 6000,
            });
        }
        setLoadingClusterId(null);
    };

    const handleSwapPlaylist = async (cluster: ClusterDTO) => {
        setLoadingClusterId(cluster.id!);
        const playbackApi = new PlaybackControllerApi();
        try {
            // If current playlist is playlist1, swap to alternative, else swap to default
            if (cluster.currentPlaylistId === cluster.playlist1) {
                await playbackApi.startPlaybackAlternative(
                    { id: cluster.id! },
                    { withCredentials: true },
                );
                toastRef.current?.show({
                    severity: "info",
                    summary: "Swapped",
                    detail: `Swapped to alternative playlist for ${cluster.name}`,
                });
            } else {
                await playbackApi.startPlaybackDefault(
                    { id: cluster.id! },
                    { withCredentials: true },
                );
                toastRef.current?.show({
                    severity: "info",
                    summary: "Swapped",
                    detail: `Swapped to default playlist for ${cluster.name}`,
                });
            }
            await fetchData();
        } catch (error: any) {
            console.error("Swap playlist failed. Full error:", error);
            const detailMessage = getDetailedErrorMessage(error, `Swap playlist failed for ${cluster.name}.`);
            toastRef.current?.show({
                severity: "error",
                summary: "Swap Playlist Error",
                detail: detailMessage,
                life: 6000,
            });
        }
        setLoadingClusterId(null);
    };

    return (
        <div className="playback-table-wrapper">
            <Toast ref={toastRef} />
            <DataTable
                header={[
                    { node: "Cluster", hideWhenSmall: null, sortable: true },
                    { node: "Current Playlist", hideWhenSmall: null, sortable: true },
                    { node: "Current Song", hideWhenSmall: null, sortable: true },
                    { node: "State", hideWhenSmall: null, sortable: true },
                    {
                        node: "Action",
                        hideWhenSmall: null,
                        disableFilter: true,
                        grow: 0.5,
                    },
                ]}
                data={clusters.map((cluster) => [
                    cluster.name,
                    getPlaylistLabel(cluster.currentPlaylistId),
                    getSongLabel(cluster.currentSongId),
                    cluster.isPlaying ? "Playing" : "Paused",
                    <div style={{ display: "flex", gap: "0.5rem" }} key={`actions-${cluster.id}`}>
                        <Button
                            key={`playpause-${cluster.id}`}
                            icon={cluster.isPlaying ? "pi pi-pause" : "pi pi-play"}
                            className="custom-button"
                            tooltip={cluster.isPlaying ? "Pause" : "Play"}
                            loading={loadingClusterId === cluster.id}
                            onClick={() => handlePlayPause(cluster)}
                            disabled={loadingClusterId !== null && loadingClusterId !== cluster.id} // Disable if another cluster is loading
                        />
                        <Button
                            key={`skip-${cluster.id}`}
                            icon="pi pi-forward"
                            className="custom-button"
                            tooltip="Skip Song"
                            loading={loadingClusterId === cluster.id}
                            onClick={() => handleSkip(cluster)}
                            disabled={loadingClusterId !== null && loadingClusterId !== cluster.id} // Disable if another cluster is loading
                        />
                        <Button
                            key={`swap-${cluster.id}`}
                            icon="pi pi-refresh"
                            className="custom-button"
                            tooltip="Swap Playlist"
                            loading={loadingClusterId === cluster.id}
                            onClick={() => handleSwapPlaylist(cluster)}
                            disabled={loadingClusterId !== null && loadingClusterId !== cluster.id} // Disable if another cluster is loading
                        />
                    </div>,
                ])}
            />
        </div>
    );
};

export default PlaybackTable;