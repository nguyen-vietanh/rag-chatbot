import Alert from "@mui/material/Alert";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import CircularProgress from "@mui/material/CircularProgress";
import Typography from "@mui/material/Typography";
import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { verifyEmail } from "../api/registerApi";
import { errorMessages, UNEXPECTED_ERROR_MESSAGE } from "../constants/errors";

const VerifyEmailPage = () => {
    const [searchParams] = useSearchParams();
    const token = searchParams.get("token");
    const [verification, setVerification] = useState({ status: "verifying", errorCode: null });

    useEffect(() => {
        const verifyToken = async () => {
            try {
                await verifyEmail(token);
                setVerification({ status: "verified", errorCode: null });
            } catch (error) {
                const errorCode = error.response?.data?.detail?.[0]?.code ?? null;
                setVerification({ status: "failed", errorCode });
            }
        };
        verifyToken();
    }, [token]);

    return (
        <Box sx={{ minHeight: "100dvh", display: "flex", justifyContent: "center", alignItems: "center", px: 2, py: 4 }}>
            <Box sx={{ width: "100%", maxWidth: 400, display: "flex", flexDirection: "column", gap: 2 }}>
                <Typography component="h1" variant="h5" sx={{ fontWeight: 700 }}>Xác minh email</Typography>
                {verification.status === "verifying" && (
                    <Box sx={{ display: "flex", alignItems: "center", gap: 1.5 }}>
                        <CircularProgress size={20} />
                        <Typography color="text.secondary">Đang xác minh email...</Typography>
                    </Box>
                )}
                {verification.status === "verified" && (
                    <Alert severity="success">Xác minh email thành công. Bạn có thể đăng nhập ngay bây giờ.</Alert>
                )}
                {verification.status === "failed" && (
                    <Alert severity="error">
                        {errorMessages[verification.errorCode] ?? UNEXPECTED_ERROR_MESSAGE}
                    </Alert>
                )}
                {verification.status !== "verifying" && (
                    <Button component={Link} to="/login" variant="contained" size="large" fullWidth>
                        Đến trang đăng nhập
                    </Button>
                )}
            </Box>
        </Box>
    );
};

export default VerifyEmailPage;
