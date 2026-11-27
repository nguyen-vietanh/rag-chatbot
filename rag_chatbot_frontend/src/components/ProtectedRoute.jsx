import Alert from "@mui/material/Alert";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import CircularProgress from "@mui/material/CircularProgress";
import { HttpStatusCode } from "axios";
import { useEffect, useState } from "react";
import { Navigate } from "react-router-dom";
import { me } from "../api/authApi";
import { getErrorMessage } from "../utils/errors";
import ChatLayout from "./ChatLayout";

const SESSION_ENDED_STATUSES = [HttpStatusCode.BadRequest, HttpStatusCode.Unauthorized];

const centeredScreenSx = {
    minHeight: "100dvh",
    display: "flex",
    flexDirection: "column",
    justifyContent: "center",
    alignItems: "center",
    gap: 2,
    px: 2,
};

const ProtectedRoute = () => {
    const [session, setSession] = useState({ status: "checking", user: null, errorMessage: null });
    const [checkAttempt, setCheckAttempt] = useState(0);

    useEffect(() => {
        const checkSession = async () => {
            try {
                const responseBody = await me();
                setSession({ status: "authenticated", user: responseBody.data, errorMessage: null });
            } catch (error) {
                const status = SESSION_ENDED_STATUSES.includes(error.response?.status) ? "unauthenticated" : "failed";
                setSession({ status, user: null, errorMessage: getErrorMessage(error) });
            }
        };
        checkSession();
    }, [checkAttempt]);

    const retrySessionCheck = () => {
        setSession({ status: "checking", user: null, errorMessage: null });
        setCheckAttempt(attempt => attempt + 1);
    };

    if (session.status === "checking") {
        return (
            <Box sx={centeredScreenSx}>
                <CircularProgress />
            </Box>
        );
    }

    if (session.status === "unauthenticated") {
        return <Navigate to="/login" replace />;
    }

    if (session.status === "failed") {
        return (
            <Box sx={centeredScreenSx}>
                <Alert severity="error">{session.errorMessage}</Alert>
                <Button variant="contained" onClick={retrySessionCheck}>Thử lại</Button>
            </Box>
        );
    }

    return <ChatLayout user={session.user} />;
};

export default ProtectedRoute;
