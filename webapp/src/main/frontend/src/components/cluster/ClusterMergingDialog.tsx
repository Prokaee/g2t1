import {
    ClusterControllerApi,
    ClusterDTO,
    NetworkDTO,
    PlaylistDTO,
} from "../../generated-skeleton-api";
import React, {useEffect, useRef, useState} from "react";
import {Dialog} from "primereact/dialog";
import {Button} from "primereact/button";
import {Dropdown} from "primereact/dropdown";
import {Toast} from "primereact/toast";

interface ClusterMergingDialogProps {
    clusters: ClusterDTO[];
    setClusters: React.Dispatch<React.SetStateAction<ClusterDTO[]>>;
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    networks: NetworkDTO[];
    playlists: PlaylistDTO[];
}

const ClusterMergingDialog : React.FC<ClusterMergingDialogProps> = ({clusters, setClusters, dialogVisibility, setDialogVisibility, networks, playlists}) => {

    const toastRef = useRef<Toast>(null);

    const [selectedCluster1, setSelectedCluster1] = useState<ClusterDTO | null>(null);
    const [selectedCluster2, setSelectedCluster2] = useState<ClusterDTO | null>(null);
    const [reSync, setReSync] = useState<boolean>(false);

    /**
     * Reset form fields when the dialog is reopened
     */
    useEffect(() => {
        setSelectedCluster1(null);
        setSelectedCluster2(null);
    }, [reSync]);


    /**
     * Cancel button handler: close dialog and reset state
     */
    const handleCancel = () => {
        setDialogVisibility(false);
        setReSync(!reSync);
    }

    /**
     * Save (merge) handler: performs auto or manual merge depending on optional fields
     */
    const handleSave = async () => {
        const clusterController = new ClusterControllerApi();

        if (!selectedCluster1) return;
        if (!selectedCluster2) return;

        try {
            const clusterData = await clusterController.mergeClusters({id1: selectedCluster1.id!, id2: selectedCluster2.id!}).then(response => response.data);

            // update local state
            setClusters((prevClusters) => [
                ...prevClusters.filter(
                    (cluster) => cluster.id !== selectedCluster1.id && cluster.id !== selectedCluster2.id
                ),
                clusterData,
            ]);

            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'success',
                    summary: 'Clusters Merged',
                    detail: `Clusters were merged successfully. The merged cluster is "${clusterData.name}"`,
                    life: 3000
                });
            }

        } catch (error : any) {
            console.error("Error merging clusters " + error);

            if (toastRef.current) {
                // eslint-disable-next-line @typescript-eslint/no-var-requires
                const { getDetailedErrorMessage } = require("../../utilities/errorHelpers");
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Cluster Merge Failed',
                    detail: getDetailedErrorMessage(error, "Cluster Merge Failed"),
                    life: 3000
                });
            }
        }

        setReSync(!reSync);
        setDialogVisibility(false);
    }

    /**
     * Footer buttons for the Dialog
     */
    const footer = (
        <div style={{ display: "flex", justifyContent: "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            <Button
                label="Merge"
                icon="pi pi-arrow-down-left-and-arrow-up-right-to-center"
                onClick={handleSave}
                autoFocus
                disabled={ !selectedCluster1 || !selectedCluster2 || selectedCluster1 === selectedCluster2 }
            />
        </div>
    );

    return (
        <>
            <Dialog
                header="Merge Clusters"
                visible={dialogVisibility}
                style={{ width: "90%", maxWidth: "500px" }}
                footer={footer}
                onHide={handleCancel}
                modal
            >
                {/* Dropdown to select cluster 1 to merge */}
                <div className="p-field" style={{ marginTop: "10px" }}>
                    <h3>Select Cluster 1</h3>
                    <Dropdown
                        id="network"
                        value={selectedCluster1}
                        options={clusters}
                        onChange={(e) => setSelectedCluster1(e.value)}
                        placeholder="Select Cluster"
                        className="w-full"
                        optionLabel="name"
                        emptyMessage="No existing clusters found. Please create a new cluster first."
                        filter
                    />
                </div>

                {/* Dropdown to select cluster 2 to merge */}
                <div className="p-field" style={{ marginTop: "10px" }}>
                    <h3>Select Cluster 2</h3>
                    <Dropdown
                        id="network"
                        value={selectedCluster2}
                        options={clusters}
                        onChange={(e) => setSelectedCluster2(e.value)}
                        placeholder="Select Cluster"
                        className="w-full"
                        optionLabel="name"
                        emptyMessage="No existing clusters found. Please create a new cluster first."
                        filter
                        invalid={(selectedCluster1 === selectedCluster2) && (selectedCluster1 !== null && selectedCluster2 !== null)}
                    />
                </div>
            </Dialog>

            <Toast ref={toastRef} />
        </>
    )
}

export default ClusterMergingDialog;