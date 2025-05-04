/**
 * Validates the settings for Night Mode, Eco Mode, and Timed Playback.
 * Ensures that the start and end times for Night Mode are in HH:mm format,
 * Eco Mode timeout follows the ISO-8601 duration format, and Timed Playback start time is in HH:mm format.
 *
 * @param options - The options containing the settings to validate.
 * @returns {boolean} - Returns true if all validations pass, otherwise false.
 */
export function validateModes(
    options: {
        nightMode: boolean;
        startTime: string;
        endTime: string;
        ecoModeEnabled: boolean;
        ecoModeTimeout: string;
        timedPlaybackEnabled: boolean;
        timedPlaybackStart: string;
        showToast: (options: { severity: string, summary: string, detail: string }) => void;
    }
): boolean {

    // Regular expression to match valid time in HH:mm format
    const timeRegex = /^([01]\d|2[0-3]):[0-5]\d$/;

    // Regular expression to match valid ISO-8601 duration format (e.g., P1DT2H or PT30S)
    const durationRegex = /^P(?!$)(\d+D)?(T(?=\d|$)(\d+H)?(\d+M)?(\d+S)?)?$/;

    const {
        nightMode, startTime, endTime,
        ecoModeEnabled, ecoModeTimeout,
        timedPlaybackEnabled, timedPlaybackStart,
        showToast
    } = options;

    if (nightMode && (!timeRegex.test(startTime) || !timeRegex.test(endTime))) {
        showToast({
            severity: 'warn',
            summary: 'Invalid Night Mode Time',
            detail: 'Start and End time for Night Mode must be in HH:mm format.'
        });
        return false;
    }

    if (ecoModeEnabled && !durationRegex.test(ecoModeTimeout)) {
        showToast({
            severity: 'warn',
            summary: 'Invalid Eco Mode Timeout',
            detail: 'Eco Mode timeout must be in ISO-8601 duration format (e.g., P1DT2H or PT30S).'
        });
        return false;
    }

    if (timedPlaybackEnabled && !timeRegex.test(timedPlaybackStart)) {
        showToast({
            severity: 'warn',
            summary: 'Invalid Timed Playback Start Time',
            detail: 'Timed Playback start time must be in HH:mm format.'
        });
        return false;
    }

    return true;
}
