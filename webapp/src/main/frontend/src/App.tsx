/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import './styles/App.css';
import "primereact/resources/themes/lara-light-cyan/theme.css";
import React, {Suspense} from "react";
import {BrowserRouter, Route, Routes} from "react-router-dom";
import {
    BuildingRoute,
    ClusterRoute,
    HomePageRoute,
    LoginsRoute,
    LogoutsRoute,
    ManageUsersRoute,
    NetworkRoute, NotificationRoute, PlaybackRoute, PlaylistRoute, RoomRoute, SetupRoute
} from "./routes";
import PrivateRoute from './components/PrivateRoute';
import {UserProvider} from "./Contexts/AuthenticatedUserContext";
import Setup from "./views/Setup";
import PrivateRouteWithNotifications from "./components/PrivateRouteWithNotifications";

const App: React.FC = () => {
    return (
        // Wrap the application in the UserProvider, which allows to access the authenticated user
        <UserProvider>
            <Suspense fallback={<div>Loading...</div>}>
                <BrowserRouter>
                    <Routes>
                        <Route path={LoginsRoute.url} Component={LoginsRoute.component}/>
                        {/* Protected Routes (authentication required) */}
                        <Route element={<PrivateRouteWithNotifications/>}>
                            <Route path={HomePageRoute.url} Component={HomePageRoute.component}/>
                            <Route path={PlaybackRoute.url} Component={PlaybackRoute.component}/>
                            <Route path={ManageUsersRoute.url} Component={ManageUsersRoute.component}/>
                            <Route path={BuildingRoute.url} Component={BuildingRoute.component} />
                            <Route path={ClusterRoute.url} Component={ClusterRoute.component}/>
                            <Route path={NetworkRoute.url} Component={NetworkRoute.component}/>
                            <Route path={PlaylistRoute.url} Component={PlaylistRoute.component}/>
                            <Route path={RoomRoute.url} Component={RoomRoute.component}/>
                            <Route path={SetupRoute.url} Component={SetupRoute.component} />
                        </Route>
                        <Route element={<PrivateRoute/>}>
                            <Route path={LogoutsRoute.url} Component={LogoutsRoute.component}/>
                            <Route path={NotificationRoute.url} Component={NotificationRoute.component} />
                        </Route>
                        {/* end of protected routes */}
                    </Routes>
                </BrowserRouter>
            </Suspense>
        </UserProvider>
    );
}

export default App;
