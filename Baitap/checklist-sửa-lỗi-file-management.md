---

title: Checklist Sửa Lỗi File Management & Export PDF tags:

* spring-boot
* bugfix
* file-management
* security status: in-progress

---

# Báo Cáo Lỗi & Hướng Giải Quyết - File Management

> \[!abstract\] Tổng quan Tài liệu này tổng hợp toàn bộ các lỗi logic, lỗ hổng phân quyền, sai lệch HTTP Status Code và cấu hình dư thừa trong module quản lý file (`FileServiceImpl`, `FileRepo`, `PdfConverter`, `Permission`, `OrderServiceImpl`) kèm mã nguồn khắc phục trực tiếp.

---

## 1. Lỗi Nghiêm Trọng (Critical Bugs)

### 1.1. Đảo ngược điều kiện `validateFile()` trong `FileServiceImpl`

* **Vị trí:** `FileServiceImpl.java` $\rightarrow$ `validateFile()`
* **Vấn đề:**
  * Biểu thức `!SAFE_IMAGE_MIMES.contains(mime) || !DOCUMENT_MIMES.contains(mime)` luôn trả về `true` (theo định luật De Morgan) vì một file không thể vừa là ảnh vừa là PDF cùng lúc $\rightarrow$ mọi file độc hại (`.exe`, `.sh`, `.html`...) đều vượt qua bước kiểm tra.
  * Tập `DOCUMENT_MIMES` chỉ chứa `"application/pdf"`, thiếu các định dạng Office/TXT mà `DocumentToPdfConverter` hỗ trợ.
  * Hàm trả về `detectedType` gốc (có thể chứa `; charset=UTF-8`) thay vì `normalizedMimeType`, làm sai lệch lúc đối chiếu `supports(mimeType)`.
* **Hướng giải quyết:** Gộp danh sách MIME hợp lệ, bỏ phủ định kép và trả về `normalizedMimeType`.

```java
public static final Set<String> ALLOWED_MIMES = Set.of(
        "image/jpeg", "image/png", "image/gif", "image/jpg",
        "application/pdf", "text/plain",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "application/x-tika-ooxml", "application/x-tika-msoffice"
);

public String validateFile(MultipartFile multipartFile) {
    if (multipartFile == null || multipartFile.isEmpty()) {
        throw new GeneralException("Uploaded file must not be empty!");
    }
    try (TikaInputStream tikaInputStream = TikaInputStream.get(multipartFile.getInputStream())) {
        String detectedType = tika.detect(tikaInputStream);
        String normalizedMimeType = detectedType.split(";")[0].trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_MIMES.contains(normalizedMimeType)) {
            throw new GeneralException("Unsupported file type: " + normalizedMimeType);
        }
        return normalizedMimeType;
    } catch (IOException e) {
        throw new GeneralException("Cannot read file content to validate file type!");
    }
}
```

### 1.2. Import nhầm `@Param` và lệch tên tham số trong `FileRepo`

* **Vị trí:** `FileRepo.java` $\rightarrow$ `activeFilesBuilk()`
* **Vấn đề:**
  * Import nhầm `io.lettuce.core.dynamic.annotation.Param` (của Redis) thay vì `org.springframework.data.repository.query.Param`.
  * JPQL dùng `:username` nhưng annotation khai báo `@Param("user")`, gây lỗi `No argument for named parameter ':username'` khi gọi `/submit`.
* **Hướng giải quyết:** Đổi đúng package import của Spring Data JPA và đồng bộ tên tham số.

```java
import org.springframework.data.repository.query.Param;

@Modifying(clearAutomatically = true)
@Query("""
        UPDATE StoredFile f
        SET f.status = :newStatus,
            f.isActive = true,
            f.updatedAt = CURRENT_TIMESTAMP
        WHERE f.fileCode IN :fileCodes
          AND f.uploadedBy.userName = :username
          AND f.status = :expectedStatus
        """)
int activeFilesBulk(
        @Param("fileCodes") List<UUID> fileCodes,
        @Param("username") String username,
        @Param("newStatus") String newStatus,
        @Param("expectedStatus") String expectedStatus);
```

### 1.3. Nuốt `IOException` và thiếu plugin WebP trong `ImageToPdfConverter`

