import React, { useEffect, useRef, useState } from "react";
import DataTable from "../widgets/DataTable";
import "../../styles/Playback.css";
import { useUser } from "../../Contexts/AuthenticatedUserContext";
import { Toast } from "primereact/toast";
import {
    ClusterControllerApi,
    ClusterDTO,
    PlaybackControllerApi,
    RaspberryPiControllerApi,
    UserxRole,
    PlaybackStateFrontendDTO,
} from "../../generated-skeleton-api";
import { Button } from "primereact/button";
import "../../styles/Button.css";
import {getDetailedErrorMessage} from "../../utilities/errorHelpers";
import { Dialog } from "primereact/dialog";
import { AxiosResponse } from "axios";

interface PlaybackTableProps {}

// Define types for loading states
type ClusterActionLoading = {
    playMain?: boolean;
    playAlt?: boolean;
    stop?: boolean;
    skip?: boolean;
    details?: boolean;
};
type ClusterLoadingStates = {
    [clusterId: number]: ClusterActionLoading;
};
type PiLoadingStates = {
    [piId: number]: boolean;
};

const PlaybackTable: React.FC<PlaybackTableProps> = ({}) => {
    const { getCurrentUser } = useUser();
    const user = getCurrentUser();
    const toastRef = useRef<Toast>(null);

    const [clusters, setClusters] = useState<ClusterDTO[]>([]);

    const [isSyncDialogVisible, setIsSyncDialogVisible] = useState(false);
    const [currentClusterIdForSync, setCurrentClusterIdForSync] = useState<number | null>(null);
    const [failedPisForSync, setFailedPisForSync] = useState<{ [key: string]: string; } | null>(null);

    const [isDetailsDialogVisible, setIsDetailsDialogVisible] = useState(false);
    const [currentClusterDetails, setCurrentClusterDetails] = useState<PlaybackStateFrontendDTO | null>(null);
    const [currentClusterIdForDetails, setCurrentClusterIdForDetails] = useState<number | null>(null);
    const [failedPisInDetails, setFailedPisInDetails] = useState<{ [key: string]: string; } | null>(null);

    // Loading states
    const [clusterActionLoading, setClusterActionLoading] = useState<ClusterLoadingStates>({});
    const [piSyncLoading, setPiSyncLoading] = useState<PiLoadingStates>({});

    /**
     * Fetch clusters on mount
     */
    useEffect(() => {
        fetchClusters().then(() => {});
    }, []);

    /**
     * Set loading state for a cluster action
     * @param clusterId - ID of the cluster
     * @param action - Action name (playMain, playAlt, stop, skip, details)
     * @param isLoading - Whether the action is currently loading
     */
    const setLoadingState = (clusterId: number, action: keyof ClusterActionLoading, isLoading: boolean) => {
        setClusterActionLoading(prev => ({
            ...prev,
            [clusterId]: {
                ...prev[clusterId],
                [action]: isLoading
            }
        }));
    };

    /**
     * Set loading state for a specific Raspberry Pi sync action
     * @param piId - Generated ID of the Raspberry Pi
     * @param isLoading - Whether the Pi is currently syncing
     */
    const setPiLoadingState = (piId: number, isLoading: boolean) => {
        setPiSyncLoading(prev => ({
            ...prev,
            [piId]: isLoading
        }));
    };

    /**
     * Fetch all clusters (depending on user role)
     */
    const fetchClusters = async () => {
        const clusterController = new ClusterControllerApi();
        try {
            let response: AxiosResponse<ClusterDTO[]>;
            if (user.roles?.includes(UserxRole.SYSTEM_ADMIN)) {
                response = await clusterController.getAllClusters();
            } else {
                response = await clusterController.getClustersByUser({ id: user.id!});
            }
            setClusters(response.data);
        } catch (error) {
            toastRef.current?.show({
                severity: "error",
                summary: "Error Fetching Clusters",
                detail: getDetailedErrorMessage(error, "Could not load cluster data."),
                life: 5000,
            });
        }
    };

    /**
     * Handle playback command (play, stop, skip)
     * @param command - Function to call from controller
     * @param cluster_id - Cluster ID
     * @param commandName - Name to display in toast
     * @param actionKey - Key of the action for loading state
     */
    const handlePlaybackCommand = async (
        command: (params: { id: number }) => Promise<AxiosResponse<{ [key: string]: string; }>>,
        cluster_id: number,
        commandName: string,
        actionKey: keyof ClusterActionLoading
    ) => {
        setLoadingState(cluster_id, actionKey, true);
        try {
            const response = await command({ id: cluster_id });
            if (response.status === 207) {
                toastRef.current?.show({
                    severity: "warn",
                    summary: `${commandName} Partially Successful`,
                    detail: `Command sent, but some Raspberry Pis reported issues.`,
                    life: 5000,
                });
                setFailedPisForSync(response.data);
                setCurrentClusterIdForSync(cluster_id);
                setIsSyncDialogVisible(true);
            } else if (response.status >= 200 && response.status < 300) {
                toastRef.current?.show({
                    severity: "success",
                    summary: `${commandName} Control`,
                    detail: `${commandName} command sent successfully for cluster ${cluster_id}.`,
                    life: 3000,
                });
                if (isDetailsDialogVisible && currentClusterIdForDetails === cluster_id) {
                    handleViewDetails(cluster_id, false);
                }
            }
        } catch (error) {
            toastRef.current?.show({
                severity: "error",
                summary: `Error ${commandName}`,
                detail: getDetailedErrorMessage(error, `Failed to send ${commandName.toLowerCase()} command.`),
                life: 5000,
            });
        } finally {
            setLoadingState(cluster_id, actionKey, false);
        }
    };

    /**
     * Wrapper to handle Play Default/Alternative command
     * @param cluster_id - Cluster ID
     * @param main - Whether to play default (true) or alternative (false) playlist
     */
    const handlePlay = (cluster_id: number, main: boolean) => {
        const playbackController = new PlaybackControllerApi();
        const command = main ? playbackController.startPlaybackDefault : playbackController.startPlaybackAlternative;
        const commandName = main ? "Play Default" : "Play Alternative";
        const actionKey = main ? 'playMain' : 'playAlt';
        handlePlaybackCommand(command.bind(playbackController), cluster_id, commandName, actionKey);
    };

    /**
     * Stop playback for a given cluster
     * @param cluster_id - Cluster ID
     */
    const handleStop = (cluster_id: number) => {
        const playbackController = new PlaybackControllerApi();
        handlePlaybackCommand(playbackController.stopPlayback.bind(playbackController), cluster_id, "Stop Playback", 'stop');
    };

    /**
     * Skip current track for a given cluster
     * @param cluster_id - Cluster ID
     */
    const handleSkip = (cluster_id: number) => {
        const playbackController = new PlaybackControllerApi();
        handlePlaybackCommand(playbackController.skipPlayback.bind(playbackController), cluster_id, "Skip Track", 'skip');
    };

    /**
     * Fetch and show playback details for a cluster
     * @param cluster_id - Cluster ID
     * @param openDialog - Whether to open the dialog after fetching details (default true)
     */
    const handleViewDetails = async (cluster_id: number, openDialog: boolean = true) => {
        if (openDialog) setLoadingState(cluster_id, 'details', true);
        const clusterController = new ClusterControllerApi();
        setCurrentClusterIdForDetails(cluster_id);
        try {
            const response = await clusterController.getPlaybackInformation({ id: cluster_id });
            setCurrentClusterDetails(response.data);
            if (response.data.failedRaspberryPies && Object.keys(response.data.failedRaspberryPies).length > 0) {
                setFailedPisInDetails(response.data.failedRaspberryPies);
            } else {
                setFailedPisInDetails(null);
            }
            if (openDialog) {
                setIsDetailsDialogVisible(true);
            }
        } catch (error) {
            toastRef.current?.show({
                severity: "error",
                summary: "Error Fetching Details",
                detail: getDetailedErrorMessage(error, "Could not load playback details."),
                life: 5000,
            });
            setCurrentClusterDetails(null);
            setFailedPisInDetails(null);
            if (openDialog) {
                setIsDetailsDialogVisible(false);
            }
        } finally {
            if (openDialog) setLoadingState(cluster_id, 'details', false);
        }
    };

    /**
     * Manually sync a Raspberry Pi
     * @param piGeneratedId - ID of the Pi
     * @param currentFailedPis - Current map of failed Pis
     * @param setFailedPisState - State setter for failed Pis
     * @param onAllSyncedOrClosed - Optional callback if all Pis are synced
     * @param reFetchDetailsForClusterId - Cluster ID to re-fetch playback details for (optional)
     */
    const handleSyncPi = async (
        piGeneratedId: number,
        currentFailedPis: { [key: string]: string; } | null,
        setFailedPisState: React.Dispatch<React.SetStateAction<{ [key: string]: string; } | null>>,
        onAllSyncedOrClosed?: () => void,
        reFetchDetailsForClusterId?: number | null
    ) => {
        setPiLoadingState(piGeneratedId, true);
        const raspberryPiController = new RaspberryPiControllerApi();
        try {
            await raspberryPiController.synchronizeRaspberryPi({ id: piGeneratedId });
            toastRef.current?.show({
                severity: "info",
                summary: "Sync Initiated",
                detail: `Raspberry Pi (Generated ID: ${piGeneratedId}) sync command sent.`,
                life: 3000,
            });

            if (currentFailedPis) {
                const updatedFailedPis = { ...currentFailedPis };
                delete updatedFailedPis[piGeneratedId.toString()];

                if (Object.keys(updatedFailedPis).length === 0) {
                    setFailedPisState(null);
                    if (onAllSyncedOrClosed) onAllSyncedOrClosed();
                } else {
                    setFailedPisState(updatedFailedPis);
                }
            }
            if (reFetchDetailsForClusterId) {
                handleViewDetails(reFetchDetailsForClusterId, false);
            }
        } catch (error) {
            toastRef.current?.show({
                severity: "error",
                summary: "Sync Error",
                detail: getDetailedErrorMessage(error, `Failed to sync Raspberry Pi (Generated ID: ${piGeneratedId}).`),
                life: 5000,
            });
        } finally {
            setPiLoadingState(piGeneratedId, false);
        }
    };

    /**
     * Footer for the sync dialog.
     * Closes the dialog and resets sync-related state.
     */
    const syncDialogFooter = (
        <div>
            <Button label="Close" icon="pi pi-times" onClick={() => {
                setIsSyncDialogVisible(false);
                setFailedPisForSync(null);
                setCurrentClusterIdForSync(null);
            }} className="p-button-text" />
        </div>
    );


    /**
     * Footer for the details dialog.
     * Closes the dialog and retains existing state.
     */
    const detailsDialogFooter = (
        <div>
            <Button label="Close" icon="pi pi-times" onClick={() => setIsDetailsDialogVisible(false)} className="p-button-text" />
        </div>
    );


    return (
        <div className="playback-table-wrapper">
            <Toast ref={toastRef} />
            <DataTable
                header={[
                    { node: "Cluster", hideWhenSmall: null, sortable: true },
                    { node: "Action", hideWhenSmall: null, disableFilter: true },
                ]}
                data={clusters.map((cluster) => [
                    cluster.name,
                    <>
                        <Button
                            key={`play-main-${cluster.id}`}
                            icon={"pi pi-play"}
                            tooltip={"Play Default Playlist"}
                            onClick={() => handlePlay(cluster.id!, true)}
                            loading={clusterActionLoading[cluster.id!]?.playMain || false}
                            className={"playback-button"}
                        />
                        <Button
                            key={`play-alternative-${cluster.id}`}
                            icon={"pi pi-play"}
                            tooltip={"Play Alternative Playlist"}
                            onClick={() => handlePlay(cluster.id!, false)}
                            loading={clusterActionLoading[cluster.id!]?.playAlt || false}
                            className={"playback-button"}
                        />
                        <Button
                            key={`pause-${cluster.id}`}
                            icon={"pi pi-pause"}
                            tooltip={"Stop"}
                            onClick={() => handleStop(cluster.id!)}
                            loading={clusterActionLoading[cluster.id!]?.stop || false}
                            className={"playback-button"}
                        />
                        <Button
                            key={`skip-${cluster.id}`}
                            icon={"pi pi-step-forward"}
                            tooltip={"Skip Track"}
                            onClick={() => handleSkip(cluster.id!)}
                            loading={clusterActionLoading[cluster.id!]?.skip || false}
                            className={"playback-button"}
                        />
                        <Button
                            key={`view-details-${cluster.id}`}
                            icon={"pi pi-eye"}
                            tooltip={"View details"}
                            onClick={() => handleViewDetails(cluster.id!)}
                            loading={clusterActionLoading[cluster.id!]?.details || false}
                            className={"playback-button"}
                        />
                    </>
                ])}
            />

            {isSyncDialogVisible && currentClusterIdForSync && failedPisForSync && (
                <Dialog
                    header={`Sync Issues for Cluster ${clusters.find(c => c.id === currentClusterIdForSync)?.name || currentClusterIdForSync}`}
                    visible={isSyncDialogVisible}
                    style={{ width: "50vw", minWidth: "350px" }}
                    footer={syncDialogFooter}
                    onHide={() => {
                        setIsSyncDialogVisible(false);
                        setFailedPisForSync(null);
                        setCurrentClusterIdForSync(null);
                    }}
                >
                    <p>The following Raspberry Pis reported issues during the last command. You can attempt to sync them individually.</p>
                    {Object.entries(failedPisForSync).length > 0 ? (
                        Object.entries(failedPisForSync).map(([piId, errorMessage]) => (
                            <div key={`sync-${piId}`} className="p-d-flex p-jc-between p-ai-center p-mb-2" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
                                <span style={{ flexGrow: 1, marginRight: '1rem' }}>
                                    Raspberry Pi (Generated ID): {piId} <br />
                                    Error: <em>{errorMessage}</em>
                                </span>
                                <Button
                                    label="Sync"
                                    icon="pi pi-sync"
                                    onClick={() => handleSyncPi(
                                        Number(piId),
                                        failedPisForSync,
                                        setFailedPisForSync,
                                        () => setIsSyncDialogVisible(false)
                                    )}
                                    className="p-button-sm p-button-warning"
                                    loading={piSyncLoading[Number(piId)] || false}
                                />
                            </div>
                        ))
                    ) : (
                        <p>No specific Pi failures identified for this command.</p>
                    )}
                </Dialog>
            )}

            {isDetailsDialogVisible && currentClusterDetails && currentClusterIdForDetails && (
                <Dialog
                    header={`Playback Details for Cluster ${clusters.find(c => c.id === currentClusterIdForDetails)?.name || currentClusterIdForDetails}`}
                    visible={isDetailsDialogVisible}
                    style={{ width: "60vw", minWidth: "400px" }}
                    footer={detailsDialogFooter}
                    onHide={() => {
                        setIsDetailsDialogVisible(false);
                        setCurrentClusterDetails(null);
                        setCurrentClusterIdForDetails(null);
                        setFailedPisInDetails(null);
                    }}
                >
                    <div>
                        <p><strong>Status:</strong> {currentClusterDetails.isPlaying ? "Playing" : "Stopped/Paused"}</p>
                        <p><strong>Current Song:</strong> {currentClusterDetails.songName || "N/A"} (ID: {currentClusterDetails.currentSongId || "N/A"})</p>
                        <p><strong>Current Playlist:</strong> {currentClusterDetails.playlistName || "N/A"} (ID: {currentClusterDetails.currentPlaylistId || "N/A"})</p>
                    </div>
                    {failedPisInDetails && Object.keys(failedPisInDetails).length > 0 && (
                        <>
                            <hr style={{margin: "1rem 0"}}/>
                            <h4>Raspberry Pi Issues:</h4>
                            <p>The following Raspberry Pis reported issues or could not be reached:</p>
                            {Object.entries(failedPisInDetails).map(([piId, errorMessage]) => (
                                <div key={`details-sync-${piId}`} className="p-d-flex p-jc-between p-ai-center p-mb-2" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
                                    <span style={{ flexGrow: 1, marginRight: '1rem' }}>
                                        Raspberry Pi (Generated ID): {piId} <br />
                                        Error: <em>{errorMessage}</em>
                                    </span>
                                    <Button
                                        label="Sync"
                                        icon="pi pi-sync"
                                        onClick={() => handleSyncPi(
                                            Number(piId),
                                            failedPisInDetails,
                                            setFailedPisInDetails,
                                            undefined,
                                            currentClusterIdForDetails
                                        )}
                                        className="p-button-sm p-button-warning"
                                        loading={piSyncLoading[Number(piId)] || false}
                                    />
                                </div>
                            ))}
                        </>
                    )}
                </Dialog>
            )}
        </div>
    );
};

export default PlaybackTable;