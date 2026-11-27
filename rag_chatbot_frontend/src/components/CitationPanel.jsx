import Box from "@mui/material/Box";
import IconButton from "@mui/material/IconButton";
import Typography from "@mui/material/Typography";
import { FiX } from "react-icons/fi";
import MarkdownContent from "./MarkdownContent";

const CitationPanel = ({ citation, onClose }) => (
    <Box component="aside" aria-label="Trích dẫn" sx={{ flexGrow: 1, minWidth: 0, minHeight: 0, display: "flex", flexDirection: "column" }}>
        <Box sx={{ display: "flex", alignItems: "center", gap: 1, minHeight: 56, pl: 2, pr: 1, borderBottom: 1, borderColor: "divider" }}>
            <Typography component="h2" variant="subtitle1" noWrap title={citation.label} sx={{ fontWeight: 600, flexGrow: 1 }}>
                {citation.label}
            </Typography>
            <IconButton aria-label="Đóng trích dẫn" onClick={onClose}>
                <FiX />
            </IconButton>
        </Box>
        <Box sx={{ flexGrow: 1, minHeight: 0, overflowY: "auto", p: 2 }}>
            <MarkdownContent content={citation.content} sx={{ fontSize: 14, lineHeight: 1.7 }} />
        </Box>
    </Box>
);

export default CitationPanel;
