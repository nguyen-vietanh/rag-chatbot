import axios, { HttpStatusCode } from "axios";
import { REFRESH_TOKEN_ALREADY_REVOKED } from "../constants/errors.js";

const axiosClient = axios.create({
    baseURL: "/api",
    headers: {
        Accept: "application/json",
    },
});

let refreshPromise = null;

export const refreshSession = () => {
    refreshPromise ??= axiosClient
        .post("/auth/refresh", null, { skipAuthRefresh: true })
        .finally(() => {
            refreshPromise = null;
        });
    return refreshPromise;
};

const redirectToLogin = () => {
    window.location.assign("/login");
};

const refreshThenRetry = async (error) => {
    if (error.config.hasRetried) {
        redirectToLogin();
        throw error;
    }

    try {
        await refreshSession();
    } catch (refreshError) {
        const wasRotatedByAnotherTab = refreshError.response?.data?.code === REFRESH_TOKEN_ALREADY_REVOKED;
        if (!wasRotatedByAnotherTab) {
            if (refreshError.response?.status === HttpStatusCode.BadRequest) {
                redirectToLogin();
            }
            throw refreshError;
        }
    }

    return axiosClient({ ...error.config, hasRetried: true });
};

axiosClient.interceptors.response.use(
    (response) => response.data,
    (error) => {
        const isSessionExpired = error.response?.status === HttpStatusCode.Unauthorized;
        if (isSessionExpired && !error.config.skipAuthRefresh) {
            return refreshThenRetry(error);
        }
        return Promise.reject(error);
    }
);

export default axiosClient;
