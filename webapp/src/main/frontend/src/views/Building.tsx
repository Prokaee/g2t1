import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import NavbarComponent from "../components/NavbarComponent";
import {FooterComponent} from "../components/FooterComponent";
import BuildingManagementComponent from "../components/BuildingManagementComponent";

const Building = () => {
    return (
        <>
            <NavbarComponent />
            <BuildingManagementComponent />
            <FooterComponent />
        </>
    )
}

export default Building;
