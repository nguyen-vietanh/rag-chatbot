import Alert from "@mui/material/Alert";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Typography from "@mui/material/Typography";
import { useState } from "react";
import { FiPlus } from "react-icons/fi";
import { useOutletContext } from "react-router-dom";
import ChatHeader from "../components/ChatHeader";
import { getErrorMessage } from "../utils/errors";

const NewConversationPage = () => {
    const { startNewConversation } = useOutletContext();
    const [isCreating, setIsCreating] = useState(false);
    const [errorMessage, setErrorMessage] = useState(null);

    const handleCreateConversation = async () => {
        setIsCreating(true);
        setErrorMessage(null);
        try {
            await startNewConversation();
        } catch (error) {
            setErrorMessage(getErrorMessage(error));
            setIsCreating(false);
        }
    };

    return (
        <Box sx={{ display: "flex", flexDirection: "column", height: "100%" }}>
            <ChatHeader title="RAG Chatbot" />
            <Box component="main" sx={{
                flexGrow: 1,
                display: "flex",
                flexDirection: "column",
                justifyContent: "center",
                alignItems: "center",
                gap: 2,
                px: 2,
                pb: "10vh",
                textAlign: "center",
            }}>
                <Typography component="h2" sx={{ fontSize: { xs: 24, sm: 28 }, fontWeight: 500 }}>
                    Hỏi đáp với tài liệu của bạn
                </Typography>
                <Typography color="text.secondary" sx={{ maxWidth: 480 }}>
                    Tạo cuộc trò chuyện, thêm tệp PDF, DOCX, MD hoặc TXT, rồi đặt câu hỏi. Mỗi cuộc trò chuyện có bộ nguồn riêng.
                </Typography>
                {errorMessage && <Alert severity="error">{errorMessage}</Alert>}
                <Button variant="contained" size="large" startIcon={<FiPlus />} loading={isCreating} onClick={handleCreateConversation}
                    sx={{ mt: 1, px: 3 }}
                >
                    Cuộc trò chuyện mới
                </Button>
            </Box>
        </Box>
    );
};

export default NewConversationPage;
