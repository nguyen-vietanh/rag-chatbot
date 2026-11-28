import Alert from "@mui/material/Alert";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import CircularProgress from "@mui/material/CircularProgress";
import Drawer from "@mui/material/Drawer";
import IconButton from "@mui/material/IconButton";
import Tooltip from "@mui/material/Tooltip";
import Typography from "@mui/material/Typography";
import useMediaQuery from "@mui/material/useMediaQuery";
import { HttpStatusCode } from "axios";
import { useEffect, useState } from "react";
import { FiFileText, FiTrash2 } from "react-icons/fi";
import { useNavigate, useOutletContext, useParams } from "react-router-dom";
import { deleteChatHistory, getConversationChatHistory, streamChat } from "../api/conversationApi";
import { getConversationDocuments } from "../api/documentApi";
import ChatComposer from "../components/ChatComposer";
import ChatHeader from "../components/ChatHeader";
import ChatMessage from "../components/ChatMessage";
import CitationPanel from "../components/CitationPanel";
import ConfirmDeleteDialog from "../components/ConfirmDeleteDialog";
import SourcePanel from "../components/SourcePanel";
import { CONVERSATION_NOT_FOUND } from "../constants/errors";
import { getErrorMessage, getFieldErrorText } from "../utils/errors";

const EMPTY_SOURCES = { documents: [], selectedIds: [] };
const READING_WIDTH = 768;
const SIDE_PANEL_WIDTH = 360;
const POLLING_INTERVAL_IN_MS = 3000;
const INVALID_CONVERSATION_STATUSES = [HttpStatusCode.BadRequest, HttpStatusCode.NotFound];

const readingColumnSx = { width: "100%", maxWidth: READING_WIDTH, mx: "auto", px: { xs: 2, sm: 3 } };

const thinkingDotSx = {
    width: 12,
    height: 12,
    borderRadius: "50%",
    bgcolor: "text.primary",
    animation: "thinking-pulse 1.2s ease-in-out infinite",
    "@keyframes thinking-pulse": { "0%, 100%": { transform: "scale(0.7)", opacity: 0.5 }, "50%": { transform: "scale(1)", opacity: 1 } },
    "@media (prefers-reduced-motion: reduce)": { animation: "none" },
};

const mergeLoadedDocuments = (currentSources, loadedDocuments) => {
    const previouslyReadyIds = currentSources.documents
        .filter(document => document.status === "READY")
        .map(document => document.id);
    const newlyReadyIds = loadedDocuments
        .filter(document => document.status === "READY" && !previouslyReadyIds.includes(document.id))
        .map(document => document.id);
    return { documents: loadedDocuments, selectedIds: [...currentSources.selectedIds, ...newlyReadyIds] };
};

const removeDeletedDocuments = (currentSources, deletedIds) => ({
    documents: currentSources.documents.filter(document => !deletedIds.includes(document.id)),
    selectedIds: currentSources.selectedIds.filter(id => !deletedIds.includes(id)),
});

