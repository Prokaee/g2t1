import React, {useEffect, useRef, useState} from 'react';
import {Dialog} from "primereact/dialog";
import {Dropdown} from "primereact/dropdown";
import {Button} from "primereact/button";
import {
    RaspberryPiControllerApi,
    RaspberryPiDTO,
    ClusterDTO
} from "../../generated-skeleton-api";
import {InputText} from "primereact/inputtext";
import {confirmDialog, ConfirmDialog} from 'primereact/confirmdialog';
import {DataTable} from 'primereact/datatable';
import {Column} from 'primereact/column';
import {Toast} from "primereact/toast";

interface EditRaspberryPiDialogProps {
    dialogVisibility: boolean;
    onHide: () => void;
    raspberryPiToEdit: RaspberryPiDTO | null;
    availableClusters: ClusterDTO[];
}

const EditRaspberryPiDialog = ({
                                   dialogVisibility,
                                   onHide,
                                   raspberryPiToEdit,
                                   availableClusters
                               }: EditRaspberryPiDialogProps) => {

    const toastRef = useRef<Toast>(null);
    const [selectedClusterId, setSelectedClusterId] = useState<number | null | undefined>(null);
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [isDeleting, setIsDeleting] = useState<boolean>(false);
    const [assignedSensorStationsData, setAssignedSensorStationsData] = useState<{ id: number }[]>([]);

    const raspberryPiApi = new RaspberryPiControllerApi();

    /**
     * Effect to initialize dialog form when a Raspberry Pi is provided for editing.
     */
    useEffect(() => {
        if (raspberryPiToEdit) {
            setSelectedClusterId(raspberryPiToEdit.cluster);
            if (raspberryPiToEdit.sensorStations && raspberryPiToEdit.sensorStations.length > 0) {
                setAssignedSensorStationsData(raspberryPiToEdit.sensorStations.map(id => ({id})));
            } else {
                setAssignedSensorStationsData([]);
            }
        } else {
            setSelectedClusterId(null);
            setAssignedSensorStationsData([]);
        }
    }, [raspberryPiToEdit]);

    /**
     * Reset internal state and hide the dialog.
     */
    const resetDialogStateAndHide = () => {
        setSelectedClusterId(null);
        setIsLoading(false);
        setIsDeleting(false);
        setAssignedSensorStationsData([]);
        onHide();
    };

    /**
     * Save changes made to the Raspberry Pi.
     */
    const handleSaveChanges = async () => {
        if (!raspberryPiToEdit || raspberryPiToEdit.id === undefined) {
            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Error',
                    detail: 'No Raspberry Pi selected for editing.',
                    life: 3000
                });
            }
            return;
        }
        if (selectedClusterId === undefined || selectedClusterId === null) {
            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Validation Error',
                    detail: 'Please select a cluster.',
                    life: 3000
                });
            }
            return;
        }
        setIsLoading(true);
        try {
            const updatedPiDTO: RaspberryPiDTO = {
                ...raspberryPiToEdit,
                cluster: selectedClusterId,
            };
            await raspberryPiApi.updateRaspberryPi(
                {id: raspberryPiToEdit.id, raspberryPiDTO: updatedPiDTO},
                {withCredentials: true}
            );
            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'success',
                    summary: 'Success',
                    detail: 'Raspberry Pi updated successfully!',
                    life: 3000
                });
            }
            resetDialogStateAndHide();
        } catch (err) {
            console.error("Error updating Raspberry Pi:", err);
            let errorMessage = "An error occurred while updating the Raspberry Pi.";
            // @ts-ignore
            if (err.isAxiosError && err.response && err.response.data && err.response.data.message) {
                // @ts-ignore
                errorMessage = err.response.data.message;
                // @ts-ignore
            } else if (err.message) {
                // @ts-ignore
                errorMessage = err.message;
            }
            if (toastRef.current) {
                toastRef.current.show({severity: 'error', summary: 'Update Failed', detail: errorMessage, life: 4000});
            }
        } finally {
            setIsLoading(false);
        }
    };

    /**
     * Open confirmation dialog before deletion.
     */
    const confirmDelete = () => {
        if (!raspberryPiToEdit || raspberryPiToEdit.id === undefined) return;
        confirmDialog({
            message: `Are you sure you want to delete Raspberry Pi (Generated ID: ${raspberryPiToEdit.generatedId || raspberryPiToEdit.id})? This action cannot be undone.`,
            header: 'Confirm Deletion',
            icon: 'pi pi-exclamation-triangle',
            acceptClassName: 'p-button-danger',
            accept: handleDelete,
        });
    };

    /**
     * Delete the Raspberry Pi.
     */
    const handleDelete = async () => {
        if (!raspberryPiToEdit || raspberryPiToEdit.id === undefined) return;
        setIsDeleting(true);
        try {
            await raspberryPiApi.deleteRaspberryPi(
                {id: raspberryPiToEdit.id},
                {withCredentials: true}
            );
            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'info',
                    summary: 'Deleted',
                    detail: 'Raspberry Pi deleted successfully.',
                    life: 3000
                });
            }
            resetDialogStateAndHide();
        } catch (err) {
            console.error("Error deleting Raspberry Pi:", err);
            let errorMessage = "An error occurred while deleting the Raspberry Pi.";
            // @ts-ignore
            if (err.isAxiosError && err.response && err.response.data && err.response.data.message) {
                // @ts-ignore
                errorMessage = err.response.data.message;
                // @ts-ignore
            } else if (err.message) {
                // @ts-ignore
                errorMessage = err.message;
            }
            if (toastRef.current) {
                toastRef.current.show({
                    severity: 'error',
                    summary: 'Deletion Failed',
                    detail: errorMessage,
                    life: 4000
                });
            }
        } finally {
            setIsDeleting(false);
        }
    };

    /**
     * Dialog footer: delete, cancel, save buttons with loading/disabled states.
     */
    const dialogFooter = (
        <div style={{display: "flex", justifyContent: "space-between", width: "100%", paddingTop: '1rem'}}>
            <Button
                label="Delete"
                icon="pi pi-trash"
                className="p-button-danger"
                onClick={confirmDelete}
                disabled={isLoading || isDeleting || !raspberryPiToEdit}
                loading={isDeleting}
            />
            <div className="p-d-flex">
                <Button label="Cancel" icon="pi pi-times" onClick={resetDialogStateAndHide}
                        className="p-button-text p-mr-2" disabled={isLoading || isDeleting}/>
                <Button label="Save Changes" icon={isLoading ? "pi pi-spin pi-spinner" : "pi pi-check"}
                        onClick={handleSaveChanges} disabled={isLoading || isDeleting || !raspberryPiToEdit}
                        loading={isLoading}/>
            </div>
        </div>
    );

    return (
        <>
            <Toast ref={toastRef}/>
            <ConfirmDialog/>
            <Dialog
                header={raspberryPiToEdit ? `Edit Raspberry Pi (Generated Id: ${raspberryPiToEdit.generatedId || 'N/A'})` : "Edit Raspberry Pi"}
                visible={dialogVisibility}
                style={{width: "90%", maxWidth: "600px"}}
                footer={dialogFooter}
                onHide={resetDialogStateAndHide}
                modal
                dismissableMask
            >
                {raspberryPiToEdit ? (
                    <div className="p-fluid">
                        <div className="p-field p-mb-3">
                            <label htmlFor="rpiDbId" className="p-d-block p-mb-1">Database Id</label>
                            <InputText id="rpiDbId" value={raspberryPiToEdit.id?.toString() || 'N/A'} readOnly
                                       className="w-full"/>
                        </div>

                        <div className="p-field p-mb-3" style={{marginTop: "10px"}}>
                            <label htmlFor="rpiGeneratedId" className="p-d-block p-mb-1">Generated Id</label>
                            <InputText id="rpiGeneratedId" value={raspberryPiToEdit.generatedId?.toString() || 'N/A'}
                                       readOnly className="w-full"/>
                        </div>

                        <div className="p-field p-mb-3" style={{marginTop: "10px"}}>
                            <label htmlFor="clusterDropdown" className="p-d-block p-mb-1">Assign to Cluster</label>
                            <Dropdown
                                id="clusterDropdown"
                                value={selectedClusterId}
                                options={availableClusters.map(cluster => ({
                                    label: cluster.name || `Cluster Id: ${cluster.id}`,
                                    value: cluster.id
                                }))}
                                onChange={(e) => setSelectedClusterId(e.value)}
                                placeholder="Select a Cluster"
                                disabled={isLoading || isDeleting}
                                className="w-full"
                                filter
                            />
                        </div>

                        <div className="p-field p-mt-4" style={{marginTop: "10px"}}>
                            <label id="assignedStationsLabel" className="p-d-block p-mb-1">Assigned Sensor Stations</label>
                            <DataTable
                                value={assignedSensorStationsData}
                                aria-labelledby="assignedStationsLabel"
                                scrollable
                                scrollHeight="150px"
                                emptyMessage="None assigned."
                                size="small"
                                className="p-datatable-sm w-full"
                            >
                                <Column field="id" header="Sensor Station ID" style={{width: '100%'}}/>
                            </DataTable>
                        </div>
                    </div>
                ) : (
                    <div className="p-text-center p-p-3">
                        <i className="pi pi-spin pi-spinner" style={{fontSize: '2rem'}}></i>
                        <p>Loading Raspberry Pi data...</p>
                    </div>
                )}
            </Dialog>
        </>
    );
};

export default EditRaspberryPiDialog;