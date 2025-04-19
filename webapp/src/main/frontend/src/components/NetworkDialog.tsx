import React, {useEffect, useState} from "react";
import {Dialog} from "primereact/dialog";
import {NetworkControllerApi, NetworkDTO} from "../generated-skeleton-api";
import {Button} from "primereact/button";
import {InputText} from "primereact/inputtext";

interface NetworkDialogProps {
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    networks: NetworkDTO[];
    setNetworks: React.Dispatch<React.SetStateAction<NetworkDTO[]>>;
    selectedNetwork: NetworkDTO | null;
    isNewNetwork: boolean;
}

const NetworkDialog : React.FC<NetworkDialogProps> = ({
    dialogVisibility, setDialogVisibility, networks, setNetworks, selectedNetwork, isNewNetwork}) => {

    const [name, setName] = useState<string>("");
    const [resetName, setResetName] = useState<boolean>(false);


    useEffect(() => {
        if (!isNewNetwork && selectedNetwork) {
            setName(selectedNetwork.name || "")
        } else {
            setName("")
        }
    }, [selectedNetwork, isNewNetwork, resetName])

    // TODO: create useEffect hook to fetch members of network

    const handleCancel = () => {
        setDialogVisibility(false);
        setResetName(!resetName);
    }

    const handleSave = async () => {
        const networkController = new NetworkControllerApi();

        if (isNewNetwork) {
            const newNetworkDTO: NetworkDTO = {
                name: name
            };
            try {
                const newNetwork = await networkController
                    .createNetwork({ networkCreateDTO: newNetworkDTO })
                    .then((response) => response.data);

                setNetworks([...networks, newNetwork]);
            } catch (error) {
                console.error("Error creating network:", error);
                // TODO: Toast message
            }
        } else {
            if (!selectedNetwork?.id) return;

            const updatedNetwork: NetworkDTO = {
                ...selectedNetwork,
                name: name
            };

            try {
                await networkController.updateNetwork({ id: selectedNetwork.id, networkDTO: updatedNetwork });

                setNetworks(
                    networks.map((network) =>
                        network.id === selectedNetwork.id ? updatedNetwork : network
                    )
                );
            } catch (error) {
                console.error("Error updating playlist:", error);
                // TODO: Toast message
            }
        }

        setDialogVisibility(false);
    };


    const handleDelete = async () => {
        console.log("delete", selectedNetwork?.id);
        if (!selectedNetwork?.id) return;

        try {
            const networkController = new NetworkControllerApi();
            await networkController.deleteNetwork({ id: selectedNetwork.id, networkDTO: selectedNetwork });

            setNetworks(networks.filter((network) => network.id !== selectedNetwork.id));
        } catch (error) {
            console.error("Error deleting playlist:", error);
            // TODO: Toast message
        }

        setDialogVisibility(false);
    };


    const footer = (
        <div style={{ display: "flex", justifyContent: isNewNetwork ? "flex-end" : "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            {!isNewNetwork && (
                <Button label="Delete" icon="pi pi-trash" className="p-button-danger" onClick={handleDelete} />
            )}
            <Button
                label={isNewNetwork ? "Create" : "Save"}
                icon="pi pi-check"
                onClick={handleSave}
                disabled={!name}
                autoFocus
            />
        </div>
    );


    return (
        <Dialog
            header={isNewNetwork ? "Create New Network" : "Edit \"" + selectedNetwork?.name + "\"" }
            visible={dialogVisibility}
            style={{ width: "90%", maxWidth: "500px" }}
            footer={footer}
            onHide={handleCancel}
            modal
        >
            <div className="p-field">
                <InputText
                    id="networkName"
                    value={name}
                    placeholder="Network Name"
                    onChange={(e) => setName(e.target.value)}
                    autoFocus
                    style={{ width: "100%", marginBottom: "10px" }}
                />
            </div>

            {/* TODO: list of all users in network and option to add/remove users */}


        </Dialog>
    )
}

export default NetworkDialog;