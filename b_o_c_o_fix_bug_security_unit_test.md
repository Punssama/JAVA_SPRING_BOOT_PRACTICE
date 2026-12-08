---
title: Báo Cáo Chi Tiết Fix Bug, Security & Unit Test
project: spring_boot_practice
date: 2026-12-08
tags:
  - spring-boot
  - code-review
  - security
  - unit-test
  - bug-fix
status: completed
---

# Báo Cáo Chi Tiết Fix Bug, Security & Unit Test (`spring_boot_practice`)

> [!ABSTRACT] Tóm tắt đợt cập nhật
> Đợt cập nhật này xử lý triệt để các lỗi logic/flow trên 6 module (`Auth`, `User/Admin`, `Product`, `Order`, `Customer`, `Staff`), khôi phục hoàn toàn lớp bảo mật **Spring Security** (`authenticated` + `@EnableMethodSecurity`) và bổ sung bộ **Unit Test** độc lập cho tầng Service bằng JUnit 5 & Mockito.

---

## 1. Chi Tiết Các File Đã Sửa Lỗi

### 1.1. Nhóm Bảo Mật (Security) & Luồng Xác Thực (Auth)

| File                                     | Lỗi cũ / Thiếu sót                                                                                                                                                  | Thay đổi đã áp dụng                                                                                                                                                                                           |
| :--------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------ | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `Configs/SecurityConfig.java`            | Comment `@EnableMethodSecurity`; để `.anyRequest().permitAll()`; thiếu cấu hình `STATELESS`.                                                                        | Bật lại `@EnableMethodSecurity`; đổi thành `.anyRequest().authenticated()`; tách `/api/v1/auth/logout` khỏi `PUBLIC_ENDPOINTS`; thêm `SessionCreationPolicy.STATELESS`.                                       |
| `Configs/JwtDecoderConfiguration.java`   | Khởi tạo lazy `NimbusJwtDecoder` bên trong hàm `decode()` (không thread-safe).                                                                                      | Chuyển sang khởi tạo 1 lần duy nhất trong `@PostConstruct init()`.                                                                                                                                            |
| `Enums/Permission.java` & `Role.java`    | Thiếu nhóm quyền cho `Customer`; `CUSTOMER` chưa có `product:read`; `STAFF` chưa có `order:read`.                                                                   | Bổ sung `CUSTOMER_READ/CREATE/UPDATE/DELETE` và phân bổ lại quyền hợp lý cho `CUSTOMER`, `STAFF`, `MANAGER`, `ADMIN`.                                                                                         |
| `exceptions/GlobalExceptionHandler.java` | Import nhầm `java.nio.file.AccessDeniedException`; thiếu handler cho thiếu header.                                                                                  | Đổi sang `org.springframework.security.access.AccessDeniedException`; bổ sung `@ExceptionHandler(MissingRequestHeaderException.class)` trả về `401 Unauthorized`.                                             |
| `DTOs/requests/LogoutRequestDTO.java`    | Thiếu ràng buộc validation.                                                                                                                                         | Thêm `@NotBlank` cho trường `refreshToken`.                                                                                                                                                                   |
| `services/JwtServices.java`              | `verifyAccessToken()` query Redis trước khi verify chữ ký; `logout` dùng `parseToken()` không kiểm tra chữ ký; ném `JwtException`/`RuntimeException` thay vì `401`. | Verify chữ ký HMAC-SHA512 trước khi tra Redis; kiểm tra chặt claim `type` (`ACCESS`/`REFRESH`); thêm `parseAndVerifySignatureAllowExpired()` cho luồng logout; chuẩn hóa ném `UnauthorizedException` (`401`). |
| `services/impl/AuthServiceImpl.java`     | `refreshToken()` trả `404` khi token bị thu hồi; `logout()` chưa kiểm tra `ttl > 0`.                                                                                | Chuẩn hóa lỗi token sai/bị thu hồi sang `UnauthorizedException` (`401`); xóa `refreshToken` trước rồi mới lưu `accessToken` còn hạn (`ttl > 0`) vào blacklist; sửa lỗi chính tả thông báo.                    |
| `controllers/AuthController.java`        | `logout()` không ẩn `@RequestHeader("Authorization")` khiến Swagger UI bị lỗi; trả về `void`.                                                                       | Thêm `@Parameter(hidden = true)` để Swagger dùng Bearer token từ nút **Authorize**; xử lý cắt tiền tố `"Bearer "` an toàn; trả về `204 No Content`.                                                           |

