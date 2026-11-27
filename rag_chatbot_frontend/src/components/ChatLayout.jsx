import Box from "@mui/material/Box";
import Drawer from "@mui/material/Drawer";
import useMediaQuery from "@mui/material/useMediaQuery";
import { useEffect, useState } from "react";
import { Outlet, useNavigate } from "react-router-dom";
import { createConversation, getConversationList } from "../api/conversationApi";
import { getErrorMessage } from "../utils/errors";
import ChatSidebar from "./ChatSidebar";

const SIDEBAR_WIDTH = 260;

const ChatLayout = ({ user }) => {
    const navigate = useNavigate();
    const isDesktop = useMediaQuery(theme => theme.breakpoints.up("md"));
    const [conversationList, setConversationList] = useState({ conversations: [], isLoading: true, errorMessage: null });
    const [isMobileSidebarOpen, setIsMobileSidebarOpen] = useState(false);

    useEffect(() => {
        getConversationList()
            .then(responseBody => setConversationList({
                conversations: responseBody.data.conversations,
                isLoading: false,
                errorMessage: null,
            }))
            .catch(error => setConversationList({ conversations: [], isLoading: false, errorMessage: getErrorMessage(error) }));
    }, []);

    const changeConversations = (change) => {
        setConversationList(current => ({ ...current, conversations: change(current.conversations) }));
    };

    const closeMobileSidebar = () => setIsMobileSidebarOpen(false);

    const startNewConversation = async () => {
        const { data: createdConversation } = await createConversation();
        changeConversations(conversations => [createdConversation, ...conversations]);
        closeMobileSidebar();
        navigate(`/chat/${createdConversation.id}`);
    };

    const sidebar = (
        <ChatSidebar user={user} conversationList={conversationList}
            onNewConversation={startNewConversation}
            onConversationsChange={changeConversations}
            onNavigate={closeMobileSidebar}
        />
    );

    return (
        <Box sx={{ display: "flex", height: "100dvh" }}>
            {isDesktop ? (
                <Box sx={{ display: "flex", width: SIDEBAR_WIDTH, flexShrink: 0, bgcolor: "background.sidebar" }}>
                    {sidebar}
                </Box>
            ) : (
                <Drawer open={isMobileSidebarOpen} onClose={closeMobileSidebar}
                    slotProps={{ paper: { sx: { width: `min(${SIDEBAR_WIDTH}px, 85vw)`, bgcolor: "background.sidebar", backgroundImage: "none" } } }}
                >
                    {sidebar}
                </Drawer>
            )}
            <Box sx={{ flexGrow: 1, minWidth: 0, display: "flex", flexDirection: "column" }}>
                <Outlet context={{
                    conversations: conversationList.conversations,
                    startNewConversation,
                    openSidebar: () => setIsMobileSidebarOpen(true),
                }} />
            </Box>
        </Box>
    );
};

export default ChatLayout;
