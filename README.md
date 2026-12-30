# RAG Chatbot

Chatbot hỏi đáp về nội dung trong tài liệu do người dùng upload. Triển khai cơ chế RAG.

## Công nghệ sử dụng

### Frontend

- React(Javascript)
- MUI
- React Router DOM
- Axios
- React Markdown, remark-gfm: dùng để hiển thị câu trả lời dạng Github Flavored Mardown

### Backend

- Java
- Spring Boot
- Spring AI
- Spring Security, Spring OAuth2 Resource Server
- Spring Data JPA

### Database

- MySQL: lưu dữ liệu người dùng, metadata tài liệu, lịch sử hội thoại 
- Redis Stack: dùng làm vector database lưu vector của tài liệu đã được chunk để phục vụ bước retrieval trong RAG
- Local file storage: lưu file tài liệu gốc trên file system của backend server

### Other

- LLM: OpenAI API
- Docker
- Nginx

## Kiến trúc high-level

```mermaid
flowchart LR
    Browser["<b>Trình duyệt</b><br/>React SPA"]

    subgraph Compose["Docker Compose"]
        Nginx["<b>Nginx</b><br/>HTTPS + static files"]
        subgraph Server["Backend server"]
            direction TB
            Backend["<b>Spring Boot</b><br/>REST API + tác vụ nền"]
            Storage[("<b>Local file storage</b><br/>File tài liệu gốc")]
            Backend --> Storage
        end
        MySQL[("<b>MySQL</b><br/>Dữ liệu ứng dụng")]
        Redis[("<b>Redis Stack</b><br/>Vector store + Streams")]
        Mail["<b>Mailpit</b><br/>SMTP"]
    end

    OpenAI["<b>OpenAI API</b><br/>Chat + Embedding"]

    Browser -->|HTTPS| Nginx
    Nginx -->|/api| Server
    Server --> MySQL
    Server --> Redis
    Server --> Mail
    Server --> OpenAI

    classDef client fill:#dbeafe,stroke:#2563eb,color:#1e3a8a
    classDef app fill:#dcfce7,stroke:#16a34a,color:#14532d
    classDef data fill:#ffedd5,stroke:#ea580c,color:#7c2d12
    classDef external fill:#f3e8ff,stroke:#9333ea,color:#581c87
    class Browser client
    class Nginx,Backend app
    class MySQL,Redis,Storage data
    class Mail,OpenAI external
    style Compose fill:transparent,stroke:#94a3b8,stroke-dasharray:5 5
    style Server fill:transparent,stroke:#16a34a
```

- **Nginx**: Reverse proxy, xử lý HTTPS, phục vụ static build của frontend và chuyển các request `/api/*` tới backend.
- **Xử lý bất đồng bộ**: các thao tác chậm (gửi email xác thực, xử lý tài liệu mới tải lên, dọn dẹp file và vector
  khi xóa tài liệu/hội thoại) được phát thành Spring event. Sau khi transaction commit, event được đẩy vào
  Redis Stream; các listener đọc stream theo consumer group và thực hiện công việc. Nhờ vậy request của người dùng
  trả về ngay, và tác vụ chỉ chạy khi dữ liệu đã được lưu thành công.

### Luồng nạp tài liệu (ingestion)

1. Người dùng tải file lên → backend kiểm tra loại file, kích thước, trùng lặp; lưu file và metadata
   với trạng thái `PROCESSING`.
2. Listener của stream `document-ingestion` đọc file bằng Apache Tika.
3. Chuẩn hóa xuống dòng, chia nhỏ văn bản theo chiến lược recursive chunking, có overlap.
4. Tạo embedding và lưu vào vector database kèm metadata.
5. Cập nhật trạng thái tài liệu: `READY`, hoặc `PARSED_FAILED` / `CHUNK_FAILED` / `EMBED_FAILED` nếu lỗi.

### Luồng hỏi đáp (RAG)

1. Nạp 20 tin nhắn gần nhất của cuộc hội thoại làm lịch sử.
2. **Query rewriting**: dùng LLM viết lại câu hỏi dựa trên lịch sử hội thoại.
3. **Retrieval**: tìm 20 chunk gần nhất trong vector store, chỉ trong các tài liệu
   người dùng đã chọn.
4. **Reranking**: LLM chấm lại độ liên quan và giữ 5 chunk tốt nhất.
5. **Generation**: đưa các chunk làm ngữ cảnh cho LLM sinh câu trả lời dạng Markdown, stream từng token về.
   client qua Server-Sent Events.
6. Lưu câu hỏi, câu trả lời và các trích dẫn vào MySQL.

## Chức năng

