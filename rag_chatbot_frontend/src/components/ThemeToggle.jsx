import IconButton from "@mui/material/IconButton";
import { useColorScheme } from "@mui/material/styles";
import Tooltip from "@mui/material/Tooltip";
import { FiMoon, FiSun } from "react-icons/fi";

const ThemeToggle = () => {
    const { mode, systemMode, setMode } = useColorScheme();
    const isDark = (systemMode ?? mode) === "dark";
    const label = isDark ? "Chuyển sang giao diện sáng" : "Chuyển sang giao diện tối";

    return (
        <Tooltip title={label} placement="right">
            <IconButton aria-label={label} onClick={() => setMode(isDark ? "light" : "dark")} sx={{ borderRadius: 2 }}>
                {isDark ? <FiSun /> : <FiMoon />}
            </IconButton>
        </Tooltip>
    );
};

export default ThemeToggle;
