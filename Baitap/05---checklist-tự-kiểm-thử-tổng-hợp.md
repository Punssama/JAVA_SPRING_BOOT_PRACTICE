---

title: 05 - Checklist tự kiểm thử tổng hợp tags:

* spring-boot
* testing
* checklist
* qa

---

# Checklist tự kiểm thử tổng hợp (Acceptance Criteria)

Sử dụng danh sách này để kiểm tra lần lượt từng tính năng trên Swagger hoặc Postman sau khi hoàn thiện code.

---

## 1. Module Convert File sang PDF (\[\[01_convert_file_pdf\]\])

* \[ \] **File PDF gốc:** Upload một file `.pdf` và gọi API xem bản PDF $\rightarrow$ trả về trực tiếp file gốc, không tạo thêm bản sao thừa trong thư mục `converted/`.
* \[ \] **File Ảnh (PNG/JPG):** Upload ảnh độ phân giải lớn (3000×2000 px) và ảnh nhỏ (200×200 px) $\rightarrow$ file PDF xuất ra hiển thị ảnh nằm cân giữa trang A4, không bị cắt mất góc và ảnh nhỏ không bị phóng to làm vỡ nét.
* \[ \] **File Office tiếng Việt (DOCX/XLSX):** Upload tài liệu có bảng biểu và tiếng Việt có dấu $\rightarrow$ bản PDF giữ nguyên định dạng bảng, hiển thị đầy đủ dấu tiếng Việt (không hiện ô vuông `□□□`).
* \[ \] **Cơ chế Cache:** Gọi xem cùng một file `.docx` 2 lần liên tiếp $\rightarrow$ lần 1 có log gọi sang Gotenberg và cột `converted_path` trong DB được cập nhật; lần 2 phản hồi gần như tức thì và không phát sinh request sang Gotenberg.
* \[ \] **Giả mạo định dạng (Spoofing):** Đổi đuôi một file `.exe` hoặc `.zip` thành `.docx` rồi upload và gọi convert $\rightarrow$ Tika phát hiện đúng MIME type thật và hệ thống từ chối chuyển đổi với thông báo lỗi rõ ràng.
* \[ \] **Phân quyền & Soft Delete:** Thử xem bản PDF của file `DRAFT` bằng tài khoản user khác (kỳ vọng `403`), hoặc xem file đã bị soft delete (kỳ vọng `404`).

---

## 2. Xuất hóa đơn đơn hàng ra PDF (\[\[02_export_invoice_pdf\]\])

* \[ \] **Tránh N+1 Query:** Bật `spring.jpa.show-sql=true` và xuất hóa đơn của một đơn hàng có 20+ dòng sản phẩm $\rightarrow$ chỉ phát sinh 1 câu `SELECT ... JOIN FETCH` duy nhất.
* \[ \] **Định dạng & Ngắt trang:** Bảng sản phẩm kéo dài qua trang A4 thứ 2 $\rightarrow$ tiêu đề bảng (`<thead>`) tự động lặp lại ở đầu trang mới và không có dòng sản phẩm nào bị cắt đôi.
* \[ \] **Phân quyền:** User A không thể gọi API xuất hóa đơn đơn hàng của User B (trả về `403`), ngoại trừ tài khoản `ADMIN` / `STAFF`.

---

## 3. Giới hạn số lần đăng nhập sai (\[\[03_login_limit\]\])

* \[ \] **Tăng bộ đếm & Reset:** Nhập sai mật khẩu 3 lần liên tiếp $\rightarrow$ `failed_attempt` trong DB tăng lên `3`. Ở lần thứ 4 nhập đúng mật khẩu $\rightarrow$ đăng nhập thành công và `failed_attempt` tự động reset về `0`.
* \[ \] **Khóa tài khoản:** Nhập sai mật khẩu 5 lần liên tiếp $\rightarrow$ tài khoản bị khóa (`locked_until` được gán giá trị +15 phút), lần thử tiếp theo trả về lỗi `423`/`429` kèm số phút chờ còn lại (kể cả khi nhập đúng mật khẩu).
* \[ \] **Tự mở khóa:** Chỉnh `locked_until` lùi về quá khứ trong DB để test nhanh $\rightarrow$ đăng nhập lại bằng mật khẩu đúng thành công và `locked_until` trở về `null`.
* \[ \] **Chống User Enumeration:** Nhập username không tồn tại và nhập sai mật khẩu của username có thật đều trả về cùng một thông báo lỗi chung (`401`).

---

## 4. Refresh Token & Tự động Logout (\[\[04_refresh_token_logout\]\])

* \[ \] **Cấp mới token (Rotation):** Dùng `refreshToken_1` gọi `/api/v1/auth/refresh` $\rightarrow$ nhận được `accessToken_2` và `refreshToken_2`; trong DB `refreshToken_1` đã đổi thành `revoked = true`.
* \[ \] **Phát hiện dùng lại token cũ:** Thử dùng lại `refreshToken_1` thêm một lần nữa $\rightarrow$ hệ thống từ chối (`401`) và thu hồi toàn bộ refresh token đang hoạt động của user đó.
* \[ \] **Tự động Logout khi hết hạn:** Chỉnh `expiry_date` của Refresh Token về quá khứ trong DB $\rightarrow$ gọi `/api/v1/auth/refresh` trả về `401 Unauthorized`, bản ghi token hết hạn bị xóa khỏi DB và cookie bị xóa (`maxAge=0`).
* \[ \] **Logout chủ động:** Gọi `/api/v1/auth/logout` $\rightarrow$ Refresh Token bị đánh dấu `revoked = true` và không thể dùng để xin Access Token mới nữa.