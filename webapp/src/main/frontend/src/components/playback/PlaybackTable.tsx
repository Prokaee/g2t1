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
    RaspberryPiControllerApi,
    SongControllerApi,
    SongDTO,
} from "../../generated-skeleton-api";
import { Button } from "primereact/button";
import "../../styles/Button.css";
import {getDetailedErrorMessage} from "../../utilities/errorHelpers";
import { Dialog } from "primereact/dialog";
import { AxiosResponse } from "axios";

interface PlaybackTableProps {}

const PlaybackTable: React.FC<PlaybackTableProps> = ({}) => {
    const { getCurrentUser } = useUser();
    const user = getCurrentUser();
    const toastRef = useRef<Toast>(null);

    const [clusters, setClusters] = useState<ClusterDTO[]>([]);
    const [loadingClusterId, setLoadingClusterId] = useState<number | null>(null);
    const [playlistTitles, setPlaylistTitles] = useState<Record<number, string>>({});
    const [songTitles, setSongTitles] = useState<Record<number, string>>({});

    const [showSyncDialog, setShowSyncDialog] = useState<boolean>(false);
    const [piToSync, setPiToSync] = useState<number[]>([]);
    const [isSyncing, setIsSyncing] = useState<boolean>(false);
    const [syncDialogMessage, setSyncDialogMessage] = useState<string>("");

    const fetchSongTitles = async () => {
        try {
            const songApi = new SongControllerApi();
            const songsResp = await songApi.getAllSongs({ withCredentials: true });
            const songs: SongDTO[] = Array.from(songsResp.data as any);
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

    const fetchPlaylistTitles = async (playlistIds: number[]) => {
        const playlistApi = new PlaylistControllerApi();
        const newTitles: Record<number, string> = {};
        const uniqueIdsToFetch = playlistIds.filter(id => id && !(id in playlistTitles));

        if (uniqueIdsToFetch.length === 0) return;

        await Promise.all(
            uniqueIdsToFetch.map(async (id) => {
                try {
                    const resp = await playlistApi.getPlaylist({ id }, { withCredentials: true });
                    const playlist: PlaylistDTO = resp.data;
                    if (playlist && playlist.id !== undefined && playlist.title) {
                        newTitles[playlist.id] = playlist.title;
                    }
                } catch (error) {
                    newTitles[id] = `Playlist #${id}`;
                }
            })
        );
        setPlaylistTitles(prev => ({ ...prev, ...newTitles }));
    };

    const fetchData = async () => {
        if (!user || user.id === undefined) return;
        try {
            const clusterController = new ClusterControllerApi();
            const clusterData = await clusterController
                .getClustersByUser({ id: user.id! }, { withCredentials: true })
                .then((response) => response.data);
            setClusters(clusterData);

            const playlistIds = Array.from(
                new Set(
                    clusterData
                        .flatMap((c: ClusterDTO) => [c.currentPlaylistId, c.playlist1, c.playlist2])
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
                life: 6000,
            });
        }
    };

    useEffect(() => {
        fetchSongTitles();
    }, []);

    useEffect(() => {
        fetchData();
    }, []);

    const getPlaylistLabel = (playlistId: number | undefined) => {
        if (!playlistId) return "NO PLAYLIST";
        return playlistTitles[playlistId] || `Playlist #${playlistId}`;
    };

    const getSongLabel = (songId: number | undefined) => {
        if (!songId) return "NO SONG";
        return songTitles[songId] || `Song #${songId}`;
    };

    const handleApiAction = async (
        cluster: ClusterDTO,
        action: () => Promise<AxiosResponse<{ [key: string]: any }>>,
        successSummary: string,
        successDetail: string,
        errorSummary: string
    ) => {
        if (cluster.id === undefined) return;
        setLoadingClusterId(cluster.id);
        try {
            const response = await action();

            if (response.status === 207) {
                const piData = response.data; // response.data is already the body for 207
                const piIdsToSync = Object.keys(piData).map(Number).filter(id => piData[id] === null);

                if (piIdsToSync.length > 0) {
                    setPiToSync(piIdsToSync);
                    setSyncDialogMessage(
                        `Action for cluster '${cluster.name}' was processed, but the following Raspberry Pis require synchronization to reflect the changes:`
                    );
                    setShowSyncDialog(true);
                    toastRef.current?.show({
                        severity: "warn",
                        summary: "Synchronization Recommended",
                        detail: `Cluster '${cluster.name}' updated. Some devices need sync.`,
                        life: 5000,
                    });
                } else {
                    toastRef.current?.show({
                        severity: "info",
                        summary: "Action Processed (207)",
                        detail: `Action for cluster '${cluster.name}' processed with multi-status. No specific PIs reported for sync.`,
                        life: 3000,
                    });
                }
            } else { // For other success codes like 200, 204 etc.
                toastRef.current?.show({
                    severity: "success",
                    summary: successSummary,
                    detail: successDetail,
                });
            }
            await fetchData();
        } catch (error: any) {
            console.error(`${errorSummary} failed. Full error:`, error);
            const detailMessage = getDetailedErrorMessage(error, `${errorSummary} failed for ${cluster.name}.`);
            toastRef.current?.show({
                severity: "error",
                summary: errorSummary,
                detail: detailMessage,
                life: 6000,
            });
        } finally {
            setLoadingClusterId(null);
        }
    };

    const handlePlayPause = async (cluster: ClusterDTO) => {
        const playbackApi = new PlaybackControllerApi();
        const action = cluster.isPlaying
            ? () => playbackApi.stopPlayback({ id: cluster.id! }, { withCredentials: true })
            : () => playbackApi.startPlaybackDefault({ id: cluster.id! }, { withCredentials: true });

        await handleApiAction(
            cluster,
            action,
            cluster.isPlaying ? "Paused" : "Playing",
            `Playback ${cluster.isPlaying ? "paused" : "started"} for ${cluster.name}`,
            "Playback Action Error"
        );
    };

    const handleSkip = async (cluster: ClusterDTO) => {
        const playbackApi = new PlaybackControllerApi();
        await handleApiAction(
            cluster,
            () => playbackApi.skipPlayback({ id: cluster.id! }, { withCredentials: true }),
            "Skipped",
            `Skipped song for ${cluster.name}`,
            "Skip Song Error"
        );
    };

    const handleSwapPlaylist = async (cluster: ClusterDTO) => {
        const playbackApi = new PlaybackControllerApi();
        const isDefaultPlaylistActive = cluster.currentPlaylistId === cluster.playlist1;
        const action = isDefaultPlaylistActive
            ? () => playbackApi.startPlaybackAlternative({ id: cluster.id! }, { withCredentials: true })
            : () => playbackApi.startPlaybackDefault({ id: cluster.id! }, { withCredentials: true });

        await handleApiAction(
            cluster,
            action,
            "Swapped",
            `Swapped to ${isDefaultPlaylistActive ? "alternative" : "default"} playlist for ${cluster.name}`,
            "Swap Playlist Error"
        );
    };

    const handleSynchronizePis = async () => {
        setIsSyncing(true);
        const raspberryPiApi = new RaspberryPiControllerApi();
        const syncResults = { successful: 0, failed: 0, failedIds: [] as number[] };

        for (const piId of piToSync) {
            try {
                await raspberryPiApi.synchronizeRaspberryPi({ id: piId }, { withCredentials: true });
                syncResults.successful++;
            } catch (error: any) {
                syncResults.failed++;
                syncResults.failedIds.push(piId);
                console.error(`Failed to synchronize Raspberry Pi ${piId}:`, error);
                const detailMessage = getDetailedErrorMessage(error, `Failed to synchronize Pi ${piId}.`);
                toastRef.current?.show({
                    severity: "error",
                    summary: `Sync Error Pi ${piId}`,
                    detail: detailMessage,
                    life: 4000,
                });
            }
        }

        setIsSyncing(false);
        setShowSyncDialog(false);

        if (syncResults.failed === 0 && syncResults.successful > 0) {
            toastRef.current?.show({
                severity: "success",
                summary: "Synchronization Complete",
                detail: `All ${syncResults.successful} Raspberry Pis synchronized successfully.`,
                life: 3000,
            });
        } else if (syncResults.successful > 0) {
            toastRef.current?.show({
                severity: "warn",
                summary: "Partial Synchronization",
                detail: `${syncResults.successful} Pi(s) synchronized. ${syncResults.failed} Pi(s) failed (IDs: ${syncResults.failedIds.join(', ')}).`,
                life: 5000,
            });
        } else if (syncResults.failed > 0) {
            toastRef.current?.show({
                severity: "error",
                summary: "Synchronization Failed",
                detail: `Failed to synchronize all ${syncResults.failed} Raspberry Pi(s) (IDs: ${syncResults.failedIds.join(', ')}).`,
                life: 5000,
            });
        } else {
            toastRef.current?.show({
                severity: "info",
                summary: "Synchronization Processed",
                detail: "Synchronization process finished.",
                life: 3000,
            });
        }
        setPiToSync([]);
        await fetchData();
    };

    const syncDialogFooter = (
        <div>
            <Button label="Cancel" icon="pi pi-times" onClick={() => { setShowSyncDialog(false); setPiToSync([]); }} className="p-button-text" disabled={isSyncing} />
            <Button label="Synchronize" icon="pi pi-sync" onClick={handleSynchronizePis} loading={isSyncing} autoFocus />
        </div>
    );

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
                            loading={loadingClusterId === cluster.id && !showSyncDialog}
                            onClick={() => handlePlayPause(cluster)}
                            disabled={(loadingClusterId !== null && loadingClusterId !== cluster.id) || showSyncDialog}
                        />
                        <Button
                            key={`skip-${cluster.id}`}
                            icon="pi pi-forward"
                            className="custom-button"
                            tooltip="Skip Song"
                            loading={loadingClusterId === cluster.id && !showSyncDialog}
                            onClick={() => handleSkip(cluster)}
                            disabled={(loadingClusterId !== null && loadingClusterId !== cluster.id) || showSyncDialog || !cluster.isPlaying}
                        />
                        <Button
                            key={`swap-${cluster.id}`}
                            icon="pi pi-refresh"
                            className="custom-button"
                            tooltip="Swap Playlist"
                            loading={loadingClusterId === cluster.id && !showSyncDialog}
                            onClick={() => handleSwapPlaylist(cluster)}
                            disabled={(loadingClusterId !== null && loadingClusterId !== cluster.id) || showSyncDialog || !cluster.playlist2}
                        />
                    </div>,
                ])}
            />
            <Dialog
                header="Synchronization Required"
                visible={showSyncDialog}
                style={{ width: '50vw', minWidth: '350px' }}
                modal
                footer={syncDialogFooter}
                onHide={() => {
                    if (!isSyncing) {
                        setShowSyncDialog(false);
                        setPiToSync([]);
                    }
                }}
            >
                <p>{syncDialogMessage}</p>
                {piToSync.length > 0 && (
                    <>
                        <p>Raspberry Pi IDs to synchronize:</p>
                        <ul>
                            {piToSync.map(piId => <li key={piId}>{piId}</li>)}
                        </ul>
                    </>
                )}
            </Dialog>
        </div>
    );
};

export default PlaybackTable;