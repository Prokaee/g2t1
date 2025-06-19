import React, {useEffect, useRef, useState} from "react";
import {Dialog} from "primereact/dialog";
import {
    BuildingControllerApi, BuildingCreateDTO,
    BuildingDTO, RoomControllerApi, RoomDTO,
} from "../../generated-skeleton-api";
import {Button} from "primereact/button";
import {InputText} from "primereact/inputtext";
import {Toast} from "primereact/toast";
import {DataTable} from "primereact/datatable";
import {Column} from "primereact/column";
import {ConfirmDialog, confirmDialog} from "primereact/confirmdialog";

/**
 * Props passed to the BuildingDialog component.
 */
interface BuildingDialogProps {
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    buildings: BuildingDTO[];
    setBuildings: React.Dispatch<React.SetStateAction<BuildingDTO[]>>;
    selectedBuilding: BuildingDTO | null;
    isNewBuilding: boolean;
}

const BuildingDialog : React.FC<BuildingDialogProps> = ({
                                                            dialogVisibility, setDialogVisibility, buildings, setBuildings, selectedBuilding, isNewBuilding }
) => {

    const toastRef = useRef<Toast>(null);

    const [name, setName] = useState<string>("");
    const [reSync, setReSync] = useState<boolean>(false);
    const [loading, setLoading] = useState<boolean>(false);
    const [rooms, setRooms] = useState<RoomDTO[]>([]);


    /**
     * Sync the building name field with selected building or clear if new building.
     */
    useEffect(() => {
        if (isNewBuilding) {
            setName("");
        } else if (selectedBuilding) {
            setName(selectedBuilding.name || "");
        }
    }, [selectedBuilding, reSync]);

    useEffect(() => {
        const fetchRooms = async () => {
            setLoading(true);
            try {
                const roomController = new RoomControllerApi();

                const roomData = await roomController.getAllRooms({withCredentials: true}).then(response => response.data);

                setRooms(roomData);
            } catch (error: any) {
                console.error('Error fetching rooms:', error);
            } finally {
                setLoading(false);
            }
        }

        fetchRooms();
    }, [selectedBuilding]);

    /**
     * Cancel handler - closes the dialog and resets input.
     */
    const handleCancel = () => {
        setDialogVisibility(false);
        setReSync(!reSync);
    }

    /**
     * Open confirmation dialog before deletion.
     */
    const confirmDelete = () => {
        if (!selectedBuilding?.id) return;
        confirmDialog({
            message: `Are you sure you want to delete Building (Name: ${selectedBuilding.name})? This action cannot be undone.`,
            header: 'Confirm Deletion',
            icon: 'pi pi-exclamation-triangle',
            acceptClassName: 'p-button-danger',
            accept: handleDelete,
        });
    };

    /**
     * Delete handler - deletes the selected building via API and updates list.
     */
    const handleDelete = async () => {
        console.log("delete", selectedBuilding);
        if (!selectedBuilding?.id) return;

        try {
            let buildingName = selectedBuilding.name;

            const buildingController = new BuildingControllerApi();
            await buildingController.deleteBuilding({id: selectedBuilding.id});

            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'info',
                    summary: 'Building Deleted',
                    detail: `Building "${buildingName}" has been deleted successfully.`,
                    life: 3000
                });
            }

            setBuildings(buildings.filter((building) => building.id !== selectedBuilding.id));
        } catch (error: any) {
            console.error("Error deleting building: " + error);
            if (toastRef.current) {
                // eslint-disable-next-line @typescript-eslint/no-var-requires
                const { getDetailedErrorMessage } = require("../../utilities/errorHelpers");
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Building Deletion Failed',
                    detail: getDetailedErrorMessage(error, "Building Deletion Failed"),
                    life: 3000
                });
            }

        }

        setDialogVisibility(false);
    }

    /**
     * Save handler - creates or updates the building based on dialog mode.
     */
    const handleSave = async () => {
        const buildingController = new BuildingControllerApi();

        // create new building
        if (isNewBuilding) {
            const newBuildingDTO: BuildingCreateDTO = {
                name: name
            };

            try {
                console.log("creating "  + newBuildingDTO);
                const newBuilding = await buildingController.createBuilding({buildingCreateDTO: newBuildingDTO},
                    {
                        headers: { "Content-Type": "application/json"},
                        withCredentials: true
                    })
                    .then(response => response.data);

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'success',
                        summary: 'Building Created',
                        detail: `Building "${newBuilding.name}" has been created successfully.`,
                        life: 3000
                    });
                }


                setBuildings([...buildings, newBuilding]);
            } catch (error : any) {
                console.error("Error creating building " + error);
                if (toastRef.current) {
                    // eslint-disable-next-line @typescript-eslint/no-var-requires
                    const { getDetailedErrorMessage } = require("../../utilities/errorHelpers");
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Building Creation Failed',
                        detail: getDetailedErrorMessage(error, "Building Creation Failed"),
                        life: 3000
                    });
                }

            }
        } else {  // update existing building
            if (!selectedBuilding?.id) return;

            const updatedBuilding: BuildingDTO = {
                ...selectedBuilding,
                name: name
            };

            try {
                await buildingController.updateBuilding({id: selectedBuilding.id, buildingDTO: updatedBuilding},
                    {
                        headers: { "Content-Type": "application/json" },
                        withCredentials: true
                    });

                if (toastRef.current) {
                    toastRef.current.show({
                        severity: 'success',
                        summary: 'Building Updated',
                        detail: `Building "${updatedBuilding.name}" has been updated successfully.`,
                        life: 3000
                    });
                }

                setBuildings(buildings.map((building) => building.id === selectedBuilding.id ? updatedBuilding : building));
            } catch (error : any) {
                console.error("Error updating building " + error);
                if (toastRef.current) {
                    // eslint-disable-next-line @typescript-eslint/no-var-requires
                    const { getDetailedErrorMessage } = require("../../utilities/errorHelpers");
                    toastRef.current.show({
                        severity: 'error',
                        summary: 'Playlist Update Failed',
                        detail: getDetailedErrorMessage(error, "Playlist Update Failed"),
                        life: 3000
                    });
                }

            }
        }

        setDialogVisibility(false);
    }


    /**
     * Footer buttons for the Dialog
     */
    const footer = (
        <div style={{ display: "flex", justifyContent: isNewBuilding ? "flex-end" : "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            {!isNewBuilding && (
                <Button label="Delete" icon="pi pi-trash" className="p-button-danger" onClick={confirmDelete} />
            )}
            <Button
                label={isNewBuilding ? "Create" : "Save"}
                icon="pi pi-save"
                onClick={handleSave}
                disabled={!name}
                autoFocus
            />
        </div>
    );


    return (
        <>
            <Dialog
                header={isNewBuilding ? "Create new Building" : "Edit \"" + selectedBuilding?.name + "\""}
                visible={dialogVisibility}
                style={{ width: "90%", maxWidth: "500px" }}
                footer={footer}
                onHide={handleCancel}
                modal
            >
                {/* Input field for building name */}
                <div className="p-field">
                    <InputText
                        id="buildingName"
                        value={name}
                        placeholder="Building Name"
                        onChange={(e) => setName(e.target.value)}
                        autoFocus
                        style={{ width: "100%", marginBottom: "10px" }}
                    />
                </div>

                {!isNewBuilding && (
                    <>
                        <hr />
                        <div className="p-field" style={{ marginTop: "10px" }}>
                            <h3>Rooms in {selectedBuilding?.name}</h3>
                            <DataTable value={rooms} tableStyle={{ minWidth: '100%' }} size="small" loading={loading} emptyMessage="No rooms in building">
                                <Column field="name" header="Name" />
                            </DataTable>
                        </div>
                    </>
                )}

            </Dialog>

            <Toast ref={toastRef} />
            <ConfirmDialog />
        </>
    )
}

export default BuildingDialog;