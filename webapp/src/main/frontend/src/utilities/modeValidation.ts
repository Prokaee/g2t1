/**
 * Validates the start and end times for Night Mode.
 * Ensures both times are in the correct "HH:mm" 24-hour format if night mode is enabled.
 *
 * @param options - Object containing:
 *   - nightMode: whether night mode is enabled.
 *   - startTime: start time string in HH:mm format.
 *   - endTime: end time string in HH:mm format.
 *   - showToast: function to show warning messages.
 * @returns true if valid or night mode is disabled, false otherwise.
 */
export function validateNightMode (
    options: {
        nightMode: boolean;
        startTime: string;
        endTime: string;
        showToast: (options: { severity: string, summary: string, detail: string }) => void;
    }
): boolean {

    // Regular expression to match valid time in HH:mm format
    const timeRegex = /^([01]\d|2[0-3]):[0-5]\d$/;

    const {nightMode, startTime, endTime, showToast} = options;

    if (nightMode && (!timeRegex.test(startTime) || !timeRegex.test(endTime))) {
        showToast({
            severity: 'warn',
            summary: 'Invalid Night Mode Time',
            detail: 'Start and End time for Night Mode must be in HH:mm format.'
        });
        return false;
    }

    return true;
}

/**
 * Validates the timeout duration for Eco Mode.
 * Ensures the timeout is in valid ISO-8601 duration format if eco mode is enabled.
 *
 * @param options - Object containing:
 *   - ecoModeEnabled: whether eco mode is enabled.
 *   - ecoModeTimeout: timeout duration string in ISO-8601 format.
 *   - showToast: function to show warning messages.
 * @returns true if valid or eco mode is disabled, false otherwise.
 */
export function validateEcoMode (
    options: {
        ecoModeEnabled: boolean;
        ecoModeTimeout: string;
        showToast: (options: { severity: string, summary: string, detail: string }) => void;
    }
): boolean  {

    // Regular expression to match valid ISO-8601 duration format (e.g., P1DT2H or PT30S)
    const durationRegex = /^P(?=\d|T)(\d+Y)?(\d+M)?(\d+D)?(T(\d+H)?(\d+M)?(\d+S)?)?$/;

    const {ecoModeEnabled, ecoModeTimeout, showToast} = options;

    if (ecoModeEnabled && !durationRegex.test(ecoModeTimeout)) {
        showToast({
            severity: 'warn',
            summary: 'Invalid Eco Mode Timeout',
            detail: 'Eco Mode timeout must be in ISO-8601 duration format (e.g., P1DT2H or PT30S).'
        });
        return false;
    }

    return true;
}

/**
 * Validates the start time for Timed Playback.
 * Ensures the time is in "HH:mm" format if timed playback is enabled.
 *
 * @param options - Object containing:
 *   - timedPlaybackEnabled: whether timed playback is enabled.
 *   - timedPlaybackStart: start time string in HH:mm format.
 *   - showToast: function to show warning messages.
 * @returns true if valid or timed playback is disabled, false otherwise.
 */
export function validateTimedPlayback (
    options: {
        timedPlaybackEnabled: boolean;
        timedPlaybackStart: string;
        showToast: (options: { severity: string, summary: string, detail: string }) => void;
    }
) : boolean {

    // Regular expression to match valid time in HH:mm format
    const timeRegex = /^([01]\d|2[0-3]):[0-5]\d$/;

    const {timedPlaybackEnabled, timedPlaybackStart, showToast} = options;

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
