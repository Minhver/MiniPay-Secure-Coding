@'
# Chuẩn Lập Trình An Toàn — Dự án MiniPay

Tham chiếu: **OWASP ASVS v4.0 (Level 1)**, **CWE Top 25**, **CERT Oracle Coding Standard for Java / C**.

## 1. Bảng ánh xạ quy tắc cốt lõi

| Quy tắc gốc | Ý nghĩa | Tương đương & Áp dụng trong MiniPay |
| :--- | :--- | :--- |
| **STR31-C** (CWE-20) | Đảm bảo đủ không gian lưu trữ và giới hạn độ dài chuỗi | Giới hạn kích thước payload HTTP (`server.tomcat.max-http-form-post-size`); dùng `@Size(max=...)` cho tên người dùng, ghi chú giao dịch, từ khóa tìm kiếm. |
| **FIO30-C** (CWE-134) | Không đưa dữ liệu người dùng trực tiếp vào chuỗi định dạng | Tuyệt đối không dùng `String.format(userInput, ...)` hoặc nối chuỗi vào template log; sử dụng tham số hóa log (`log.info("Msg: {}", sanitize(input))`) và chống Log Injection (`\r`, `\n`). |
| **INT30–33-C** (CWE-190) | Ngăn chặn tràn số nguyên và sai số làm tròn | Dùng kiểu `long` (đơn vị đồng) thay cho `double`/`float` cho tiền tệ; dùng `Math.addExact()`, `Math.subtractExact()` và kiểm tra miền giá trị `[1, 10^12]`. |
| **CON43-C, POS35-C** (CWE-362) | Tránh tranh chấp dữ liệu (Race Condition / TOCTOU) | Bọc nghiệp vụ chuyển/rút tiền trong `@Transactional`; khóa hàng CSDL (`SELECT ... FOR UPDATE`) hoặc cập nhật có điều kiện (`UPDATE account SET balance = balance - ? WHERE id = ? AND balance >= ?`). |
| **SER12-J, SER13-J** (CWE-502) | Không giải tuần tự hóa dữ liệu không tin cậy | Không dùng `ObjectInputStream` để đọc file backup/import; chuyển sang định dạng văn bản thuần (JSON/CSV) có kiểm tra schema chặt chẽ hoặc cấu hình `ObjectInputFilter` whitelist. |

## 2. Quy tắc bổ sung cho Web & CSDL (OWASP ASVS L1)
* **SQL Injection (CWE-89):** Sử dụng PreparedStatement / Spring Data JPA parameterized queries; cấm nối chuỗi SQL trong chức năng tìm kiếm và đăng nhập.
* **Kiểm soát truy cập (CWE-284 / IDOR):** Mọi truy vấn xem chi tiết giao dịch/biên nhận phải kiểm tra quyền sở hữu (`sender_id == currentUserId || receiver_id == currentUserId`).
* **Xác thực & Mật khẩu (CWE-916):** Sử dụng `BCryptPasswordEncoder` (work factor >= 10) thay vì SHA-1/MD5.
* **Chống CSRF & Trùng lặp (CWE-352):** Bật Spring Security CSRF token cho mọi endpoint `POST` thay đổi trạng thái; sử dụng `Idempotency-Key` cho giao dịch chuyển tiền.
'@ | Set-Content -Path SECURE_CODING.md -Encoding UTF8