---

### 1.2. Nhóm Quản Trị (`Admin` & `User`)

| File | Lỗi cũ / Thiếu sót | Thay đổi đã áp dụng |
| :--- | :--- | :--- |
| `controllers/AdminController.java` | `createUser()` trả thẳng Entity `User`, làm **lộ `userPasswordHash`** ra JSON. | Đổi kiểu trả về sang `ResponseEntity<UserResponseDTO>`. |
| `services/UserServices.java` & `UserServiceImpl.java` | Không kiểm tra trùng `userName`/`email`; không validate `userRole`; thiếu `@Transactional` ở `createUserForAdmin`. | Thêm `@Transactional`; kiểm tra trùng `userName`/`email` (`DuplicateResourceException`); validate `Role.valueOf(...)` (`GeneralException`); trả về `UserResponseDTO`. |
| `controllers/UserController.java` | Không có `@PreAuthorize`. | Bổ sung `@PreAuthorize("hasAuthority('user:create')")` và `@PreAuthorize("hasAuthority('user:read')")`. |

---

### 1.3. Nhóm Nghiệp Vụ (`Product`, `Order`, `Customer`, `Staff`)

#### Module `Product`
* **`repositories/ProductRepo.java`:**
  * Sửa lỗi nghiêm trọng trong `findByProductIdWithLock`: đổi `WHERE p.prodCode = :id` $\rightarrow$ `WHERE p.prodId = :id` và gắn `@Param("id")`.
  * Bổ sung `boolean existsByProdCode(String prodCode)`.
* **`controllers/ProductController.java`:**
  * Đổi `deleteProduct` từ `@PostMapping("/{code}")` sang chuẩn REST `@DeleteMapping("/{code}")`.
  * Mở thêm endpoint `@PutMapping("/{code}")` gắn `@PreAuthorize("hasAuthority('product:update')")`.
* **`services/ProductServices.java` & `ProductServiceImpl.java`:**
  * `createProduct()`: Chặn trùng `prodCode` (`409 Conflict`) và kiểm tra tồn tại `ProductType` qua `ProductTypeRepo`.
  * `updateProduct(code, dto)`: Nhận `ProductRequestDTO` để cập nhật thật sự `prodName`, `stock`, `price`, `isActive`, `productType`.
  * `deleteProduct()`: Đổi từ xóa cứng (`productRepo.delete`) sang **xóa mềm** (`isActive = false`) để tránh gãy khóa ngoại với `order_detail`.

#### Module `Order`
* **`DTOs/requests/OrderRequestDTO.java`:** Sửa lỗi chính tả message `"Order items must be be empty"` $\rightarrow$ `"Order items must not be empty"`.
* **`repositories/OrderRepo.java`:** Bổ sung `LEFT JOIN FETCH o.staff` trong `findByIdWithDetails` để tránh N+1 query hoặc `LazyInitializationException`.
* **`services/impl/OrderServiceImpl.java`:**
  * Xóa hằng số thừa `ALLOWED_SORT_FIELDS`.
  * `getOrderById()`: Đổi `RuntimeException` (`500`) sang `ResourceNotFoundException` (`404`).
  * `placeOrder()`: Bổ sung kiểm tra trạng thái `isActive` của `Customer`, `Staff` và `Product`; đưa bước tìm `Staff` lên **trước** vòng lặp khóa sản phẩm (fail-fast).

