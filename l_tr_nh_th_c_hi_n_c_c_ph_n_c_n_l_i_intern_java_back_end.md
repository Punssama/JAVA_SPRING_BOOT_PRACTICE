---
title: Lộ Trình Thực Hiện Các Phần Còn Lại (Intern Java Back-end)
tags:
  - spring-boot
  - java-backend
  - intern-roadmap
  - checklist
created: 2026-12-03
project: spring_boot_practice
---

# Danh Sách Công Việc Còn Lại — Lộ Trình Intern Java Back-end

Tài liệu gom toàn bộ các hạng mục còn thiếu của dự án `spring_boot_practice` so với lộ trình 11 tuần, sắp xếp theo mức độ ưu tiên từ **P0** đến **P3**.

## Tổng quan mức độ ưu tiên

| Mức độ                  | Nhóm công việc                                                           | Thuộc lộ trình          | Đầu ra cần đạt                                                                    |
| :---------------------- | :----------------------------------------------------------------------- | :---------------------- | :-------------------------------------------------------------------------------- |
| **P0 — Làm ngay**       | Vá lỗi Security/RBAC tồn đọng & bảo mật `.env`                           | Tuần 10 & 11            | Hệ thống Auth + phân quyền chạy sạch, không trả sai mã `500`/`403`                |
| **P1 — Cốt lõi GĐ2**    | CRUD `Product`, `Customer` + Paging/Sorting + Swagger + Custom Validator | Tuần 7, 8 & Bài tập GĐ2 | Đủ API theo đề bài, phân trang/sắp xếp chuẩn, test được trên Swagger              |
| **P2 — Kiểm thử & Git** | Unit Test tầng Service + Bài tập nhánh `feature/discount-logic`          | Tuần 10 & Tuần 11 (GĐ3) | Test xanh cho `Order`/`Auth`, hoàn thành PR, xử lý conflict, Conventional Commits |
| **P3 — Nâng cao**       | Thymeleaf + Gửi Email HTML xác nhận đơn hàng                             | Tuần 10                 | Render được HTML bằng Thymeleaf và gửi mail đơn hàng qua SMTP                     |

---

## P0: Chốt sạch lỗi tồn đọng trong Security & Auth

> [!IMPORTANT]
> Xử lý dứt điểm nhóm này trước khi thêm tính năng mới để tránh gãy luồng phân quyền và bảo mật khi review code.

- [x] **Sửa `Role.java` và `Permission.java`:** ✅ 2026-12-03
  - Xóa các quyền bị khai báo trùng trong `Set.of(...)` ở `STAFF`, `MANAGER`, `ADMIN` (đang gây lỗi khởi tạo enum `IllegalArgumentException`).
  - Sửa lỗi chính tả `"user:delte"` thành `"user:delete"` trong `Permission.java`.
- [x] **Sửa `@PreAuthorize` trên các Controller:** ✅ 2026-12-03
  - `StaffController`: đổi `hasAuthority('MANAGER')` sang `hasAuthority('staff:read')` / `staff:create` / `staff:update` / `staff:delete` (hoặc dùng `hasRole('MANAGER')`).
  - `OrderController`: đổi `hasAuthority('USER')` ở `getAllOrders()` sang `hasAuthority('order:read')`; bổ sung `@PreAuthorize` cho `getOrderById` và `placeOrder`.
  - `AdminController` & `UserController`: bổ sung `@PreAuthorize("hasRole('ADMIN')")` (hoặc theo `user:*`).
  - Sửa `AdminController.createUser()` trả về `UserResponseDTO` thay vì trả thẳng Entity `User` (đang làm lộ `userPasswordHash`).
- [x] **Bổ sung handler trong `GlobalExceptionHandler.java`:** ✅ 2026-12-03
  - Thêm `@ExceptionHandler(AccessDeniedException.class)` trả về `403 Forbidden`.
  - Thêm `@ExceptionHandler(DisabledException.class)` trả về `403 Forbidden`.
  - Thêm `@ExceptionHandler(GeneralException.class)` trả về `400 Bad Request` (cho lỗi hết tồn kho).
- [x] **Sửa so sánh chuỗi trong `JwtServices.java`:** ✅ 2026-12-03
  - Đổi `jwtType == "REFRESH"` và `jwtType == "ACCESS"` sang `"REFRESH".equals(jwtType)` và `"ACCESS".equals(jwtType)`.
  - Tách rõ hàm verify cho `logout()` (kiểm tra chữ ký, đúng `type`, không ném lỗi khi Access Token đã hết hạn) để không chặn nhầm khi gọi logout.
- [x] **Bảo mật `jwt.secret-key`:** ✅ 2026-12-03
  - Đưa secret key từ `application.yaml` ra file `.env` dưới dạng `${JWT_SECRET_KEY}`.
  - Kiểm tra chắc chắn `.gitignore` đã chặn `.env`.

---

## P1: Hoàn thiện phần bắt buộc của Bài tập lớn Giai đoạn 2

- [x] **CRUD cho `Product` (Sản phẩm):** ✅ 2026-12-06
  - Tạo `ProductRequestDTO` (có `@NotBlank`, `@Positive` cho giá, `@Min(0)` cho tồn kho) và `ProductResponseDTO`.
  - Tạo `ProductMapper`, `ProductServices`, `ProductServiceImpl`, `ProductController`.
  - Bổ sung nhóm quyền `PRODUCT_READ`, `PRODUCT_CREATE`, `PRODUCT_UPDATE`, `PRODUCT_DELETE` vào `Permission` và gán cho các `Role` phù hợp.
