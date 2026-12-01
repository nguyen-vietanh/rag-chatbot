# RAG Chatbot

Chatbot hỏi đáp trên tài liệu của chính người dùng theo kỹ thuật RAG (Retrieval-Augmented Generation).
Người dùng tạo cuộc hội thoại, tải tài liệu (PDF, DOCX, Markdown, TXT) lên, rồi đặt câu hỏi.
Hệ thống tìm các đoạn văn bản liên quan trong tài liệu, đưa chúng cho LLM làm ngữ cảnh và trả về
câu trả lời kèm trích dẫn nguồn. Nếu tài liệu không chứa câu trả lời, chatbot sẽ nói là không trả lời được
thay vì tự bịa ra.

## Công nghệ sử dụng

### Frontend

- React(Javascript)
- MUI
- React Router DOM
- Axios
- React Markdown + remark-gfm để hiển thị câu trả lời dạng Markdown

### Backend

- Java
- Spring Boot
- Spring AI

### Database

- MySQL
- Redis Stack(vector store)
- Local file storage(Docker volume): lưu file tài liệu gốc

## Kiến trúc high-level

```mermaid
flowchart LR
    Browser[Trình duyệt<br/>React SPA]
    Nginx[Nginx<br/>HTTPS + static files]
    Backend[Spring Boot<br/>REST API]
    MySQL[(MySQL)]
    Redis[(Redis Stack<br/>Vector store + Streams)]
    Storage[(File storage)]
    OpenAI[OpenAI API<br/>Chat + Embedding]
    Mail[SMTP<br/>Mailpit]

    Browser -->|HTTPS| Nginx
    Nginx -->|/api| Backend
    Backend --> MySQL
    Backend --> Redis
    Backend --> Storage
    Backend --> OpenAI
    Backend --> Mail
```

- **Nginx** phục vụ frontend và chuyển các request `/api/*` tới backend.
- **Backend** là một ứng dụng Spring Boot duy nhất, chia theo tầng `controller` → `service` → `repository`.
- **Xử lý bất đồng bộ**: các thao tác chậm (gửi email xác thực, xử lý tài liệu mới tải lên, dọn dẹp file và vector
  khi xóa tài liệu/hội thoại) được phát thành Spring event. Sau khi transaction commit, event được đẩy vào
  Redis Stream; các listener đọc stream theo consumer group và thực hiện công việc. Nhờ vậy request của người dùng
  trả về ngay, và tác vụ chỉ chạy khi dữ liệu đã được lưu thành công.

### Luồng nạp tài liệu (ingestion)

1. Người dùng tải file lên → backend kiểm tra loại file, kích thước, trùng lặp; lưu file và metadata
   với trạng thái `PROCESSING`.
2. Listener của stream `document-ingestion` đọc file bằng Apache Tika.
3. Chuẩn hóa xuống dòng, chia nhỏ văn bản theo token (chunk 512 token, overlap 102 token).
4. Tạo embedding và lưu vào Redis vector store kèm metadata (id và tên tài liệu).
5. Cập nhật trạng thái tài liệu: `READY`, hoặc `PARSED_FAILED` / `CHUNK_FAILED` / `EMBED_FAILED` nếu lỗi.

### Luồng hỏi đáp (RAG)

1. Nạp 20 tin nhắn gần nhất của cuộc hội thoại làm lịch sử.
2. **Query rewriting**: LLM viết lại câu hỏi thành câu truy vấn độc lập (giải quyết các tham chiếu tới lịch sử),
   dùng thuật ngữ trang trọng như trong tài liệu.
3. **Retrieval**: tìm 20 chunk gần nhất trong vector store (ngưỡng similarity 0.7), chỉ trong các tài liệu
   người dùng đã chọn.
4. **Reranking**: LLM chấm lại độ liên quan và giữ 5 chunk tốt nhất.
5. **Generation**: đưa các chunk làm ngữ cảnh cho LLM sinh câu trả lời dạng Markdown, stream từng token về
   client qua Server-Sent Events.
6. Lưu câu hỏi, câu trả lời và các trích dẫn (tài liệu, số trang, đoạn văn bản) vào MySQL.

## Chức năng

- **Tài khoản**: đăng ký, xác thực email qua link, đăng nhập, đăng xuất, tự động làm mới phiên đăng nhập.
- **Cuộc hội thoại**: tạo mới, xem danh sách, đổi tên, xóa cuộc hội thoại, xóa toàn bộ tin nhắn.
- **Tài liệu**: tải lên tối đa 10 file mỗi lần (PDF, DOCX, MD, TXT; tối đa 20 MB/file, 200 MB/lần), xem danh sách
  và trạng thái xử lý, xóa từng tài liệu hoặc tất cả tài liệu của cuộc hội thoại.
- **Hỏi đáp**: chọn tài liệu muốn hỏi, nhận câu trả lời dạng stream, hiển thị Markdown, xem trích dẫn nguồn
  của từng câu trả lời.

## Ảnh minh họa

**Đăng nhập**

![Trang đăng nhập](images/login.png)

**Hỏi đáp trên tài liệu đã tải lên**: câu trả lời dạng Markdown kèm danh sách trích dẫn, bảng "Nguồn" bên phải
để thêm, chọn hoặc xóa tài liệu.

![Hỏi đáp và quản lý nguồn](images/chat-sources.png)

**Xem trích dẫn và từ chối khi tài liệu không có thông tin**: bấm vào một trích dẫn để xem đoạn văn bản gốc;
với câu hỏi nằm ngoài tài liệu, chatbot trả lời là không đủ thông tin thay vì tự bịa ra.

![Trích dẫn và câu trả lời khi thiếu thông tin](images/citation.png)

## Chạy ứng dụng giống production ở local

Toàn bộ ứng dụng chạy trong container phía sau nginx tại `https://localhost`.

Yêu cầu: Docker, [mkcert](https://github.com/FiloSottile/mkcert).

1. Tạo chứng chỉ tin cậy cho `localhost` (chỉ một lần):

   ```bash
   mkcert -install
   mkcert -cert-file certs/localhost.pem -key-file certs/localhost-key.pem localhost 127.0.0.1 ::1
   ```

2. Tạo file secrets và điền `LLM_API_KEY`, `JWT_SECRET`:

   ```bash
   cp rag_chatbot_backend/.env.example rag_chatbot_backend/.env
   ```

3. Build và khởi động:

   ```bash
   docker compose --profile app up --build
   ```

4. Mở `https://localhost`. Email xác thực được gửi tới Mailpit tại `http://localhost:8025`.

## Phát triển

`docker compose up` (không có profile) chỉ khởi động MySQL, Redis và Mailpit.
Chạy backend từ IDE và frontend bằng `npm run dev`.
