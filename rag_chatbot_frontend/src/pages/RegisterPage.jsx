import Alert from "@mui/material/Alert";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Link from "@mui/material/Link";
import TextField from "@mui/material/TextField";
import Typography from "@mui/material/Typography";
import { useState } from "react";
import { Link as RouterLink } from "react-router-dom";
import { register } from "../api/registerApi";
import { errorMessages, VALIDATION_ERROR } from "../constants/errors";
import { getErrorMessage, groupFieldErrorCodes } from "../utils/errors";

const RegisterPage = () => {
    const [form, setForm] = useState({ email: "", password: "" });
    const [fieldErrors, setFieldErrors] = useState({});
    const [formError, setFormError] = useState(null);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [isRegistered, setIsRegistered] = useState(false);

    const handleFieldChange = (event) => {
        setForm({ ...form, [event.target.name]: event.target.value });
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        setIsSubmitting(true);
        setFieldErrors({});
        setFormError(null);
        try {
            await register(form.email, form.password);
            setIsRegistered(true);
        } catch (error) {
            const errorBody = error.response?.data;
            if (errorBody?.code === VALIDATION_ERROR) {
                setFieldErrors(groupFieldErrorCodes(errorBody.detail));
            } else {
                setFormError(getErrorMessage(error));
            }
        } finally {
            setIsSubmitting(false);
        }
    };

    const getFieldErrorText = (field) => fieldErrors[field]?.map(code => errorMessages[code]).join("\n");

    return (
        <Box sx={{ minHeight: "100dvh", display: "flex", justifyContent: "center", alignItems: "center", px: 2, py: 4 }}>
            <Box component="form" noValidate onSubmit={handleSubmit}
                sx={{ width: "100%", maxWidth: 400, display: "flex", flexDirection: "column", gap: 2 }}
            >
                <Box sx={{ mb: 1 }}>
                    <Typography component="h1" variant="h5" sx={{ fontWeight: 700 }}>Tạo tài khoản</Typography>
                    <Typography color="text.secondary">Tải tài liệu lên và đặt câu hỏi về chúng</Typography>
                </Box>
                {isRegistered ? (
                    <Alert severity="success">
                        Đăng ký thành công. Email xác thực đã được gửi tới <strong>{form.email}</strong>.
                        Vui lòng kiểm tra hộp thư để kích hoạt tài khoản.
                    </Alert>
                ) : (
                    <>
                        {formError && <Alert severity="error">{formError}</Alert>}
                        <TextField label="Email" name="email" type="email" autoComplete="email" fullWidth
                            value={form.email}
                            onChange={handleFieldChange}
                            disabled={isSubmitting}
                            error={Boolean(fieldErrors.email)}
                            helperText={getFieldErrorText("email")}
                        />
                        <TextField label="Mật khẩu" name="password" type="password" autoComplete="new-password" fullWidth
                            value={form.password}
                            onChange={handleFieldChange}
                            disabled={isSubmitting}
                            error={Boolean(fieldErrors.password)}
                            helperText={getFieldErrorText("password")}
                        />
                        <Button type="submit" variant="contained" size="large" fullWidth loading={isSubmitting}>
                            Đăng ký
                        </Button>
                    </>
                )}
                <Typography variant="body2" color="text.secondary" align="center">
                    Đã có tài khoản? <Link component={RouterLink} to="/login">Đăng nhập</Link>
                </Typography>
            </Box>
        </Box>
    );
};

export default RegisterPage;