- [x] **CRUD cho `Customer` (Khách hàng):** ✅ 2026-12-08
  - Tạo `CustomerRequestDTO`, `CustomerResponseDTO`, `CustomerMapper`, `CustomerServices`, `CustomerServiceImpl`, `CustomerController`.
  - Bổ sung phân quyền cho nhóm API khách hàng.
- [ ] **Phân trang & Sắp xếp (Paging & Sorting — Tuần 8):**
  - Nâng cấp `GET /api/v1/product`, `GET /api/v1/order`, `GET /api/v1/staff` nhận `Pageable` (`?page=0&size=10&sort=price,desc`).
  - Trả về `Page<...>` hoặc tạo `PageResponseDTO<T>` gọn gồm `content`, `pageNumber`, `pageSize`, `totalElements`, `totalPages`.
  - Viết thêm 1 method/endpoint mẫu dùng **custom paging bằng `LIMIT`/`OFFSET`** để bao trọn lý thuyết Tuần 8.
- [x] **Hoàn thiện Swagger UI (Tuần 8):** ✅ 2026-12-08
  - Mở thêm `"/v3/api-docs/**"`, `"/swagger-ui.html"` trong `SecurityConfig.java` để Swagger tải được JSON spec mà không dính `401`.
  - Tạo `OpenApiConfig` cấu hình `SecurityScheme` kiểu `HTTP Bearer JWT` để nhập Access Token ngay trên giao diện Swagger UI.
- [ ] **Custom Validator (Tuần 7):**
  - Tạo tối thiểu 1 annotation validation tự định nghĩa (`@Constraint` + `ConstraintValidator`), ví dụ `@StrongPassword` cho `UserRequestDTO` hoặc `@ValidStaffCode` cho `StaffRequestDTO`.

---

## P2: Unit Testing & Quy trình Git (Giai đoạn 3 — Tuần 11)

- [ ] **Unit Test tầng Service với JUnit 5 & Mockito (Tuần 10):**
  - `OrderServiceImplTest`:
    - Test `placeOrder()` thành công: kiểm chứng tồn kho (`stock`) giảm đúng số lượng và `orderRepo.save()` được gọi đúng 1 lần.
    - Test `placeOrder()` thất bại: tồn kho không đủ ném `GeneralException` và không gọi `save()`.
    - Test không tìm thấy `Customer` / `Product` / `Staff` ném `ResourceNotFoundException`.
  - `AuthServiceImplTest`:
    - Test `login()`: thành công, sai mật khẩu (`UnauthorizedException`), tài khoản bị khóa (`DisabledException`).
    - Test `register()`: thành công, trùng username/email (`DuplicateResourceException`).
    - Test `refreshToken()`: token hợp lệ có trong Redis vs token bị thu hồi không còn trong Redis.
- [ ] **Bài tập thực hành Git (Tuần 11):**
  - Tổ chức nhánh chuẩn: `main` $\leftarrow$ `develop` $\leftarrow$ `feature/...`.
  - Tạo nhánh `feature/discount-logic`: triển khai tính năng **giảm giá 10% cho đơn hàng có tổng tiền lớn hơn `1.000.000`** kèm Unit Test kiểm chứng cả 2 nhánh (dưới và trên 1 triệu).
  - Đặt lịch sử commit theo chuẩn **Conventional Commits** (`feat(order): ...`, `fix(auth): ...`, `refactor(...): ...`, `test(order): ...`).
  - Tạo Pull Request để mentor review; giả lập chỉnh sửa cùng dòng code trên `main` để thực hành xử lý **merge conflict** (và phân biệt `git merge` với `git rebase`).

---

## P3: Các chủ đề nâng cao còn lại (Tuần 10)

> [!TIP]
> Gộp chung **Thymeleaf** và **Gửi Email** thành một luồng nghiệp vụ thực tế (gửi mail HTML xác nhận đơn hàng ngay khi đặt hàng thành công) để bài làm có chiều sâu và thực tiễn hơn.

- [ ] **Cài đặt dependencies:**
  - Thêm `spring-boot-starter-thymeleaf` và `spring-boot-starter-mail` vào `pom.xml`.
- [ ] **Cấu hình SMTP:**
  - Cấu hình `spring.mail.*` trong `application.yaml` (dùng Mailtrap để test hoặc Gmail App Password; lưu thông tin mật khẩu trong `.env`).
- [ ] **Template Engine (Thymeleaf):**
  - Tạo file `src/main/resources/templates/order-confirmation.html` sử dụng `th:text`, `th:each`, `th:if` để hiển thị mã đơn, thông tin khách hàng, bảng sản phẩm và tổng tiền.
  - Tạo 1 `@Controller` nhỏ trả trực tiếp view HTML từ server (ví dụ `GET /orders/{id}/view` dùng `Model`) để bao trọn phần server-side rendering.
- [ ] **Service gửi Email HTML:**
  - Viết `MailService` sử dụng `JavaMailSender` + `MimeMessageHelper` + `TemplateEngine` của Thymeleaf để render HTML và gửi mail.
  - Bật `@EnableAsync` và gắn `@Async` cho hàm gửi mail khi gọi từ `OrderServiceImpl.placeOrder()` để API đặt hàng không bị chậm.