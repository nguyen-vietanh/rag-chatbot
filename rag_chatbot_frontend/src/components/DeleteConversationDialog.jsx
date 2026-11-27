import Alert from "@mui/material/Alert";
import Button from "@mui/material/Button";
import Dialog from "@mui/material/Dialog";
import DialogActions from "@mui/material/DialogActions";
import DialogContent from "@mui/material/DialogContent";
import DialogContentText from "@mui/material/DialogContentText";
import DialogTitle from "@mui/material/DialogTitle";
import { useState } from "react";
import { deleteConversation } from "../api/conversationApi";
import { getErrorMessage } from "../utils/errors";

const DeleteConversationDialog = ({ conversation, onClose, onDeleted }) => {
    const [isDeleting, setIsDeleting] = useState(false);
    const [errorMessage, setErrorMessage] = useState(null);

    const handleDelete = async () => {
        setIsDeleting(true);
        setErrorMessage(null);
        try {
            await deleteConversation(conversation.id);
            onDeleted(conversation.id);
        } catch (error) {
            setErrorMessage(getErrorMessage(error));
            setIsDeleting(false);
        }
    };

    return (
        <Dialog open fullWidth maxWidth="xs" onClose={onClose}>
            <DialogTitle>Xóa cuộc trò chuyện?</DialogTitle>
            <DialogContent>
                <DialogContentText>"{conversation.title}" và các nguồn của nó sẽ bị xóa vĩnh viễn.</DialogContentText>
                {errorMessage && <Alert severity="error" sx={{ mt: 2 }}>{errorMessage}</Alert>}
            </DialogContent>
            <DialogActions sx={{ px: 3, pb: 2 }}>
                <Button disabled={isDeleting} onClick={onClose}>Hủy</Button>
                <Button color="error" variant="contained" loading={isDeleting} onClick={handleDelete}>Xóa</Button>
            </DialogActions>
        </Dialog>
    );
};

export default DeleteConversationDialog;
