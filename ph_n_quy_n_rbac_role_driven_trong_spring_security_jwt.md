---
title: Giải Thích Chi Tiết Phân Quyền Role-Driven RBAC (Spring Security & JWT)
tags:
  - spring-boot
  - spring-security
  - jwt
  - rbac
  - study-notes
created: 2026-12-03
---

# Giải Thích Chi Tiết Phân Quyền Role-Driven RBAC

Tài liệu này giải thích bản chất từng dòng code trong cơ chế **Role-Driven RBAC** (JWT chỉ mang tên `role`, còn Spring Security tự suy ra tập `Permission` tương ứng).

---

## 1. Bức tranh tổng quan (Ví dụ tòa nhà công ty)

Trước khi đọc code, hãy hình dung toàn bộ luồng bảo mật giống như việc **đi vào một tòa nhà công ty**:

* **JWT (Token)** là **thẻ từ nhân viên** — trên thẻ chỉ in gọn tên (`sub`) và chức vụ (`role: STAFF`).
* **`JwtDecoder`** là **máy quét thẻ ngoài cổng** — kiểm tra thẻ có phải do công ty in ra không (chữ ký), còn hạn không, có bị báo mất không (Redis Blacklist).
* **`JwtAuthenticationConverter`** là **bác bảo vệ cầm bảng quy định** — đọc chữ `STAFF` trên thẻ, tra bảng quy định (`Role` enum) xem chức vụ đó được cấp những chìa khóa nào, rồi đeo chùm chìa khóa đó lên người bạn (`SecurityContext`).
* **`@PreAuthorize`** là **ổ khóa điện tử ở từng cửa phòng** (từng API) — muốn mở phòng `DELETE /staff` thì trên người bắt buộc phải có chìa khóa `staff:delete`.

---

## 2. File `Role.java` — Bảng quy định chức vụ & chùm chìa khóa

```java
@Getter
@RequiredArgsConstructor
public enum Role {
    CUSTOMER(Set.of(
            ORDER_CREATE,
            ORDER_READ
    )),
    STAFF(Set.of(
            ORDER_CREATE,
            ORDER_READ,
            STAFF_READ
    )),
    ADMIN(Set.of(
            ORDER_CREATE, ORDER_READ,
            STAFF_READ, STAFF_CREATE, STAFF_UPDATE, STAFF_DELETE,
            USER_READ, USER_CREATE
    ));

    private final Set<Permission> permissions;

    public Collection<GrantedAuthority> getGrantedAuthorities() {
        List<GrantedAuthority> authorities = this.permissions.stream()
                .map(p -> (GrantedAuthority) new SimpleGrantedAuthority(p.getValue()))
                .collect(Collectors.toList());
        authorities.add(new SimpleGrantedAuthority("ROLE_" + this.name()));
        return authorities;
    }
}
```

### Phân tích các chi tiết quan trọng

1. **Tại sao dùng `Set.of(...)` mà không dùng `List.of(...)`?**
   * Quyền của một vai trò không bao giờ trùng lặp và không quan trọng thứ tự.
   * `Set.of(...)` tạo ra tập **bất biến (immutable)** — không ai có thể vô tình gọi `.add()` hay `.clear()` làm hỏng cấu hình quyền lúc ứng dụng đang chạy.
2. **Tại sao kiểu trả về phải là `Collection<GrantedAuthority>`?**
   * Spring Security là framework tổng quát, nó không biết enum `Permission` hay `Role` của bạn là gì.
   * Ngôn ngữ chung duy nhất Spring Security hiểu về "một quyền" là interface **`GrantedAuthority`** (bên trong chỉ có 1 hàm `getAuthority()` trả về `String`).
3. **`SimpleGrantedAuthority` là gì?**
   * Vì `GrantedAuthority` là interface nên không `new` trực tiếp được. `SimpleGrantedAuthority` là class "vỏ bọc" đơn giản nhất của Spring: truyền chuỗi `"staff:read"` vào là thành một `GrantedAuthority` hợp lệ.
4. **Tại sao phải ép kiểu `(GrantedAuthority)` và dùng `.collect(Collectors.toList())`?**
   * **Ép kiểu:** Trong Java Generics, `List<SimpleGrantedAuthority>` không gán thẳng sang `List<GrantedAuthority>` được, nên cần ép kiểu `(GrantedAuthority)` trong `.map(...)`.
   * **Bẫy Java 16+:** Nếu dùng `.toList()` thay vì `.collect(Collectors.toList())`, Java trả về một **List không thể chỉnh sửa (unmodifiable)**. Ngay dòng sau gọi `authorities.add(...)` sẽ văng lỗi `UnsupportedOperationException`.
5. **Tại sao cộng thêm `"ROLE_" + this.name()`?**
   * `@PreAuthorize("hasAuthority('staff:read')")` $\rightarrow$ Spring tìm chính xác chuỗi **`"staff:read"`**.
   * `@PreAuthorize("hasRole('STAFF')")` $\rightarrow$ Spring **tự động cộng thêm tiền tố `ROLE_`** rồi mới tìm chuỗi **`"ROLE_STAFF"`**.
   * Nhờ thêm `"ROLE_STAFF"` vào danh sách, bạn có thể dùng linh hoạt cả `hasAuthority(...)` lẫn `hasRole(...)` ở Controller.

---

## 3. File `JwtServices.java` — In thông tin lên thẻ từ

```java
JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
        .subject(user.getUserName())
        .claim("role", user.getUserRole().toUpperCase())
        .claim("type", isRefresh ? "REFRESH" : "ACCESS")
        .jwtID(jwtId)
        .issueTime(issueTime)
        .expirationTime(expiredTime)
        .build();
```

