export const VALIDATION_ERROR = "VALIDATION_ERROR";
export const AUTHENTICATION_ERROR = "AUTHENTICATION_ERROR";
export const REFRESH_TOKEN_ALREADY_REVOKED = "REFRESH_TOKEN_ALREADY_REVOKED";

export const UNEXPECTED_ERROR_MESSAGE = "Đã có lỗi xảy ra, vui lòng thử lại";

export const errorMessages = {
    BLANK_EMAIL: "Email không được trống",
    INVALID_EMAIL_FORMAT: "Email không đúng định dạng",
    EMAIL_MAXLEN_EXCEEDED: "Email không được dài quá 255 ký tự",
    EMAIL_ALREADY_REGISTERED: "Email đã được đăng ký",
    BLANK_PASSWORD: "Mật khẩu không được trống",

    INVALID_PASSWORD_MINLEN: "Mật khẩu phải có ít nhất 12 ký tự",
    COMPROMISED_PASSWORD: "Mật khẩu này đã bị lộ trong các vụ rò rỉ dữ liệu, vui lòng chọn mật khẩu khác",

    EMAIL_NOT_VERIFIED: "Email chưa được xác thực, vui lòng kiểm tra hộp thư để kích hoạt tài khoản",
    AUTHENTICATION_ERROR: "Email hoặc mật khẩu không đúng",

    BLANK_EMAIL_VERIFICATION_TOKEN: "Token xác minh email không được trống",
    EMAIL_VERIFICATION_TOKEN_NOT_FOUND: "Không tìm thấy token xác minh email",
    EMAIL_VERIFICATION_TOKEN_EXPIRED: "Token xác minh email đã hết hạn",

    BLANK_TITLE: "Tiêu đề hội thoại không được để trống",
    TITLE_LENGTH_LIMIT_EXCEEDED: "Tiêu đề hội thoại không được dài quá 100 ký tự"
};
