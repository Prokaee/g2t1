import {ClusterDTO, NetworkDTO, PlaylistDTO} from "../generated-skeleton-api";
import {Dialog} from "primereact/dialog";
import {Button} from "primereact/button";
import {useEffect, useState} from "react";
import {InputText} from "primereact/inputtext";

/**
 * Props passed to ClusterDialog
 */
interface RoomDialogProps {
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    clusters: ClusterDTO[];
    setClusters: React.Dispatch<React.SetStateAction<ClusterDTO[]>>;
    selectedCluster: ClusterDTO | null;
    isNewCluster: boolean;
}

const ClusterDialog : React.FC<RoomDialogProps> = ({
    dialogVisibility, setDialogVisibility, clusters, setClusters, selectedCluster, isNewCluster }) => {

    const [name, setName] = useState<string>("");
    const [resetName, setResetName] = useState<boolean>(false);
    const [playlists, setPlaylists] = useState<PlaylistDTO[]>([]);
    const [playlist1, setPlaylist1] = useState<PlaylistDTO | null>(null);
    const [playlist2, setPlaylist2] = useState<PlaylistDTO | null>(null);
    const [allNetworks, setAllNetworks] = useState<NetworkDTO[]>([]);
    const [selectedNetwork, setSelectedNetwork] = useState<NetworkDTO | null>(null);

    useEffect(() => {
        if (isNewCluster) {
            setName("");
        } else if (selectedCluster) {
            setName(selectedCluster.name || "");
        }
    }, [selectedCluster, resetName]);

    // TODO: useEffect hook to fetch playlists available to the user

    // TODO: useEffect hook to fetch all networks available to the user

    // TODO:: figure out how to handle room, maybe set rooms in room management component and initialize with empty array?

    // TODO: figure out how to handle raspberry pies


    const handleSave = () => {
        console.log("save");
    }

    const handleDelete = () => {
        console.log("delete");
    }


    const handleCancel = () => {
        setResetName(!resetName);
        setDialogVisibility(false);
    }

    /** Footer buttons for the Dialog */
    const footer = (
        <div style={{ display: "flex", justifyContent: isNewCluster ? "flex-end" : "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            {!isNewCluster && (
                <Button label="Delete" icon="pi pi-trash" className="p-button-danger" onClick={handleDelete} />
            )}
            <Button
                label={isNewCluster ? "Create" : "Save"}
                icon="pi pi-save"
                onClick={handleSave}
                disabled={!name}
                autoFocus
            />
        </div>
    );


    return (
        <Dialog
            header={isNewCluster ? "New Cluster" : "Edit \" "+ selectedCluster?.name + "\""}
            visible={dialogVisibility}
            style={{ width: "90%", maxWidth: "500px" }}
            footer={footer}
            onHide={handleCancel}
            modal
        >

            {/* Input field for building name */}
            <div className="p-field">
                <h3>Cluster name</h3>
                <InputText
                    id="clusterName"
                    value={name}
                    placeholder="Cluster Name"
                    onChange={(e) => setName(e.target.value)}
                    autoFocus
                    style={{ width: "100%", marginBottom: "10px" }}
                />
            </div>

            {/* TODO: add all relevant input fields for cluster creation */}



        </Dialog>
    )
}

export default ClusterDialog;
