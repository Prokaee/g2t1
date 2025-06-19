/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import globalAxios, { AxiosError } from "axios";

export const API_BASE_URL = process.env.REACT_APP_BACKEND_SERVER_URL

// Configure the global axios which is used by the generated API
globalAxios.defaults.baseURL = API_BASE_URL;

// Add a request interceptor to add the bearer token to all requests if available
globalAxios.interceptors.request.use(request => {
    const accessToken = localStorage.getItem(BEARER_TOKEN_LOCAL_STORAGE_KEY);
    console.log("stored token: " + accessToken);
    if (accessToken) {
        request.headers['Authorization'] = `Bearer ${accessToken}`;
    }
    return request;
}, (error: AxiosError) => {
    return Promise.reject(error);
});

export const BEARER_TOKEN_LOCAL_STORAGE_KEY: string = 'bearerToken';
