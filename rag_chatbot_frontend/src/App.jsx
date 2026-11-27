import { useEffect, useState } from "react";
import { BrowserRouter, Navigate, Route, Routes, useParams } from "react-router-dom";
import { csrf } from "./api/authApi";
import ProtectedRoute from "./components/ProtectedRoute";
import PublicLayout from "./components/PublicLayout";
import ConversationPage from "./pages/ConversationPage";
import LoginPage from "./pages/LoginPage";
import NewConversationPage from "./pages/NewConversationPage";
import RegisterPage from "./pages/RegisterPage";
import VerifyEmailPage from "./pages/VerifyEmailPage";

const ConversationRoute = () => {
    const { conversationId } = useParams();
    return <ConversationPage key={conversationId} />;
};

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
                <Route element={<ProtectedRoute />}>
                    <Route path="/chat" element={<NewConversationPage />} />
                    <Route path="/chat/:conversationId" element={<ConversationRoute />} />
                </Route>
                <Route path="*" element={<Navigate to="/chat" replace />} />
            </Routes>
        </BrowserRouter>
    );
};

export default App;
