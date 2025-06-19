import React, {useEffect, useState, useRef} from 'react';
import DataTable from "../widgets/DataTable";
import "../../styles/Notification.css";
import {EntityNotificationDTO, NotificationControllerApi} from "../../generated-skeleton-api";
import { Calendar } from 'primereact/calendar';
import { Button } from 'primereact/button';

const getFormattedDateTime = (date: Date | null | undefined): string => {
    if (!date) return "";
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = date.getDate().toString().padStart(2, '0');
    const hours = date.getHours().toString().padStart(2, '0');
    const minutes = date.getMinutes().toString().padStart(2, '0');
    return `${year}-${month}-${day}T${hours}:${minutes}`;
};

// Calculate default date range (7 days ago until tomorrow)
const tomorrowInitial = new Date();
tomorrowInitial.setDate(tomorrowInitial.getDate() + 1);
const sevenDaysAgoInitial = new Date();
sevenDaysAgoInitial.setDate(tomorrowInitial.getDate() - 7);
sevenDaysAgoInitial.setHours(0, 0, 0, 0);

// Initial values for calendar inputs and backend API parameters
const INITIAL_CALENDAR_FROM_DATE: Date = sevenDaysAgoInitial;
const INITIAL_CALENDAR_TO_DATE: Date = tomorrowInitial;

const INITIAL_API_FROM_DATE_STR = getFormattedDateTime(INITIAL_CALENDAR_FROM_DATE);
const INITIAL_API_TO_DATE_STR = getFormattedDateTime(INITIAL_CALENDAR_TO_DATE);

interface NotificationTableProps {
}

