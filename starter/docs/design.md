
# LAB 2 — THIẾT KẾ AN TOÀN VÀ MÔ HÌNH HÓA MỐI ĐE DỌA

## 1. Áp dụng nguyên tắc Saltzer–Schroeder

### 1.1. Sơ đồ luồng dữ liệu

```mermaid
flowchart TB
    U["Thành viên"]
    A["Quản trị viên"]

    subgraph TB1["TB1 — Ranh giới tin cậy 1: Người dùng và ứng dụng"]
        WEB["Web Application<br/>Spring MVC / Security"]
        CLI["CLI Application<br/>MiniPayCli"]
    end

    subgraph APP["Tầng xử lý ứng dụng"]
        SVC["Service Layer<br/>Auth / Ledger / Export / Backup"]
        CORE["Core Layer<br/>Money / Validators"]
    end

    subgraph TB2["TB2 — Ranh giới tin cậy 2: Ứng dụng và dữ liệu lưu trữ"]
        DB[("CSDL H2")]
        QUEUE[("Hàng đợi giao dịch chờ duyệt")]
        FILE[("Tệp xuất / Sao lưu")]
    end

    U -->|"HTTP, biểu mẫu, tham số URL"| WEB
    A -->|"HTTP, yêu cầu quản trị"| WEB

    U -->|"Lệnh và dữ liệu nhập"| CLI
    A -->|"Lệnh quản trị"| CLI

    WEB -->|"Yêu cầu xử lý"| SVC
    CLI -->|"Yêu cầu xử lý"| SVC

    SVC <--> CORE
    SVC <--> DB
    SVC <--> QUEUE
    SVC <--> FILE

    FILE -->|"Dữ liệu sao lưu khi khôi phục"| SVC
```

### 1.2. Mô tả các thành phần

- **Thành viên:** Thực hiện đăng nhập, nạp tiền, chuyển tiền và tra cứu giao dịch.
- **Quản trị viên:** Thực hiện các chức năng quản trị và xử lý giao dịch chờ duyệt.
- **Web Application:** Tiếp nhận yêu cầu HTTP từ trình duyệt.
- **CLI Application:** Tiếp nhận lệnh và dữ liệu từ terminal.
- **Service Layer:** Xử lý nghiệp vụ xác thực, giao dịch, xuất dữ liệu và sao lưu.
- **Core Layer:** Chứa các thành phần xử lý cốt lõi như Money và Validators.
- **CSDL H2:** Lưu trữ thông tin tài khoản và giao dịch.
- **Hàng đợi giao dịch chờ duyệt:** Lưu các giao dịch cần được quản trị viên xử lý.
- **Tệp xuất / Sao lưu:** Lưu dữ liệu được xuất hoặc sao lưu.

### 1.3. Ranh giới tin cậy (Trust Boundaries)

**TB1 — Ranh giới giữa người dùng và ứng dụng**

- Người dùng bên ngoài gửi dữ liệu qua HTTP, biểu mẫu, tham số URL hoặc CLI.
- Dữ liệu đầu vào được xem là không đáng tin cậy.
- Cần kiểm tra dữ liệu, xác thực người dùng và phân quyền trước khi xử lý.

**TB2 — Ranh giới giữa ứng dụng và dữ liệu lưu trữ**

- Service Layer tương tác với CSDL H2, hàng đợi giao dịch và tệp xuất/sao lưu.
- Cần kiểm soát quyền truy cập, tính toàn vẹn dữ liệu và xác thực dữ liệu sao lưu trước khi khôi phục.

## 2. Giảm bề mặt tấn công (Attack Surface Reduction)

STRIDE là mô hình phân tích các mối đe dọa bảo mật, gồm sáu nhóm:

