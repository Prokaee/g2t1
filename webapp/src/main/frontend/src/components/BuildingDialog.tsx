import React, {useEffect, useState} from "react";
import {Dialog} from "primereact/dialog";
import {
    BuildingControllerApi, BuildingCreateDTO,
    BuildingDTO,
    NetworkControllerApi,
    NetworkDTO,
    UserxControllerApi
} from "../generated-skeleton-api";
import {Button} from "primereact/button";
import {InputText} from "primereact/inputtext";
import building from "../views/Building";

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

    const [name, setName] = useState<string>("");
    const [resetName, setResetName] = useState<boolean>(false);


    /**
     * Sync name of building
     */
    useEffect(() => {
        if (isNewBuilding) {
            setName("");
        } else if (selectedBuilding) {
            setName(selectedBuilding.name || "");
        }
    }, [selectedBuilding, resetName]);

    const handleCancel = () => {
        setDialogVisibility(false);
        setResetName(!resetName);
    }

    const handleDelete = async () => {
        console.log("delete", selectedBuilding);
        if (!selectedBuilding?.id) return;

        try {
            const buildingController = new BuildingControllerApi();
            await buildingController.deleteBuilding({id: selectedBuilding.id});

            setBuildings(buildings.filter((building) => building.id !== selectedBuilding.id));
        } catch (error: any) {
            console.error("Error deleting building: " + error);
        }

        setDialogVisibility(false);
    }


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

                setBuildings([...buildings, newBuilding]);
            } catch (error : any) {
                console.error("Error creating building " + error);
            }
        } else {  // update existing building
            if (!selectedBuilding?.id) return;

            const updatedBuilding: BuildingDTO = {
                name: name
            };

            try {
                await buildingController.updateBuilding({id: selectedBuilding.id, buildingDTO: updatedBuilding},
                    {
                        headers: { "Content-Type": "application/json" },
                        withCredentials: true
                    });

                setBuildings(buildings.map((building) => building.id === selectedBuilding.id ? updatedBuilding : building));
            } catch (error : any) {
                console.error("Error updating building " + error);
            }
        }

        setDialogVisibility(false);
    }


    /** Footer buttons for the Dialog */
    const footer = (
        <div style={{ display: "flex", justifyContent: isNewBuilding ? "flex-end" : "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            {!isNewBuilding && (
                <Button label="Delete" icon="pi pi-trash" className="p-button-danger" onClick={handleDelete} />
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

        </Dialog>

)
}

export default BuildingDialog;