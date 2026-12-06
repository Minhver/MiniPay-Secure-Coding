@'
# Đặc tả Tài sản, Yêu cầu Bảo mật & Abuse Cases — MiniPay

## 1. Phân loại Tài sản & Mục tiêu CIA

| Tài sản (Asset) | Tính bí mật (C) | Tính toàn vẹn (I) | Tính sẵn sàng (A) | Giải trình |
| :--- | :---: | :---: | :---: | :--- |
| **Số dư tài khoản** | Trung bình | **Rất cao** | Cao | Sai lệch số dư gây thất thoát tài chính trực tiếp cho quỹ câu lạc bộ. |
| **Sổ cái giao dịch** | Cao | **Rất cao** | Cao | Không được phép sửa/xóa lịch sử giao dịch đã khớp lệnh. |
| **Mật khẩu & Phiên đăng nhập** | **Rất cao** | **Rất cao** | Trung bình | Lộ mật khẩu dẫn đến chiếm đoạt tài khoản (Account Takeover). |
| **Nhật ký kiểm toán (Audit Log)** | Trung bình | **Rất cao** | Trung bình | Là bằng chứng truy vết điều tra; không được chèn giả hoặc xóa log. |
| **Hàng đợi giao dịch chờ duyệt** | Trung bình | **Cao** | Trung bình | Tránh việc thành viên tự ý duyệt lệnh hoặc sửa số tiền trước khi admin duyệt. |
| **Dữ liệu sao lưu (Backup)** | Cao | **Cao** | Trung bình | Phải đảm bảo tính xác thực khi phục hồi, tránh mã độc qua deserialization. |

### Tác nhân đe dọa (Threat Actors)
1. **Thành viên tò mò:** Người dùng hợp lệ cố gắng xem biên nhận hoặc số dư của thành viên khác bằng cách thay đổi tham số URL/ID.
2. **Thành viên gian lận:** Người dùng cố tình khai thác lỗi logic (số âm, race condition, chia nhỏ giao dịch) để trục lợi tiền.
3. **Tài khoản bị chiếm (Compromised Account):** Kẻ tấn công sử dụng thông tin đăng nhập bị lộ hoặc đánh cắp phiên qua XSS/CSRF.
4. **Kẻ tấn công từ mạng (External Attacker):** Khai thác các lỗ hổng đầu vào (SQLi, Deserialization) trên các endpoint công khai.
5. **Quản trị viên lạm quyền:** Admin cố tình chỉnh sửa lịch sử giao dịch hoặc xóa dấu vết trong nhật ký kiểm toán.

---

## 2. Yêu cầu Bảo mật (Security Requirements)

| Mã | Yêu cầu bảo mật | Kiểm chứng (Verification) |
| :--- | :--- | :--- |
| **SR01** | Mật khẩu PHẢI được lưu trữ bằng hàm băm chậm có muối ngẫu nhiên (BCrypt/Argon2), không dùng SHA-1/MD5. | `Lab5AccessTest.v07_*` |
| **SR02** | Chi tiết giao dịch và biên nhận CHỈ hai bên tham gia (và quản trị viên với giao dịch chờ duyệt) mới được phép xem. | `v08_*` (IDOR tests) |
| **SR03** | Mọi truy vấn CSDL PHẢI được tham số hóa hoàn toàn; cấm nối chuỗi đầu vào người dùng vào câu lệnh SQL. | `Lab4InjectionH2Test`, SpotBugs |
| **SR04** | Số dư tài khoản KHÔNG BAO GIỜ âm; tổng tiền trong toàn hệ thống phải được bảo toàn sau mọi giao dịch đồng thời. | `Lab6RaceTest`, `Lab8PropertyTest` |
| **SR05** | Số tiền giao dịch PHẢI là số nguyên hợp lệ nằm trong khoảng `[1, 10^12]` đồng, không chấp nhận số âm hoặc tràn số. | `Lab7MoneyAndDataTest.v14_*` |
| **SR06** | Mọi yêu cầu `POST` làm thay đổi trạng thái hệ thống PHẢI có cơ chế bảo vệ chống giả mạo yêu cầu liên trang (CSRF). | `WebSecurityTest.v09_*` |
| **SR07** | Các hành động nạp, chuyển, duyệt giao dịch và đăng nhập PHẢI được ghi vào nhật ký kiểm toán không thể giả mạo (chống Log Injection). | `Lab3InputTest.v01_*` |
| **SR08** | Cùng một yêu cầu giao dịch gửi lại nhiều lần (retry/replay) KHÔNG được phép tạo ra giao dịch thứ hai. | `v13_*` (Idempotency tests) |

---

## 3. Phân tích Abuse Cases

