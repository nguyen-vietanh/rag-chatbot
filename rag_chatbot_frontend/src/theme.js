import { createTheme } from "@mui/material/styles";

const theme = createTheme({
    cssVariables: { colorSchemeSelector: "data-color-scheme" },
    colorSchemes: {
        light: {
            palette: {
                primary: { main: "#0D0D0D", contrastText: "#FFFFFF" },
                text: { primary: "#0D0D0D", secondary: "#5D5D5D" },
                background: {
                    default: "#FFFFFF",
                    paper: "#FFFFFF",
                    sidebar: "#F9F9F9",
                    bubble: "#F4F4F4",
                    composer: "#FFFFFF",
                },
                divider: "#E5E5E5",
            },
        },
        dark: {
            palette: {
                primary: { main: "#ECECEC", contrastText: "#0D0D0D" },
                text: { primary: "#ECECEC", secondary: "#B4B4B4" },
                background: {
                    default: "#212121",
                    paper: "#2A2A2A",
                    sidebar: "#181818",
                    bubble: "#303030",
                    composer: "#303030",
                },
                divider: "#383838",
            },
        },
    },
    shape: { borderRadius: 8 },
    shadows: Array(25).fill("none"),
    typography: {
        fontFamily: '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif',
        button: { textTransform: "none", fontWeight: 500 },
    },
    components: {
        MuiButton: {
            defaultProps: { disableElevation: true },
            styleOverrides: { root: { borderRadius: 9999 } },
        },
        MuiOutlinedInput: { styleOverrides: { root: { borderRadius: 12 } } },
        MuiDialog: { styleOverrides: { paper: { borderRadius: 16 } } },
        MuiMenu: { styleOverrides: { paper: { borderRadius: 12 } } },
        MuiFormHelperText: { styleOverrides: { root: { whiteSpace: "pre-line" } } },
    },
});

export default theme;