- **Tài khoản**: đăng ký, xác thực email qua link, đăng nhập, đăng xuất, tự động làm mới phiên đăng nhập.
- **Cuộc hội thoại**: tạo mới, xem danh sách, đổi tên, xóa cuộc hội thoại, xóa toàn bộ tin nhắn.
- **Tài liệu**: upload, xem danh sách.
  và trạng thái xử lý, xóa từng tài liệu hoặc tất cả tài liệu của cuộc hội thoại.
- **Hỏi đáp**: chọn tài liệu muốn hỏi, nhận câu trả lời dạng stream, hiển thị Markdown, xem trích dẫn nguồn
  của từng câu trả lời.

## Ảnh minh họa

**Hỏi đáp trên tài liệu đã tải lên**: câu trả lời dạng Markdown kèm danh sách trích dẫn

![Hỏi đáp và quản lý nguồn](images/chat-sources.png)

**Xem trích dẫn và từ chối khi tài liệu không có thông tin**: bấm vào một trích dẫn để xem đoạn văn bản gốc;
với câu hỏi nằm ngoài tài liệu, chatbot trả lời là không đủ thông tin.

![Trích dẫn và câu trả lời khi thiếu thông tin](images/citation.png)

## Đóng gói và chạy hệ thống tại local với Docker

### Windows 11

Toàn bộ ứng dụng chạy trong container phía sau nginx tại `https://localhost`. Các lệnh dưới đây chạy trong PowerShell.

#### Bước 1: Cài công cụ

```powershell
winget install -e --id Git.Git
winget install -e --id Docker.DockerDesktop
winget install -e --id FiloSottile.mkcert
```

Khởi động lại máy nếu được yêu cầu, mở Docker Desktop và đợi đến khi Docker chạy xong. Sau đó mở một cửa sổ
PowerShell mới để nhận các lệnh vừa cài.

#### Bước 2: Tải mã nguồn

```powershell
git clone https://github.com/nguyen-vietanh/rag-chatbot.git
cd rag-chatbot
```

Các bước sau đều chạy tại thư mục `rag-chatbot` này.

#### Bước 3: Tạo chứng chỉ HTTPS cho `localhost`

```powershell
mkdir certs
mkcert -install
mkcert -cert-file certs/localhost.pem -key-file certs/localhost-key.pem localhost 127.0.0.1 ::1
```

Bấm **Yes** nếu Windows hỏi có cài chứng chỉ không. Trong thư mục `certs` phải có 2 file `localhost.pem` và
`localhost-key.pem`.

#### Bước 4: Tạo file `.env`

```powershell
cp rag_chatbot_backend/.env.example rag_chatbot_backend/.env
```

#### Bước 5: Tạo `JWT_SECRET`

`JWT_SECRET` là khóa ký token đăng nhập, gồm 32 byte ngẫu nhiên mã hóa Base64:

```powershell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

Sao chép chuỗi được in ra để dùng ở bước 6.

#### Bước 6: Điền file `.env`

```powershell
notepad rag_chatbot_backend/.env
```

Điền 2 giá trị rồi lưu lại, không thêm dấu cách quanh dấu `=`:

```properties
LLM_API_KEY=<API key tạo tại https://platform.openai.com/api-keys>
JWT_SECRET=<chuỗi vừa tạo ở bước 5>
```

#### Bước 7: Build và khởi động

Đảm bảo các cổng 80, 443, 3306, 6379, 1025 và 8025 chưa bị ứng dụng khác sử dụng, rồi chạy:

```powershell
docker compose --profile app up --build -d
```

Lần đầu sẽ lâu hơn vì phải tải image và thư viện.

#### Bước 8: Kiểm tra

```powershell
docker compose --profile app ps
docker compose --profile app logs -f backend
```

Cả 5 service `mysql`, `redis`, `mailpit`, `backend`, `nginx` phải đang chạy. Khi log backend có dòng
`Started RagChatbotBackendApplication` là ứng dụng đã sẵn sàng. Nhấn `Ctrl + C` để thoát xem log.

#### Bước 9: Sử dụng

1. Mở `https://localhost` và đăng ký tài khoản.
2. Mở Mailpit tại `http://localhost:8025`, bấm vào link trong email xác thực.
3. Đăng nhập, tạo cuộc trò chuyện, thêm tài liệu và đặt câu hỏi.

#### Bước 10: Dừng ứng dụng

```powershell
docker compose --profile app down
```

Dữ liệu vẫn được giữ lại cho lần chạy sau. Để xóa toàn bộ dữ liệu (tài khoản, hội thoại, tài liệu), thêm `-v`
vào cuối lệnh trên.

