import React, { useEffect, useRef, FC } from "react";
import { Toast } from 'primereact/toast';
import { EntityNotificationDTO, NotificationControllerApi } from "../../generated-skeleton-api";

interface NotificationProviderProps {
    pollingIntervalMs?: number;
}

const NotificationProvider: React.FC<NotificationProviderProps> = ({ pollingIntervalMs = 2000 }) => {
    const toast = useRef<Toast>(null);
    const pollingActive = useRef(true);

    useEffect(() => {
        pollingActive.current = true;
        const notificationApi = new NotificationControllerApi();

        let intervalId: ReturnType<typeof setInterval> | undefined;

        /**
         * Periodically checks for new notifications and displays them as toasts.
         * Handles sorting and formatting of notifications.
         */
        const checkAndFetchNotifications = async () => {
            console.log("Checking for new notifications...");
            if (!pollingActive.current) {
                if (intervalId) clearInterval(intervalId);
                return;
            }

            try {
                // Check all-inboxes/check-new
                const { data: hasNew } = await notificationApi.existNewNotifications();

                if (hasNew) {
                    // Check /all-inboxes
                    const { data: notificationsSet } = await notificationApi.fetchNewNotifications();

                    let notificationsArray = Array.from(notificationsSet);

                    // Sort notifications by timestamp, newest first
                    notificationsArray.sort((a, b) => {
                        if (!a.timestamp && !b.timestamp) return 0; // Both missing, treat as equal
                        if (!a.timestamp) return 1;  // a is missing, treat as older, so b comes first
                        if (!b.timestamp) return -1; // b is missing, treat as older, so a comes first
                        return new Date(b.timestamp).getTime() - new Date(a.timestamp).getTime();
                    });

                    if (notificationsArray.length > 0) {
                        console.log(`Fetched and sorted ${notificationsArray.length} new notifications.`);
                    }

                    // Create a primereact toast per notification
                    notificationsArray.forEach((notification: EntityNotificationDTO) => {
                        console.log(`Creating toast for notification ${notification.body}`);
                        if (toast.current) {
                            toast.current.show({
                                severity: 'info',
                                summary: notification.subject || 'Neue Benachrichtigung',
                                detail: notification.body || `Details zur Benachrichtigung ID: ${notification.id}`,
                                life: 7000, // milliseconds the toast stays visible
                                //data: notification.,
                            });
                        }
                    });
                }
            } catch (error: any) {
                console.error("Error checking or fetching notifications:", error);
                if (error.response && error.response.status === 403) {
                    console.warn("Access forbidden (403) to fetch notifications. User might not have required roles. Stopping polling.");
                    pollingActive.current = false; // Stop further polling
                    if (intervalId) clearInterval(intervalId);

                    // eslint-disable-next-line @typescript-eslint/no-var-requires
                    const { getDetailedErrorMessage } = require("../../utilities/errorHelpers");
                    toast.current?.show({
                        severity: 'error',
                        summary: 'Error',
                        detail: getDetailedErrorMessage(
                            "No permission to access notifications.",
                            "No permission to access notifications. Please check with your administrator."
                        ),
                        life: 10000,
                        sticky: true,
                    });
                }
                // For other errors, polling continues unless explicitly stopped.
            }
        };

        // Initial check
        checkAndFetchNotifications().then(r => {});

        // Set up polling
        intervalId = setInterval(checkAndFetchNotifications, pollingIntervalMs);

        // Cleanup on unmount
        return () => {
            if (intervalId) {
                clearInterval(intervalId);
            }
            console.log("Unmounted. Stopping polling.");
            pollingActive.current = false; // Ensure polling stops on unmount
        };
    }, [pollingIntervalMs]); // Re-run effect if pollingIntervalMs changes

    return <Toast ref={toast} position="bottom-right" />;
};

export default NotificationProvider;