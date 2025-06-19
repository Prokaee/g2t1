import React, {useEffect, useRef, useState} from "react";
import {Dialog} from "primereact/dialog";
import {
    ClusterControllerApi,
    ClusterDTO, EcoModeSettingsDTO,
    LocalTime, NetworkControllerApi, NetworkDTO,
    SettingsControllerApi
} from "../generated-skeleton-api";
import {Button} from "primereact/button";
import {InputSwitch} from "primereact/inputswitch";
import {validateEcoMode} from "../utilities/modeValidation";
import {Toast} from "primereact/toast";
import {InputNumber} from "primereact/inputnumber";

interface NightModeSettingsProps {
    dialogVisibility: boolean;
    setDialogVisibility: React.Dispatch<React.SetStateAction<boolean>>;
    cluster?: ClusterDTO | null;
    network?: NetworkDTO | null;
}

const EcoModeSettings: React.FC<NightModeSettingsProps> = ({dialogVisibility, setDialogVisibility, cluster, network}) => {

    const toastRef = useRef<Toast>(null);

    const [reset, setReset] = useState<boolean>(false);
    const [ecoMode, setEcoMode] = useState<boolean>(false);
    const [days, setDays] = useState<number | null>(null);
    const [hours, setHours] = useState<number | null>(null);
    const [minutes, setMinutes] = useState<number | null>(null);
    const [seconds, setSeconds] = useState<number| null>(null);
    const [durationString, setDurationString] = useState<string>("");
    const [isTimeoutZero, setIsTimeoutZero] = useState<boolean>(true);

    /**
     * Reset night mode and time inputs when `reset` or `cluster` changes
     */
    useEffect(() => {
        setEcoMode(false);
        setDays(null);
        setHours(null);
        setMinutes(null);
        setSeconds(null);
        setDurationString("");
    }, [reset, cluster]);

    /**
     * Effect hook to generate the ISO-8601 duration string when the time values (days, hours, minutes, seconds) change.
     */
    useEffect(() => {
        const d = days ?? 0;
        const h = hours ?? 0;
        const m = minutes ?? 0;
        const s = seconds ?? 0;

        let duration = "P";
        if (d > 0) duration += `${d}D`;
        if (h > 0 || m > 0 || s > 0) {
            duration += "T";
            if (h > 0) duration += `${h}H`;
            if (m > 0) duration += `${m}M`;
            if (s > 0) duration += `${s}S`;
        }

        const isZero = d === 0 && h === 0 && m === 0 && s === 0;
        setIsTimeoutZero(isZero);
        setDurationString(isZero ? "PT0S" : duration);
    }, [days, hours, minutes, seconds]);

    /**
     * Save button handler
     */
    const handleSave = async () => {
        if (!(cluster || network)) return;

        try {
            const clusterController = new ClusterControllerApi();
            const networkController = new NetworkControllerApi();
            const settingsController = new SettingsControllerApi();

            if (!validateEcoMode({
                ecoModeEnabled: ecoMode,
                ecoModeTimeout: durationString,
                showToast: ({ summary, detail }) => {
                    toastRef.current?.show({ severity: 'warn', summary, detail, life: 3000 });
                }
            })) {
                return;
            }

            if (ecoMode) {  // activate eco mode
                const updatedEcoMode : EcoModeSettingsDTO = {
                    timeout: durationString as LocalTime,
                }

                if (cluster) {  // handle updates for cluster
                    await settingsController.configureEcoMode1({id: cluster.id!, ecoModeSettingsDTO: updatedEcoMode}, {withCredentials: true});
                    await clusterController.activateEcoMode1({id: cluster.id!}, {withCredentials: true});
                }
                else if (network) {
                    await settingsController.configureEcoMode({id: network.id!, ecoModeSettingsDTO: updatedEcoMode}, {withCredentials: true});
                    await networkController.activateEcoMode({id: network.id!}, {withCredentials: true});
                }

            } else {  // deactivate eco mode
                if (cluster) {  // update cluster
                    await clusterController.deactivateEcoMode1({id: cluster.id!}, {withCredentials: true});
                }
                else if (network) {
                    await networkController.deactivateEcoMode({id: network.id!}, {withCredentials: true});
                }

            }
            toastRef.current?.show({
                severity: 'success',
                summary: 'Eco Mode Settings Broadcasted',
                detail: 'Broadcasted eco mode settings to all associated rooms.',
                life: 3000
            });
        } catch (error : any) {
            console.error("Error saving eco mode settings " + error);
            // Use getDetailedErrorMessage for error toast
            // eslint-disable-next-line @typescript-eslint/no-var-requires
            const { getDetailedErrorMessage } = require("../utilities/errorHelpers");
            toastRef.current?.show({
                severity: 'error',
                summary: 'Eco Mode Settings Failed',
                detail: getDetailedErrorMessage(error, "Eco Mode Settings Failed"),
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
                disabled={ecoMode && isTimeoutZero}
            />
        </div>
    );

    return (
        <>
            <Dialog
                header={"EcoMode-Settings" + (cluster ? ` for ${cluster.name}` : "")}
                visible={dialogVisibility}
                style={{ width: "90%", maxWidth: "500px" }}
                footer={footer}
                onHide={handleCancel}
                modal
            >

                {/* Eco Mode Switch */}
                <div className="flex items-center gap-3">
                    <h4 style={{marginBottom: "5pt"}}>Eco Mode Settings</h4>
                    <label htmlFor="ecoMode" className="font-semibold" style={{ marginRight: "10px" }}>
                        Eco Mode
                    </label>
                    <InputSwitch id="ecoMode" checked={ecoMode} onChange={(e) => setEcoMode(e.value)} />
                </div>

                {/* Eco Mode Timeout */}
                {ecoMode && (
                    <div className="flex flex-col gap-3 mt-3">
                        <p style={{ marginBottom: "5pt" }}>Eco Mode Timeout</p>
                        <InputNumber value={days} onValueChange={(e) => setDays(e.value ?? 0)} placeholder="Days (default = 0)" />
                        <InputNumber value={hours} onValueChange={(e) => setHours(e.value ?? 0)} placeholder="Hours (default = 0)" />
                        <InputNumber value={minutes} onValueChange={(e) => setMinutes(e.value ?? 0)} placeholder="Minutes (default = 0)" />
                        <InputNumber value={seconds} onValueChange={(e) => setSeconds(e.value ?? 0)} placeholder="Seconds (default = 0)" />
                    </div>
                )}


            </Dialog>

            <Toast ref={toastRef} />
        </>
    )

}

export default EcoModeSettings;