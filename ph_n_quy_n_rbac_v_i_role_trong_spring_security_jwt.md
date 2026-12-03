---
title: Phân Quyền RBAC với Role trong Spring Security 6 & JWT
tags:
  - spring-boot
  - spring-security
  - jwt
  - rbac
  - backend
created: 2026-12-03
---

# Phân Quyền RBAC với Role (Spring Security + OAuth2 Resource Server)

Tài liệu hướng dẫn triển khai phân quyền theo vai trò (`ADMIN`, `STAFF`, `CUSTOMER`) cho dự án sử dụng `spring-boot-starter-oauth2-resource-server` và JWT.

---

## 1. Gắn `role` vào Payload của JWT

Trong `JwtServices.java`, bổ sung claim `role` (và `type` để phân biệt Access/Refresh Token) khi khởi tạo `JWTClaimsSet`:

```java
JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
        .subject(user.getUserName())
        .claim("role", user.getUserRole().toUpperCase()) // "ADMIN", "STAFF", "CUSTOMER"
        .claim("type", isRefresh ? "REFRESH" : "ACCESS")
        .jwtID(jwtId)
        .issueTime(issueTime)
        .expirationTime(expiredTime)
        .build();
```

---

## 2. Cấu hình Spring Security đọc claim `"role"`

> [!NOTE] Tại sao cần `JwtAuthenticationConverter`?
> Mặc định, Spring Security `oauth2ResourceServer` chỉ đọc claim `scope` hoặc `scp` và gắn tiền tố `SCOPE_`. Nếu bạn lưu quyền trong claim `role`, bắt buộc phải cấu hình `JwtAuthenticationConverter` để ánh xạ lại.

Mở `SecurityConfig.java`:
1. Gắn `@EnableMethodSecurity` lên class để bật `@PreAuthorize`.
2. Cấu hình `SessionCreationPolicy.STATELESS`.
3. Khai báo bean `jwtAuthenticationConverter()` và gắn vào `.oauth2ResourceServer(...)`.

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
                        // Phân quyền theo nhóm URL
                        .requestMatchers("/api/v1/user/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/staff/**").hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers("/api/v1/staff/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/order/place").hasAnyRole("CUSTOMER", "STAFF", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/order/**").hasAnyRole("ADMIN", "STAFF")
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
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName("role"); // Tên claim trong JWT
        authoritiesConverter.setAuthorityPrefix("ROLE_");     // Ghép thành "ROLE_ADMIN" cho hasRole("ADMIN")

        JwtAuthenticationConverter jwtConverter = new JwtAuthenticationConverter();
        jwtConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return jwtConverter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

> [!TIP] Quy tắc tiền tố `ROLE_`
> Hàm `hasRole("ADMIN")` của Spring Security luôn tự động tìm authority có tên `ROLE_ADMIN`. Nhờ `setAuthorityPrefix("ROLE_")`, trong Database và JWT bạn chỉ cần lưu gọn là `"ADMIN"`, `"STAFF"`, `"CUSTOMER"`.

---

## 3. Phân quyền chi tiết bằng `@PreAuthorize` trên Controller

Kết hợp `@PreAuthorize` trực tiếp trên các endpoint giúp dễ đọc và hỗ trợ kiểm tra quyền sở hữu tài nguyên sau này:

```java
// StaffController.java
@GetMapping()
@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
public ResponseEntity<List<StaffResponseDTO>> getAllStaffs() { ... }

@DeleteMapping("/{code}")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<Void> deleteStaff(@PathVariable String code) { ... }
```

```java
// OrderController.java
@PostMapping("/place")
@PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'ADMIN')")
public ResponseEntity<OrderResponseDTO> placeOrder(@Valid @RequestBody OrderRequestDTO orderRequestDTO) { ... }
```

### So sánh 2 cách phân quyền

| Tiêu chí | `requestMatchers` (`SecurityConfig`) | `@PreAuthorize` (Controller/Service) |
| :--- | :--- | :--- |
| **Ưu điểm** | Quản lý tập trung toàn bộ luật bảo mật tại một chỗ. | Rõ ràng ngay tại endpoint; viết được biểu thức SpEL phức tạp. |
| **Khi nào dùng** | Khóa nhanh cả một cụm URL (ví dụ `/api/v1/admin/**`). | Phân quyền chi tiết từng method hoặc kiểm tra chủ sở hữu dữ liệu. |

---

## 4. Bắt lỗi `403 Forbidden` trong `GlobalExceptionHandler`

> [!WARNING] Tránh lỗi trả về `500 Internal Server Error`
> Khi dùng `@PreAuthorize`, nếu user không đủ quyền, Spring Security sẽ ném `AccessDeniedException` (hoặc `AuthorizationDeniedException`) tại tầng Controller. Nếu `GlobalExceptionHandler` có `@ExceptionHandler(Exception.class)` mà không có handler riêng cho `AccessDeniedException`, lỗi `403` sẽ bị bắt nhầm và trả về `500`.

Bổ sung vào `GlobalExceptionHandler.java` (import `org.springframework.security.access.AccessDeniedException`):

```java
@ExceptionHandler(AccessDeniedException.class)
public ResponseEntity<ErrorResponse> handleAccessDenied(
        AccessDeniedException ex, HttpServletRequest request) {
    ErrorResponse error = ErrorResponse.builder()
            .status(HttpStatus.FORBIDDEN.value())
            .message("Bạn không có quyền truy cập tài nguyên này")
            .path(request.getRequestURI())
            .timestamp(LocalDateTime.now())
            .build();
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
}
```

---

## 5. Checklist kiểm thử (Postman)

- [ ] Đăng nhập bằng tài khoản `CUSTOMER` $\rightarrow$ giải mã JWT trên [jwt.io](https://jwt.io) thấy có `"role": "CUSTOMER"`.
- [ ] Dùng token `CUSTOMER` gọi `GET /api/v1/user` $\rightarrow$ trả về **`403 Forbidden`**.
- [ ] Dùng token `CUSTOMER` gọi `DELETE /api/v1/staff/{code}` $\rightarrow$ trả về **`403 Forbidden`**.
- [ ] Cập nhật `user_role = 'ADMIN'` trong PostgreSQL, đăng nhập (hoặc gọi `/refresh`) lại $\rightarrow$ gọi `GET /api/v1/user` trả về **`200 OK`**.