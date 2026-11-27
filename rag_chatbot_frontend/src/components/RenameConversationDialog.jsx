import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Dialog from "@mui/material/Dialog";
import DialogActions from "@mui/material/DialogActions";
import DialogContent from "@mui/material/DialogContent";
import DialogTitle from "@mui/material/DialogTitle";
import TextField from "@mui/material/TextField";
import { useState } from "react";
import { updateConversationTitle } from "../api/conversationApi";
import { getFieldErrorText } from "../utils/errors";

const RenameConversationDialog = ({ conversation, onClose, onRenamed }) => {
    const [title, setTitle] = useState(conversation.title);
    const [isSaving, setIsSaving] = useState(false);
    const [errorMessage, setErrorMessage] = useState(null);

    const handleSubmit = async (event) => {
        event.preventDefault();
        setIsSaving(true);
        setErrorMessage(null);
        try {
            const { data: renamedConversation } = await updateConversationTitle(conversation.id, title);
            onRenamed(renamedConversation);
        } catch (error) {
            setErrorMessage(getFieldErrorText(error, ["title"]));
            setIsSaving(false);
        }
    };

    return (
        <Dialog open fullWidth maxWidth="xs" onClose={onClose}>
            <Box component="form" noValidate onSubmit={handleSubmit}>
                <DialogTitle>Đổi tên cuộc trò chuyện</DialogTitle>
                <DialogContent>
                    <TextField label="Tên mới" fullWidth autoFocus margin="dense"
                        value={title}
                        onChange={(event) => setTitle(event.target.value)}
                        error={Boolean(errorMessage)}
                        helperText={errorMessage}
                    />
                </DialogContent>
                <DialogActions sx={{ px: 3, pb: 2 }}>
                    <Button disabled={isSaving} onClick={onClose}>Hủy</Button>
                    <Button type="submit" variant="contained" loading={isSaving}>Lưu</Button>
                </DialogActions>
            </Box>
        </Dialog>
    );
};

export default RenameConversationDialog;
