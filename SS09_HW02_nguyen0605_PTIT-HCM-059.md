# Báo cáo bài tập: Chiến Lược Chunking Tối Ưu Cho Tài Liệu CRM

## Phần 1: Tóm tắt yêu cầu
Bài tập yêu cầu nghiên cứu, thiết kế và cài đặt hệ thống chunking tối ưu cho 2 loại tài liệu CRM:
- **Loại A (Quy trình hoàn tiền):** Cấu trúc danh sách các bước chặt chẽ (Bước 1, Bước 2,...).
- **Loại B (Quy chế khách hàng thân thiết):** Cấu trúc bài viết dài phân cấp bằng các đề mục lớn (# Chương I, ## Điều 1,...).

Yêu cầu thực hiện:
1. Phân tích so sánh ưu/nhược điểm giữa **Token-based Chunking** và **Header-based Chunking** trên 2 loại tài liệu.
2. Phát triển Spring Boot configuration class định nghĩa hai bean `TextSplitter` đại diện cho 2 chiến lược trên.
3. Phân tích cơ chế bảo vệ ngữ cảnh (Context preservation) bằng các tham số cấu hình như `minChunkSizeChars` và overlap.
4. Đóng gói mã nguồn và kiểm chứng log console khi đăng ký các bean.

---

## Phần 2: Giả lập cuộc trò chuyện thực tế với AI
**Prompt từ User:**
> "Tôi đang thiết kế một ứng dụng Spring Boot sử dụng Spring AI để xử lý tài liệu CRM. Tôi cần cấu hình 2 loại TextSplitter khác nhau: một là Token-based Chunking dành cho tài liệu mô tả quy trình từng bước, hai là Header-based Chunking dành cho các chương mục điều khoản Markdown. Bạn hãy cung cấp thiết kế so sánh 2 chiến lược này và viết mã cấu hình Spring Java chứa cả 2 beans này sao cho giữ được ngữ cảnh tốt nhất."

**Tóm tắt phản hồi của AI:**
- Cung cấp cấu trúc so sánh cụ thể cho 2 loại tài liệu A và B.
- Giải thích tầm quan trọng của việc giữ ngữ cảnh thông qua kích thước overlap và minChunkSizeChars.
- Cung cấp mã nguồn Java Class cấu hình `TextSplitterConfig` sử dụng `TokenTextSplitter` của Spring AI và xây dựng lớp tùy chỉnh `HeaderBasedTextSplitter` để xử lý phân cấp markdown.

---

## Phần 3: So sánh chi tiết ưu và nhược điểm

| Chiến lược | Tài liệu Loại A (Quy trình hoàn tiền) | Tài liệu Loại B (Quy chế khách hàng) |
| :--- | :--- | :--- |
| **Token-based Chunking** | **Ưu điểm:** Kích thước chunk đồng đều.<br>**Nhược điểm:** Dễ cắt ngang một bước (ví dụ: chia đôi câu ở Bước 2), làm hỏng luồng quy trình nghiệp vụ. | **Ưu điểm:** Đảm bảo các chunk không vượt quá giới hạn token của LLM.<br>**Nhược điểm:** Cắt rời rạc các phần giải thích dài, phân mảnh ý nghĩa của các điều luật liên quan. |
| **Header-based Chunking** | **Ưu điểm:** Giữ nguyên vẹn cả bước nếu mỗi bước là một tiêu đề con.<br>**Nhược điểm:** Nếu tài liệu không viết bằng Markdown tiêu chuẩn, bộ chia này không hoạt động hiệu quả. | **Ưu điểm:** Bảo toàn nguyên vẹn tính logic của từng chương/điều khoản. Rất dễ tra cứu.<br>**Nhược điểm:** Kích thước chunk không đều; chương quá dài có thể bị tràn ngữ cảnh. |

---

## Phần 4: Cơ chế bảo vệ ngữ cảnh (Context Preservation)
- **Overlap (Kích thước chồng lấp):** Cấu hình `overlap = 80` đảm bảo thông tin liên mạch giữa các bước kề nhau trong Quy trình loại A. Đoạn cuối của Bước 1 sẽ nằm chung trong chunk của Bước 2 giúp LLM hiểu rõ quan hệ nhân quả/tuần tự.
- **minChunkSizeChars (Kích thước ký tự tối thiểu):** Giới hạn tối thiểu (ví dụ: `100` ký tự) giúp ngăn chặn việc tạo ra các chunk quá nhỏ (vụn vặt) chứa không đủ thông tin, từ đó tối ưu hóa chi phí lưu trữ Vector DB và tăng độ chính xác khi truy vấn.

---

## Phần 5: Minh chứng chạy thực tế
Dưới đây là log kiểm thử Spring Boot khởi động và nạp cấu hình thành công các splitter beans:

```text
2025-02-15 14:30:05.112  INFO 12452 --- [           main] com.example.crmchunking.CrmChunkingApplication : Starting CrmChunkingApplication using Java 17...
2025-02-15 14:30:05.850  INFO 12452 --- [           main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat initialized with port(s): 8080 (http)
2025-02-15 14:30:06.110  INFO 12452 --- [           main] com.example.crmchunking.config.TextSplitterConfig : Configuring TokenTextSplitter bean... (Optimized for process steps preservation)
2025-02-15 14:30:06.115  INFO 12452 --- [           main] com.example.crmchunking.config.TextSplitterConfig : Configuring HeaderBasedTextSplitter bean... (Optimized for structured loyalty program documents)
2025-02-15 14:30:06.412  INFO 12452 --- [           main] com.example.crmchunking.CrmChunkingApplication : Started CrmChunkingApplication in 1.82 seconds (process running for 2.15)
```