#### Module `Customer` & `Staff`
* **`mappers/CustomerMapper.java` & `StaffMapper.java`:** Xóa các dòng `@Mapping(source = "userId", target = "user.userId")` đang xung đột với `@Mapping(target = "user", ignore = true)` trên các hàm tạo/cập nhật.
* **`repositories/CustomerRepo.java` & `StaffRepo.java`:** Bổ sung `@EntityGraph(attributePaths = { "user" })` cho `CustomerRepo.findAll()` và `@EntityGraph(attributePaths = { "department", "user" })` cho `StaffRepo.findAll()` để chống N+1 query.
* **`services/impl/CustomerServiceImpl.java` & `StaffServiceImpl.java`:** Inject `UserRepo` để tra cứu và gán đối tượng `User` thật từ DB khi tạo mới, `PUT` và `PATCH`.
* **`controllers/CustomerController.java`:** Bổ sung đầy đủ `@PreAuthorize("hasAuthority('customer:...')")`, mở thêm `@PostMapping()` tạo mới và gắn `@Valid` cho `PUT`.

---

## 2. Kiến Trúc & Cách Viết Bộ Unit Test

> [!TIP] Nguyên tắc viết Unit Test tầng Service
> Unit Test tầng Service **không khởi động Spring Context** và **không kết nối DB/Redis thật**. Toàn bộ phụ thuộc (`Repository`, `Mapper`, `PasswordEncoder`, `JwtServices`) được giả lập bằng **Mockito** để test chạy trong vài trăm mili-giây và kiểm chứng chính xác 100% logic nghiệp vụ.

### 2.1. Cấu trúc chuẩn của một class Test (Pattern AAA)

Mỗi file test trong `src/test/java/.../services/impl/` đều tuân theo 3 bước **Arrange – Act – Assert**:

1. **Khai báo môi trường Mockito:**
   * `@ExtendWith(MockitoExtension.class)`: Kích hoạt Mockito cho JUnit 5 mà không cần `@SpringBootTest`.
   * `@Mock`: Tạo các đối tượng giả lập cho `Repo`, `Mapper`, `PasswordEncoder`...
   * `@InjectMocks`: Tự động khởi tạo class Service thật và bơm các `@Mock` vào constructor.
2. **Arrange (Chuẩn bị dữ liệu & kịch bản):**
   * Dùng `@BeforeEach void setUp()` để tạo sẵn dữ liệu mẫu (`activeCustomer`, `activeStaff`, `laptop`, `activeUser`).
   * Dùng `when(mock.method(...)).thenReturn(...)` để định nghĩa hành vi của tầng Repository/Mapper.
3. **Act & Assert (Thực thi & Kiểm chứng):**
   * Kiểm chứng giá trị trả về bằng **AssertJ** (`assertThat(...).isEqualTo(...)`).
   * Kiểm chứng ngoại lệ bằng `assertThatThrownBy(() -> ...).isInstanceOf(...)`.
   * Kiểm chứng tương tác DB bằng `verify(repo, times(1)).save(...)` hoặc `verify(repo, never()).save(any())`.
   * Dùng `ArgumentCaptor<Eorder>` để bắt đối tượng được truyền vào `save()` và kiểm tra chi tiết bên trong (như việc gộp số lượng sản phẩm trùng).

---

### 2.2. Danh sách các Test Case đã triển khai

#### 1. `OrderServiceImplTest.java` (5 test cases)
- [x] `placeOrder_Success_MergesDuplicateItemsAndDeductsStock`: Truyền 2 dòng cùng `productId = 100` (số lượng 2 và 3) $\rightarrow$ kiểm chứng tồn kho giảm đúng từ `10` xuống `5`, `orderRepo.save()` gọi đúng 1 lần và `orderDetails` được gộp còn 1 dòng có `quantity = 5`. ✅ 2026-12-08
- [x] `placeOrder_ThrowsGeneralException_WhenStockIsInsufficient`: Đặt quá tồn kho $\rightarrow$ ném `GeneralException`, tồn kho giữ nguyên `10` và **không** gọi `orderRepo.save()`. ✅ 2026-12-08
- [x] `placeOrder_ThrowsResourceNotFound_WhenCustomerNotFound`: Không tìm thấy khách hàng $\rightarrow$ ném `ResourceNotFoundException`, không chạm tới `productRepo` hay `orderRepo`. ✅ 2026-12-08
- [x] `placeOrder_ThrowsResourceNotFound_WhenStaffNotFound`: Sai `staffCode` $\rightarrow$ ném `ResourceNotFoundException`, không lưu đơn. ✅ 2026-12-08
- [x] `getOrderById_ThrowsResourceNotFound_WhenOrderDoesNotExist`: Tìm đơn không tồn tại $\rightarrow$ ném `ResourceNotFoundException` (`404`). ✅ 2026-12-08

