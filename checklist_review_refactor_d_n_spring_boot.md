# Checklist Review & Refactor Dự Án `spring_boot_practice`

Tài liệu này tổng hợp các lỗi logic, lỗ hổng bảo mật, phần còn thiếu và các điểm cần tối ưu trong dự án hiện tại. Bạn có thể tick `[x]` sau khi hoàn thành từng hạng mục.
---

## 1. Ưu tiên cao (P0) — Lỗ hổng bảo mật & Gãy logic luồng Auth

### 1.1. Vá lỗ hổng hoán đổi token (Token Confusion)
- [ ] **File:** `JwtServices.java`
  - Thêm claim `.claim("type", isRefresh ? "REFRESH" : "ACCESS")` khi build `JWTClaimsSet` trong `generateToken()`.
  - Trong `verifyToken()`: Bắt buộc kiểm tra `type` phải là `"ACCESS"` (nếu là `"REFRESH"` thì trả về `false` ngay).
  - Trong `parseAndVerifyToken()` (dành cho Refresh Token): Bắt buộc kiểm tra `type` phải là `"REFRESH"` (nếu là `"ACCESS"` thì ném `UnauthorizedException`).
  - Khôi phục thời hạn Access Token từ `15 giây` lên `5–15 phút` sau khi test xong.

### 1.2. Sửa thứ tự và bảo mật trong hàm `logout()`
- [x] **File:** `AuthServiceImpl.java` ✅ 2026-12-03
  - **Đưa lệnh xóa Refresh Token lên trước:** Hiện tại lệnh `if (expirationTime.before(new Date())) return;` nằm trước `deleteById`, khiến khi Access Token hết hạn thì Refresh Token 7 ngày không bị xóa khỏi Redis.
  - **Xác thực chữ ký khi logout:** Dùng hàm có kiểm tra chữ ký (`MACVerifier`) thay vì chỉ `parseToken()` để tránh bị giả mạo `jti` phá phiên người khác.
  - Chỉ lưu Access Token vào Blacklist khi `accessExpirationTime.after(new Date())`.
- [x] **File:** `AuthController.java` ✅ 2026-12-03
  - Sửa `authHeader.replace("Bearer", "")` thành `authHeader.substring(7).trim()` (hoặc `replace("Bearer ", "").trim()`) để tránh sót khoảng trắng đầu chuỗi.
  - Xóa dòng `log.info("token:{}", authHeader)` để không làm lộ token nhạy cảm ra file log.

### 1.3. Chuẩn hóa mã lỗi `401 Unauthorized` cho Frontend Silent Refresh
- [x] **File:** `JwtDecoderConfiguration.java` ✅ 2026-12-03
  - Đổi `throw new RuntimeException("Invalid Token");` thành `throw new JwtException("Invalid or expired token");` để Spring Security trả đúng mã `401` thay vì `500`.
- [x] **File:** `JwtServices.java` & `AuthServiceImpl.java` ✅ 2026-12-03
  - Đổi các `RuntimeException` / `ResourceNotFoundException` trong luồng `parseAndVerifyToken()` và `refreshToken()` (khi token sai, hết hạn, hoặc không có trong Redis) sang `UnauthorizedException` (`401`).

---

## 2. Ưu tiên trung bình (P1) — Lỗi logic nghiệp vụ & Xử lý ngoại lệ

### 2.1. Tối ưu & chống Deadlock trong `Order`
- [x] **File:** `OrderServiceImpl.java` ✅ 2026-12-03
  - **Đưa truy vấn `staffRepo.findByStaffCode(...)` ra ngoài vòng lặp `for`** để tránh lặp lại N câu query DB cho cùng một đơn hàng.
  - **Đổi `new LinkedHashMap<>()` thành `new TreeMap<>()`** cho biến `mergedItems` để luôn khóa tồn kho (`PESSIMISTIC_WRITE`) theo thứ tự `productId` tăng dần, triệt tiêu nguy cơ Deadlock khi 2 user đặt trùng sản phẩm ngược thứ tự.
- [x] **File:** `OrderController.java` ✅ 2026-12-03
  - Đổi kiểu trả về của `getOrderById()` từ Entity `Eorder` sang `ResponseEntity<OrderResponseDTO>` (map qua `OrderMapper`) để tránh lỗi `LazyInitializationException` và không lộ cấu trúc DB.

### 2.2. Sửa lỗi tiềm ẩn ở `Staff`, `User` & `Models`
- [x] **File:** `StaffServiceImpl.java` ✅ 2026-12-03
  - Trong `getByStaffCode()`: Đổi `if (staff.getIsActive())` thành `if (Boolean.TRUE.equals(staff.getIsActive()))` để tránh `NullPointerException`; nếu nhân viên không còn hoạt động nên ném `ResourceNotFoundException` thay vì trả về `200 OK` với body `null`.
  - Trong `createStaff()`: Kiểm tra sự tồn tại của `User` qua `userRepo.findById(staffRequestDto.getUserId())` trước khi lưu `Staff`.
- [x] **File:** `UserServiceImpl.java` ✅ 2026-12-03
  - Bổ sung kiểm tra trùng `userName`, `email` và `trim()` dữ liệu trong `createUser()` tương tự `AuthServiceImpl.register()` (hoặc gom chung logic tạo user).
- [x] **File:** `PurchaseDetail.java` ✅ 2026-12-03
  - Đổi kiểu `private double price;` sang `private BigDecimal price;` để đồng nhất với `OrderDetail` và tránh sai số tiền tệ.

