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
    const [autoSelectedRaspberryPi, setAutoSelectedRaspberryPi] = useState<RaspberryPiDTO | null>(null);
    const [createdSensorStation, setCreatedSensorStation] = useState<SensorStationDTO | null>(null);
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [error, setError] = useState<string | null>(null);
    const [selectedRoomClusterName, setSelectedRoomClusterName] = useState<string>("-");
    const [autoSelectedPiDisplayName, setAutoSelectedPiDisplayName] = useState<string>("-");

    const sensorStationController = new SensorStationControllerApi();

    const resetDialogState = () => {
        setSelectedRoom(null);
        setAutoSelectedRaspberryPi(null);
        setCreatedSensorStation(null);
        setIsLoading(false);
        setError(null);
        setSelectedRoomClusterName("-");
        setAutoSelectedPiDisplayName("-");
    };

    const handleDialogHide = () => {
        resetDialogState();
        onHide();
    };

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

    useEffect(() => {
        if (selectedRoom && selectedRoom.cluster != null) {
            const rpisInCluster = availableRaspberryPis.filter(pi => pi.cluster === selectedRoom.cluster);
            if (rpisInCluster.length > 0) {
                const firstPi = rpisInCluster[0];
                setAutoSelectedRaspberryPi(firstPi);
                setAutoSelectedPiDisplayName(`RPi Id: ${firstPi.generatedId}`);
            } else {
                setAutoSelectedRaspberryPi(null);
                setAutoSelectedPiDisplayName("None available in this room's cluster");
            }
        } else {
            setAutoSelectedRaspberryPi(null);
            setAutoSelectedPiDisplayName("-");
        }
    }, [selectedRoom, availableRaspberryPis]);


    const handleCreateSensorStation = async () => {
        if (!selectedRoom?.id) {
            setError("Please select a room.");
            return;
        }
        if (!autoSelectedRaspberryPi?.id) {
            setError("No managing Raspberry Pi could be determined for the selected room. Ensure the room's cluster has at least one Raspberry Pi.");
            return;
        }

        setIsLoading(true);
        setError(null);

        try {
            const sensorStationCreateDTO: SensorStationCreateDTO = {
                room: selectedRoom.id,
                raspberryPi: autoSelectedRaspberryPi.id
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

            <div className="p-field p-col-12">
                <label>Room's Cluster</label>
                <p style={{
                    margin: '0', padding: '0.75rem 0.75rem', border: '1px solid #ced4da', borderRadius: '3px',
                    backgroundColor: '#e9ecef', color: selectedRoomClusterName === "-" ? '#6c757d' : '#495057',
                    minHeight: 'calc(1.5em + 0.75rem * 2 + 2px)', display: 'flex', alignItems: 'center'
                }}>
                    {selectedRoomClusterName}
                </p>
            </div>

            <div className="p-field p-col-12">
                <label>Managing Raspberry Pi</label>
                <p style={{
                    margin: '0',
                    padding: '0.75rem 0.75rem',
                    border: '1px solid #ced4da',
                    borderRadius: '3px',
                    backgroundColor: '#e9ecef',
                    color: autoSelectedPiDisplayName === "-" || autoSelectedPiDisplayName.startsWith("None") ? '#6c757d' : '#495057',
                    minHeight: 'calc(1.5em + 0.75rem * 2 + 2px)',
                    display: 'flex',
                    alignItems: 'center'
                }}>
                    {autoSelectedPiDisplayName}
                </p>
            </div>

            <div className="p-col-12 p-d-flex p-jc-end" style={{marginTop: "20px"}}>
                <Button
                    label="Create Sensor Station"
                    icon={isLoading ? "pi pi-spin pi-spinner" : "pi pi-check"}
                    onClick={handleCreateSensorStation}
                    disabled={!selectedRoom || !autoSelectedRaspberryPi || isLoading}
                />
            </div>
        </div>
    );

    const renderSuccessContent = () => (
        <>
            <h4>Successfully Registered Sensor Station!</h4>
            <p>Sensor Station Id: <strong>{createdSensorStation?.id}</strong></p>
            <p>Assigned to
                Room: <strong>{selectedRoom?.name || `Id: ${selectedRoom?.id}`}</strong> (Cluster: {selectedRoomClusterName})
            </p>
            <p>Managed by Raspberry Pi: <strong>{autoSelectedPiDisplayName}</strong></p>

            <h5>To complete the Sensor Station setup:</h5>
            <ol>
                <li>Hardcode the Sensor Station Id <strong>{createdSensorStation?.id}</strong> onto the Arduino device.
                </li>
                <li>Ensure the Arduino Sensor-Station is configured to connect to the Raspberry Pi
                    (ID: {autoSelectedRaspberryPi?.generatedId || autoSelectedRaspberryPi?.id}).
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