import axiosClient from "./axiosClient";

export const csrf = () => {
    return axiosClient.get("/auth/csrf");
};

export const me = () => {
    return axiosClient.get("/auth/me");
};

export const login = (email, password) => {
    return axiosClient.post("/auth/login", { email, password }, { skipAuthRefresh: true });
};

export const logout = () => {
    return axiosClient.post("/auth/logout");
};
