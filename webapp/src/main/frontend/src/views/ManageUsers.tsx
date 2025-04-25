/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import {FooterComponent} from "../components/FooterComponent";
import SidebarComponent from "../components/sidebar/SideBar";
import UserTable from '../components/user-management/UserTable';
import BottomBar from "../components/bottombar/BottomBar";

/**
 * Component / View for managing users.
 */

class ManageUsers extends React.Component {
    render() {
        return (
            <div className="page-with-bottombar">
                <div className="page-with-sidebar">
                    <SidebarComponent/>
                    <UserTable/>
                </div>
                <BottomBar/>
            </div>

        );
    }
}

export default ManageUsers;
