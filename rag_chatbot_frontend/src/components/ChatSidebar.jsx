import Alert from "@mui/material/Alert";
import Avatar from "@mui/material/Avatar";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import CircularProgress from "@mui/material/CircularProgress";
import IconButton from "@mui/material/IconButton";
import Menu from "@mui/material/Menu";
import MenuItem from "@mui/material/MenuItem";
import Snackbar from "@mui/material/Snackbar";
import Tooltip from "@mui/material/Tooltip";
import Typography from "@mui/material/Typography";
import { useState } from "react";
import { FiEdit, FiEdit2, FiLogOut, FiMoreHorizontal, FiTrash2 } from "react-icons/fi";
import { Link, useMatch, useNavigate } from "react-router-dom";
import { logout } from "../api/authApi";
import { getErrorMessage } from "../utils/errors";
import DeleteConversationDialog from "./DeleteConversationDialog";
import RenameConversationDialog from "./RenameConversationDialog";
import ThemeToggle from "./ThemeToggle";

const rowSx = {
    display: "flex",
    alignItems: "center",
    minHeight: 36,
    borderRadius: 2,
    color: "text.primary",
    "&:hover": { bgcolor: "action.hover" },
};

const conversationRowSx = {
    ...rowSx,
    "&:hover .conversation-menu-button, &:focus-within .conversation-menu-button, & .conversation-menu-button[aria-expanded='true']": {
        visibility: "visible",
    },
};

const ChatSidebar = ({ user, conversationList, onNewConversation, onConversationsChange, onNavigate }) => {
    const navigate = useNavigate();
    const activeConversationId = useMatch("/chat/:conversationId")?.params.conversationId;
    const [isCreating, setIsCreating] = useState(false);
    const [sidebarError, setSidebarError] = useState(null);
    const [menu, setMenu] = useState(null);
    const [dialog, setDialog] = useState(null);

    const handleNewConversation = async () => {
        setIsCreating(true);
        setSidebarError(null);
        try {
            await onNewConversation();
        } catch (error) {
            setSidebarError(getErrorMessage(error));
        } finally {
            setIsCreating(false);
        }
    };

    const handleLogout = async () => {
        try {
            await logout();
            navigate("/login", { replace: true });
        } catch (error) {
            setSidebarError(getErrorMessage(error));
        }
    };

    const openDialog = (type) => {
        setDialog({ type, conversation: menu.conversation });
        setMenu(null);
    };

    const applyRename = (renamedConversation) => {
        onConversationsChange(conversations => conversations.map(conversation => (
            conversation.id === renamedConversation.id ? { ...conversation, title: renamedConversation.title } : conversation
        )));
        setDialog(null);
    };

    const applyDelete = (deletedId) => {
        onConversationsChange(conversations => conversations.filter(conversation => conversation.id !== deletedId));
        setDialog(null);
        if (String(deletedId) === activeConversationId) {
            navigate("/chat", { replace: true });
        }
    };

    return (
        <Box component="nav" aria-label="Cuộc trò chuyện" sx={{ flexGrow: 1, minWidth: 0, display: "flex", flexDirection: "column", p: 1 }}>
            <Typography component={Link} to="/chat" onClick={onNavigate}
                sx={{ px: 1.5, py: 1.5, fontWeight: 600, fontSize: 18, color: "text.primary", textDecoration: "none" }}
            >
                RAG Chatbot
            </Typography>

            <Button startIcon={<FiEdit />} loading={isCreating} loadingPosition="start" onClick={handleNewConversation}
                sx={{ ...rowSx, justifyContent: "flex-start", px: 1.5, fontWeight: 400 }}
            >
                Cuộc trò chuyện mới
            </Button>

            <Typography variant="body2" color="text.secondary" sx={{ px: 1.5, pt: 3, pb: 1 }}>Gần đây</Typography>

            <Box sx={{ flexGrow: 1, minHeight: 0, overflowY: "auto" }}>
                {conversationList.isLoading && <CircularProgress size={20} sx={{ mx: 1.5 }} />}
                {conversationList.errorMessage && <Alert severity="error">{conversationList.errorMessage}</Alert>}
                {!conversationList.isLoading && !conversationList.errorMessage && conversationList.conversations.length === 0 && (
                    <Typography variant="body2" color="text.secondary" sx={{ px: 1.5 }}>Chưa có cuộc trò chuyện nào</Typography>
                )}
                {conversationList.conversations.map(conversation => {
                    const isActive = String(conversation.id) === activeConversationId;
                    return (
                        <Box key={conversation.id} sx={{ ...conversationRowSx, bgcolor: isActive ? "action.selected" : "transparent" }}>
                            <Typography component={Link} to={`/chat/${conversation.id}`} onClick={onNavigate} noWrap
                                aria-current={isActive ? "page" : undefined}
                                title={conversation.title}
                                sx={{ flexGrow: 1, minWidth: 0, px: 1.5, py: 1, fontSize: 14, color: "inherit", textDecoration: "none" }}
                            >
                                {conversation.title}
                            </Typography>
                            <IconButton size="small" className="conversation-menu-button"
                                aria-label={`Tùy chọn cho ${conversation.title}`}
                                aria-haspopup="menu"
                                aria-expanded={menu?.conversation.id === conversation.id}
                                onClick={(event) => setMenu({ anchorElement: event.currentTarget, conversation })}
                                sx={{ mr: 0.5, visibility: isActive ? "visible" : "hidden", "@media (hover: none)": { visibility: "visible" } }}
                            >
                                <FiMoreHorizontal size={16} />
                            </IconButton>
                        </Box>
                    );
                })}
            </Box>

            <Box sx={{ display: "flex", alignItems: "center", gap: 1, pt: 1, px: 0.5, borderTop: 1, borderColor: "divider" }}>
                <Avatar sx={{ width: 28, height: 28, fontSize: 13, bgcolor: "primary.main", color: "primary.contrastText" }}>
                    {user.email[0].toUpperCase()}
                </Avatar>
                <Typography variant="body2" noWrap title={user.email} sx={{ flexGrow: 1, minWidth: 0 }}>{user.email}</Typography>
                <ThemeToggle />
                <Tooltip title="Đăng xuất">
                    <IconButton aria-label="Đăng xuất" onClick={handleLogout}>
                        <FiLogOut size={18} />
                    </IconButton>
                </Tooltip>
            </Box>

            <Menu anchorEl={menu?.anchorElement} open={Boolean(menu)} onClose={() => setMenu(null)}>
                <MenuItem onClick={() => openDialog("rename")} sx={{ gap: 1.5 }}><FiEdit2 size={14} /> Đổi tên</MenuItem>
                <MenuItem onClick={() => openDialog("delete")} sx={{ gap: 1.5, color: "error.main" }}><FiTrash2 size={14} /> Xóa</MenuItem>
            </Menu>

            {dialog?.type === "rename" && (
                <RenameConversationDialog conversation={dialog.conversation} onClose={() => setDialog(null)} onRenamed={applyRename} />
            )}
            {dialog?.type === "delete" && (
                <DeleteConversationDialog conversation={dialog.conversation} onClose={() => setDialog(null)} onDeleted={applyDelete} />
            )}

            <Snackbar open={sidebarError !== null} autoHideDuration={5000} onClose={() => setSidebarError(null)}>
                <Alert severity="error" onClose={() => setSidebarError(null)}>{sidebarError}</Alert>
            </Snackbar>
        </Box>
    );
};

export default ChatSidebar;
