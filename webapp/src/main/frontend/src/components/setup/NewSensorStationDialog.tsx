import {Dialog} from "primereact/dialog";
import {
    RoomDTO,
    RaspberryPiDTO,
    SensorStationControllerApi,
    SensorStationCreateDTO,
    SensorStationDTO,
    ClusterDTO
} from "../../generated-skeleton-api";
import {Dropdown} from "primereact/dropdown";
import {useEffect, useState} from "react";
import {Button} from "primereact/button";

interface NewSensorStationDialogProps {
    dialogVisibility: boolean;
    onHide: () => void;
    availableRooms: RoomDTO[];
    availableRaspberryPis: RaspberryPiDTO[];
    availableClusters: ClusterDTO[];
}

const NewSensorStationDialog = ({
                                    dialogVisibility,
                                    onHide,
                                    availableRooms,
                                    availableRaspberryPis,
                                    availableClusters
                                }: NewSensorStationDialogProps) => {

    const [selectedRoom, setSelectedRoom] = useState<RoomDTO | null>(null);
    const [selectedRaspberryPi, setSelectedRaspberryPi] = useState<RaspberryPiDTO | null>(null);
    const [filteredRaspberryPis, setFilteredRaspberryPis] = useState<RaspberryPiDTO[]>([]);
    const [createdSensorStation, setCreatedSensorStation] = useState<SensorStationDTO | null>(null);
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [error, setError] = useState<string | null>(null);
    const [selectedRoomClusterName, setSelectedRoomClusterName] = useState<string>("-");

    const sensorStationController = new SensorStationControllerApi();

    /**
     * Resets all internal states when the dialog is closed
     */
    const resetDialogState = () => {
        setSelectedRoom(null);
        setSelectedRaspberryPi(null);
        setFilteredRaspberryPis([]);
        setCreatedSensorStation(null);
        setIsLoading(false);
        setError(null);
        setSelectedRoomClusterName("-");
    };

    /**
     * Handles hiding/closing the dialog
     */
    const handleDialogHide = () => {
        resetDialogState();
        onHide();
    };

    /**
     * Update the displayed cluster name when the selected room changes
     */
    useEffect(() => {
        if (selectedRoom) {
            if (selectedRoom.cluster != null) {
                const cluster = availableClusters.find(c => c.id === selectedRoom.cluster);
                setSelectedRoomClusterName(cluster?.name || `Cluster Id: ${selectedRoom.cluster}`);
            } else {
                setSelectedRoomClusterName("N/A - No Cluster Assigned");
            }
        } else {
            setSelectedRoomClusterName("-");
        }
    }, [selectedRoom, availableClusters]);

    /**
     * Filter Raspberry Pis based on the room's cluster
     */
    useEffect(() => {
        setSelectedRaspberryPi(null); // Reset selected Pi when room changes
        if (selectedRoom && selectedRoom.cluster != null) {
            const rpisInCluster = availableRaspberryPis.filter(pi => pi.cluster === selectedRoom.cluster);
            setFilteredRaspberryPis(rpisInCluster);
        } else {
            setFilteredRaspberryPis([]);
        }
    }, [selectedRoom, availableRaspberryPis]);

    /**
     * Handles the submission to create a new Sensor Station
     */
    const handleCreateSensorStation = async () => {
        if (!selectedRoom?.id) {
            setError("Please select a room.");
            return;
        }
        if (!selectedRaspberryPi?.id) {
            setError("Please select a managing Raspberry Pi.");
            return;
        }

        setIsLoading(true);
        setError(null);

        try {
            const sensorStationCreateDTO: SensorStationCreateDTO = {
                room: selectedRoom.id,
                raspberryPi: selectedRaspberryPi.id
            };
            const response = await sensorStationController.createSensorStation(
                {sensorStationCreateDTO},
                {withCredentials: true}
            );

            const ssData: SensorStationDTO = response.data;
            if (ssData?.id != null) {
                setCreatedSensorStation(ssData);
            } else {
                setError("Failed to create Sensor Station. Response did not contain a valid Sensor Station object with an Id.");
            }
        } catch (e: unknown) {
            console.error("Error creating Sensor Station:", e);
            let errorMessage = "An error occurred while creating the Sensor Station. Please try again.";

            const errorObj = e as any;
            if (errorObj?.response?.data?.message && typeof errorObj.response.data.message === 'string') {
                errorMessage = errorObj.response.data.message;
            } else if (errorObj?.message && typeof errorObj.message === 'string') {
                errorMessage = errorObj.message;
            }
            setError(errorMessage);
        } finally {
            setIsLoading(false);
        }
    };

    /**
     * Renders form to create a new Sensor Station
     */
    const renderInitialContent = () => (
        <div className="p-fluid p-formgrid p-grid">
            {error && <div className="p-col-12"><p className="p-error">{error}</p></div>}
            <div className="p-field p-col-12">
                <label htmlFor="roomDropdown">Room</label>
                <Dropdown
                    id="roomDropdown"
                    placeholder="Select Room"
                    options={availableRooms.map(room => ({
                        label: room.name || `Room ID: ${room.id}`,
                        value: room
                    }))}
                    value={selectedRoom}
                    onChange={(e) => setSelectedRoom(e.value)}
                    disabled={isLoading}
                    style={{width: '100%'}}
                />
            </div>

            <div className="p-field p-col-12" style={{marginTop: "10px"}}>
                <label htmlFor="roomClusterName">Room's Cluster</label>
                <p id="roomClusterName" style={{
                    margin: '0', padding: '0.75rem 0.75rem', border: '1px solid #ced4da', borderRadius: '3px',
                    backgroundColor: '#e9ecef', color: selectedRoomClusterName === "-" ? '#6c757d' : '#495057',
                    minHeight: 'calc(1.5em + 0.75rem * 2 + 2px)', display: 'flex', alignItems: 'center'
                }}>
                    {selectedRoomClusterName}
                </p>
            </div>

            <div className="p-field p-col-12" style={{marginTop: "10px"}}>
                <label htmlFor="raspberryPiDropdown">Managing Raspberry Pi</label>
                <Dropdown
                    id="raspberryPiDropdown"
                    placeholder={!selectedRoom ? "Select a room first" : filteredRaspberryPis.length === 0 ? "No RPi available in this cluster" : "Select Raspberry Pi"}
                    options={filteredRaspberryPis.map(pi => ({
                        label: `RPi Id: ${pi.generatedId || pi.id}`,
                        value: pi
                    }))}
                    value={selectedRaspberryPi}
                    onChange={(e) => setSelectedRaspberryPi(e.value)}
                    disabled={isLoading || !selectedRoom || filteredRaspberryPis.length === 0}
                    style={{width: '100%'}}
                />
            </div>

            <div className="p-col-12 p-d-flex p-jc-end" style={{marginTop: "10px"}}>
                <Button
                    label="Create Sensor Station"
                    icon={isLoading ? "pi pi-spin pi-spinner" : "pi pi-check"}
                    onClick={handleCreateSensorStation}
                    disabled={!selectedRoom || !selectedRaspberryPi || isLoading}
                />
            </div>
        </div>
    );

    /**
     * Renders success message with setup instructions
     */
    const renderSuccessContent = () => (
        <>
            <h4>Successfully Registered Sensor Station!</h4>
            <p>Sensor Station Id: <strong>{createdSensorStation?.id}</strong></p>
            <p>Assigned to
                Room: <strong>{selectedRoom?.name || `Id: ${selectedRoom?.id}`}</strong> (Cluster: {selectedRoomClusterName})
            </p>
            <p>Managed by Raspberry
                Pi: <strong>{`RPi Id: ${selectedRaspberryPi?.generatedId || selectedRaspberryPi?.id}`}</strong></p>

            <h5>To complete the Sensor Station setup:</h5>
            <ol>
                <li>Hardcode the Sensor Station Id <strong>{createdSensorStation?.generatedId}</strong> onto the Arduino device.
                </li>
            </ol>

            <div className="p-d-flex p-jc-end" style={{marginTop: "20px"}}>
                <Button
                    label="DONE"
                    onClick={handleDialogHide}
                    icon="pi pi-thumbs-up"
                />
            </div>
        </>
    );

    return (
        <Dialog
            onHide={handleDialogHide}
            visible={dialogVisibility}
            header={"Register new Sensor Station"}
            modal
            dismissableMask
            style={{width: '50vw', minWidth: '350px'}}
            footer={!createdSensorStation ? (
                <Button label="Cancel" icon="pi pi-times" onClick={handleDialogHide} className="p-button-text"/>
            ) : null}
        >
            {createdSensorStation === null ? renderInitialContent() : renderSuccessContent()}
        </Dialog>
    );
}

export default NewSensorStationDialog;