const ConversationPage = () => {
    const navigate = useNavigate();
    const { conversationId } = useParams();
    const { conversations } = useOutletContext();
    const [conversation, setConversation] = useState(null);
    const [messages, setMessages] = useState([]);
    const [sources, setSources] = useState(EMPTY_SOURCES);
    const [draft, setDraft] = useState("");
    const [promptError, setPromptError] = useState(null);
    const [isSending, setIsSending] = useState(false);
    const [streamingAnswer, setStreamingAnswer] = useState("");
    const [loadError, setLoadError] = useState(null);
    const [loadAttempt, setLoadAttempt] = useState(0);
    const [viewedCitation, setViewedCitation] = useState(null);
    const [isSourcesOpen, setIsSourcesOpen] = useState(false);
    const [isClearHistoryDialogOpen, setIsClearHistoryDialogOpen] = useState(false);
    const hasRoomForSideColumn = useMediaQuery(theme => theme.breakpoints.up("lg"));

    const hasProcessingDocument = sources.documents.some(document => document.status === "PROCESSING");
    const hasReadyDocument = sources.documents.some(document => document.status === "READY");
    const isEmptyConversation = messages.length === 0 && !isSending;
    const title = conversations.find(item => String(item.id) === conversationId)?.title ?? conversation?.title ?? "Trò chuyện";

    const applyLoadedDocuments = (loadedDocuments) => {
        setPromptError(null);
        setSources(currentSources => mergeLoadedDocuments(currentSources, loadedDocuments));
    };

    const applyDeletedDocuments = (deletedIds) => {
        setPromptError(null);
        setSources(currentSources => removeDeletedDocuments(currentSources, deletedIds));
    };

    const clearChatHistory = async () => {
        await deleteChatHistory(conversationId);
        setMessages([]);
        setViewedCitation(null);
        setIsClearHistoryDialogOpen(false);
    };

    const changeSelectedDocuments = (selectedIds) => {
        setPromptError(null);
        setSources(currentSources => ({ ...currentSources, selectedIds }));
    };

    useEffect(() => {
        const loadConversation = async () => {
            try {
                const [conversationBody, documentsBody] = await Promise.all([
                    getConversationChatHistory(conversationId),
                    getConversationDocuments(conversationId),
                ]);
                setConversation(conversationBody.data);
                setMessages(conversationBody.data.messages);
                setSources(currentSources => mergeLoadedDocuments(currentSources, documentsBody.data.documents));
            } catch (error) {
                if (INVALID_CONVERSATION_STATUSES.includes(error.response?.status)) {
                    navigate("/chat", { replace: true });
                    return;
                }
                setLoadError(getErrorMessage(error));
            }
        };
        loadConversation();
    }, [conversationId, loadAttempt, navigate]);

    useEffect(() => {
        if (!hasProcessingDocument) {
            return undefined;
        }
        const intervalId = setInterval(() => {
            getConversationDocuments(conversationId)
                .then(responseBody => setSources(currentSources => mergeLoadedDocuments(currentSources, responseBody.data.documents)))
                .catch(() => {});
        }, POLLING_INTERVAL_IN_MS);
        return () => clearInterval(intervalId);
    }, [conversationId, hasProcessingDocument]);

    const retryLoad = () => {
        setLoadError(null);
        setLoadAttempt(attempt => attempt + 1);
    };

    const sendPrompt = async () => {
        if (isSending) {
            return;
        }

        const prompt = draft;
        const pendingMessage = { id: crypto.randomUUID(), type: "USER", content: prompt, citations: [] };
        const withoutPendingMessage = (currentMessages) => currentMessages.filter(message => message.id !== pendingMessage.id);

        setMessages(currentMessages => [...currentMessages, pendingMessage]);
        setDraft("");
        setPromptError(null);
        setIsSending(true);

        try {
            const chatResult = await streamChat(conversationId, prompt, sources.selectedIds,
                token => setStreamingAnswer(currentAnswer => currentAnswer + token));
            setMessages(currentMessages => [...withoutPendingMessage(currentMessages), chatResult.userMessage, chatResult.assistantMessage]);
        } catch (error) {
            if (error.response?.data?.code === CONVERSATION_NOT_FOUND) {
                navigate("/chat", { replace: true });
                return;
            }
            setMessages(withoutPendingMessage);
            setDraft(prompt);
            setPromptError(getFieldErrorText(error, ["prompt", "documentIds"]));
        } finally {
            setStreamingAnswer("");
            setIsSending(false);
        }
    };

    const toggleCitation = (citation, label) => {
        setViewedCitation(current => (
            current?.id === citation.id ? null : { id: citation.id, label, content: citation.content }
        ));
    };

    const openSources = () => {
        setViewedCitation(null);
        setIsSourcesOpen(true);
    };

    const closeSidePanel = () => {
        if (viewedCitation) {
            setViewedCitation(null);
            return;
        }
        setIsSourcesOpen(false);
    };

    const sourcePanel = isSourcesOpen && (
        <SourcePanel conversationId={conversationId} sources={sources}
            onDocumentsLoaded={applyLoadedDocuments}
            onDocumentsDeleted={applyDeletedDocuments}
            onSelectionChange={changeSelectedDocuments}
            onClose={() => setIsSourcesOpen(false)}
        />
    );
    const sidePanel = viewedCitation
        ? <CitationPanel citation={viewedCitation} onClose={() => setViewedCitation(null)} />
        : sourcePanel;

    return (
        <Box sx={{ display: "flex", height: "100%" }}>
            <Box sx={{ flexGrow: 1, minWidth: 0, display: "flex", flexDirection: "column" }}>
                <ChatHeader title={title}>
                    {messages.length > 0 && (
                        <Tooltip title="Xóa lịch sử trò chuyện">
                            <span>
                                <IconButton aria-label="Xóa lịch sử trò chuyện" disabled={isSending}
                                    onClick={() => setIsClearHistoryDialogOpen(true)}
                                    sx={{ color: "text.secondary" }}
                                >
                                    <FiTrash2 size={18} />
                                </IconButton>
                            </span>
                        </Tooltip>
                    )}
                    <Button color="inherit" startIcon={<FiFileText />} onClick={isSourcesOpen ? () => setIsSourcesOpen(false) : openSources}
                        aria-pressed={isSourcesOpen}
                        sx={{ flexShrink: 0, color: "text.secondary", "&:hover": { bgcolor: "action.hover" } }}
                    >
                        {sources.selectedIds.length} nguồn
                    </Button>
                </ChatHeader>

                {loadError && (
                    <Alert severity="error" sx={{ m: 2 }}
                        action={<Button color="inherit" size="small" onClick={retryLoad}>Thử lại</Button>}
                    >
                        {loadError}
                    </Alert>
                )}

                {!conversation && !loadError && (
                    <Box sx={{ flexGrow: 1, display: "flex", justifyContent: "center", alignItems: "center" }}>
                        <CircularProgress />
                    </Box>
                )}

                {conversation && (
                    <Box component="main" sx={{ flexGrow: 1, minHeight: 0, display: "flex", flexDirection: "column" }}>
                        <Box sx={{ flexGrow: 1, minHeight: 0, overflowY: "auto", display: "flex", flexDirection: "column-reverse" }}>
                            <Box sx={{ ...readingColumnSx, flexGrow: 1, py: 3, display: "flex", flexDirection: "column", gap: 4 }}>
                                {isEmptyConversation && (
                                    <Box sx={{ mt: "auto", textAlign: "center" }}>
                                        <Typography component="h2" sx={{ fontSize: { xs: 24, sm: 28 }, fontWeight: 500 }}>
                                            Bạn muốn biết gì từ tài liệu?
                                        </Typography>
                                        {!hasReadyDocument && (
                                            <Typography color="text.secondary" sx={{ mt: 1 }}>
                                                Bấm + để thêm nguồn PDF, DOCX, MD hoặc TXT.
                                            </Typography>
                                        )}
                                    </Box>
                                )}
                                {messages.map(message => (
                                    <ChatMessage key={message.id} message={message}
                                        viewedCitationId={viewedCitation?.id}
                                        onCitationClick={toggleCitation}
                                    />
                                ))}
                                {isSending && streamingAnswer && (
                                    <ChatMessage message={{ id: "streaming", type: "ASSISTANT", content: streamingAnswer, citations: [] }}
                                        viewedCitationId={viewedCitation?.id}
                                        onCitationClick={toggleCitation}
                                    />
                                )}
                                {isSending && !streamingAnswer && (
                                    <Box role="status" sx={{ display: "flex", alignItems: "center", gap: 1.5, color: "text.secondary" }}>
                                        <Box sx={thinkingDotSx} />
                                        <Typography variant="body2">Đang tìm câu trả lời...</Typography>
                                    </Box>
                                )}
                            </Box>
                        </Box>
                        <Box sx={{ ...readingColumnSx, pb: 1.5 }}>
                            <ChatComposer draft={draft} onDraftChange={setDraft} onSend={sendPrompt}
                                isSending={isSending}
                                errorMessage={promptError}
                                onAddSources={openSources}
                            />
                        </Box>
                        <Box sx={{ flexGrow: isEmptyConversation ? 1 : 0 }} />
                    </Box>
                )}
            </Box>

            {hasRoomForSideColumn && sidePanel && (
                <Box sx={{ display: "flex", width: SIDE_PANEL_WIDTH, flexShrink: 0, bgcolor: "background.sidebar", borderLeft: 1, borderColor: "divider" }}>
                    {sidePanel}
                </Box>
            )}
            {!hasRoomForSideColumn && (
                <Drawer anchor="right" open={Boolean(sidePanel)} onClose={closeSidePanel}
                    slotProps={{ paper: { sx: { width: `min(${SIDE_PANEL_WIDTH}px, 90vw)`, bgcolor: "background.sidebar", backgroundImage: "none" } } }}
                >
                    {sidePanel}
                </Drawer>
            )}

            {isClearHistoryDialogOpen && (
                <ConfirmDeleteDialog title="Xóa lịch sử trò chuyện?"
                    description="Toàn bộ tin nhắn và trích dẫn sẽ bị xóa vĩnh viễn. Các nguồn vẫn được giữ lại."
                    onConfirm={clearChatHistory}
                    onClose={() => setIsClearHistoryDialogOpen(false)}
                />
            )}
        </Box>
    );
};

export default ConversationPage;
