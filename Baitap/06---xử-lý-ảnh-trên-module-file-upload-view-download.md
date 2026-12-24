---

title: 06 - Xử lý Ảnh trên Module File (Upload, View, Download) tags:

* spring-boot
* java
* image
* file-storage
* security
* backend

---

# Hướng dẫn mở rộng Module File cho Ảnh (Upload, View, Download)

Tài liệu này hướng dẫn cách tận dụng lại hoàn toàn module `StoredFile` hiện tại (`DRAFT` $\rightarrow$ `ACTIVE`, lưu đĩa bằng UUID, stream `Resource`, phân quyền và soft delete) để hỗ trợ thêm ảnh mà không cần tách bảng hay tạo Controller riêng.

---

## 1. So sánh luồng xử lý: PDF vs. Ảnh

| Thao tác                    | Phần giữ nguyên từ PDF                                                                                            | Phần cần mở rộng cho Ảnh                                                                                                                                     |
| :-------------------------- | :---------------------------------------------------------------------------------------------------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Upload**                  | Luồng Two-step (`DRAFT` $\rightarrow$ `ACTIVE`), lưu bằng tên UUID, ghi metadata vào DB, dọn file rác nếu lỗi DB. | Mở rộng whitelist MIME type (kiểm tra bằng Tika *magic bytes*), áp giới hạn dung lượng riêng (ví dụ 5MB), tùy chọn nén/tạo thumbnail và xóa EXIF.            |
| **View (`inline`)**         | Kiểm tra tồn tại, chưa soft delete, kiểm tra quyền, stream `Resource`.                                            | Lấy `Content-Type` động từ cột `mimeType`; thêm `Cache-Control` và header `X-Content-Type-Options: nosniff`; xử lý phân tách ảnh công khai vs. ảnh riêng tư. |
| **Download (`attachment`)** | Giống 100% — `Content-Disposition: attachment` ép trình duyệt tải về.                                             | Truyền `Content-Type` động theo file (hoặc `application/octet-stream`).                                                                                      |
| **Soft Delete**             | Giống 100% — kiểm tra chủ sở hữu, cập nhật `deletedAt`.                                                           | Nếu có tạo bản `thumbnailPath`, nhớ dọn dẹp đồng bộ cùng file gốc.                                                                                           |

---

## 2. Khung code gợi ý (Skeleton)

### 2.1. Whitelist MIME type an toàn lúc Upload

Chỉ cho phép các định dạng ảnh bitmap phổ biến và luôn đọc MIME type thật từ nội dung file bằng **Apache Tika** (không tin tưởng `file.getContentType()` do client gửi lên):

```java
public final class AllowedFileTypes {
    // Chỉ cho phép ảnh bitmap an toàn — KHÔNG đưa image/svg+xml vào danh sách xem inline
    public static final Set<String> SAFE_IMAGE_MIMES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    public static final Set<String> DOCUMENT_MIMES = Set.of(
            "application/pdf"
            // ... bổ sung các MIME type Office nếu cho phép upload tài liệu
    );
}
```

### 2.2. Endpoint View dùng chung cho cả PDF và Ảnh (`FileController`)

Thay vì hardcode `MediaType.APPLICATION_PDF`, trả về `Content-Type` động kèm các header bảo mật và cache:

```java
@GetMapping("/{fileCode}/view")
public ResponseEntity<Resource> viewFile(
        @PathVariable UUID fileCode,
        Authentication authentication // Có thể null nếu là endpoint công khai cho ảnh ACTIVE
) {
    FileResourceResult result = fileService.getFileForView(fileCode, authentication);

    ContentDisposition disposition = ContentDisposition.inline()
            .filename(result.originalName(), StandardCharsets.UTF_8)
            .build();

    // TODO: Chọn CacheControl phù hợp theo độ nhạy cảm của file
    // - Ảnh công khai (avatar, sản phẩm): CacheControl.maxAge(Duration.ofDays(7)).cachePublic().immutable()
    // - Ảnh/tài liệu riêng tư (CCCD, hóa đơn): CacheControl.maxAge(Duration.ofHours(1)).cachePrivate()
    CacheControl cacheControl = result.isPublic()
            ? CacheControl.maxAge(Duration.ofDays(7)).cachePublic().immutable()
            : CacheControl.maxAge(Duration.ofHours(1)).cachePrivate();

    return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(result.mimeType()))
            .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
            .header("X-Content-Type-Options", "nosniff")
            .cacheControl(cacheControl)
            .body(result.resource());
}
```

### 2.3. Tùy chọn mở rộng: Nén ảnh, tạo Thumbnail & xóa EXIF

