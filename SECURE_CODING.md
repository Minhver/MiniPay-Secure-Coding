\# MINIPAY - SECURE CODING STANDARD



\## 1. Mục đích



Tài liệu quy định các nguyên tắc lập trình an toàn áp dụng cho MiniPay, nhằm hạn chế lỗi bảo mật, bảo vệ thông tin người dùng và đảm bảo tính toàn vẹn của giao dịch tài chính.



\## 2. Tài liệu tham chiếu



\- OWASP Application Security Verification Standard (ASVS) - Level 1.

\- CWE Top 25.

\- CERT Secure Coding Standards.

\- OWASP Cheat Sheet Series.



\## 3. Nguyên tắc lập trình an toàn



\### 3.1. Kiểm tra dữ liệu đầu vào

\- Kiểm tra kiểu dữ liệu, độ dài và miền giá trị của mọi dữ liệu đầu vào.

\- Không tin tưởng dữ liệu gửi từ trình duyệt.

\- Từ chối dữ liệu không hợp lệ trước khi xử lý.



\### 3.2. Phòng chống SQL Injection

\- Sử dụng truy vấn tham số hóa hoặc PreparedStatement.

\- Không nối trực tiếp dữ liệu người dùng vào câu lệnh SQL.

\- Rà soát các chức năng đăng nhập, tài khoản và giao dịch.



\### 3.3. Bảo vệ mật khẩu

\- Không lưu mật khẩu dạng văn bản thuần.

\- Sử dụng thuật toán băm mật khẩu chuyên dụng có salt như BCrypt hoặc Argon2id.

\- Không ghi mật khẩu, token hoặc thông tin xác thực vào log.



\### 3.4. Bảo vệ giao dịch

\- Số tiền phải là giá trị hợp lệ và nằm trong giới hạn quy định.

\- Không chấp nhận số tiền âm hoặc bằng 0.

\- Không sử dụng float hoặc double để tính toán tiền.

\- Kiểm tra số dư trước khi trừ tiền.

\- Sử dụng transaction và cơ chế cập nhật có điều kiện để tránh race condition.

\- Có cơ chế chống xử lý lặp yêu cầu giao dịch.



\### 3.5. Kiểm soát truy cập

\- Người dùng chỉ được truy cập dữ liệu thuộc quyền của mình.

\- Kiểm tra quyền ở phía máy chủ đối với mọi thao tác đọc và ghi.

\- Không chỉ dựa vào ID do trình duyệt gửi lên.

\- Các chức năng quản trị phải được giới hạn theo vai trò.



\### 3.6. Bảo vệ phiên và CSRF

\- Các thao tác thay đổi trạng thái phải được bảo vệ CSRF.

\- Cookie phiên cần có thuộc tính bảo mật phù hợp.

\- Phiên đăng nhập phải được xử lý đúng khi đăng xuất hoặc hết hạn.



\### 3.7. Nhật ký kiểm toán

\- Ghi nhận đăng nhập, nạp tiền, chuyển tiền và phê duyệt.

\- Nhật ký cần có thời gian và chủ thể thực hiện.

\- Không ghi mật khẩu hoặc dữ liệu bí mật.

\- Hạn chế quyền sửa và xóa nhật ký.



\### 3.8. Xử lý ngoại lệ và dữ liệu

\- Không hiển thị stack trace hoặc thông tin nội bộ cho người dùng.

\- Không deserialization dữ liệu không tin cậy.

\- Kiểm tra định dạng và kích thước dữ liệu được tải lên.

\- Đóng tài nguyên đúng cách và xử lý ngoại lệ phù hợp.



\## 4. Ánh xạ quy tắc và kiểm chứng



| Quy tắc | Ý nghĩa | Áp dụng trong MiniPay |

|---|---|---|

| STR31-C | Giới hạn dữ liệu chuỗi | Giới hạn độ dài dữ liệu đầu vào |

| FIO30-C | Không dùng dữ liệu không tin cậy làm chuỗi định dạng | Không dùng dữ liệu người dùng làm mẫu định dạng |

| INT30-33-C | Phép toán số nguyên an toàn | Kiểm tra giới hạn số tiền, tránh tràn số |

| CON43-C | Tránh tranh chấp đồng thời | Dùng transaction và khóa phù hợp |

| POS35-C | Tránh tranh chấp tài nguyên | Kiểm soát cập nhật dữ liệu đồng thời |

| SER12-J | Tránh deserialization dữ liệu không tin cậy | Không giải tuần tự hóa dữ liệu không đáng tin |



Các quy tắc CERT C/C++ trong bảng được sử dụng làm nguyên tắc tham khảo; việc triển khai thực tế được điều chỉnh theo Java và Spring Boot.



\## 5. Quy trình áp dụng



1\. Kiểm tra dữ liệu đầu vào.

2\. Xác thực và phân quyền trước khi truy cập dữ liệu.

3\. Sử dụng truy vấn tham số hóa.

4\. Kiểm tra tính hợp lệ của giao dịch.

5\. Ghi nhật ký các thao tác quan trọng.

6\. Chạy kiểm thử tự động trước khi hợp nhất mã nguồn.

7\. Rà soát lỗi bảo mật trước khi phát hành.



\## 6. Phạm vi áp dụng



Quy chuẩn áp dụng cho mã nguồn MiniPay và là cơ sở cho việc kiểm thử, đánh giá và cải thiện bảo mật trong các Lab tiếp theo.



Trong Lab 1, nhóm thiết lập quy chuẩn và ghi nhận trạng thái ban đầu, chưa tiến hành sửa các lỗi bảo mật.

