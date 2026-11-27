import Alert from "@mui/material/Alert";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Checkbox from "@mui/material/Checkbox";
import Chip from "@mui/material/Chip";
import IconButton from "@mui/material/IconButton";
import List from "@mui/material/List";
import ListItem from "@mui/material/ListItem";
import ListItemIcon from "@mui/material/ListItemIcon";
import ListItemText from "@mui/material/ListItemText";
import Typography from "@mui/material/Typography";
import { useState } from "react";
import { BsFiletypeDocx, BsFiletypeMd, BsFiletypePdf, BsFiletypeTxt } from "react-icons/bs";
import { FiFileText, FiPlus, FiTrash2, FiX } from "react-icons/fi";
import {
    deleteConversationDocument,
    deleteConversationDocuments,
    getConversationDocuments,
    uploadConversationDocuments,
} from "../api/documentApi";
import { errorMessages, UNEXPECTED_ERROR_MESSAGE } from "../constants/errors";
import ConfirmDeleteDialog from "./ConfirmDeleteDialog";

const READY_STATUS = "READY";

const UNAVAILABLE_STATUS_CHIPS = {
    PROCESSING: { label: "Đang xử lý", color: "info" },
    PARSED_FAILED: { label: "Đọc thất bại", color: "error" },
    CHUNK_FAILED: { label: "Phân đoạn thất bại", color: "error" },
    EMBED_FAILED: { label: "Nhúng thất bại", color: "error" },
};

const FILE_ICONS = {
    pdf: BsFiletypePdf,
    docx: BsFiletypeDocx,
    md: BsFiletypeMd,
    txt: BsFiletypeTxt,
};

const UPLOAD_ERROR_FILE_NAMES = {
    EMPTY_FILE_SUBMITTED: detail => detail.map(file => file.name),
    FILE_SIZE_LIMIT_EXCEED: detail => detail.map(file => file.name),
    BLANK_FILE_EXTENSION: detail => detail,
    UNSUPPORTED_MIME_TYPE: detail => detail.files.map(file => file.name),
    INVALID_FILE_EXTENSION: detail => detail.map(file => file.name),
    DUPLICATE_DOCUMENT_SUBMITTED: detail => detail.flat().map(file => file.name),
    DUPLICATE_DOCUMENT_UPLOADED: detail => detail.map(file => file.name),
};

const getUploadErrorFileNames = (errorBody) => {
    const extractFileNames = UPLOAD_ERROR_FILE_NAMES[errorBody?.code];
    return extractFileNames ? [...new Set(extractFileNames(errorBody.detail))] : [];
};

const getFileIcon = (fileName) => {
    const extension = fileName.split(".").pop().toLowerCase();
    return FILE_ICONS[extension] ?? FiFileText;
};

const formatFileSize = (sizeInBytes) => {
    const oneMegabyte = 1024 * 1024;
    return sizeInBytes < oneMegabyte
        ? `${(sizeInBytes / 1024).toFixed(1)} KB`
        : `${(sizeInBytes / oneMegabyte).toFixed(1)} MB`;
};