| Nhóm | Ý nghĩa | Mối đe dọa trong MiniPay |
|---|---|---|
| S - Spoofing | Giả mạo danh tính | Kẻ tấn công giả mạo phiên đăng nhập của người dùng (V10). |
| T - Tampering | Giả mạo, chỉnh sửa dữ liệu | Sửa tham số `id` trên URL hoặc nhập số tiền âm (V08, V14). |
| R - Repudiation | Chối bỏ hành động | Người dùng giả mạo hoặc chèn nội dung vào dòng nhật ký (V01). |
| I - Information Disclosure | Rò rỉ thông tin | Lỗi hệ thống tiết lộ thông tin nội bộ hoặc truy cập dữ liệu người khác (V18, IDOR). |
| D - Denial of Service | Từ chối dịch vụ | Gửi giá trị `size` quá lớn hoặc khai thác regex gây tiêu tốn tài nguyên (V04). |
| E - Elevation of Privilege | Leo thang đặc quyền | Người dùng thông thường truy cập chức năng quản trị `/admin` (V11). |

### 2.1. Biện pháp giảm thiểu

- **Spoofing:** Xác thực người dùng và quản lý phiên an toàn.
- **Tampering:** Kiểm tra dữ liệu đầu vào, kiểm tra quyền sở hữu tài nguyên.
- **Repudiation:** Ghi nhật ký có kiểm soát và chống giả mạo nội dung log.
- **Information Disclosure:** Không hiển thị lỗi nội bộ, kiểm soát quyền truy cập dữ liệu.
- **Denial of Service:** Giới hạn kích thước đầu vào, phân trang và thời gian xử lý.
- **Elevation of Privilege:** Kiểm tra quyền tại cả Web và Service Layer.
## 3. Data Flow Diagram (DFD) — Level 1

| STT | Rủi ro kiến trúc | Nguyên nhân | Tác động | Biện pháp giảm thiểu |
|---|---|---|---|---|
| 1 | Tài khoản `club` là điểm lỗi đơn | Nhiều giao dịch phụ thuộc vào một tài khoản trung gian | Khi tài khoản gặp sự cố, các giao dịch có thể bị gián đoạn | Kiểm tra số dư, ghi nhận giao dịch và xây dựng cơ chế đối soát |
| 2 | Phụ thuộc vào tệp H2 Database | Dữ liệu được lưu trữ trong tệp cơ sở dữ liệu cục bộ | Tệp bị hỏng hoặc mất có thể làm mất dữ liệu | Sao lưu định kỳ và kiểm tra khả năng khôi phục |
| 3 | Quyền quản trị quá rộng | Một tài khoản quản trị có thể thực hiện nhiều chức năng nhạy cảm | Nếu tài khoản bị chiếm quyền, toàn hệ thống có nguy cơ bị ảnh hưởng | Áp dụng nguyên tắc đặc quyền tối thiểu |
| 4 | Rủi ro trong hàng đợi phê duyệt | Dữ liệu có thể thay đổi giữa thời điểm kiểm tra và thời điểm thực hiện | Có thể phát sinh giao dịch không hợp lệ | Kiểm tra lại trạng thái và dữ liệu ngay trước khi thực hiện giao dịch |
| 5 | Rủi ro từ tệp sao lưu | Tệp sao lưu có thể bị chỉnh sửa hoặc thay thế | Khôi phục dữ liệu không đáng tin cậy | Kiểm soát quyền truy cập, xác minh tính toàn vẹn và kiểm tra tệp trước khi khôi phục |
## 4. Phân tích mối đe dọa STRIDE

### ADR-01: Sử dụng kiểu long để biểu diễn tiền tệ

- **Bối cảnh:** Hệ thống MiniPay cần xử lý số tiền trong các giao dịch.
- **Quyết định:** Sử dụng kiểu `long` để lưu số tiền theo đơn vị VND thay vì `double`.
- **Lý do:** Tránh sai số khi tính toán số thực, đảm bảo tính chính xác của giao dịch tài chính.
- **Hệ quả:** Các phép tính tiền tệ cần được kiểm tra tràn số và dữ liệu đầu vào hợp lệ.

### ADR-02: Tách biệt Core và Framework

- **Bối cảnh:** MiniPay có thể cung cấp nhiều cách tương tác như Web và CLI.
- **Quyết định:** Core không phụ thuộc vào Spring Framework hoặc các lớp Web.
- **Lý do:** Giúp nghiệp vụ độc lập với giao diện, dễ kiểm thử và tái sử dụng.
- **Hệ quả:** Các lớp Web và CLI phải gọi nghiệp vụ thông qua Service Layer.

