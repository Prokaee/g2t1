import {Card} from "primereact/card";
import {useEffect, useState} from "react";
import {BuildingControllerApi, BuildingDTO} from "../generated-skeleton-api";
import {Button} from "primereact/button";
import BuildingDialog from "./BuildingDialog";

const BuildingManagementComponent = () => {

    const [buildings, setBuildings] = useState<BuildingDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [dialogVisibility, setDialogVisibility] = useState<boolean>(false);
    const [selectedBuilding, setSelectedBuilding] = useState<BuildingDTO | null>(null);
    const [isNewBuilding, setIsNewBuilding] = useState<boolean>(false);


    useEffect(() => {
        const fetchBuildings = async () => {
            setLoading(true);
            try {
                const buildingController = new BuildingControllerApi();
                const buildingData = await buildingController.getAllBuildings({withCredentials: true}).then(response => response.data);
                console.log(buildingData);
                setBuildings(buildingData);
            } catch (error : any) {
                console.error(error);
            } finally {
                setLoading(false);
            }
        }

        fetchBuildings();
    }, []);

    return (
        <Card title="Building Overview" className="m-4" style={{ height: 'auto'}}>
            {/* Button to create new building */}
            <Button
                icon="pi pi-plus"
                style={{ marginBottom: '10px' }}
                tooltip="Create New Building"
                onClick={() => {
                    setIsNewBuilding(true);
                    setSelectedBuilding(null);
                    setDialogVisibility(true);
                }
                }
            />

            <BuildingDialog
                dialogVisibility={dialogVisibility}
                setDialogVisibility={setDialogVisibility}
                buildings={buildings}
                setBuildings={setBuildings}
                selectedBuilding={selectedBuilding}
                isNewBuilding={isNewBuilding}
            />

            {/* Loop over buildings to display info as cards */}
            {buildings.map(building => (
                <div key={building.id} className="p-col-12 p-md-4 p-lg-3">
                    <Card
                        title={
                            <div className="p-d-flex p-ai-center">
                                <span className="p-mr-2">{building.name}  </span>
                            </div>
                        }
                        style={{ width: '100%', marginBottom: '2rem', height: 'auto' }}
                    >
                        {/* TODO: might need to change buttons */}
                        <Button
                            icon="pi pi-pencil"
                            className="p-button-secondary"
                            tooltip="Edit Building"
                            onClick={() => {
                                setSelectedBuilding(building);
                                setIsNewBuilding(false);
                                setDialogVisibility(true);
                                }}
                        />
                    </Card>
                </div>

            ))}
        </Card>
    )
}

export default BuildingManagementComponent;