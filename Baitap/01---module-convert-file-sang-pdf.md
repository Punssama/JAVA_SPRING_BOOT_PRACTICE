---

title: 01 - Module Convert File sang PDF tags:

* spring-boot
* java
* pdf
* gotenberg
* backend

---

# Hướng dẫn triển khai Module Convert File sang PDF

Tài liệu này mô tả kiến trúc, yêu cầu kỹ thuật và khung code gợi ý (skeleton) để mở rộng module quản lý file hiện tại (`upload`, `view`, `download`, `soft delete`) với khả năng chuyển đổi đa định dạng sang PDF theo cơ chế **On-Demand + Caching**.

---

## 1. Tổng quan kiến trúc & Luồng xử lý

Thay vì viết nhiều nhánh `if-else` trong `FileService`, luồng chuyển đổi nên tách thành 3 lớp trách nhiệm rõ ràng:

1. **Nhận diện định dạng thật (Apache Tika):** Đọc *magic bytes* ở đầu file để lấy MIME type thực tế, tránh phụ thuộc hoàn toàn vào đuôi file trong `originalName`.
2. **Điều phối (Router + Strategy Pattern):** Tự động chọn bộ chuyển đổi (`PdfConverterStrategy`) phù hợp với MIME type vừa nhận diện.
3. **Cache kết quả trên ổ đĩa & Database:** Lưu đường dẫn file `.pdf` đã xuất vào `StoredFile` để các lượt truy cập sau tái sử dụng ngay mà không tốn CPU chạy lại quá trình chuyển đổi.

### Luồng chạy chuẩn khi client gọi API (`GET /api/v1/file/{fileCode}/pdf`)

1. Kiểm tra file tồn tại, chưa bị soft delete (`deletedAt == null`), và kiểm tra quyền truy cập của người dùng (`DRAFT` chỉ chủ sở hữu xem; `ACTIVE` tùy theo quy tắc nghiệp vụ).
2. Kiểm tra cột `convertedPath` trong DB: nếu đã có giá trị và file vật lý vẫn tồn tại trên ổ đĩa $\rightarrow$ bỏ qua bước convert, stream thẳng `Resource` về client.
3. Nếu chưa có bản PDF cache:
   * Dùng Tika đọc MIME type thật của file nguồn.
   * Nếu đã là `application/pdf` $\rightarrow$ stream thẳng file gốc (Pass-through).
   * Nếu là nhóm ảnh (`image/*`) $\rightarrow$ chuyển qua **Apache PDFBox**.
   * Nếu là nhóm tài liệu Office/Text (`.docx`, `.xlsx`, `.pptx`, `.txt`, `.rtf`...) $\rightarrow$ gửi sang **Gotenberg** qua HTTP API.
4. Lưu file `.pdf` kết quả vào thư mục riêng (ví dụ `uploads/converted/`), cập nhật `convertedPath` vào DB, sau đó trả về `ResponseEntity<Resource>` với `Content-Type: application/pdf`.

---

## 2. Yêu cầu hệ thống & Cấu hình

### 2.1. Hạ tầng Docker (Gotenberg)

```bash
docker run -d --name gotenberg -p 3000:3000 gotenberg/gotenberg:9
```

> \[!TIP\] Tối ưu dung lượng image Nếu chỉ cần convert tài liệu Office/Text và không cần render HTML qua Chromium, bạn có thể dùng tag `gotenberg/gotenberg:9-libreoffice`. Tuy nhiên, nếu dùng Gotenberg cho cả tính năng xuất hóa đơn ở \[\[02_export_invoice_pdf\]\], hãy giữ bản đầy đủ `gotenberg/gotenberg:9`.

### 2.2. Dependencies (`pom.xml`)

```xml
<!-- Đọc magic bytes nhận diện MIME type thật -->
<dependency>
    <groupId>org.apache.tika</groupId>
    <artifactId>tika-core</artifactId>
    <version>3.0.0</version>
</dependency>

<!-- Xử lý ảnh sang PDF thuần Java -->
<dependency>
    <groupId>org.apache.pdfbox</groupId>
    <artifactId>pdfbox</artifactId>
    <version>3.0.5</version>
</dependency>
```

### 2.3. Cấu hình (`application.yaml`)

```yaml
app:
  storage:
    upload-dir: uploads/raw
    converted-dir: uploads/converted
  gotenberg:
    url: http://localhost:3000
    connect-timeout-seconds: 5
    read-timeout-seconds: 30
```

### 2.4. Mở rộng Entity `StoredFile`

Bổ sung thêm cột `convertedPath` (`String`, nullable) để lưu đường dẫn tương đối tới file `.pdf` trong thư mục `converted-dir`.

---

## 3. Khung code gợi ý (Skeleton)

### 3.1. Interface chuẩn (`PdfConverterStrategy`)

