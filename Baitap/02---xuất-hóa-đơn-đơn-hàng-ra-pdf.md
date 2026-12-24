---

title: 02 - Xuất hóa đơn đơn hàng ra PDF tags:

* spring-boot
* java
* pdf
* thymeleaf
* gotenberg
* backend

---

# Hướng dẫn triển khai Xuất hóa đơn đơn hàng (Order + OrderDetails) ra PDF

Tài liệu này hướng dẫn cách xuất dữ liệu động từ nhiều bảng (`Order`, `Customer/User`, `List<OrderDetail>`, `Product`) thành biểu mẫu hóa đơn PDF có bảng biểu, tổng tiền và tự động ngắt trang.

---

## 1. Lựa chọn kiến trúc Render hóa đơn

| Giải pháp | Thư viện / Công cụ | Ưu điểm | Nhược điểm |
| :--- | :--- | :--- | :--- |
| **Cách 1: HTML Template + Gotenberg Chromium** *(Khuyên dùng)* | `spring-boot-starter-thymeleaf` + Gotenberg (`/forms/chromium/convert/html`) | Tận dụng ngay container Gotenberg đang có; thiết kế giao diện hóa đơn bằng HTML/CSS thuần cực kỳ dễ căn chỉnh bảng, tự động ngắt trang khi đơn hàng có nhiều dòng sản phẩm. | Phụ thuộc dịch vụ Gotenberg đang chạy. |
| **Cách 2: HTML Template + OpenHTMLToPDF** | `thymeleaf` + `io.github.openhtmltopdf:openhtmltopdf-pdfbox` | Chạy thuần nội bộ trong JVM, không cần gọi HTTP ra ngoài. | Chỉ hỗ trợ CSS 2.1 (khó dùng Flexbox/Grid hiện đại), phải tự cấu hình nạp file font `.ttf` trong code Java. |

> \[!NOTE\] Luồng xử lý theo Cách 1 (Thymeleaf + Gotenberg) `Truy vấn Order kèm Details (JOIN FETCH)` $\rightarrow$ `Render chuỗi HTML từ template invoice.html (Thymeleaf)` $\rightarrow$ `Gửi chuỗi HTML sang Gotenberg (/forms/chromium/convert/html)` $\rightarrow$ `Nhận byte[] PDF và stream về client`.

---

## 2. Yêu cầu hệ thống & Khung code gợi ý

### 2.1. Dependency (`pom.xml`)

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
```

### 2.2. Template HTML (`src/main/resources/templates/invoice.html`)

Sử dụng các thuộc tính `th:text`, `th:each` của Thymeleaf để lặp danh sách chi tiết đơn hàng:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8"/>
    <style>
        @page { size: A4; margin: 15mm; }
        body { font-family: 'DejaVu Sans', Arial, sans-serif; font-size: 13px; }
        table { width: 100%; border-collapse: collapse; margin-top: 16px; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
        /* Ngăn không cho 1 dòng sản phẩm bị cắt đôi khi nhảy sang trang A4 mới */
        tr { break-inside: avoid; }
        thead { display: table-header-group; }
    </style>
</head>
<body>
    <h2>HÓA ĐƠN BÁN HÀNG #<span th:text="${order.orderCode}">ORD-001</span></h2>
    <p>Khách hàng: <strong th:text="${order.customerName}">Nguyễn Văn A</strong></p>
    <table>
        <thead>
            <tr>
                <th>STT</th>
                <th>Sản phẩm</th>
                <th>Số lượng</th>
                <th>Đơn giá</th>
                <th>Thành tiền</th>
            </tr>
        </thead>
        <tbody>
            <tr th:each="item, stat : ${order.items}">
                <td th:text="${stat.count}">1</td>
                <td th:text="${item.productName}">Sản phẩm A</td>
                <td th:text="${item.quantity}">2</td>
                <td th:text="${#numbers.formatDecimal(item.unitPrice, 0, 'COMMA', 0, 'POINT')}">100,000</td>
                <td th:text="${#numbers.formatDecimal(item.subTotal, 0, 'COMMA', 0, 'POINT')}">200,000</td>
            </tr>
        </tbody>
    </table>
    <h3 style="text-align: right;">
        Tổng thanh toán: <span th:text="${#numbers.formatDecimal(order.totalAmount, 0, 'COMMA', 0, 'POINT')}">200,000</span> VNĐ
    </h3>
</body>
</html>
```

### 2.3. Service xuất hóa đơn (`InvoicePdfService`)

```java
@Service
@RequiredArgsConstructor
public class InvoicePdfService {

    private final OrderRepository orderRepo;
    private final TemplateEngine templateEngine; // Spring tự tiêm Thymeleaf TemplateEngine
    private final RestClient gotenbergRestClient;

    @Transactional(readOnly = true)
    public OrderInvoiceDto loadOrderData(UUID orderCode, String currentUsername) {
        // TODO 1: Dùng câu query có JOIN FETCH để lấy Order + OrderDetails + Product trong 1 query duy nhất
        // (Tránh lỗi N+1 query khi duyệt từng dòng chi tiết đơn hàng)
        
        // TODO 2: Kiểm tra quyền (chỉ chủ đơn hàng hoặc ADMIN/STAFF mới được xuất hóa đơn)
        // TODO 3: Map sang DTO phẳng (OrderInvoiceDto) để giải phóng Persistence Context trước khi gọi Gotenberg
        return null;
    }

    public byte[] generateInvoicePdf(UUID orderCode, String currentUsername) {
        // Bước 1: Lấy dữ liệu trong transaction ngắn
        OrderInvoiceDto invoiceDto = loadOrderData(orderCode, currentUsername);

        // Bước 2: Đổ dữ liệu vào template Thymeleaf -> sinh chuỗi HTML
        Context context = new Context();
        context.setVariable("order", invoiceDto);
        String renderedHtml = templateEngine.process("invoice", context);

        // Bước 3: Gửi sang Gotenberg endpoint /forms/chromium/convert/html
        // TODO: Tạo ByteArrayResource từ renderedHtml.getBytes(StandardCharsets.UTF_8)
        // BẮT BUỘC override getFilename() trả về chính xác "index.html"
        // Đưa vào MultiValueMap với key "files" và POST tới "/forms/chromium/convert/html"
        return new byte[0];
    }
}
```

---

## 3. Các bẫy thường gặp khi xuất hóa đơn PDF

* **Bẫy đặt tên file HTML với Gotenberg:** Endpoint `/forms/chromium/convert/html` bắt buộc file HTML chính gửi lên trong key `files` phải có `getFilename()` là **`index.html`**. Nếu đặt tên khác (ví dụ `invoice.html`), Gotenberg sẽ trả về lỗi `400 Bad Request`.
* **Lỗi N+1 Query trên `OrderDetails`:** Nếu `Order` có 30 món hàng và quan hệ `@OneToMany` để mặc định `FetchType.LAZY`, việc gọi `detail.getProduct().getName()` trong vòng lặp map DTO sẽ bắn thêm 30 câu `SELECT` xuống bảng `products`. Hãy viết sẵn câu `@Query("SELECT o FROM Order o LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product WHERE o.orderCode = :code")` trong `OrderRepository`.
* **Cache hóa đơn theo trạng thái đơn hàng:** Nếu đơn hàng đã chốt (`COMPLETED` / `PAID`), bạn có thể lưu file PDF hóa đơn vào ổ đĩa để tải lại tức thì; nhưng nếu đơn hàng vẫn đang cho phép chỉnh sửa (`PENDING`), không nên cache mà phải render lại từ dữ liệu mới nhất.