* **AC-01: Rút/chuyển trùng qua tranh chấp đồng thời (Race Condition)**
  * **Ai:** Thành viên gian lận.
  * **Mục đích:** Chi tiêu vượt quá số dư thực tế đang có.
  * **Các bước:** Tài khoản có số dư 90.000đ. Kẻ tấn công dùng công cụ (Burp Intruder / script đa luồng) gửi đồng thời 20 request chuyển 10.000đ cùng một mili-giây.
  * **Hậu quả:** Nhiều lệnh cùng vượt qua bước kiểm tra `balance >= amount` trước khi số dư bị trừ, khiến số dư âm và thất thoát tiền quỹ.
  * **Biện pháp:** Khóa hàng CSDL (`FOR UPDATE`) kết hợp giao dịch ACID (SR04, Lab 6).

* **AC-02: Chuyển tiền số âm để "kéo" tiền từ nạn nhân**
  * **Ai:** Thành viên gian lận.
  * **Mục đích:** Chiếm đoạt tiền từ tài khoản người khác mà không cần sự đồng ý.
  * **Các bước:** Kẻ tấn công chặn request `POST /transfer` và sửa tham số `amount=-50000` gửi tới ID của nạn nhân.
  * **Hậu quả:** Phép tính `sender.balance - (-50000)` làm tăng tiền của kẻ tấn công và trừ tiền của nạn nhân.
  * **Biện pháp:** Kiểm tra miền giá trị đầu vào `1 <= amount <= 10^12` ở cả tầng Controller và Service (SR05, Lab 7).

* **AC-03: Đọc trộm biên nhận người khác qua IDOR**
  * **Ai:** Thành viên tò mò hoặc kẻ tấn công.
  * **Mục đích:** Thu thập thông tin lịch sử giao dịch, số tiền và ghi chú riêng tư của thành viên khác.
  * **Các bước:** Sau khi xem biên nhận của mình tại `/receipt?id=105`, kẻ tấn công thay đổi tuần tự tham số thành `id=101`, `102`, `103`...
  * **Hậu quả:** Rò rỉ dữ liệu tài chính cá nhân của toàn bộ người dùng.
  * **Biện pháp:** Kiểm tra quyền sở hữu bản ghi (`currentUser` phải là người gửi hoặc người nhận) trước khi trả về dữ liệu (SR02).

* **AC-04: Tải lên bản sao lưu độc hại (Insecure Deserialization)**
  * **Ai:** Quản trị viên lạm quyền hoặc kẻ tấn công chiếm được quyền upload backup.
  * **Mục đích:** Thực thi mã từ xa (RCE) trên máy chủ ứng dụng.
  * **Các bước:** Kẻ tấn công tạo một payload Java serialized độc hại (sử dụng chuỗi gadget) và tải lên chức năng phục hồi dữ liệu (Restore).
  * **Hậu quả:** Máy chủ thực thi lệnh hệ điều hành tùy ý khi gọi `ObjectInputStream.readObject()`.
  * **Biện pháp:** Loại bỏ Java native serialization, chuyển sang JSON/CSV thuần văn bản hoặc áp dụng `ObjectInputFilter` nghiêm ngặt (SER12-J).

* **AC-05: Chia nhỏ giao dịch (Smurfing / Structuring) để né ngưỡng duyệt hoặc phí**
  * **Ai:** Thành viên gian lận.
  * **Mục đích:** Chuyển lượng tiền lớn mà không bị đưa vào hàng đợi chờ Admin phê duyệt (ví dụ ngưỡng duyệt là 200đ) hoặc né phí giao dịch.
  * **Các bước:** Thay vì chuyển 1.000đ một lần, kẻ tấn công thực hiện liên tiếp 6 giao dịch trị giá 199đ.
  * **Hậu quả:** Vượt qua cơ chế kiểm soát phê duyệt thủ công của câu lạc bộ.
  * **Biện pháp:** Áp dụng giới hạn tổng hạn mức giao dịch theo khung thời gian (rate/velocity limit) và cộng dồn giao dịch trong ngày để kích hoạt ngưỡng duyệt.

* **AC-06: Chèn dòng giả vào nhật ký kiểm toán (Log Forging / Injection)**
  * **Ai:** Thành viên gian lận.
  * **Mục đích:** Che giấu hành vi gian lận hoặc vu khống người dùng khác trong file log.
  * **Các bước:** Nhập nội dung ghi chú chuyển tiền chứa ký tự xuống dòng: `Thanh toan\n[INFO] ADMIN approved tx_id=999 by user=victim`.
  * **Hậu quả:** Hệ thống ghi nhận các dòng log giả mạo, làm sai lệch quá trình điều tra sự cố.
  * **Biện pháp:** Loại bỏ hoặc mã hóa các ký tự điều khiển (`\r`, `\n`, `\t`) trước khi ghi log (SR07, FIO30-C, Lab 3).
'@ | Set-Content -Path docs\requirements.md -Encoding UTF8