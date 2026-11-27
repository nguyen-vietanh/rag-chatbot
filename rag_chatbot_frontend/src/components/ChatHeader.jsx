import Box from "@mui/material/Box";
import IconButton from "@mui/material/IconButton";
import Typography from "@mui/material/Typography";
import { FiMenu } from "react-icons/fi";
import { useOutletContext } from "react-router-dom";

const ChatHeader = ({ title, children }) => {
    const { openSidebar } = useOutletContext();

    return (
        <Box component="header" sx={{ display: "flex", alignItems: "center", gap: 1, minHeight: 56, px: 1.5, flexShrink: 0 }}>
            <IconButton aria-label="Mở danh sách trò chuyện" onClick={openSidebar} sx={{ display: { md: "none" } }}>
                <FiMenu />
            </IconButton>
            <Typography component="h1" noWrap title={title} sx={{ flexGrow: 1, minWidth: 0, px: 1, fontSize: 18, fontWeight: 500 }}>
                {title}
            </Typography>
            {children}
        </Box>
    );
};

export default ChatHeader;
