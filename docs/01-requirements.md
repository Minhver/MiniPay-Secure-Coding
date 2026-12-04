\# 01. SECURITY REQUIREMENTS - SAFESUBMIT



\## 1. Bối cảnh



SafeSubmit là hệ thống nộp bài và chấm điểm trực tuyến. Hệ thống xử lý bài nộp của sinh viên, điểm số, nhận xét, thông tin tài khoản và nhật ký kiểm toán.



Mục tiêu của tài liệu là xác định các tài sản cần bảo vệ, mục tiêu CIA, tác nhân đe dọa và các yêu cầu bảo mật có thể kiểm chứng.



\## 2. Tài sản và mục tiêu CIA



| Tài sản | Confidentiality (C) | Integrity (I) | Availability (A) | Ghi chú |

|---|---|---|---|---|

| Bài nộp (tệp) | Cao | Cao | Trung bình | Không để sinh viên khác đọc hoặc thay thế |

| Điểm và nhận xét | Cao | Rất cao | Trung bình | Sửa điểm trái phép có tác động lớn |

| Mật khẩu | Rất cao | Cao | Thấp | Chỉ lưu dạng băm có muối |

| Nhật ký kiểm toán | Trung bình | Rất cao | Thấp | Không được sửa hoặc xóa trái phép |



\## 3. Tác nhân đe dọa



1\. Sinh viên tò mò: tìm cách xem bài nộp hoặc điểm của sinh viên khác.

2\. Sinh viên có ý đồ gian lận: tìm cách thay đổi bài nộp hoặc kết quả chấm điểm.

3\. Tài khoản bị chiếm: bị kẻ tấn công sử dụng để truy cập hệ thống.

4\. Kẻ tấn công từ Internet: tìm cách khai thác biểu mẫu, tham số URL hoặc chức năng tải tệp.



\## 4. Bề mặt tiếp xúc



\- Biểu mẫu đăng ký và đăng nhập.

\- Tham số URL và dữ liệu gửi trong HTTP request.

\- Chức năng tải bài nộp.

\- Chức năng nhập tệp sao lưu.

\- Các thư viện và phụ thuộc bên thứ ba.



\## 5. Yêu cầu bảo mật



| Mã | Yêu cầu | Cách kiểm chứng |

|---|---|---|

| SR01 | Mật khẩu PHẢI được lưu bằng hàm băm chậm có muối. | Kiểm tra cột mật khẩu và rà soát mã |

| SR02 | Mỗi bài nộp CHỈ được xem bởi chủ bài và giảng viên của lớp đó. | Kiểm thử phân quyền theo ma trận |

| SR03 | Mọi truy vấn cơ sở dữ liệu PHẢI được tham số hóa. | SAST và rà soát mã |

| SR04 | Tệp tải lên PHẢI giới hạn loại và kích thước, đồng thời được lưu với tên do máy chủ sinh. | Kiểm thử biên và kiểm thử tệp tải lên không hợp lệ |

| SR05 | Điểm PHẢI nằm trong khoảng từ 0 đến điểm tối đa. | Kiểm thử biên và fuzz testing |

| SR06 | Mọi thao tác làm thay đổi trạng thái PHẢI có bảo vệ CSRF. | Kiểm thử yêu cầu không có token phải bị từ chối |

| SR07 | Sự kiện đăng nhập, chấm điểm và nhập sao lưu PHẢI được ghi nhật ký kiểm toán. | Kiểm tra các sự kiện xuất hiện trong nhật ký |



\## 6. Phạm vi



Tài liệu này xác định yêu cầu bảo mật ban đầu cho SafeSubmit. Các yêu cầu được dùng làm cơ sở cho việc xây dựng abuse case, đánh giá rủi ro và kiểm thử ở các giai đoạn tiếp theo.

