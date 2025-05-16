/**
 * Helper function to generate detailed error messages for frontend toasts.
 * Formats error objects, server responses, and status codes for user-friendly display.
 *
 * @param error - The error object thrown by an API call or other operation.
 * @param baseMessage - The base message to display before error details.
 * @returns A detailed error message string.
 */
export function getDetailedErrorMessage(error: any, baseMessage: string): string {
    let message = baseMessage;
    if (error?.response?.data) {
        const payload = typeof error.response.data === 'object'
            ? JSON.stringify(error.response.data, null, 2) // Pretty print JSON
            : String(error.response.data);
        message += `\nServer Response: ${payload}`;
    } else if (error?.message) {
        message += `\nError: ${error.message}`;
    } else if (typeof error === 'string') {
        message += `\nDetails: ${error}`;
    }
    // Include status code if available
    if (error?.response?.status) {
        message += `\nStatus: ${error.response.status}`;
    }
    return message;
}