const NotificationTable: React.FC<NotificationTableProps> = () => {
    const [notifications, setNotifications] = useState<EntityNotificationDTO[]>([]);
    const [isLoading, setIsLoading] = useState<boolean>(false);

    const [apiFromDate, setApiFromDate] = useState<string>(INITIAL_API_FROM_DATE_STR);
    const [apiToDate, setApiToDate] = useState<string>(INITIAL_API_TO_DATE_STR);

    const [calendarFromDate, setCalendarFromDate] = useState<Date | null>(INITIAL_CALENDAR_FROM_DATE);
    const [calendarToDate, setCalendarToDate] = useState<Date | null>(INITIAL_CALENDAR_TO_DATE);

    const [isFilterPopupVisible, setIsFilterPopupVisible] = useState(false);
    const filterActionsContainerRef = useRef<HTMLDivElement>(null);

    /**
     * Fetches notifications from the backend API within the specified date range,
     * sorts them by timestamp (newest first), and updates the state.
     */
    const fetchAndSetNotifications = async (fromDate: string, toDate: string) => {
        if (!fromDate || !toDate) {
            console.warn("From and To dates must be valid to fetch notifications.");
            setNotifications([]);
            return;
        }
        setIsLoading(true);
        try {
            const notificationController = new NotificationControllerApi();
            const notificationData = await notificationController.fetchNotificationsFromInterval({
                from: fromDate,
                to: toDate
            }).then(response => response.data);

            let notificationsArray = Array.from(notificationData);
            notificationsArray.sort((a, b) => {
                if (!a.timestamp && !b.timestamp) return 0;
                if (!a.timestamp) return 1;
                if (!b.timestamp) return -1;
                return new Date(b.timestamp).getTime() - new Date(a.timestamp).getTime();
            });
            setNotifications(notificationsArray);
        } catch (error: any) {
            console.error("Error fetching notifications:", error);
            setNotifications([]);
        } finally {
            setIsLoading(false);
        }
    };
    /**
     * Trigger data fetch when from/to API dates change
     */
    useEffect(() => {
        fetchAndSetNotifications(apiFromDate, apiToDate);
    }, [apiFromDate, apiToDate]);

    /**
     * Hides the filter popup if user clicks outside of it (or its calendar panel).
     */
    useEffect(() => {
        const handleClickOutside = (event: MouseEvent) => {
            const target = event.target as HTMLElement;
            if (filterActionsContainerRef.current && !filterActionsContainerRef.current.contains(target) &&
                !target.closest('.p-datepicker, .p-calendar-panel, .p-component-overlay')) {
                setIsFilterPopupVisible(false);
            }
        };

        if (isFilterPopupVisible) {
            document.addEventListener('mousedown', handleClickOutside);
        }
        return () => {
            document.removeEventListener('mousedown', handleClickOutside);
        };
    }, [isFilterPopupVisible]);

    /**
     * Applies the selected calendar range to the API query parameters.
     */
    const handleApplyFilters = () => {
        const fromStr = getFormattedDateTime(calendarFromDate);
        const toStr = getFormattedDateTime(calendarToDate);

        if (fromStr && toStr) {
            setApiFromDate(fromStr);
            setApiToDate(toStr);
            setIsFilterPopupVisible(false);
        } else {
            console.warn("Both 'From' and 'To' dates are required to apply filters.");
        }
    };

    /**
     * Manually triggers a refresh of the current notifications.
     */
    const handleRefresh = () => {

        fetchAndSetNotifications(apiFromDate, apiToDate);
    };

    // The content shown in the filter popup (calendar pickers + apply button)
    const filterControlsContent = (
        <>
            <div className="p-field">
                <label htmlFor="fromDateFilterCal">From:</label>
                <Calendar
                    id="fromDateFilterCal"
                    value={calendarFromDate}
                    onChange={(e) => {
                        setCalendarFromDate(e.value as Date | null);
                    }}
                    showTime
                    hourFormat="24"
                    dateFormat="yy-mm-dd"
                    className="filter-calendar"
                    panelClassName="filter-custom-calendar-panel"
                    placeholder="Select From Date"
                    showIcon
                />
            </div>
            <div className="p-field">
                <label htmlFor="toDateFilterCal">To:</label>
                <Calendar
                    id="toDateFilterCal"
                    value={calendarToDate}
                    onChange={(e) => {
                        setCalendarToDate(e.value as Date | null);
                    }}
                    showTime
                    hourFormat="24"
                    dateFormat="yy-mm-dd"
                    className="filter-calendar"
                    panelClassName="filter-custom-calendar-panel"
                    placeholder="Select To Date"
                    showIcon
                />
            </div>
            <Button
                label="Apply"
                icon="pi pi-check"
                onClick={handleApplyFilters}
                className="p-button-sm filter-apply-button-prime"
            />
        </>
    );

    // The filter + refresh buttons (and popup) rendered above the table
    const filterMenu = (
        <div className="filter-actions-container" ref={filterActionsContainerRef}>
            <Button
                label="Filter"
                icon="pi pi-filter"
                className="p-button-text filter-toggle-button"
                onClick={() => {
                    setIsFilterPopupVisible(!isFilterPopupVisible);
                }}
                tooltip="Filter Notifications"
                tooltipOptions={{ position: 'top' }}
            />
            <Button
                icon="pi pi-refresh"
                className={`p-button-text p-button-rounded refresh-button ${isLoading ? 'p-disabled p-button-loading' : ''}`}
                onClick={handleRefresh}
                disabled={isLoading}
                tooltip="Refresh Notifications"
                tooltipOptions={{ position: 'top' }}
                pt={{
                    icon: {className: isLoading ? 'p-button-loading-icon pi-spin' : ''}
                }}
            />
            <div className={`filter-popup-content ${isFilterPopupVisible ? 'visible' : ''}`}>
                {filterControlsContent}
            </div>
        </div>
    );

    return (
        <div className="notification-table-wrapper">
            <DataTable
                header={[
                    {node: 'Actor', hideWhenSmall: null, grow: 0.3, sortable: true},
                    {node: "Subject", hideWhenSmall: null, grow: 0.5, sortable: true},
                    {node: 'Content', hideWhenSmall: null, sortable: true},
                    {node: 'Timestamp', hideWhenSmall: 800, grow: 0.4, sortable: true},
                ]}
                data={notifications.map((notification) => [
                    notification.entityName + " - " + notification.id,
                    notification.subject,
                    notification.body,
                    notification.timestamp,
                ])}
                topLeft={filterMenu}
                filterable={true}
                supportManyRows={true}
            />
        </div>
    );
};

export default NotificationTable;