* **Vị trí:** `ImageToPdfConverter.java` $\rightarrow$ `convert()`
* **Vấn đề:**
  * Khối `catch (IOException e)` chỉ gọi `e.printStackTrace()` mà không ném exception, làm luồng chạy tiếp sang `Files.move(tempFile, targetedFile)` và ném `NoSuchFileException`.
  * `SUPPORTED_MIMES` chứa `"image/webp"` nhưng PDFBox 3.0.5 không hỗ trợ đọc WebP mặc định nếu chưa thêm thư viện `webp-imageio`.
* **Hướng giải quyết:** Xóa `"image/webp"` khỏi `SUPPORTED_MIMES` (hoặc cài thêm plugin ImageIO) và ném `GeneralException` khi lỗi I/O.

```java
private static final Set<String> SUPPORTED_MIMES = Set.of(
        "image/jpg", "image/png", "image/gif", "image/tiff", "image/jpeg"
);

// Trong khối catch của convert():
} catch (IOException e) {
    throw new GeneralException("Failed to convert image to PDF: " + e.getMessage());
}
```

### 1.4. Bỏ quên cấu hình Timeout & kiểm tra Body rỗng ở Gotenberg Converters

* **Vị trí:** `DocumentToPdfConverter.java` và `HtmlToPdfConverter.java`
* **Vấn đề:**
  * Tiêm `connectTimeout` và `readTimeout` từ `application.yaml` nhưng không gắn vào `RestClient`.
  * Kiểm tra `if (pdfEntity == null)` là vô nghĩa vì `RestClient.toEntity()` không trả về `null`; cần kiểm tra mảng byte bên trong để tránh `IllegalArgumentException` khi khởi tạo `ByteArrayResource`.
* **Hướng giải quyết:** Cấu hình `SimpleClientHttpRequestFactory` và kiểm tra độ dài mảng byte trả về.

```java
SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
factory.setConnectTimeout(Duration.ofSeconds(connectTimeout));
factory.setReadTimeout(Duration.ofSeconds(readTimeout));

this.restClient = RestClient.builder()
        .baseUrl(gotenbergUrl)
        .requestFactory(factory)
        .build();
```

---

## 2. Lỗi Phân Quyền, Bảo Mật & HTTP Status Code

### 2.1. Sai định nghĩa quyền `FILE_VIEW` và thiếu `@PreAuthorize`

* **Vị trí:** `Permission.java`, `Role.java`, `FileController.java`
* **Vấn đề:**
  * `FILE_VIEW("file:delete")` gán nhầm chuỗi `"file:delete"` thay vì `"file:view"`; `FILE_DELELTE` bị sai chính tả.
  * Endpoint `GET /api/v1/file/{fileCode}/pdf` trong `FileController` chưa có `@PreAuthorize`.
* **Hướng giải quyết:**

```java
// Permission.java
FILE_READ("file:read"),
FILE_UPDATE("file:update"),
FILE_DELETE("file:delete"),
FILE_VIEW("file:view"),
FILE_DOWNLOAD("file:download"),
FILE_UPLOAD("file:upload"),
FILE_SUBMIT("file:submit");

// FileController.java
@GetMapping("/{fileCode}/pdf")
@PreAuthorize("hasAuthority('file:view')")
public ResponseEntity<Resource> viewFileAsPdf(@PathVariable UUID fileCode, Authentication authentication) { ... }
```

### 2.2. Sai loại Exception khiến API trả về lỗi `500` thay vì `400` / `403` / `404`

* **Vị trí:** `FileServiceImpl.java` và `OrderServiceImpl.java`
* **Vấn đề:** `GlobalExceptionHandler` có `@ExceptionHandler(Exception.class)` bắt toàn bộ ngoại lệ chưa được khai báo handler riêng và trả về `500 Internal Server Error`:
  * `FileServiceImpl.submitFile()`: dùng `ResponseStatusException(HttpStatus.BAD_REQUEST)` $\rightarrow$ đổi sang `GeneralException` (`400`).
  * `FileServiceImpl.deleteFile()`: dùng `RuntimeException("Can access file")` $\rightarrow$ đổi sang `org.springframework.security.access.AccessDeniedException` (`403`).
  * `FileServiceImpl.downloadOrViewFile()`: dùng `SecurityException` và `IllegalStateException` $\rightarrow$ đổi sang `AccessDeniedException` (`403`) và `GeneralException` / `ResourceNotFoundException` (`400`/`404`).
  * `OrderServiceImpl.exportInvoice()`: import nhầm `com.java.spring_boot_practice.exceptions.AccessDeniedException` thay vì `org.springframework.security.access.AccessDeniedException` (`403`).

