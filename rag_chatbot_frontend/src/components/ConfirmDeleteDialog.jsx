import Alert from "@mui/material/Alert";
import Button from "@mui/material/Button";
import Dialog from "@mui/material/Dialog";
import DialogActions from "@mui/material/DialogActions";
import DialogContent from "@mui/material/DialogContent";
import DialogContentText from "@mui/material/DialogContentText";
import DialogTitle from "@mui/material/DialogTitle";
import { useState } from "react";
import { getErrorMessage } from "../utils/errors";

const ConfirmDeleteDialog = ({ title, description, onConfirm, onClose }) => {
    const [isDeleting, setIsDeleting] = useState(false);
    const [errorMessage, setErrorMessage] = useState(null);

    const handleConfirm = async () => {
        setIsDeleting(true);
        setErrorMessage(null);
        try {
            await onConfirm();
        } catch (error) {
            setErrorMessage(getErrorMessage(error));
            setIsDeleting(false);
        }
    };

    return (
        <Dialog open fullWidth maxWidth="xs" onClose={onClose}>
            <DialogTitle>{title}</DialogTitle>
            <DialogContent>
                <DialogContentText>{description}</DialogContentText>
                {errorMessage && <Alert severity="error" sx={{ mt: 2 }}>{errorMessage}</Alert>}
            </DialogContent>
            <DialogActions sx={{ px: 3, pb: 2 }}>
                <Button disabled={isDeleting} onClick={onClose}>Hủy</Button>
                <Button color="error" variant="contained" loading={isDeleting} onClick={handleConfirm}>Xóa</Button>
            </DialogActions>
        </Dialog>
    );
};

export default ConfirmDeleteDialog;
