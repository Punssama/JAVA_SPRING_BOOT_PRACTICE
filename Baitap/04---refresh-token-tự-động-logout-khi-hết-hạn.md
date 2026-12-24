---

title: 04 - Refresh Token & Tự động Logout khi hết hạn tags:

* spring-boot
* security
* jwt
* refresh-token
* backend

---

# Hướng dẫn triển khai Refresh Token & Tự động Logout khi hết hạn

Tài liệu này giải thích cơ chế phối hợp giữa Backend và Frontend để cấp mới Access Token, áp dụng **Refresh Token Rotation** và tự động đăng xuất người dùng khi Refresh Token hết hạn.

---

## 1. Bản chất cơ chế "Logout khi hết hạn Refresh Token"

Trong kiến trúc JWT Stateless:

* **Access Token** có thời gian sống ngắn (ví dụ: **15 phút**), gắn vào header `Authorization: Bearer <token>`.
* **Refresh Token** có thời gian sống dài hơn (ví dụ: **7 ngày** hoặc **24 giờ**), dùng để xin cấp lại Access Token mới khi Access Token cũ hết hạn.

1. Khi Access Token hết hạn, API nghiệp vụ trả về **`401 Unauthorized`**.
2. Interceptor trên Frontend (Axios/Fetch) tự động chặn lỗi `401` này và gọi ngầm sang endpoint **`POST /api/v1/auth/refresh`** kèm Refresh Token.
3. Tại Backend, `RefreshTokenService` kiểm tra Refresh Token trong database:
   * **Còn hạn và chưa bị thu hồi (`revoked == false`):** Cấp cặp token mới (vô hiệu hóa token cũ và sinh token mới — *Refresh Token Rotation*).
   * **Đã quá hạn (`expiryDate < now`) hoặc đã bị thu hồi:** Xóa/đánh dấu hết hạn token trong DB và trả về **`401 Unauthorized`** (kèm mã lỗi rõ ràng như `REFRESH_TOKEN_EXPIRED`).
4. Khi Frontend nhận lỗi từ chính API `/auth/refresh`, Interceptor biết phiên đăng nhập đã hết hạn hoàn toàn $\rightarrow$ **xóa sạch token ở client và điều hướng người dùng về trang `/login`**.

---

## 2. Thiết kế bảng `refresh_tokens` & Khung code gợi ý

### 2.1. Entity `RefreshToken`

```java
@Entity
@Table(name = "refresh_tokens")
@Getter @Setter @NoArgsConstructor
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token; // Chuỗi UUID ngẫu nhiên hoặc chuỗi đã hash SHA-256

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Instant expiryDate;

    @Column(nullable = false)
    private boolean revoked = false;

    public boolean isExpired() {
        return Instant.now().isAfter(this.expiryDate);
    }
}
```

### 2.2. Service xử lý cấp mới & thu hồi (`RefreshTokenService`)

```java
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    @Value("${app.jwt.refresh-expiration-ms:604800000}") // Mặc định 7 ngày
    private long refreshTokenDurationMs;

    private final RefreshTokenRepository refreshTokenRepo;
    private final JwtService jwtService;

    @Transactional
    public RefreshToken createRefreshToken(User user) {
        // TODO: Tạo đối tượng RefreshToken mới với token = UUID.randomUUID().toString()
        // expiryDate = Instant.now().plusMillis(refreshTokenDurationMs)
        // Lưu xuống DB và trả về
        return null;
    }

    @Transactional
    public TokenRefreshResponse refreshAccessToken(String requestRefreshToken) {
        RefreshToken existingToken = refreshTokenRepo.findByToken(requestRefreshToken)
                .orElseThrow(() -> new TokenRefreshException("Refresh token không tồn tại"));

        // 1. Kiểm tra nếu token đã bị thu hồi trước đó -> Nghi vấn lộ token!
        if (existingToken.isRevoked()) {
            // Thu hồi toàn bộ refresh token của user này để ép đăng nhập lại từ đầu
            refreshTokenRepo.revokeAllByUser(existingToken.getUser());
            throw new TokenRefreshException("Phiên đăng nhập không hợp lệ, vui lòng đăng nhập lại");
        }

        // 2. Kiểm tra hết hạn -> Xóa bản ghi và ném lỗi để client tự động logout
        if (existingToken.isExpired()) {
            refreshTokenRepo.delete(existingToken);
            throw new TokenRefreshException("Refresh token đã hết hạn, vui lòng đăng nhập lại");
        }

        // 3. Refresh Token Rotation: Thu hồi token cũ và tạo cặp Access + Refresh Token mới
        existingToken.setRevoked(true);
        RefreshToken newRefreshToken = createRefreshToken(existingToken.getUser());
        String newAccessToken = jwtService.generateAccessToken(existingToken.getUser());

        return new TokenRefreshResponse(newAccessToken, newRefreshToken.getToken());
    }

    @Transactional
    public void logout(String requestRefreshToken) {
        // TODO: Tìm token theo chuỗi gửi lên và đánh dấu revoked = true (hoặc xóa khỏi DB)
    }
}
```

### 2.3. Cấu hình Cookie bảo mật (`HttpOnly Cookie`)

Thay vì trả Refresh Token trong JSON body để Frontend lưu vào `localStorage` (dễ bị đánh cắp qua XSS), nên gửi Refresh Token thông qua `HttpOnly Cookie`:

```java
// Trong AuthController khi login hoặc refresh thành công:
ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", refreshToken.getToken())
        .httpOnly(true)       // JavaScript trên trình duyệt không thể đọc được
        .secure(true)         // Chỉ gửi qua HTTPS (tắt thành false khi chạy localhost HTTP)
        .sameSite("Strict")   // Chống tấn công CSRF
        .path("/api/v1/auth") // Cookie chỉ tự động đính kèm khi gọi đúng đường dẫn auth
        .maxAge(Duration.ofDays(7))
        .build();

return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
        .body(new AccessTokenResponse(accessToken));
```

Khi user bấm Logout hoặc Refresh Token hết hạn, server trả về cookie rỗng với `maxAge(0)` để trình duyệt tự xóa cookie ngay lập tức.

---

## 3. Lưu ý dọn dẹp dữ liệu rác

* Các Refresh Token đã hết hạn nhưng người dùng tắt trình duyệt và không quay lại sẽ tồn đọng trong bảng `refresh_tokens`.
* Tạo tác vụ định kỳ (`@Scheduled(cron = "0 0 3 * * *")` — chạy lúc 3h sáng mỗi ngày) gọi câu lệnh:

  ```java
  @Modifying
  @Query("DELETE FROM RefreshToken r WHERE r.expiryDate < :now OR r.revoked = true")
  void deleteExpiredOrRevokedTokens(@Param("now") Instant now);
  ```