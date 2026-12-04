\# MINIPAY - SECURITY REQUIREMENTS



\## 1. Bối cảnh và mục tiêu



MiniPay là ứng dụng quản lý tài khoản và giao dịch tài chính. Các chức năng liên quan đến tài khoản, số dư và lịch sử giao dịch cần được bảo vệ nhằm hạn chế truy cập trái phép, gian lận và sai lệch dữ liệu.



Mục tiêu của tài liệu là xác định tài sản cần bảo vệ, tác nhân đe dọa, yêu cầu bảo mật và các tình huống lạm dụng có thể xảy ra.



\## 2. Tài sản và mục tiêu CIA



| Tài sản | Confidentiality | Integrity | Availability | Ghi chú |

|---|---|---|---|---|

| Thông tin tài khoản | Cao | Cao | Cao | Bảo vệ thông tin người dùng |

| Số dư tài khoản | Trung bình | Rất cao | Cao | Không được tự ý thay đổi |

| Sổ giao dịch | Cao | Rất cao | Cao | Phải lưu đúng lịch sử |

| Mật khẩu | Rất cao | Cao | Trung bình | Chỉ lưu dạng băm có salt |

| Nhật ký kiểm toán | Trung bình | Rất cao | Trung bình | Không được sửa hoặc xóa trái phép |

| Hàng đợi phê duyệt | Trung bình | Cao | Cao | Chỉ người có quyền được xử lý |



CIA:

\- Confidentiality: Tính bí mật.

\- Integrity: Tính toàn vẹn.

\- Availability: Tính sẵn sàng.



\## 3. Tác nhân đe dọa



1\. Người dùng tò mò: cố gắng xem thông tin hoặc giao dịch của người khác.

2\. Người dùng có ý đồ gian lận: lợi dụng chức năng giao dịch để chiếm đoạt tiền.

3\. Tài khoản bị chiếm quyền: kẻ tấn công sử dụng thông tin đăng nhập bị lộ.

4\. Kẻ tấn công từ Internet: khai thác lỗi đầu vào, xác thực hoặc phân quyền.

5\. Quản trị viên lạm quyền: sử dụng quyền cao để truy cập hoặc thay đổi dữ liệu trái phép.



\## 4. Yêu cầu bảo mật



| Mã | Yêu cầu bảo mật | Cách kiểm chứng |

|---|---|---|

| SR01 | Mật khẩu PHẢI được lưu bằng hàm băm chậm có salt. | Kiểm tra dữ liệu lưu trữ và rà soát mã |

| SR02 | Giao dịch CHỈ được xem bởi các bên liên quan và quản trị viên có quyền phù hợp. | Kiểm thử phân quyền |

| SR03 | Mọi truy vấn cơ sở dữ liệu PHẢI sử dụng tham số hóa. | Lab4InjectionH2Test và rà soát mã |

| SR04 | Số dư tài khoản KHÔNG ĐƯỢC âm và các giao dịch PHẢI bảo toàn giá trị tiền. | Lab6RaceTest và Lab8PropertyTest |

| SR05 | Số tiền giao dịch PHẢI là số nguyên trong khoảng \[1, 10^12]. | Lab7MoneyAndDataTest |

| SR06 | Mọi yêu cầu POST làm thay đổi trạng thái PHẢI được bảo vệ CSRF. | WebSecurityTest |

| SR07 | Các sự kiện nạp tiền, chuyển tiền, phê duyệt và đăng nhập PHẢI được ghi nhật ký kiểm toán. | Lab3InputTest và kiểm tra log |

| SR08 | Một yêu cầu giao dịch được gửi lặp lại KHÔNG ĐƯỢC tạo giao dịch trùng. | Kiểm thử gửi lại cùng yêu cầu |



\## 5. Abuse cases



\### AC-01: Gửi đồng thời nhiều yêu cầu giao dịch

\- Tác nhân: Người dùng có ý đồ gian lận.

