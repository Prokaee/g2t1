import {Card} from "primereact/card";
import React, {useEffect, useState} from "react";
import {BuildingControllerApi, BuildingDTO} from "../../generated-skeleton-api";
import {Button} from "primereact/button";
import BuildingDialog from "./BuildingDialog";
import DataTable from "../widgets/DataTable";
import EditButton from "../user-management/EditButton";
import GroovyButton from "../widgets/GroovyButton";
import "../../styles/Button.css"

const BuildingTable = () => {

    const [buildings, setBuildings] = useState<BuildingDTO[]>([]);
    const [loading, setLoading] = useState<boolean>(false);
    const [dialogVisibility, setDialogVisibility] = useState<boolean>(false);
    const [selectedBuilding, setSelectedBuilding] = useState<BuildingDTO | null>(null);
    const [isNewBuilding, setIsNewBuilding] = useState<boolean>(false);


    /**
     * Fetch buildings from API when the component mounts.
     */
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

    /**
     * Renders the table with building data and manages the building creation/editing dialog.
     */
    return (
        <div className="building-table-wrapper">
            <DataTable
                header={[
                    {node: 'Building Name', hideWhenSmall: null, sortable: true},
                    {node: 'Amount Rooms', hideWhenSmall: 800, sortable: true},
                    {node: 'Action', hideWhenSmall: null, disableFilter: true, grow: 0.5},
                ]}
                data={buildings.map((building) => [
                    building.name,
                    building.rooms?.length || 0,
                    <Button
                        key={`edit${building.id}`}
                        icon="pi pi-pencil"
                        onClick={() => {
                            setSelectedBuilding(building);
                            setIsNewBuilding(false);
                            setDialogVisibility(true);
                        }}
                        className="custom-button"
                        tooltip="Edit Building"
                    />
                ])}
                topLeft={
                    <GroovyButton
                        inner="+"
                        onClick={() => {
                            setIsNewBuilding(true);
                            setSelectedBuilding(null);
                            setDialogVisibility(true);
                        }}
                        style={{height: '25px'}}
                    />
                }
                filterable={true}
            />

            <BuildingDialog
                dialogVisibility={dialogVisibility}
                setDialogVisibility={setDialogVisibility}
                buildings={buildings}
                setBuildings={setBuildings}
                selectedBuilding={selectedBuilding}
                isNewBuilding={isNewBuilding}
            />
        </div>
    )
}

export default BuildingTable;