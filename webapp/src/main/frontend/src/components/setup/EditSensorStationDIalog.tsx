import React, {useEffect, useRef, useState} from 'react';
import {Dialog} from "primereact/dialog";
import {Dropdown} from "primereact/dropdown";
import {Button} from "primereact/button";
import {
    SensorStationControllerApi,
    SensorStationDTO,
    RoomDTO,
    RaspberryPiDTO,
    ClusterDTO
} from "../../generated-skeleton-api";
import {InputText} from "primereact/inputtext";
import {confirmDialog, ConfirmDialog} from 'primereact/confirmdialog';
import {Toast} from "primereact/toast";

interface EditSensorStationDialogProps {
    dialogVisibility: boolean;
    onHide: () => void;
    sensorStationToEdit: SensorStationDTO | null;
    availableRooms: RoomDTO[];
    availableRaspberryPis: RaspberryPiDTO[];
    availableClusters: ClusterDTO[];
}

const EditSensorStationDialog = ({
                                     dialogVisibility,
                                     onHide,
                                     sensorStationToEdit,
                                     availableRooms,
                                     availableRaspberryPis,
                                     availableClusters
                                 }: EditSensorStationDialogProps) => {

    const toastRef = useRef<Toast>(null);
    const [selectedRoomId, setSelectedRoomId] = useState<number | null | undefined>(null);
    const [selectedRaspberryPiId, setSelectedRaspberryPiId] = useState<number | null | undefined>(null);
    const [currentRoomClusterName, setCurrentRoomClusterName] = useState<string>("-");
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [isDeleting, setIsDeleting] = useState<boolean>(false);

    const sensorStationApi = new SensorStationControllerApi();

    /**
     * On component mount or when a new station is passed, update state accordingly
     */
    useEffect(() => {
        if (sensorStationToEdit) {
            setSelectedRoomId(sensorStationToEdit.room);
            setSelectedRaspberryPiId(sensorStationToEdit.raspberryPi);
        } else {
            setSelectedRoomId(null);
            setSelectedRaspberryPiId(null);
            setCurrentRoomClusterName("-");
        }
    }, [sensorStationToEdit]);

    /**
     * Whenever the selected room changes, determine and show the room's cluster name
     */
    useEffect(() => {
        if (selectedRoomId !== null && selectedRoomId !== undefined) {
            const room = availableRooms.find(r => r.id === selectedRoomId);
            if (room && room.cluster !== undefined && room.cluster !== null) {
                const cluster = availableClusters.find(c => c.id === room.cluster);
                setCurrentRoomClusterName(cluster?.name || `Cluster ID: ${room.cluster}`);
            } else if (room) {
                setCurrentRoomClusterName("N/A - No Cluster Assigned");
            } else {
                setCurrentRoomClusterName("-");
            }
        } else {
            setCurrentRoomClusterName("-");
        }
    }, [selectedRoomId, availableRooms, availableClusters]);

    /**
     * Returns the list of RPi devices in the same cluster as the selected room
     */
    const getFilteredRaspberryPis = () => {
        if (selectedRoomId === null || selectedRoomId === undefined) return [];
        const room = availableRooms.find(r => r.id === selectedRoomId);
        if (!room || room.cluster === undefined || room.cluster === null) return [];
        return availableRaspberryPis.filter(pi => pi.cluster === room.cluster);
    };

    /**
     * Resets the dialog state and closes the dialog
     */
    const resetDialogStateAndHide = () => {
        setSelectedRoomId(null);
        setSelectedRaspberryPiId(null);
        setCurrentRoomClusterName("-");
        setIsLoading(false);
        setIsDeleting(false);
        onHide();
    };

    /**
     * Handles the update/save logic for the Sensor Station
     */
    const handleSaveChanges = async () => {
        if (!sensorStationToEdit || sensorStationToEdit.id === undefined) {
            toastRef.current?.show({
                severity: 'error',
                summary: 'Error',
                detail: 'No Sensor Station selected for editing.',
                life: 3000
            });
            return;
        }
        if (selectedRoomId === undefined || selectedRoomId === null) {
            toastRef.current?.show({
                severity: 'error',
                summary: 'Validation Error',
                detail: 'Please select a Room.',
                life: 3000
            });
            return;
        }
        if (selectedRaspberryPiId === undefined || selectedRaspberryPiId === null) {
            toastRef.current?.show({
                severity: 'error',
                summary: 'Validation Error',
                detail: 'Please select a managing Raspberry Pi.',
                life: 3000
            });
            return;
        }

        setIsLoading(true);
        try {
            const updatedDto: SensorStationDTO = {
                id: sensorStationToEdit.id,
                room: selectedRoomId,
                raspberryPi: selectedRaspberryPiId,
            };
            await sensorStationApi.updateSensorStation(
                {id: sensorStationToEdit.id, sensorStationDTO: updatedDto},
                {withCredentials: true}
            );
            toastRef.current?.show({
                severity: 'success',
                summary: 'Success',
                detail: 'Sensor Station updated successfully!',
                life: 3000
            });
            resetDialogStateAndHide();
        } catch (err) {
            console.error("Error updating Sensor Station:", err);
            let errorMessage = "An error occurred while updating the Sensor Station.";
            // @ts-ignore
            if (err.isAxiosError && err.response && err.response.data && err.response.data.message) {
                // @ts-ignore
                errorMessage = err.response.data.message;
                // @ts-ignore
            } else if (err.message) {
                // @ts-ignore
                errorMessage = err.message;
            }
            // Use getDetailedErrorMessage for error toast
            // eslint-disable-next-line @typescript-eslint/no-var-requires
            const { getDetailedErrorMessage } = require("../../utilities/errorHelpers");
            toastRef.current?.show({
                severity: 'error',
                summary: 'Update Failed',
                detail: getDetailedErrorMessage(err, "Update Failed"),
                life: 4000
            });
        } finally {
            setIsLoading(false);
        }
    };

    /**
     * Opens a confirmation dialog before deletion
     */
    const confirmDelete = () => {
        if (!sensorStationToEdit || sensorStationToEdit.id === undefined) return;
        confirmDialog({
            message: `Are you sure you want to delete Sensor Station ID: ${sensorStationToEdit.id}? This action cannot be undone.`,
            header: 'Confirm Deletion',
            icon: 'pi pi-exclamation-triangle',
            acceptClassName: 'p-button-danger',
            accept: handleDelete,
        });
    };

    /**
     * Handles the delete logic for a Sensor Station
     */
    const handleDelete = async () => {
        if (!sensorStationToEdit || sensorStationToEdit.id === undefined) return;
        setIsDeleting(true);
        try {
            await sensorStationApi.deleteSensorStation(
                {id: sensorStationToEdit.id},
                {withCredentials: true}
            );
            toastRef.current?.show({
                severity: 'info',
                summary: 'Deleted',
                detail: 'Sensor Station deleted successfully.',
                life: 3000
            });
            resetDialogStateAndHide();
        } catch (err) {
            console.error("Error deleting Sensor Station:", err);
            let errorMessage = "An error occurred while deleting the Sensor Station.";
            // @ts-ignore
            if (err.isAxiosError && err.response && err.response.data && err.response.data.message) {
                // @ts-ignore
                errorMessage = err.response.data.message;
                // @ts-ignore
            } else if (err.message) {
                // @ts-ignore
                errorMessage = err.message;
            }
            // Use getDetailedErrorMessage for error toast
            // eslint-disable-next-line @typescript-eslint/no-var-requires
            const { getDetailedErrorMessage } = require("../../utilities/errorHelpers");
            toastRef.current?.show({
                severity: 'error',
                summary: 'Deletion Failed',
                detail: getDetailedErrorMessage(err, "Deletion Failed"),
                life: 4000
            });
        } finally {
            setIsDeleting(false);
        }
    };

    /**
     * Dialog footer with Delete, Cancel, and Save buttons
     */
    const dialogFooter = (
        <div style={{display: "flex", justifyContent: "space-between", width: "100%", paddingTop: '1rem'}}>
            <Button
                label="Delete"
                icon="pi pi-trash"
                className="p-button-danger"
                onClick={confirmDelete}
                disabled={isLoading || isDeleting || !sensorStationToEdit}
                loading={isDeleting}
            />
            <div className="p-d-flex">
                <Button label="Cancel" icon="pi pi-times" onClick={resetDialogStateAndHide}
                        className="p-button-text p-mr-2" disabled={isLoading || isDeleting}/>
                <Button label="Save Changes" icon={isLoading ? "pi pi-spin pi-spinner" : "pi pi-check"}
                        onClick={handleSaveChanges} disabled={isLoading || isDeleting || !sensorStationToEdit}
                        loading={isLoading}/>
            </div>
        </div>
    );

    const filteredRaspberryPis = getFilteredRaspberryPis();

    return (
        <>
            <Toast ref={toastRef}/>
            <ConfirmDialog/>
            <Dialog
                header={sensorStationToEdit ? `Edit Sensor Station (ID: ${sensorStationToEdit.id})` : "Edit Sensor Station"}
                visible={dialogVisibility}
                style={{width: "90%", maxWidth: "600px"}}
                footer={dialogFooter}
                onHide={resetDialogStateAndHide}
                modal
                dismissableMask
            >
                {sensorStationToEdit ? (
                    <div className="p-fluid">
                        <div className="p-field p-mb-3" style={{marginTop: "10px"}}>
                            <label htmlFor="ssId" className="p-d-block p-mb-1">Sensor Station ID</label>
                            <InputText id="ssId" value={sensorStationToEdit.id?.toString() || 'N/A'} readOnly
                                       className="w-full"/>
                        </div>

                        <div className="p-field p-mb-3" style={{marginTop: "10px"}}>
                            <label htmlFor="roomDropdown" className="p-d-block p-mb-1">Assign to Room</label>
                            <Dropdown
                                id="roomDropdown"
                                value={selectedRoomId}
                                options={availableRooms.map(room => ({
                                    label: room.name || `Room ID: ${room.id}`,
                                    value: room.id
                                }))}
                                onChange={(e) => {
                                    setSelectedRoomId(e.value);
                                    const newRoom = availableRooms.find(r => r.id === e.value);
                                    const currentPi = availableRaspberryPis.find(p => p.id === selectedRaspberryPiId);
                                    if (newRoom && currentPi && newRoom.cluster !== currentPi.cluster) {
                                        setSelectedRaspberryPiId(null);
                                    }
                                }}
                                placeholder="Select a Room"
                                disabled={isLoading || isDeleting}
                                className="w-full"
                                filter
                            />
                        </div>

                        <div className="p-field p-mb-3" style={{marginTop: "10px"}}>
                            <label htmlFor="clusterInput" className="p-d-block p-mb-1">Room's Cluster</label>
                            <InputText
                                id="clusterInput"
                                value={currentRoomClusterName}
                                readOnly
                                className="w-full"
                                style={{
                                    backgroundColor: '#e9ecef',
                                    color: currentRoomClusterName === "-" ? '#6c757d' : '#495057'
                                }}
                            />
                        </div>

                        <div className="p-field p-mb-3" style={{marginTop: "10px"}}>
                            <label htmlFor="raspberryPiDropdown" className="p-d-block p-mb-1">Managing Raspberry
                                Pi</label>
                            <Dropdown
                                id="raspberryPiDropdown"
                                value={selectedRaspberryPiId}
                                options={filteredRaspberryPis.map(pi => ({
                                    label: pi.generatedId ? `RPi Gen. ID: ${pi.generatedId}` : `RPi ID: ${pi.id}`,
                                    value: pi.id
                                }))}
                                onChange={(e) => setSelectedRaspberryPiId(e.value)}
                                placeholder="Select a Raspberry Pi"
                                disabled={isLoading || isDeleting || !selectedRoomId || filteredRaspberryPis.length === 0}
                                className="w-full"
                                filter
                                emptyMessage={selectedRoomId ? "No RPs in this room's cluster" : "Select a room first"}
                            />
                        </div>
                    </div>
                ) : (
                    <div className="p-text-center p-p-3">
                        <i className="pi pi-spin pi-spinner" style={{fontSize: '2rem'}}></i>
                        <p>Loading Sensor Station data...</p>
                    </div>
                )}
            </Dialog>
        </>
    );
};

export default EditSensorStationDialog;