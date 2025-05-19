import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import SidebarComponent from "../components/sidebar/SideBar";
import BottomBar from "../components/bottombar/BottomBar";
import "../styles/Notification.css"
import NotificationTable from "../components/notification/NotificationTable";

class Notifications extends React.Component {
    render() {
        return (
            <div className="page-with-bottombar">
                <div className="page-with-sidebar">
                    <SidebarComponent/>
                    <NotificationTable/>
                </div>
                <BottomBar/>
            </div>
        );
    }
}

export default Notifications;
