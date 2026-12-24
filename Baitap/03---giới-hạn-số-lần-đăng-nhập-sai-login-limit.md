---

title: 03 - Giới hạn số lần đăng nhập sai (Login Limit) tags:

* spring-boot
* security
* authentication
* brute-force
* backend

---

# Hướng dẫn triển khai Giới hạn số lần đăng nhập sai (Login Limit)

Tài liệu này mô tả cách xây dựng cơ chế chống dò mật khẩu (*Brute-force Protection*) bằng việc khóa tạm thời tài khoản sau $N$ lần nhập sai liên tiếp (ví dụ: sai **5 lần** $\rightarrow$ khóa **15 phút**).

---

## 1. Lựa chọn phương án lưu trữ bộ đếm

1. **Lưu trực tiếp trong bảng `users` (Đơn giản, phù hợp hệ thống vừa và nhỏ):** Thêm 2 cột vào entity `User`:
   * `failedAttempt` (`int`, mặc định `0`): Số lần nhập sai mật khẩu liên tiếp hiện tại.
   * `lockedUntil` (`Instant`, nullable): Mốc thời gian hết hạn khóa.
2. **Lưu trên Redis với TTL (Tốc độ cao, hỗ trợ chặn cả theo IP):** Dùng key `login:fail:{username}` với thời gian tự hủy (`EXPIRE 15m`), tránh ghi đè xuống database mỗi lần user gõ nhầm mật khẩu.

> Phần khung code bên dưới triển khai theo **Phương án 1 (Database)** để tận dụng ngay cơ sở dữ liệu hiện tại của dự án.

---

## 2. Khung code gợi ý (Skeleton)

### 2.1. Mở rộng Entity `User`

```java
// Trong User.java
@Column(nullable = false)
private int failedAttempt = 0;

private Instant lockedUntil; // null nếu không bị khóa

public boolean isAccountLocked() {
    return lockedUntil != null && Instant.now().isBefore(lockedUntil);
}
```

### 2.2. Cập nhật trực tiếp bằng JPQL trong `UserRepository`

Dùng `@Modifying` để tăng bộ đếm trực tiếp dưới DB, tránh lỗi mất đồng bộ khi nhiều request đăng nhập sai gửi dồn dập cùng lúc:

```java
@Modifying
@Query("UPDATE User u SET u.failedAttempt = u.failedAttempt + 1 WHERE u.userName = :username")
void incrementFailedAttempts(@Param("username") String username);

@Modifying
@Query("UPDATE User u SET u.failedAttempt = 0, u.lockedUntil = :lockedUntil WHERE u.userName = :username")
void lockUser(@Param("username") String username, @Param("lockedUntil") Instant lockedUntil);

@Modifying
@Query("UPDATE User u SET u.failedAttempt = 0, u.lockedUntil = null WHERE u.userName = :username")
void resetFailedAttempts(@Param("username") String username);
```

### 2.3. Service quản lý trạng thái khóa (`LoginAttemptService`)

```java
@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final Duration LOCK_DURATION = Duration.ofMinutes(15);

    private final UserRepository userRepo;

    @Transactional
    public void loginFailed(String username) {
        userRepo.findByUserName(username).ifPresent(user -> {
            // Nếu đang bị khóa rồi thì không cộng dồn thêm
            if (user.isAccountLocked()) {
                return;
            }
            int nextAttempt = user.getFailedAttempt() + 1;
            if (nextAttempt >= MAX_FAILED_ATTEMPTS) {
                userRepo.lockUser(username, Instant.now().plus(LOCK_DURATION));
            } else {
                userRepo.incrementFailedAttempts(username);
            }
        });
    }

    @Transactional
    public void loginSucceeded(String username) {
        userRepo.resetFailedAttempts(username);
    }
}
```

### 2.4. Tích hợp vào luồng `AuthService.login(...)`

```java
public AuthResponse login(LoginRequest request) {
    // Bước 1: Tìm user theo username
    User user = userRepo.findByUserName(request.getUsername())
            .orElseThrow(() -> new BadCredentialsException("Sai tên đăng nhập hoặc mật khẩu"));

    // Bước 2: Kiểm tra xem tài khoản có đang trong thời gian bị khóa không
    if (user.isAccountLocked()) {
        long minutesLeft = Duration.between(Instant.now(), user.getLockedUntil()).toMinutes() + 1;
        throw new LockedException("Tài khoản tạm khóa do nhập sai nhiều lần. Vui lòng thử lại sau " + minutesLeft + " phút.");
    }

    // Bước 3: Xác thực mật khẩu bằng AuthenticationManager
    try {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
    } catch (BadCredentialsException ex) {
        // Nhập sai -> tăng bộ đếm thất bại rồi ném lại lỗi
        loginAttemptService.loginFailed(request.getUsername());
        throw new BadCredentialsException("Sai tên đăng nhập hoặc mật khẩu");
    }

    // Bước 4: Đăng nhập thành công -> reset bộ đếm về 0 và cấp cặp Access/Refresh Token
    loginAttemptService.loginSucceeded(request.getUsername());
    return tokenService.generateTokens(user);
}
```

---

## 3. Lưu ý bảo mật quan trọng

* **Không tiết lộ tài khoản có tồn tại hay không:** Khi user nhập sai username (không tồn tại trong DB) hoặc sai mật khẩu, đều trả về chung một thông báo `"Sai tên đăng nhập hoặc mật khẩu"` (HTTP `401`) để kẻ tấn công không thể dò danh sách username hợp lệ (*User Enumeration*).
* **Tự động mở khóa khi hết giờ:** Nhờ kiểm tra `Instant.now().isBefore(lockedUntil)`, ngay khi qua 15 phút, user được phép thử đăng nhập lại mà không cần chạy cronjob nền để mở khóa. Nếu lần thử đó thành công, `loginSucceeded` sẽ xóa sạch `lockedUntil = null`.
* **Exception HTTP Status:** Bắt `LockedException` trong `@RestControllerAdvice` và trả về HTTP `423 Locked` hoặc `429 Too Many Requests` kèm thời gian chờ còn lại.