```java
public interface PdfConverterStrategy {
    boolean supports(String mimeType);
    void convert(Path sourceFile, Path targetPdfFile);
}
```

### 3.2. Bộ chuyển đổi Ảnh sang PDF (`ImageToPdfConverter`)

```java
@Component
public class ImageToPdfConverter implements PdfConverterStrategy {

    private static final Set<String> SUPPORTED_MIMES = Set.of(
            "image/jpeg", "image/png", "image/bmp", "image/gif", "image/tiff"
    );

    @Override
    public boolean supports(String mimeType) {
        return SUPPORTED_MIMES.contains(mimeType);
    }

    @Override
    public void convert(Path sourceFile, Path targetPdfFile) {
        // TODO 1: Khởi tạo PDDocument (try-with-resources) và tạo trang PDRectangle.A4
        // TODO 2: Đọc ảnh bằng PDImageXObject.createFromFileByContent(sourceFile.toFile(), document)
        // TODO 3: Tính hệ số thu phóng scale = Math.min(maxWidth / imgWidth, maxHeight / imgHeight)
        //         (giữ scale <= 1.0f để ảnh nhỏ không bị phóng to gây vỡ nét) và tọa độ (x, y) căn giữa.
        // TODO 4: Mở PDPageContentStream, gọi drawImage(...) và lưu ra targetPdfFile
        // TODO 5: Bọc IOException thành RuntimeException nghiệp vụ (FileConversionException)
    }
}
```

### 3.3. Bộ chuyển đổi Office sang PDF (`OfficeToPdfConverter`)

```java
@Component
public class OfficeToPdfConverter implements PdfConverterStrategy {

    private static final Set<String> SUPPORTED_MIMES = Set.of(
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "text/plain",
            "application/rtf"
    );

    private final RestClient restClient;

    public OfficeToPdfConverter(
            @Value("${app.gotenberg.url}") String gotenbergUrl,
            @Value("${app.gotenberg.connect-timeout-seconds:5}") int connectTimeout,
            @Value("${app.gotenberg.read-timeout-seconds:30}") int readTimeout
    ) {
        // TODO: Cấu hình SimpleClientHttpRequestFactory với connectTimeout và readTimeout
        this.restClient = RestClient.builder().baseUrl(gotenbergUrl).build();
    }

    @Override
    public boolean supports(String mimeType) {
        return SUPPORTED_MIMES.contains(mimeType);
    }

    @Override
    public void convert(Path sourceFile, Path targetPdfFile) {
        // TODO 1: Tạo MultiValueMap<String, Object>, đưa FileSystemResource(sourceFile) vào key "files"
        // TODO 2: Gọi POST /forms/libreoffice/convert với MediaType.MULTIPART_FORM_DATA
        // TODO 3: Ghi byte[] trả về ra file tạm (.tmp) rồi ATOMIC_MOVE sang targetPdfFile
    }
}
```

### 3.4. Service điều phối (`FileConversionRouter`)

```java
@Service
@RequiredArgsConstructor
public class FileConversionRouter {

    private final List<PdfConverterStrategy> strategies;
    private final Tika tika = new Tika();

    public String detectRealMimeType(Path sourceFile) {
        // TODO: Gọi tika.detect(sourceFile) và bọc IOException thành RuntimeException
        return null;
    }

    public void convertToPdf(Path sourceFile, Path targetPdfFile, String mimeType) {
        // TODO: Duyệt strategies bằng Stream (.filter(s -> s.supports(mimeType)).findFirst())
        // Không tìm thấy -> ném UnsupportedFileFormatException (HTTP 415 hoặc 400)
        // Tìm thấy -> gọi strategy.convert(sourceFile, targetPdfFile)
    }
}
```

---

## 4. Các lưu ý kỹ thuật & Bẫy thường gặp

* **Không mở `@Transactional` lúc gọi Gotenberg:** Tránh giữ chặt kết nối HikariCP trong suốt thời gian chờ mạng render file. Chỉ dùng transaction ngắn ở bước đọc metadata ban đầu và bước lưu `convertedPath` sau khi ghi xong file PDF.
* **Đuôi mở rộng của file gửi sang Gotenberg:** Gotenberg dựa vào extension trong header multipart để định tuyến sang LibreOffice. Nếu file trên ổ đĩa lưu bằng UUID không đuôi, cần override `getFilename()` trên `FileSystemResource` để trả về tên kèm đuôi từ `originalName`.
* **Ghi file an toàn qua file tạm:** Ghi dữ liệu ra file `.tmp` rồi dùng `Files.move(..., StandardCopyOption.ATOMIC_MOVE)` để tránh tạo file PDF `0 KB` bị hỏng nếu có lỗi giữa chừng.
* **Lỗi font tiếng Việt trên Docker:** Mount thư mục chứa font `.ttf` Windows (`Times New Roman`, `Arial`, `Tahoma`) vào `/usr/local/share/fonts/custom` trong container Gotenberg.