\- Mục đích: Thực hiện nhiều giao dịch vượt quá số dư.

\- Các bước: Gửi đồng thời nhiều yêu cầu chuyển hoặc rút tiền.

\- Hậu quả: Số dư âm hoặc phát sinh giao dịch sai.

\- Biện pháp dự kiến: Transaction, khóa dữ liệu và kiểm tra số dư.

\- Liên quan: SR04, SR08.



\### AC-02: Gửi số tiền âm hoặc không hợp lệ

\- Tác nhân: Người dùng có ý đồ gian lận.

\- Mục đích: Làm sai lệch phép tính giao dịch.

\- Các bước: Thay đổi tham số số tiền thành số âm, 0 hoặc vượt giới hạn.

\- Hậu quả: Sai lệch số dư hoặc dữ liệu giao dịch.

\- Biện pháp dự kiến: Kiểm tra kiểu dữ liệu và miền giá trị.

\- Liên quan: SR05.



\### AC-03: Truy cập giao dịch của người khác

\- Tác nhân: Người dùng tò mò.

\- Mục đích: Xem thông tin giao dịch không thuộc quyền của mình.

\- Các bước: Thay đổi ID giao dịch trên URL hoặc tham số gửi lên máy chủ.

\- Hậu quả: Rò rỉ thông tin tài chính.

\- Biện pháp dự kiến: Kiểm tra quyền sở hữu ở phía máy chủ.

\- Liên quan: SR02.



\### AC-04: Sử dụng tài khoản bị chiếm quyền

\- Tác nhân: Kẻ tấn công có thông tin đăng nhập bị lộ.

\- Mục đích: Thực hiện giao dịch trái phép.

\- Các bước: Đăng nhập bằng thông tin xác thực bị đánh cắp và gửi yêu cầu giao dịch.

\- Hậu quả: Thiệt hại tài chính và lộ thông tin tài khoản.

\- Biện pháp dự kiến: Bảo vệ mật khẩu, quản lý phiên và ghi nhật ký.

\- Liên quan: SR01, SR07.



\### AC-05: Gửi lại yêu cầu giao dịch

\- Tác nhân: Người dùng gian lận hoặc kẻ tấn công có khả năng phát lại yêu cầu.

\- Mục đích: Tạo nhiều giao dịch từ cùng một yêu cầu.

\- Các bước: Gửi lại cùng nội dung yêu cầu giao dịch nhiều lần.

\- Hậu quả: Giao dịch bị ghi nhận trùng.

\- Biện pháp dự kiến: Cơ chế idempotency và kiểm tra mã yêu cầu.

\- Liên quan: SR08.



\### AC-06: Thay đổi hoặc làm giả nhật ký kiểm toán

\- Tác nhân: Người dùng có quyền cao hoặc kẻ tấn công đã chiếm quyền.

\- Mục đích: Che giấu hành vi trái phép.

\- Các bước: Tìm cách sửa hoặc xóa bản ghi nhật ký.

\- Hậu quả: Mất khả năng truy vết và điều tra sự cố.

\- Biện pháp dự kiến: Giới hạn quyền ghi, bảo vệ log và ghi nhận thao tác quản trị.

\- Liên quan: SR07.



\## 6. Bề mặt tiếp xúc



\- Biểu mẫu đăng nhập và xác thực.

\- Tham số URL và dữ liệu gửi trong HTTP request.

\- Các chức năng nạp tiền, chuyển tiền và rút tiền.

\- Giao diện quản trị và phê duyệt.

\- Cơ sở dữ liệu và nhật ký kiểm toán.



\## 7. Phạm vi Lab 1



Lab 1 tập trung xác định tài sản, tác nhân, yêu cầu bảo mật và rủi ro. Các lỗi phát hiện trong baseline được ghi nhận để làm cơ sở so sánh ở các Lab sau. Không tiến hành sửa lỗi bảo mật trong giai đoạn này.

