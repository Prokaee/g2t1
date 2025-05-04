import React, {useEffect, useState} from "react";
import {InputSwitch} from "primereact/inputswitch";
import {InputMask} from "primereact/inputmask";
import {InputNumber} from "primereact/inputnumber";

interface SettingsDialogProps {
    nightMode: boolean;
    setNightMode: React.Dispatch<React.SetStateAction<boolean>>;
    ecoModeEnabled: boolean;
    setEcoModeEnabled: React.Dispatch<React.SetStateAction<boolean>>;
    timedPlaybackEnabled: boolean;
    setTimedPlaybackEnabled: React.Dispatch<React.SetStateAction<boolean>>;
    timedPlaybackStart: string;
    setTimedPlaybackStart: React.Dispatch<React.SetStateAction<string>>;
    startTime: string;
    setStartTime: React.Dispatch<React.SetStateAction<string>>;
    endTime: string;
    setEndTime: React.Dispatch<React.SetStateAction<string>>;
    disabled: boolean
    input: boolean
    durationString?: string;
    setDurationString?: React.Dispatch<React.SetStateAction<string>>;
}

const ModeSettings: React.FC<SettingsDialogProps> = ({nightMode, setNightMode, ecoModeEnabled, setEcoModeEnabled, timedPlaybackEnabled, setTimedPlaybackEnabled, timedPlaybackStart,
                                                       setTimedPlaybackStart, startTime, setStartTime, endTime, setEndTime, disabled, input, durationString, setDurationString}) => {

    const [days, setDays] = useState<number | null>(null);
    const [hours, setHours] = useState<number | null>(null);
    const [minutes, setMinutes] = useState<number | null>(null);
    const [seconds, setSeconds] = useState<number| null>(null);

    /**
     * Effect hook to generate the ISO-8601 duration string when the time values (days, hours, minutes, seconds) change.
     */
    useEffect(() => {
        const d = days ?? 0;
        const h = hours ?? 0;
        const m = minutes ?? 0;
        const s = seconds ?? 0;

        let duration = "P";  // Start of ISO-8601 duration string
        if (d > 0) duration += `${d}D`;  // Add days if greater than 0

        // If any of hours, minutes, or seconds are greater than 0, append the "T" separator and time units
        if (h > 0 || m > 0 || s > 0) {
            duration += "T";
            if (h > 0) duration += `${h}H`;
            if (m > 0) duration += `${m}M`;
            if (s > 0) duration += `${s}S`;
        }

        // In case nothing is set at all
        if (duration === "P") {
            duration = "PT0S";
        }

        if (setDurationString) {
            setDurationString(duration);
        }
    }, [days, hours, minutes, seconds]);

    /**
     * Helper function to parse the ISO-8601 duration string into a readable format.
     * Converts the duration from "P1DT2H3M4S" format to "1 day, 2 hours, 3 minutes, 4 seconds".
     * @param duration - ISO-8601 formatted duration string
     * @returns {string} - A human-readable duration string (e.g., "1 day, 2 hours, 3 minutes, 4 seconds")
     */
    function parseDurationToReadableFormat(duration: string| undefined): string {
        if (!duration) return "Invalid duration";

        // Regular expression to match the ISO-8601 duration format
        const regex = /P(?:(\d+)D)?(?:T(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?)?/;
        const match = duration.match(regex);

        if (!match) return "Invalid duration";

        // Extract values for days, hours, minutes, and seconds (defaulting to 0 if not present)
        let days = parseInt(match[1] || "0", 10);
        let hours = parseInt(match[2] || "0", 10);
        const minutes = parseInt(match[3] || "0", 10);
        const seconds = parseInt(match[4] || "0", 10);

        // Normalize hours into days
        if (hours >= 24) {
            days += Math.floor(hours / 24);
            hours = hours % 24;
        }

        // Build the readable format string for the duration
        const parts = [];
        if (days) parts.push(`${days} day${days !== 1 ? "s" : ""}`);
        if (hours) parts.push(`${hours} hour${hours !== 1 ? "s" : ""}`);
        if (minutes) parts.push(`${minutes} minute${minutes !== 1 ? "s" : ""}`);
        if (seconds) parts.push(`${seconds} second${seconds !== 1 ? "s" : ""}`);

        return parts.length > 0 ? parts.join(", ") : "0 seconds";
    }


    return (
        <>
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
                    disabled={disabled}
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
                            disabled={disabled}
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
                            disabled={disabled}
                        />
                    </div>
                </div>
            )}

            {/* Eco Mode Switch */}
            <div className="flex items-center gap-3">
                <h4 style={{marginBottom: "5pt"}}>Eco Mode Settings</h4>
                <label htmlFor="ecoMode" className="font-semibold" style={{ marginRight: "10px" }}>
                    Eco Mode
                </label>
                <InputSwitch id="ecoMode" disabled={disabled} checked={ecoModeEnabled} onChange={(e) => setEcoModeEnabled(e.value)} />
            </div>

            {/* Eco Mode Timeout */}
            {ecoModeEnabled && (
                input ? ( // shows input fields
                    <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
                        <p style={{ marginBottom: "5pt" }}>Eco Mode Timeout</p>
                        <InputNumber value={days} onValueChange={(e) => setDays(e.value ?? 0)} placeholder="Days (default = 0)" />
                        <InputNumber value={hours} onValueChange={(e) => setHours(e.value ?? 0)} placeholder="Hours (default = 0)" />
                        <InputNumber value={minutes} onValueChange={(e) => setMinutes(e.value ?? 0)} placeholder="Minutes (default = 0)" />
                        <InputNumber value={seconds} onValueChange={(e) => setSeconds(e.value ?? 0)} placeholder="Seconds (default = 0)" />
                    </div>
                ) : (  // shows duration string
                    <p>Cooldown: {parseDurationToReadableFormat(durationString)}</p>
                )
            )}

            {/* Timed Playback Switch */}
            <div className="flex items-center gap-3">
                <h4 style={{marginBottom: "5pt"}}>Timed Playback Settings</h4>
                <label htmlFor="timedPlayback" className="font-semibold" style={{ marginRight: "10px" }}>
                    Timed Playback
                </label>
                <InputSwitch id="timedPlayback" disabled={disabled} checked={timedPlaybackEnabled} onChange={(e) => setTimedPlaybackEnabled(e.value)} />
            </div>

            {/* Show Time only if Timed Playback is active */}
            {timedPlaybackEnabled && (
                <div className="flex flex-col gap-4">
                    <div className="flex flex-col gap-2">
                        <label htmlFor="startTime" className="font-semibold" style={{ marginRight: "10px" }}>
                            Start Time
                        </label>
                        <InputMask
                            id="startTime"
                            mask="99:99"
                            placeholder="HH:MM"
                            value={timedPlaybackStart}
                            onChange={(e) => setTimedPlaybackStart(e.target.value || "")}
                            slotChar="__"
                            className="w-full"
                            disabled={disabled}
                        />
                    </div>
                </div>
            )}
        </>
    )
}

export default ModeSettings;