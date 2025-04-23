import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import NavbarComponent from "../components/NavbarComponent";
import {FooterComponent} from "../components/FooterComponent";
import RoomManagementComponent from "../components/RoomManagementComponent";

const Room = () => {
    return (
        <>
            <NavbarComponent />
            <RoomManagementComponent />
            <FooterComponent />
        </>
    )
}

export default Room;