### 2.3. Bổ sung Exception Handler & Validation còn thiếu
- [ ] **File:** `GlobalExceptionHandler.java`
  - Thêm `@ExceptionHandler(GeneralException.class)` trả về `400 Bad Request` (cho lỗi hết tồn kho).
  - Thêm `@ExceptionHandler(DisabledException.class)` trả về `403 Forbidden` (cho tài khoản bị khóa).
- [ ] **File:** `LogoutRequestDTO.java`
  - Thêm `@NotBlank` cho trường `refreshToken`.

---

## 3. Ưu tiên cải thiện kiến trúc (P2) — Chống Over-engineering & Hoàn thiện Security

### 3.1. Chuyển Redis sang `StringRedisTemplate` (Khuyên dùng)
> Lý do: `@RedisHash` tạo thêm Set tổng `jwt_token` gây rò rỉ RAM khi key con hết hạn TTL mà ID trong Set không tự xóa, đồng thời dễ xung đột với JPA Repository.
- [ ] Xóa `RedisToken.java`, `RedisRepo.java`, `RedisConfiguration.java`.
- [ ] Sửa `application.yaml` từ `data.redis.*` sang chuẩn Spring Boot `spring.data.redis.host` và `spring.data.redis.port`.
- [ ] Inject `StringRedisTemplate` vào `AuthServiceImpl` và `JwtServices`:
  - Lưu Whitelist: `stringRedisTemplate.opsForValue().set("rt:" + jti, "1", Duration.ofSeconds(ttl))`
  - Lưu Blacklist: `stringRedisTemplate.opsForValue().set("bl:" + jti, "1", Duration.ofSeconds(ttl))`
  - Kiểm tra: `Boolean.TRUE.equals(stringRedisTemplate.hasKey(...))`
  - Xóa: `stringRedisTemplate.delete("rt:" + jti)`

### 3.2. Tối ưu `JwtDecoderConfiguration` & Hoàn thiện `SecurityConfig`
- [ ] **File:** `JwtDecoderConfiguration.java`
  - Khởi tạo `NimbusJwtDecoder` 1 lần duy nhất dạng `@Bean` (thread-safe) và dùng `OAuth2TokenValidator<Jwt>` để kiểm tra `type == ACCESS` + Blacklist trên Redis, tránh giải mã và verify chữ ký HS512 hai lần trên mỗi request.
- [ ] **File:** `SecurityConfig.java`
  - Thêm `.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))`.
  - Cấu hình `CorsConfigurationSource` nếu chuẩn bị ghép với Frontend (React/Vite/Vue).
  - Triển khai **RBAC**: Gắn claim `role` vào JWT, cấu hình `JwtAuthenticationConverter`, và phân quyền các endpoint (`/api/v1/staff/**`, `/api/v1/user/**`, `/api/v1/order/**`) theo vai trò `ADMIN`, `STAFF`, `CUSTOMER`.
- [ ] **File:** `application.yaml`
  - Chuyển `jwt.secret-key` ra file `.env` (`${JWT_SECRET_KEY}`) thay vì hardcode.

---

## 4. Dọn dẹp code thừa & Chuẩn hóa đặt tên (P3)

- [x] **File:** `pom.xml` ✅ 2026-12-03
  - Xóa dependency trùng `spring-boot-starter-webmvc` (đã có `spring-boot-starter-web`).
  - Xóa dependency thừa `io.lettuce:lettuce-core` (đã đi kèm trong `spring-boot-starter-data-redis`).
- [ ] **Dọn code thừa:**
  - `JwtServices.java`: Sửa dòng `JwtInfo.builder().jwtId(token).jwtId(jwtId)` (gọi `.jwtId()` 2 lần).
  - `LogoutRequestDTO.java`: Bỏ `@Getter`, `@Setter` (đã có `@Data`).
  - `OrderMapper.java`, `StaffMapper.java`, `UserMapper.java`: Xóa `INSTANCE = Mappers.getMapper(...)` vì đã dùng Spring DI (`componentModel = "spring"`).
  - Xóa file rỗng `DepartmentServices.java` (nếu chưa dùng).
  - Xóa các method trùng với `JpaRepository`: `UserRepo.findAll()`, `CustomerRepo.findByCustomerId()`, `DepartmentRepo.findByDepartmentId()`.
  - Xóa code comment dài ở `Department.java`, `Staff.java`, `StaffMapper.java` và các import không dùng ở `User.java`, `AuthServiceImpl.java`.
- [ ] **Sửa lỗi chính tả & quy ước đặt tên:**
  - `authReponseDTO` $\rightarrow$ `AuthResponseDTO`
  - `Eorder.OrderStatus.deliverd` $\rightarrow$ `delivered`
  - `Shipment.deliverdAt` $\rightarrow$ `deliveredAt`, `Shipment.ShippedAt` $\rightarrow$ `shippedAt`
  - `Supplier.supplier_id` $\rightarrow$ `supplierId`
  - `OrderMapper.caculateTotal` $\rightarrow$ `calculateTotal`
  - `OrderRequestDTO`: `"Order items must be be empty"` $\rightarrow$ `"Order items must not be empty"`
  - `StaffRequestDTO`: `@Size(max = 250, message = "Staff name must not exceed 25 characters")` $\rightarrow$ sửa message thành `250 characters`.