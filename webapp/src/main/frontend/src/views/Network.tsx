import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import NavbarComponent from "../components/NavbarComponent";
import {FooterComponent} from "../components/FooterComponent";
import NetworkManagementComponent from "../components/NetworkManagementComponent";

const Network = () => {
    return (
        <>
            <NavbarComponent />
            <NetworkManagementComponent />
            <FooterComponent />
        </>
    )
}

export default Network;
