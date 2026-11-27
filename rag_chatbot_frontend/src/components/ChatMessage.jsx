import Box from "@mui/material/Box";
import Chip from "@mui/material/Chip";
import MarkdownContent from "./MarkdownContent";

const userBubbleSx = {
    alignSelf: "flex-end",
    maxWidth: "70%",
    px: 2.5,
    py: 1.25,
    bgcolor: "background.bubble",
    borderRadius: "18px",
    whiteSpace: "pre-wrap",
    overflowWrap: "anywhere",
    lineHeight: 1.6,
};

const ChatMessage = ({ message, viewedCitationId, onCitationClick }) => {
    if (message.type === "USER") {
        return <Box sx={userBubbleSx}>{message.content}</Box>;
    }

    return (
        <Box>
            <MarkdownContent content={message.content} />
            {message.citations.length > 0 && (
                <Box sx={{ display: "flex", flexWrap: "wrap", gap: 0.75, mt: 2 }}>
                    {message.citations.map((citation, index) => {
                        const label = `${index + 1}. ${citation.document}`;
                        const isViewed = viewedCitationId === citation.id;
                        return (
                            <Chip key={citation.id} size="small" label={label}
                                aria-pressed={isViewed}
                                onClick={() => onCitationClick(citation, label)}
                                sx={{
                                    maxWidth: 240,
                                    bgcolor: isViewed ? "text.primary" : "background.bubble",
                                    color: isViewed ? "background.default" : "text.secondary",
                                    "&:hover": { bgcolor: isViewed ? "text.secondary" : "action.selected" },
                                }}
                            />
                        );
                    })}
                </Box>
            )}
        </Box>
    );
};

export default ChatMessage;
