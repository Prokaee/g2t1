import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import NavbarComponent from "../components/NavbarComponent";
import {FooterComponent} from "../components/FooterComponent";
import ClusterManagementComponent from "../components/ClusterManagementComponent";

const Cluster = () => {
    return (
        <>
            <NavbarComponent />
            <ClusterManagementComponent />
            <FooterComponent />
        </>
    )
}

export default Cluster;
