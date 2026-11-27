import axiosClient from "./axiosClient";

export const register = (email, password) => {
    return axiosClient.post("/register", { email, password });
};

export const verifyEmail = (token) => {
    return axiosClient.post("/register/verify-email", { token });
};
