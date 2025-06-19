import React, {useEffect, useRef, useState} from "react";
import {Dialog} from "primereact/dialog";
import {
    ClusterControllerApi,
    ClusterDTO,
    LocalTime, NetworkControllerApi, NetworkDTO,
    NightModeSettingsDTO,
    SettingsControllerApi
} from "../generated-skeleton-api";
import {Button} from "primereact/button";
import {InputSwitch} from "primereact/inputswitch";
import {InputMask} from "primereact/inputmask";
import {validateNightMode} from "../utilities/modeValidation";
import {Toast} from "primereact/toast";

interface NightModeSettingsProps {
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    cluster?: ClusterDTO | null;
    network?: NetworkDTO | null;
}

const NightModeSettings: React.FC<NightModeSettingsProps> = ({dialogVisibility, setDialogVisibility, cluster, network}) => {

    const toastRef = useRef<Toast>(null);

    const [reset, setReset] = useState<boolean>(false);
    const [nightMode, setNightMode] = useState<boolean>(false);
    const [startTime, setStartTime] = useState<string>("");
    const [endTime, setEndTime] = useState<string>("");

    /**
     * Reset night mode and time inputs when `reset` or `cluster` changes
     */
    useEffect(() => {
        setNightMode(false);
        setStartTime("");
        setEndTime("");
    }, [reset, cluster]);

    /**
     * Save button handler
     */
    const handleSave = async () => {
        if (!(cluster || network)) return;

        // validate input
        if (!validateNightMode({
            nightMode: nightMode,
            startTime: startTime,
            endTime: endTime,
            showToast: ({ summary, detail }) => {
                toastRef.current?.show({ severity: 'warn', summary, detail, life: 3000 });
            }
        })) {
            return;
        }

        try {
            const clusterController = new ClusterControllerApi();
            const networkController = new NetworkControllerApi();
            const settingsController = new SettingsControllerApi();

            if (nightMode) {  // activate night mode
                const updatedNightMode : NightModeSettingsDTO = {
                    startTime: startTime as LocalTime,
                    endTime: endTime as LocalTime,
                }

                if (cluster) {  // update cluster settings
                    await settingsController.configureNightMode1({id: cluster.id!, nightModeSettingsDTO: updatedNightMode}, {withCredentials: true});
                    await clusterController.activateNightMode1({id: cluster.id!}, {withCredentials: true});
                }
                else if (network) {  // update network settings
                    await settingsController.configureNightMode({id: network.id!, nightModeSettingsDTO: updatedNightMode}, {withCredentials: true});
                    await networkController. activateNightMode({id: network.id!}, {withCredentials: true});
                }

            } else {  // deactivate night mode
                if (cluster) {
                    await clusterController.deactivateNightMode1({id: cluster.id!}, {withCredentials: true});
                }
                else if (network) {
                    await networkController.deactivateNightMode({id: network.id!}, {withCredentials:true});
                }

            }

            toastRef.current?.show({
                severity: 'success',
                summary: 'Night Mode Settings Broadcasted',
                detail: 'Broadcasted night mode settings to all associated rooms.',
                life: 3000
            });
        } catch (error : any) {
            console.error("Error saving night mode settings " + error);
            // Use getDetailedErrorMessage for error toast
            // eslint-disable-next-line @typescript-eslint/no-var-requires
            const { getDetailedErrorMessage } = require("../utilities/errorHelpers");
            toastRef.current?.show({
                severity: 'error',
                summary: 'Night Mode Settings Failed',
                detail: getDetailedErrorMessage(error, "Night Mode Settings Failed"),
                life: 3000
            });
        }

        setDialogVisibility(false);
        setReset(!reset);
    }

    /**
     * Cancel button handler
     */
    const handleCancel = () => {
        setReset(!reset);
        setDialogVisibility(false);
    }


    /**
     * Footer buttons for the Dialog
     */
    const footer = (
        <div style={{ display: "flex", justifyContent: "space-between", width: "100%" }}>
            <Button label="Cancel" icon="pi pi-times" className="p-button-text" onClick={handleCancel} />
            <Button
                label={"Save"}
                icon="pi pi-save"
                onClick={handleSave}
                autoFocus
                disabled={nightMode && (!startTime || !endTime)}
            />
        </div>
    );

    return (
        <>
            <Dialog
                header={"Nightmode-Settings" + (cluster ? ` for ${cluster.name}` : "")}
                visible={dialogVisibility}
                style={{ width: "90%", maxWidth: "500px" }}
                footer={footer}
                onHide={handleCancel}
                modal
            >

                {/* Night Mode Switch */}
                <div className="flex items-center gap-2 mb-4">
                    <h4 style={{marginBottom: "5pt"}}>Night Mode Settings</h4>
                    <label
                        htmlFor="nightMode"
                        className="text-sm font-medium text-gray-800"
                    >
                        Night Mode
                    </label>
                    <InputSwitch
                        id="nightMode"
                        checked={nightMode}
                        onChange={(e) => setNightMode(e.value)}
                        className="!mt-0"
                    />
                </div>

                {/* Show Times only if Night Mode is active */}
                {nightMode && (
                    <div className="flex flex-col gap-4" style={{marginTop: "5pt"}}>
                        <div className="flex flex-col gap-2">
                            <label htmlFor="startTime" className="font-semibold" style={{ marginRight: "10px" }}>
                                Start Time
                            </label>
                            <InputMask
                                id="startTime"
                                mask="99:99"
                                placeholder="HH:MM"
                                value={startTime}
                                onChange={(e) => setStartTime(e.target.value || "")}
                                slotChar="__"
                                className="w-full"
                            />
                        </div>

                        <div className="flex flex-col gap-2" style={{ marginTop: "5pt", marginBottom: "10pt"}}>
                            <label htmlFor="endTime" className="font-semibold" style={{ marginRight: "10px" }}>
                                End Time
                            </label>
                            <InputMask
                                id="endTime"
                                mask="99:99"
                                placeholder="HH:MM"
                                value={endTime}
                                onChange={(e) => setEndTime(e.target.value || "")}
                                slotChar="__"
                                className="w-full"
                            />
                        </div>
                    </div>
                )}
            </Dialog>

            <Toast ref={toastRef} />
        </>
    )

}

export default NightModeSettings;