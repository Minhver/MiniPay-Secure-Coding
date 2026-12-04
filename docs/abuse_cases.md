\# ABUSE CASES - SAFESUBMIT



\## AC-01: Sinh viên xem bài nộp của người khác



\- Ai: Sinh viên có ý đồ gian lận.

\- Mục đích: Xem bài nộp và điểm của sinh viên khác.

\- Các bước:

&#x20; 1. Đăng nhập bằng tài khoản sinh viên.

&#x20; 2. Truy cập đường dẫn `/submission/1`.

&#x20; 3. Thay ID thành `/submission/2`.

&#x20; 4. Quan sát phản hồi của hệ thống.

\- Hậu quả: Lộ bài nộp và thông tin điểm.

\- Biện pháp dự kiến: Kiểm tra quyền sở hữu ở mọi lần truy cập.

\- Yêu cầu liên quan: SR02.



\## AC-02: Thay đổi điểm trái phép



\- Ai: Sinh viên có ý đồ gian lận.

\- Mục đích: Làm tăng điểm của bản thân.

\- Các bước:

&#x20; 1. Đăng nhập bằng tài khoản sinh viên.

&#x20; 2. Tìm cách gửi yêu cầu thay đổi điểm.

&#x20; 3. Thử thay đổi giá trị điểm trong dữ liệu gửi lên.

\- Hậu quả: Điểm số không còn chính xác.

\- Biện pháp dự kiến: Chỉ cho phép giảng viên có quyền thực hiện thao tác chấm điểm.

\- Yêu cầu liên quan: SR02, SR05.



\## AC-03: Tải lên tệp không hợp lệ



\- Ai: Sinh viên có ý đồ gian lận.

\- Mục đích: Lợi dụng chức năng tải bài nộp để đưa dữ liệu nguy hiểm vào hệ thống.

\- Các bước:

&#x20; 1. Đăng nhập vào hệ thống.

&#x20; 2. Truy cập chức năng nộp bài.

&#x20; 3. Gửi tệp có phần mở rộng hoặc kích thước không được phép.

\- Hậu quả: Ảnh hưởng đến máy chủ hoặc tài nguyên lưu trữ.

\- Biện pháp dự kiến: Giới hạn loại tệp, kích thước và sinh tên tệp ở phía máy chủ.

\- Yêu cầu liên quan: SR04.



\## AC-04: Khai thác dữ liệu đầu vào trong truy vấn cơ sở dữ liệu



\- Ai: Kẻ tấn công từ Internet.

\- Mục đích: Truy cập hoặc thay đổi dữ liệu trái phép.

\- Các bước:

&#x20; 1. Truy cập biểu mẫu hoặc chức năng có truy vấn cơ sở dữ liệu.

&#x20; 2. Gửi dữ liệu đầu vào bất thường.

&#x20; 3. Quan sát phản hồi và hành vi của ứng dụng.

\- Hậu quả: Rò rỉ hoặc thay đổi dữ liệu.

\- Biện pháp dự kiến: Sử dụng truy vấn tham số hóa và kiểm tra dữ liệu đầu vào.

\- Yêu cầu liên quan: SR03.



\## AC-05: Gửi yêu cầu thay đổi trạng thái không có CSRF token



\- Ai: Kẻ tấn công từ Internet.

\- Mục đích: Khiến người dùng đã đăng nhập thực hiện thao tác ngoài ý muốn.

\- Các bước:

&#x20; 1. Người dùng đăng nhập vào hệ thống.

&#x20; 2. Người dùng truy cập một trang do kẻ tấn công kiểm soát.

&#x20; 3. Trang đó tìm cách gửi yêu cầu làm thay đổi trạng thái hệ thống.

\- Hậu quả: Thao tác trái phép được thực hiện dưới phiên đăng nhập của người dùng.

\- Biện pháp dự kiến: Bật cơ chế bảo vệ CSRF và từ chối yêu cầu thiếu token hợp lệ.

\- Yêu cầu liên quan: SR06.



\## AC-06: Nhập tệp sao lưu độc hại



\- Ai: Kẻ tấn công hoặc người dùng có ý đồ xấu.

\- Mục đích: Lợi dụng chức năng nhập sao lưu để tác động đến hệ thống.

\- Các bước:

&#x20; 1. Tiếp cận chức năng nhập tệp sao lưu.

&#x20; 2. Cung cấp tệp được tạo có chủ đích gây hại.

&#x20; 3. Quan sát cách hệ thống xử lý tệp.

\- Hậu quả: Dữ liệu bị thay đổi hoặc máy chủ bị ảnh hưởng.

\- Biện pháp dự kiến: Kiểm tra định dạng, nguồn gốc và nội dung tệp trước khi xử lý.

\- Yêu cầu liên quan: SR07.



\## 7. Ghi chú kiểm thử



Các abuse case là kịch bản cần đánh giá. Chỉ đánh dấu một kịch bản đã được kiểm chứng khi đã thực hiện kiểm thử trên môi trường được phép và lưu lại bằng chứng tương ứng.