Khi cần tối ưu băng thông cho trang danh sách (tránh tải ảnh gốc 5–8 MB) và xóa tọa độ GPS trong EXIF ảnh chụp điện thoại, có thể thêm thư viện `net.coobird:thumbnailator`:

```xml
<dependency>
    <groupId>net.coobird</groupId>
    <artifactId>thumbnailator</artifactId>
    <version>0.4.20</version>
</dependency>
```

```java
// Gợi ý luồng tạo thumbnail (gọi sau khi lưu file gốc thành công)
public Path generateThumbnail(Path originalImagePath, Path thumbnailPath) {
    // TODO: Dùng Thumbnails.of(originalImagePath.toFile())
    //        .size(400, 400)        // Tự giữ tỷ lệ gốc, cạnh lớn nhất <= 400px
    //        .outputQuality(0.8)    // Nén dung lượng còn ~80%
    //        .toFile(thumbnailPath.toFile());
    // Lưu ý: Quá trình vẽ lại ảnh của Thumbnailator sẽ tự động loại bỏ metadata EXIF (GPS, thiết bị chụp).
    return thumbnailPath;
}
```

---

## 3. Các lưu ý bảo mật & Bẫy thực tế khi làm việc với Ảnh

> \[!WARNING\] Lỗ hổng Stored XSS từ file SVG File `.svg` (`image/svg+xml`) bản chất là mã XML và có thể nhúng thẻ `<script>` bên trong. Tuyệt đối **không** cho phép hiển thị `inline` file SVG trên cùng domain của backend. Nếu nghiệp vụ bắt buộc hỗ trợ SVG, hãy ép tải về (`Content-Disposition: attachment`) hoặc chạy bộ lọc làm sạch mã độc trước khi lưu.

* **Bẫy JWT với thẻ `<img>` trên Frontend:**
  * Trình duyệt **không tự gửi** header `Authorization: Bearer <token>` khi tải ảnh qua `<img src="/api/v1/file/{code}/view">`.
  * **Ảnh công khai đã `ACTIVE`** (avatar, ảnh bìa): Mở `permitAll()` ở `SecurityConfig` cho đường dẫn view công khai, nhưng trong Service vẫn bắt buộc lọc `status == ACTIVE` và `deletedAt == null` (tuyệt đối không để lộ ảnh `DRAFT`).
  * **Ảnh riêng tư** (CCCD, tài liệu nội bộ): Giữ nguyên khóa JWT; Frontend dùng `fetch`/`axios` có token để lấy `Blob` rồi gắn qua `URL.createObjectURL(blob)`, hoặc backend sinh **Signed URL** có thời hạn ngắn (30–60 giây).
* **Chống MIME Sniffing:** Luôn gắn header `X-Content-Type-Options: nosniff` để trình duyệt tuân thủ đúng `Content-Type` server trả về, không tự đoán và thực thi file giả mạo ảnh dưới dạng HTML/JS.
* **Không ghi đè file cũ khi đổi ảnh:** Luôn sinh `fileCode` (UUID) mới mỗi khi người dùng đổi ảnh đại diện/ảnh sản phẩm. Nhờ đó, bạn có thể yên tâm bật `Cache-Control: immutable` dài ngày mà không lo trình duyệt hiển thị ảnh cũ bị kẹt trong cache.

---

## 4. Checklist tự kiểm thử cho Ảnh

* \[ \] **Upload & Nhận diện thật:** Upload ảnh `.jpg`, `.png`, `.webp` thành công và lưu đúng `mimeType` vào DB; thử đổi đuôi file `.txt` hoặc `.exe` thành `.png` $\rightarrow$ Tika phát hiện và từ chối upload.
* \[ \] **Chặn SVG inline:** Thử upload file `.svg` $\rightarrow$ bị từ chối ở bước validate (hoặc bị ép tải về bằng `attachment`, không thực thi script trên trình duyệt).
* \[ \] **Hiển thị `inline` & Header:** Gọi API `/view` trên trình duyệt $\rightarrow$ ảnh hiển thị trực tiếp, kiểm tra tab Network thấy đúng `Content-Type: image/...`, có `X-Content-Type-Options: nosniff` và `Cache-Control`.
* \[ \] **Phân quyền `DRAFT` vs `ACTIVE`:** Ảnh còn `DRAFT` không thể xem công khai hay xem từ tài khoản khác (`403`); sau khi `submit` sang `ACTIVE`, ảnh hiển thị bình thường.
* \[ \] **Download ảnh:** Gọi API `/download` $\rightarrow$ trình duyệt bật hộp thoại lưu file với đúng `originalName` ban đầu.