### 2.3. Nguy cơ `NullPointerException` và lỗ hổng trạng thái file

* **Vị trí:** `FileServiceImpl.java`, `OrderServiceImpl.java`
* **Vấn đề:**
  * `uploadFile()`: Nếu file không có đuôi mở rộng, `StringUtils.getFilenameExtension()` trả về `null` tạo ra tên file `<uuid>.null`.
  * `downloadOrViewFile()` & `getFileAsPdf()`:
    * Gọi `storedFile.getUploadedBy().getUserName()` có thể bị NPE nếu user bị xóa (`ON DELETE SET NULL`).
    * Dùng `file.getIsActive() == true` hoặc `!storedFile.getIsActive()` dễ bị NPE khi `isActive` là `null` $\rightarrow$ dùng `Boolean.TRUE.equals(storedFile.getIsActive())`.
    * Chưa chặn tải/convert đối với file đang ở trạng thái `TEMPORARY` (chưa `submit`).
  * `OrderServiceImpl.exportInvoice()`: Gọi chuỗi `eorder.getStaff().getUser().getUserName()` sẽ NPE nếu đơn hàng không có nhân viên hoặc nhân viên chưa gắn user.

```java
// Chặn null an toàn ở OrderServiceImpl.exportInvoice()
String staffUsername = Optional.ofNullable(eorder.getStaff())
        .map(Staff::getUser)
        .map(User::getUserName)
        .orElseThrow(() -> new AccessDeniedException("Order has no assigned staff account"));

if (!authentication.getName().equals(staffUsername)) {
    throw new AccessDeniedException("You cannot export invoice for this order");
}
```

---

## 3. Tối Ưu Hiệu Năng & Dọn Dẹp Kiến Trúc

> \[!tip\] Cải thiện chất lượng code Các mục dưới đây không làm crash ứng dụng ngay lập tức nhưng giúp giảm query thừa và giữ codebase nhất quán.

* **Bỏ query thừa trong `downloadOrViewFile()`:** Đã có `username` từ `Authentication`, không cần gọi `userRepo.findByUserName(username)` chỉ để lấy lại chính chuỗi `username` đó.
* **Tái sử dụng `this.rootLocation`:** Xóa các dòng `Paths.get(uploadDir).toAbsolutePath().normalize()` lặp lại trong `uploadFile()` và `downloadOrViewFile()`, dùng trực tiếp biến thành viên `this.rootLocation` đã khởi tạo ở `@PostConstruct`.
* **Thêm `@Transactional(readOnly = true)`:** Gắn cho `downloadOrViewFile()` và `getFileAsPdf()` để đảm bảo phiên Hibernate luôn mở khi đọc quan hệ `LAZY` (`storedFile.getUploadedBy()`).
* **Đồng bộ cấu hình `application.yaml`:** Gắn `@Value("${app.storage.converted-dir}")` thay vì hardcode chuỗi `"converted"`, và xóa property `app.storage.upload-dir` dư thừa nếu đã dùng `file.upload-dir`.
* **Dọn dẹp code chết:** Xóa bean `HtmlToPdfConverter` không dùng trong `FileServiceImpl` và hai phương thức trống `updateFile()`, `viewFile()` trong `FileService`.
* **Tinh gọn `SubmitFileRequest`:** Bỏ trường `uploadedBy` khỏi DTO request, lấy danh tính người dùng trực tiếp từ `Authentication` ở tầng Controller.

---

## 4. Tiến Độ Thực Hiện

* \[ \] Sửa logic `validateFile()` và danh sách `ALLOWED_MIMES` trong `FileServiceImpl`
* \[ \] Sửa import `@Param` và tên tham số trong `FileRepo`
* \[ \] Cấu hình timeout cho `RestClient` và sửa bắt lỗi trong `DocumentToPdfConverter`, `HtmlToPdfConverter`, `ImageToPdfConverter`
* \[ \] Sửa enum `Permission` (`FILE_VIEW`, `FILE_DELETE`) và bổ sung `@PreAuthorize` cho endpoint `/pdf`
* \[ \] Chuẩn hóa các Exception sang đúng mã `400` / `403` / `404` và thêm kiểm tra `null` / `status`
* \[ \] Dọn dẹp query thừa, `rootLocation` và các property/method không sử dụng