### ADR-03: Áp dụng bảo vệ nhiều lớp (Defense in Depth)

- **Bối cảnh:** Chỉ kiểm tra dữ liệu tại giao diện là chưa đủ để bảo vệ hệ thống.
- **Quyết định:** Kiểm tra bảo mật tại Web Layer, Service Layer và Database Layer.
- **Lý do:** Nếu một lớp bảo vệ bị bỏ qua, các lớp khác vẫn có thể ngăn chặn dữ liệu không hợp lệ.
- **Hệ quả:** Cần duy trì các quy tắc kiểm tra nhất quán giữa các lớp.
## 5. Áp dụng nguyên tắc Saltzer–Schroeder

| Nguyên tắc | Áp dụng trong MiniPay |
|---|---|
| Mặc định từ chối | Các đường dẫn Web yêu cầu đăng nhập trước khi truy cập, mặc định từ chối người dùng chưa xác thực. |
| Quyền tối thiểu | Tài khoản người dùng và tài khoản CSDL chỉ được cấp những quyền cần thiết cho nhiệm vụ. |
| Điều hòa hoàn toàn | Kiểm tra quyền truy cập tại Service Layer, không chỉ dựa vào kiểm tra ở Web Layer. |
| Phân tách đặc quyền | Giao dịch nhạy cảm cần có cơ chế phê duyệt bởi người có thẩm quyền khác (four-eyes principle). |
| Cơ chế kinh tế | Giữ Core Layer nhỏ gọn, hạn chế phụ thuộc không cần thiết để giảm độ phức tạp. |
| Thiết kế mở | Không lưu bí mật hoặc thông tin xác thực trực tiếp trong mã nguồn. |
| Chấp nhận tâm lý | Thông báo lỗi rõ ràng, dễ hiểu nhưng không tiết lộ thông tin nội bộ của hệ thống. |
## 6. Giảm bề mặt tấn công (Attack Surface Reduction)

### 6.1. Danh sách các điểm đầu vào

| STT | Điểm đầu vào | Dữ liệu tiếp nhận | Rủi ro |
|---|---|---|---|
| 1 | Biểu mẫu đăng ký | Thông tin người dùng | Dữ liệu đầu vào không hợp lệ |
| 2 | Biểu mẫu nạp tiền | Số tiền giao dịch | Thay đổi giá trị giao dịch |
| 3 | Biểu mẫu chuyển tiền | Người nhận, số tiền | Giả mạo hoặc chỉnh sửa giao dịch |
| 4 | Chức năng tìm kiếm | Từ khóa tìm kiếm | Đầu vào độc hại |
| 5 | Tham số URL | id, q, page | Thay đổi tham số để truy cập trái phép |
| 6 | Tệp sao lưu | Dữ liệu cơ sở dữ liệu | Tệp bị chỉnh sửa hoặc giả mạo |
| 7 | Tên tệp xuất | Tên tệp do người dùng cung cấp | Đường dẫn tệp không an toàn |
| 8 | H2 Console | Giao diện quản trị CSDL | Truy cập trái phép vào cơ sở dữ liệu |
| 9 | Cổng mạng | Kết nối Web và các dịch vụ | Truy cập từ mạng không đáng tin cậy |

### 6.2. Biện pháp giảm bề mặt tấn công

| Thành phần | Biện pháp | Mục tiêu |
|---|---|---|
| H2 Console | Tắt khi không cần thiết | Loại bỏ giao diện quản trị CSDL không cần thiết |
| Bind 0.0.0.0 | Không sử dụng cấu hình bind ra mọi giao diện mạng nếu không cần thiết | Hạn chế phạm vi truy cập mạng |
| Biểu mẫu | Kiểm tra dữ liệu đầu vào | Ngăn dữ liệu không hợp lệ |
| Tham số URL | Kiểm tra định dạng và quyền truy cập | Ngăn truy cập trái phép |
| Tệp sao lưu và xuất | Kiểm tra tên tệp, quyền truy cập và tính toàn vẹn | Bảo vệ dữ liệu tệp |