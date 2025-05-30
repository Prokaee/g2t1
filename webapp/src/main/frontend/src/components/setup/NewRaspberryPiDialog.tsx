import {Dialog} from "primereact/dialog";
import {ClusterDTO, RaspberryPiControllerApi, RaspberryPiCreateDTO, RaspberryPiDTO} from "../../generated-skeleton-api";
import {Dropdown} from "primereact/dropdown";
import {useState} from "react";
import {Button} from "primereact/button";

interface NewRaspberryPiDialogProps {
    dialogVisibility: boolean;
    onHide: () => void;
    availableClusters: ClusterDTO[];
}

const NewRaspberryPiDialog = ({
                                  dialogVisibility, onHide, availableClusters
                              }: NewRaspberryPiDialogProps) => {

    const [selectedCluster, setSelectedCluster] = useState<ClusterDTO | null>(null);
    const [generatedId, setGeneratedId] = useState<number | null>(null);
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [error, setError] = useState<string | null>(null);

    const raspberryPiController = new RaspberryPiControllerApi();

    /**
     * resets dialog state on close or reset
     */
    const resetDialogState = () => {
        setSelectedCluster(null);
        setGeneratedId(null);
        setIsLoading(false);
        setError(null);
    };

    /**
     * Handle closing the dialog
     */
    const handleDialogHide = () => {
        resetDialogState();
        onHide();
    };

    /**
     * Handle generating a new Raspberry Pi ID via API call
     */
    const handleGenerateId = async () => {
        if (!selectedCluster || selectedCluster.id === undefined) {
            setError("Please select a cluster.");
            return;
        }

        setIsLoading(true);
        setError(null);

        try {
            const raspberryPiCreateDTO: RaspberryPiCreateDTO = {
                cluster: selectedCluster.id
            };
            const response = await raspberryPiController.createRaspberryPi({ raspberryPiCreateDTO });

            const piData : RaspberryPiDTO = response.data;
            if (piData && piData.generatedId !== undefined) {
                setGeneratedId(piData.generatedId);
            } else {
                setError("Failed to generate ID. Response did not contain a generated ID.");
            }
        } catch (err) {
            console.error("Error creating Raspberry Pi:", err);
            let errorMessage = "An error occurred while generating the ID. Please try again.";
            setError(errorMessage);
        } finally {
            setIsLoading(false);
        }
    };

    /**
     * UI for initial state (cluster selection + generate button)
     */
    const renderInitialContent = () => (
        <>
            {error && <p>{error}</p>}
            <Dropdown
                id="clusterDropdown"
                placeholder="Select Cluster"
                options={availableClusters.map(cluster => ({
                    label: cluster.name || `Cluster Id: ${cluster.id}`,
                    value: cluster
                }))}
                value={selectedCluster}
                onChange={(e) => setSelectedCluster(e.value)}
                disabled={isLoading}
            />
            <Button
                style={{ marginLeft: "10px" }}
                label="Generate Id"
                icon={isLoading ? "pi pi-spin pi-spinner" : "pi pi-check"}
                onClick={handleGenerateId}
                disabled={!selectedCluster || isLoading}
            />
        </>
    );

    /**
     * UI for success state (show generated ID and setup instructions)
     */
    const renderGeneratedIdContent = () => (
        <>
            <h4>Successfully Registered Raspberry Pi!</h4>
            <p>Generated Id: <strong>{generatedId}</strong></p>

            <h5>To complete the Raspberry Pi setup:</h5>
            <ol>
                <li>Insert the newly generated id <strong>{generatedId}</strong> into the config on the Raspberry Pi.</li>
                <li>Ensure the Raspberry Pi has network access and can reach the GrooveTrail server.</li>
            </ol>

            <Button
                label="DONE"
                onClick={handleDialogHide}
                icon="pi pi-thumbs-up"
            />
        </>
    );

    return (
        <Dialog
            onHide={handleDialogHide}
            visible={dialogVisibility}
            header={"Register new Raspberry Pi"}
            modal
            dismissableMask
            footer={!generatedId ? (
                <Button label="Cancel" icon="pi pi-times" onClick={handleDialogHide} />
            ) : null}
        >
            {generatedId === null ? renderInitialContent() : renderGeneratedIdContent()}
        </Dialog>
    );
}

export default NewRaspberryPiDialog;