const SourcePanel = ({ conversationId, sources, onDocumentsLoaded, onDocumentsDeleted, onSelectionChange, onClose }) => {
    const [isUploading, setIsUploading] = useState(false);
    const [isDragging, setIsDragging] = useState(false);
    const [uploadError, setUploadError] = useState(null);
    const [pendingDeletion, setPendingDeletion] = useState(null);

    const { documents, selectedIds } = sources;
    const readyIds = documents.filter(document => document.status === READY_STATUS).map(document => document.id);
    const isEveryReadySelected = readyIds.length > 0 && readyIds.every(id => selectedIds.includes(id));

    const uploadFiles = async (files) => {
        setIsUploading(true);
        setUploadError(null);
        try {
            const formData = new FormData();
            files.forEach(file => formData.append("documents", file));
            await uploadConversationDocuments(conversationId, formData);
            const responseBody = await getConversationDocuments(conversationId);
            onDocumentsLoaded(responseBody.data.documents);
        } catch (error) {
            const errorBody = error.response?.data;
            setUploadError({ code: errorBody?.code, fileNames: getUploadErrorFileNames(errorBody) });
        } finally {
            setIsUploading(false);
        }
    };

    const handleFileInputChange = (event) => {
        const files = Array.from(event.target.files);
        event.target.value = "";
        uploadFiles(files);
    };

    const handleDragOver = (event) => {
        event.preventDefault();
        setIsDragging(true);
    };

    const handleDragLeave = (event) => {
        if (!event.currentTarget.contains(event.relatedTarget)) {
            setIsDragging(false);
        }
    };

    const handleDrop = (event) => {
        event.preventDefault();
        setIsDragging(false);
        if (!isUploading) {
            uploadFiles(Array.from(event.dataTransfer.files));
        }
    };

    const askToDeleteDocument = (document) => {
        setPendingDeletion({
            title: "Xóa nguồn?",
            description: `"${document.name}" sẽ bị xóa vĩnh viễn khỏi cuộc trò chuyện này.`,
            documentIds: [document.id],
            sendDeleteRequest: () => deleteConversationDocument(conversationId, document.id),
        });
    };

    const askToDeleteAllDocuments = () => {
        setPendingDeletion({
            title: "Xóa tất cả nguồn?",
            description: `${documents.length} nguồn sẽ bị xóa vĩnh viễn khỏi cuộc trò chuyện này.`,
            documentIds: documents.map(document => document.id),
            sendDeleteRequest: () => deleteConversationDocuments(conversationId),
        });
    };

    const confirmDeletion = async () => {
        await pendingDeletion.sendDeleteRequest();
        onDocumentsDeleted(pendingDeletion.documentIds);
        setPendingDeletion(null);
    };

    const toggleDocument = (documentId) => {
        onSelectionChange(selectedIds.includes(documentId)
            ? selectedIds.filter(id => id !== documentId)
            : [...selectedIds, documentId]);
    };

    return (
        <Box onDragOver={handleDragOver} onDragLeave={handleDragLeave} onDrop={handleDrop}
            sx={{
                flexGrow: 1,
                minWidth: 0,
                minHeight: 0,
                display: "flex",
                flexDirection: "column",
                gap: 1.5,
                p: 2,
                outline: isDragging ? "2px dashed" : "none",
                outlineColor: "primary.main",
                outlineOffset: -4,
            }}
        >
            <Box sx={{ display: "flex", alignItems: "center", mt: -1, mr: -1 }}>
                <Typography component="h2" variant="subtitle1" sx={{ fontWeight: 600, flexGrow: 1 }}>Nguồn</Typography>
                <IconButton aria-label="Đóng nguồn" onClick={onClose}>
                    <FiX />
                </IconButton>
            </Box>

            <Button component="label" variant="outlined" startIcon={<FiPlus />} fullWidth loading={isUploading}>
                Thêm nguồn
                <input type="file" multiple hidden accept=".pdf,.docx,.md,.txt"
                    disabled={isUploading}
                    onChange={handleFileInputChange}
                />
            </Button>
            <Typography variant="caption" color="text.secondary">
                PDF, DOCX, MD, TXT. Tối đa 10 tệp mỗi lần, 20MB mỗi tệp. Không hỗ trợ PDF scan.
            </Typography>

            {uploadError && (
                <Alert severity="error" onClose={() => setUploadError(null)}>
                    {errorMessages[uploadError.code] ?? UNEXPECTED_ERROR_MESSAGE}
                    {uploadError.fileNames.length > 0 && (
                        <Box component="ul" sx={{ m: 0, pl: 2.5 }}>
                            {uploadError.fileNames.map(fileName => <li key={fileName}>{fileName}</li>)}
                        </Box>
                    )}
                </Alert>
            )}

            {documents.length === 0 ? (
                <Typography variant="body2" color="text.secondary" align="center" sx={{ mt: 2 }}>
                    Kéo thả tệp vào đây hoặc bấm Thêm nguồn
                </Typography>
            ) : (
                <>
                    <Box sx={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                        <Button size="small" color="error" startIcon={<FiTrash2 size={14} />} onClick={askToDeleteAllDocuments}>
                            Xóa tất cả
                        </Button>
                        <Box component="label" sx={{ display: "flex", alignItems: "center", cursor: "pointer" }}>
                            <Typography variant="body2">Chọn tất cả</Typography>
                            <Checkbox size="small" sx={{ ml: 0.5 }}
                                slotProps={{ input: { "aria-label": "Chọn tất cả nguồn" } }}
                                disabled={readyIds.length === 0}
                                checked={isEveryReadySelected}
                                indeterminate={selectedIds.length > 0 && !isEveryReadySelected}
                                onChange={() => onSelectionChange(isEveryReadySelected ? [] : readyIds)}
                            />
                        </Box>
                    </Box>
                    <List dense disablePadding sx={{ flexGrow: 1, minHeight: 0, overflowX: "hidden", overflowY: "auto" }}>
                        {documents.map(document => {
                            const FileIcon = getFileIcon(document.name);
                            const statusChip = UNAVAILABLE_STATUS_CHIPS[document.status];
                            return (
                                <ListItem key={document.id} disableGutters sx={{ pr: 0 }}>
                                    <ListItemIcon sx={{ minWidth: 32 }}><FileIcon size={18} /></ListItemIcon>
                                    <ListItemText primary={document.name}
                                        secondary={formatFileSize(document.size)}
                                        title={document.name}
                                        slotProps={{ primary: { noWrap: true } }}
                                    />
                                    {statusChip ? (
                                        <Chip size="small" variant="outlined" label={statusChip.label} color={statusChip.color} sx={{ ml: 1 }} />
                                    ) : (
                                        <Checkbox size="small"
                                            slotProps={{ input: { "aria-label": `Chọn ${document.name}` } }}
                                            checked={selectedIds.includes(document.id)}
                                            onChange={() => toggleDocument(document.id)}
                                        />
                                    )}
                                    <IconButton size="small" aria-label={`Xóa ${document.name}`} onClick={() => askToDeleteDocument(document)}>
                                        <FiTrash2 size={14} />
                                    </IconButton>
                                </ListItem>
                            );
                        })}
                    </List>
                </>
            )}

            {pendingDeletion && (
                <ConfirmDeleteDialog title={pendingDeletion.title} description={pendingDeletion.description}
                    onConfirm={confirmDeletion}
                    onClose={() => setPendingDeletion(null)}
                />
            )}
        </Box>
    );
};

export default SourcePanel;
