import Box from "@mui/material/Box";
import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";

const markdownSx = {
    overflowWrap: "anywhere",
    fontSize: 16,
    lineHeight: 1.75,
    "& > :first-of-type": { mt: 0 },
    "& > :last-child": { mb: 0 },
    "& p, & ul, & ol, & pre, & table": { my: 1.5 },
    "& h1, & h2, & h3, & h4": { mt: 3, mb: 1, lineHeight: 1.3, fontWeight: 600 },
    "& h1": { fontSize: "1.5rem" },
    "& h2": { fontSize: "1.25rem" },
    "& h3, & h4": { fontSize: "1.1rem" },
    "& ul, & ol": { pl: 3 },
    "& li + li": { mt: 0.5 },
    "& code": { fontFamily: "ui-monospace, SFMono-Regular, Menlo, Consolas, monospace", fontSize: "0.875em", bgcolor: "background.bubble", px: 0.5, py: 0.25, borderRadius: 1 },
    "& pre": { bgcolor: "background.bubble", p: 2, borderRadius: 3, overflowX: "auto" },
    "& pre code": { bgcolor: "transparent", p: 0 },
    "& table": { borderCollapse: "collapse", display: "block", overflowX: "auto" },
    "& th, & td": { borderBottom: 1, borderColor: "divider", px: 1.5, py: 1, textAlign: "left" },
    "& th": { fontWeight: 600 },
    "& blockquote": { m: 0, my: 1.5, pl: 2, borderLeft: 3, borderColor: "divider", color: "text.secondary" },
    "& hr": { border: 0, borderTop: 1, borderColor: "divider", my: 3 },
};

const MarkdownContent = ({ content, sx }) => (
    <Box sx={{ ...markdownSx, ...sx }}>
        <ReactMarkdown remarkPlugins={[remarkGfm]}>{content}</ReactMarkdown>
    </Box>
);

export default MarkdownContent;