* **`.claim("role", user.getUserRole().toUpperCase())`:** Luôn ép viết hoa để phòng trường hợp dữ liệu dưới DB bị nhập lộn xộn (`"staff"`, `"Staff"`), đảm bảo khớp 100% với tên hằng số trong `enum Role`.
* **Lợi ích của Role-Driven:** Không nhét cả chục permission vào JWT giúp HTTP Header luôn nhẹ. Đồng thời khi bạn thêm/bớt quyền cho `STAFF` trong code và deploy lại, nhân viên lập tức ăn quyền mới ngay ở request tiếp theo mà không cần chờ token cũ hết hạn.

---

## 4. File `SecurityConfig.java` — Phòng điều khiển trung tâm

```java
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtDecoderConfiguration jwtDecoderConfiguration;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .decoder(jwtDecoderConfiguration)
                                .jwtAuthenticationConverter(jwtAuthenticationConverter())
                        )
                );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            String roleName = jwt.getClaimAsString("role");
            if (roleName == null || roleName.isBlank()) {
                return List.of();
            }
            try {
                return Role.valueOf(roleName.toUpperCase()).getGrantedAuthorities();
            } catch (IllegalArgumentException e) {
                return List.of();
            }
        });
        return converter;
    }
}
```

### Giải thích từng phần

> [!WARNING] Bẫy quên `@EnableMethodSecurity`
> `@EnableMethodSecurity` là **công tắc nguồn** kích hoạt `@PreAuthorize`. Nếu quên dòng này, Spring Boot **không báo lỗi** mà chỉ âm thầm bỏ qua mọi `@PreAuthorize` trên Controller!

* **`SessionCreationPolicy.STATELESS`:** Tắt cơ chế tạo `HttpSession` / `JSESSIONID` mặc định của Spring Security vì dùng JWT thì mỗi request đã tự mang theo danh tính rồi, không cần tốn RAM server lưu session.
* **Dây chuyền `.decoder(...)` $\rightarrow$ `.jwtAuthenticationConverter(...)`:**
  1. `JwtDecoderConfiguration.decode()` xác thực chữ ký, hạn dùng, check Redis Blacklist $\rightarrow$ trả ra object `Jwt`.
  2. `jwtAuthenticationConverter()` nhận object `Jwt` đó để suy ra danh sách quyền và nạp vào `SecurityContext`.
* **Tư duy lập trình phòng thủ (Defensive Programming) trong `jwtAuthenticationConverter()`:**
  * **Tại sao phải truyền Lambda `jwt -> { ... }`?** Mặc định Spring chỉ đi tìm claim `"scope"` hoặc `"scp"`. Vì ta lưu quyền ở claim `"role"`, ta ghi đè lại bộ đọc mặc định bằng logic riêng.
  * **Check `roleName == null || roleName.isBlank()`:** Tránh `NullPointerException` (lỗi `500`) nếu gặp token cũ thiếu claim `role`. Trả về `List.of()` (0 quyền) để hệ thống từ chối lịch sự bằng `403 Forbidden`.
  * **Bọc `try-catch (IllegalArgumentException)` quanh `Role.valueOf(...)`:** Phòng trường hợp DB có một tên role lạ không tồn tại trong enum (ví dụ `"SUPER_BOSS"`), server không bị sập `500` mà trả về `List.of()` $\rightarrow$ `403 Forbidden`.

---

## 5. Trace thực tế khi `@PreAuthorize` hoạt động

```java
@DeleteMapping("/{code}")
@PreAuthorize("hasAuthority('staff:delete')")
public ResponseEntity<Void> deleteStaff(@PathVariable String code) { ... }
```

Nhờ `@EnableMethodSecurity`, Spring dùng **Spring AOP (Proxy)** bọc một lớp vỏ vô hình quanh `StaffController`.

**Tình huống:** Tài khoản `STAFF` gọi `DELETE /api/v1/staff/NV01`.

1. **Filter (Ngoài cổng):** `JwtDecoderConfiguration` kiểm tra chữ ký, hạn dùng và Redis Blacklist $\rightarrow$ hợp lệ, trả ra `Jwt` chứa `"role": "STAFF"`.
2. **Converter (Quầy lễ tân):** Lambda đọc `"STAFF"`, gọi `Role.STAFF.getGrantedAuthorities()`, lấy ra 4 quyền `["order:create", "order:read", "staff:read", "ROLE_STAFF"]` và lưu vào `SecurityContextHolder` của luồng hiện tại.
3. **Proxy (Trước cửa hàm `deleteStaff`):** Lớp vỏ AOP chặn request **trước khi dòng code đầu tiên trong `deleteStaff()` kịp chạy**. Nó mở `SecurityContextHolder` kiểm tra xem có `'staff:delete'` không.
4. **Kết quả:** Không có! Proxy lập tức ném `AuthorizationDeniedException` (con của `AccessDeniedException`). Hàm `deleteStaff()` không bao giờ được chạy, `GlobalExceptionHandler` bắt lỗi và trả về **`403 Forbidden`**.

---

## 6. Câu hỏi tự kiểm tra tư duy

> [!QUESTION] Tình huống thực tế
> Nếu bạn đổi `user_role` của một tài khoản từ `CUSTOMER` lên `ADMIN` trực tiếp trong PostgreSQL, thì với **Access Token mà tài khoản đó vừa nhận được 1 phút trước**, họ đã gọi được API `DELETE /api/v1/staff/NV01` ngay lập tức chưa — và vì sao?