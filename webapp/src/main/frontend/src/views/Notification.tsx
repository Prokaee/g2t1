import '../styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React from "react";
import NavbarComponent from "../components/NavbarComponent";
import {FooterComponent} from "../components/FooterComponent";

const Notification = () => {
    return (
        <>
            <NavbarComponent />
            <h1>TODO: IMPLEMENT NOTIFICATION VIEW</h1>
            <FooterComponent />
        </>
    )
}

export default Notification;
