import Box from "@mui/material/Box";
import { Outlet } from "react-router-dom";
import ThemeToggle from "./ThemeToggle";

const PublicLayout = () => (
    <>
        <Box sx={{ position: "fixed", top: 8, right: 8 }}>
            <ThemeToggle />
        </Box>
        <Outlet />
    </>
);

export default PublicLayout;
