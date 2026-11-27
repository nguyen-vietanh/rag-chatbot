import Box from "@mui/material/Box";
import IconButton from "@mui/material/IconButton";
import InputBase from "@mui/material/InputBase";
import Tooltip from "@mui/material/Tooltip";
import Typography from "@mui/material/Typography";
import { FiArrowUp, FiPlus } from "react-icons/fi";

const composerSx = {
    display: "flex",
    flexDirection: "column",
    gap: 0.5,
    px: 1.5,
    pt: 1.5,
    pb: 1,
    borderRadius: "28px",
    bgcolor: "background.composer",
    border: 1,
    borderColor: "divider",
    boxShadow: "0 4px 12px rgba(0, 0, 0, 0.06)",
    "&:focus-within": { borderColor: "text.secondary" },
};

const sendButtonSx = {
    width: 36,
    height: 36,
    bgcolor: "text.primary",
    color: "background.default",
    "&:hover": { bgcolor: "text.secondary" },
};

const ChatComposer = ({ draft, onDraftChange, onSend, isSending, errorMessage, onAddSources }) => {
    const handleKeyDown = (event) => {
        const isPlainEnter = event.key === "Enter" && !event.shiftKey && !event.nativeEvent.isComposing;
        if (isPlainEnter) {
            event.preventDefault();
            onSend();
        }
    };

    return (
        <Box>
            <Box sx={composerSx}>
                <InputBase multiline maxRows={8} fullWidth placeholder="Hỏi về các nguồn đã chọn"
                    value={draft}
                    onChange={(event) => onDraftChange(event.target.value)}
                    onKeyDown={handleKeyDown}
                    readOnly={isSending}
                    error={Boolean(errorMessage)}
                    slotProps={{ input: { "aria-label": "Câu hỏi" } }}
                    sx={{ px: 1, fontSize: 16, lineHeight: 1.5 }}
                />
                <Box sx={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                    <Tooltip title="Thêm nguồn">
                        <IconButton aria-label="Thêm nguồn" onClick={onAddSources}>
                            <FiPlus />
                        </IconButton>
                    </Tooltip>
                    <IconButton aria-label="Gửi" loading={isSending} onClick={onSend} sx={sendButtonSx}>
                        <FiArrowUp />
                    </IconButton>
                </Box>
            </Box>
            {errorMessage ? (
                <Typography role="alert" variant="body2" color="error" sx={{ mt: 1, px: 2, whiteSpace: "pre-line" }}>
                    {errorMessage}
                </Typography>
            ) : (
                <Typography variant="caption" color="text.secondary" component="p" align="center" sx={{ mt: 1 }}>
                    Chatbot có thể trả lời sai. Hãy kiểm tra trích dẫn.
                </Typography>
            )}
        </Box>
    );
};

export default ChatComposer;
