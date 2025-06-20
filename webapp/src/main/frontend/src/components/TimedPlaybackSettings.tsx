import React, {useEffect, useRef, useState} from "react";
import {Dialog} from "primereact/dialog";

import {Button} from "primereact/button";
import {InputSwitch} from "primereact/inputswitch";
import {InputMask} from "primereact/inputmask";
import {Toast} from "primereact/toast";
import {
    ClusterControllerApi,
    ClusterDTO,
    LocalTime, NetworkControllerApi, NetworkDTO,
    SettingsControllerApi,
    TimedPlaybackDTO
} from "../generated-skeleton-api";
import {validateTimedPlayback} from "../utilities/modeValidation";
import * as net from "node:net";

interface NightModeSettingsProps {
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    cluster?: ClusterDTO | null;
    network?: NetworkDTO | null;
}

const TimedPlaybackSettings: React.FC<NightModeSettingsProps> = ({dialogVisibility, setDialogVisibility, cluster, network}) => {

    const toastRef = useRef<Toast>(null);

    const [reset, setReset] = useState<boolean>(false);
    const [timedPlayback, setTimedPlayback] = useState<boolean>(false);
    const [startTime, setStartTime] = useState<string>("");

    /**
     * Reset night mode and time inputs when `reset` or `cluster` changes
     */
    useEffect(() => {
        setTimedPlayback(false);
        setStartTime("");
    }, [reset, cluster]);

    /**
     * Save button handler
     */
    const handleSave = async () => {
        if (!(cluster || network)) return;

        // validate input
        if (!validateTimedPlayback({
            timedPlaybackEnabled: timedPlayback,
            timedPlaybackStart: startTime,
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

            if (timedPlayback) {  // activate timed playback
                const newTimedPlayback : TimedPlaybackDTO = {
                    startTime: startTime as LocalTime,
                }

                if (cluster) {  // handle updates for cluster
                    await clusterController.activateTimedPlayback1({id: cluster.id!}, {withCredentials: true});
                    await settingsController.configureTimedPlayback1({id: cluster.id!, timedPlaybackDTO: newTimedPlayback}, {withCredentials: true});
                }
                else if (network) {  // handle updates for network
                    await networkController.activateTimedPlayback({id: network.id!}, {withCredentials: true});
                    await settingsController.configureTimedPlayback({id: network.id!, timedPlaybackDTO: newTimedPlayback}, {withCredentials: true});
                }
            } else {  // deactivate timed playback
                if (cluster) {
                    await clusterController.deactivateTimedPlayback1({id: cluster.id!}, {withCredentials: true});
                }
                else {
                    await networkController.deactivateTimedPlayback({id: network!.id!}, {withCredentials: true});
                }

            }
            toastRef.current?.show({
                severity: 'success',
                summary: 'Timed Playback Settings Broadcasted',
                detail: 'Broadcasted timed playback settings to all associated rooms.',
                life: 3000
            });
        } catch (error : any) {
            console.error("Error saving timed playback settings " + error);
            // Use getDetailedErrorMessage for error toast
            // eslint-disable-next-line @typescript-eslint/no-var-requires
            const { getDetailedErrorMessage } = require("../utilities/errorHelpers");
            toastRef.current?.show({
                severity: 'error',
                summary: 'Timed Playback Settings Failed',
                detail: getDetailedErrorMessage(error, "Timed Playback Settings Failed"),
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
                disabled={timedPlayback && (!startTime)}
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

                {/* Timed Playback Switch */}
                <div className="flex items-center gap-3">
                    <h4 style={{marginBottom: "5pt"}}>Timed Playback Settings</h4>
                    <label htmlFor="timedPlayback" className="font-semibold" style={{ marginRight: "10px" }}>
                        Timed Playback
                    </label>
                    <InputSwitch id="timedPlayback" checked={timedPlayback} onChange={(e) => setTimedPlayback(e.value)} />
                </div>

                {/* Show Time only if Timed Playback is active */}
                {timedPlayback && (
                    <div className="flex flex-col gap-4">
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
                    </div>
                )}

            </Dialog>

            <Toast ref={toastRef} />
        </>
    )

}

export default TimedPlaybackSettings;