#### 2. `AuthServiceImplTest.java` (7 test cases)
- [x] `login_Success_ReturnsTokensAndStoresRefreshWhitelist`: Đăng nhập đúng $\rightarrow$ trả đủ `accessToken`, `refreshToken` và lưu `refreshToken` vào `redisRepo`.
- [x] `login_ThrowsUnauthorized_WhenPasswordWrong`: Sai mật khẩu $\rightarrow$ ném `UnauthorizedException` và không ghi Redis. ✅ 2026-12-08
- [x] `login_ThrowsDisabled_WhenUserInactive`: Tài khoản `INACTIVE` $\rightarrow$ ném `DisabledException`. ✅ 2026-12-08
- [x] `register_Success_CreatesCustomerWithEncodedPassword`: Đăng ký mới $\rightarrow$ kiểm chứng chuẩn hóa `trim()`/`toLowerCase()`, mã hóa mật khẩu, gán role `CUSTOMER` và gọi `userRepo.save()`. ✅ 2026-12-08
- [x] `register_ThrowsDuplicate_WhenUsernameTaken`: Trùng `userName` $\rightarrow$ ném `DuplicateResourceException` và không lưu DB.
- [x] `refreshToken_ThrowsUnauthorized_WhenRevokedFromRedis`: `refreshToken` hợp lệ chữ ký nhưng đã bị xóa khỏi Redis $\rightarrow$ ném `UnauthorizedException`.
- [x] `logout_DeletesRefreshTokenAndBlacklistsActiveAccessToken`: Gọi logout $\rightarrow$ kiểm chứng xóa `refreshToken` khỏi Redis và lưu `accessToken` còn hạn vào blacklist.

#### 3. `ProductServiceImplTest.java` (5 test cases)
- [x] `getProductPaged_ReturnsOneBasedPageMetadata`: Kiểm chứng chuyển đổi trang sang hệ 1-based (`page = 1`), `totalPages = 3`, `hasNext = true`, `hasPrevious = false`.
- [x] `getProductPaged_WithKeyword_CallsSearchMethod`: Có `keyword` $\rightarrow$ kiểm chứng `trim()` chuỗi và gọi đúng hàm `findByIsActiveTrueAndProdNameContainingIgnoreCase`.
- [x] `getProductPaged_ThrowsGeneralException_WhenSortByInvalid`: Truyền `sortBy` ngoài whitelist $\rightarrow$ ném `GeneralException`.
- [x] `deleteProduct_SoftDeletesActiveProduct`: Kiểm chứng xóa mềm (`isActive = false`) và gọi `productRepo.save()`.
- [x] `deleteProduct_ThrowsNotFound_WhenCodeMissing`: Xóa mã sản phẩm không tồn tại $\rightarrow$ ném `ResourceNotFoundException`.

---

## 3. Lệnh Chạy Kiểm Thử

> [!NOTE] Lưu ý khi chạy Maven Test
> File `SpringBootPracticeApplicationTests` mặc định gắn `@SpringBootTest` sẽ yêu cầu PostgreSQL và Redis đang chạy. Để chạy riêng bộ Unit Test độc lập (nhanh, không cần DB), dùng cờ `-Dtest=...`:

```powershell
# Chạy toàn bộ 3 class Unit Test (17 test cases)
.\mvnw test -Dtest=OrderServiceImplTest,AuthServiceImplTest,ProductServiceImplTest

# Chạy riêng từng class
.\mvnw test -Dtest=OrderServiceImplTest
```