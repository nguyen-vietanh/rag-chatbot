import { useEffect, useState } from "react";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { csrf } from "./api/authApi";
import PublicLayout from "./components/PublicLayout";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import VerifyEmailPage from "./pages/VerifyEmailPage";

const App = () => {
    const [isCsrfRequestDone, setIsCsrfRequestDone] = useState(false);

    useEffect(() => {
        csrf()
            .catch(() => {})
            .finally(() => setIsCsrfRequestDone(true));
    }, []);

    if (!isCsrfRequestDone) {
        return null;
    }

    return (
        <BrowserRouter>
            <Routes>
                <Route element={<PublicLayout />}>
                    <Route path="/register" element={<RegisterPage />} />
                    <Route path="/verify-email" element={<VerifyEmailPage />} />
                    <Route path="/login" element={<LoginPage />} />
                </Route>
                <Route path="*" element={<Navigate to="/login" replace />} />
            </Routes>
        </BrowserRouter>
    );
};

export default App;
