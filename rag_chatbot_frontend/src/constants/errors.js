export const VALIDATION_ERROR = "VALIDATION_ERROR";
export const AUTHENTICATION_ERROR = "AUTHENTICATION_ERROR";
export const CONVERSATION_NOT_FOUND = "CONVERSATION_NOT_FOUND";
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
    TITLE_LENGTH_LIMIT_EXCEEDED: "Tiêu đề hội thoại không được dài quá 100 ký tự",

    BLANK_PROMPT: "Câu hỏi không được để trống",
    PROMPT_LENGTH_LIMIT_EXCEEDED: "Câu hỏi không được dài quá 4000 ký tự",
    EMPTY_DOCUMENT_SELECTION: "Vui lòng chọn ít nhất một nguồn",
    INVALID_DOCUMENT_SELECTION: "Nguồn đã chọn chưa sẵn sàng hoặc không thuộc cuộc trò chuyện này",

    MISSING_REQUIRED_REQUEST_PART: "Vui lòng chọn ít nhất một tệp",
    PER_UPLOAD_LIMIT_EXCEED: "Số tệp tải lên mỗi lần vượt quá giới hạn cho phép",
    TOTAL_SIZE_LIMIT_EXCEED: "Tổng dung lượng các tệp vượt quá giới hạn cho phép",
    MAX_UPLOAD_SIZE_EXCEEDED: "Dung lượng tải lên vượt quá giới hạn cho phép",
    MULTIPART_REQUEST_PARSED_FAILED: "Không đọc được dữ liệu tải lên, vui lòng thử lại",
    BLANK_FILENAME: "Không được tải lên tệp không có tên",
    EMPTY_FILE_SUBMITTED: "Không được tải lên tệp rỗng",
    FILE_SIZE_LIMIT_EXCEED: "Tệp vượt quá dung lượng cho phép",
    BLANK_FILE_EXTENSION: "Không được tải lên tệp không có phần mở rộng",
    UNSUPPORTED_MIME_TYPE: "Định dạng tệp không được hỗ trợ",
    INVALID_FILE_EXTENSION: "Phần mở rộng không khớp với nội dung tệp",
    DUPLICATE_DOCUMENT_SUBMITTED: "Các tệp sau có nội dung trùng nhau",
    DUPLICATE_DOCUMENT_UPLOADED: "Tài liệu đã được tải lên trước đó",

    DOCUMENT_NOT_FOUND: "Không tìm thấy nguồn",
    DOCUMENT_STILL_PROCESSING: "Nguồn đang được xử lý, vui lòng đợi xử lý xong rồi thử lại",

    CHAT_STREAM_FAILED: "Không nhận được câu trả lời đầy đủ, vui lòng thử lại"
};
