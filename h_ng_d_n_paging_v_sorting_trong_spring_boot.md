# Hướng dẫn Paging, Sorting và Custom Limit/Offset trong Spring Boot

Phân trang (**Paging**) và sắp xếp (**Sorting**) trong Spring Boot chia làm hai hướng tiếp cận chính: sử dụng cơ chế chuẩn `Pageable` của Spring Data JPA cho các API danh sách thông thường, và tự viết truy vấn `LIMIT` / `OFFSET` cho các báo cáo SQL phức tạp hoặc API nhận trực tiếp tham số `offset` lẻ.

---

## 1. Phân biệt `Page`, `Slice` và Custom `Limit/Offset`

Tùy vào giao diện Frontend (bảng quản trị có số trang hay cuộn vô tận) và độ phức tạp của câu SQL, bạn chọn kiểu trả về tương ứng:

| Tiêu chí | `Page<T>` (Chuẩn Spring Data) | `Slice<T>` (Cuộn vô tận) | Custom `LIMIT` / `OFFSET` |
| :--- | :--- | :--- | :--- |
| **Số câu SQL bắn xuống DB** | **2 câu** (`SELECT ... LIMIT/OFFSET` + `SELECT COUNT(*)`) | **1 câu** (`SELECT ... LIMIT size + 1`) | **1 hoặc 2 câu** (tùy có cần `totalElements` hay không) |
| **Thông tin trả về** | Có đủ `totalElements`, `totalPages` | Chỉ biết `hasNext` (còn trang sau hay không) | Tự kiểm soát hoàn toàn cấu trúc và query |
| **Khi nào nên dùng** | Bảng dữ liệu Admin (`Product`, `Customer`, `Order`) | Feed sản phẩm mobile / Infinite Scroll | Query Native SQL phức tạp (`GROUP BY`, CTE) hoặc API nhận `?limit=&offset=` |

### Hai cạm bẫy cần tránh khi làm Paging với JPA
1. **Không dùng `JOIN FETCH` trực tiếp với `Pageable`:** Nếu viết `@Query("SELECT p FROM Product p JOIN FETCH p.productType")` và trả về `Page<Product>`, Hibernate sẽ báo lỗi không sinh được câu `COUNT(*)` hoặc tải toàn bộ bảng lên RAM rồi mới cắt trang (`HHH90003004`). Với quan hệ `@ManyToOne` / `@OneToOne`, hãy dùng **`@EntityGraph`** thay thế.
2. **Không trả trực tiếp `Page<Entity>` ra Controller:** Trả thẳng object `Page` của Spring sẽ làm lộ nhiều trường thừa (`pageable`, `sort`, `empty`...) và gây cảnh báo serialize. Hãy bọc qua một class `PageResponseDTO<T>` gọn gàng.

---

## 2. Triển khai chuẩn `Pageable` + `Sort` trên module `Product`

### Bước 1: Tạo `DTOs/responses/PageResponseDTO.java` dùng chung
Quy ước chuẩn thực tế là **API nhận `page` bắt đầu từ `1`** (thân thiện với Frontend), sau đó tầng Service tự trừ đi `1` để khớp với `PageRequest` của Spring (bắt đầu từ `0`).

```java
package com.java.spring_boot_practice.DTOs.responses;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponseDTO<T> {
    private List<T> items;
    private int page;           // Trang hiện tại (1-based)
    private int size;           // Số phần tử mỗi trang
    private long totalElements; // Tổng số bản ghi khớp điều kiện
    private int totalPages;     // Tổng số trang
    private boolean hasNext;
    private boolean hasPrevious;
}
```

### Bước 2: Dùng `@EntityGraph` trong `repositories/ProductRepo.java`
`@EntityGraph` tự động sinh câu lệnh `LEFT OUTER JOIN product_type` để chống lỗi N+1 query mà vẫn tương thích 100% với `Pageable` và câu `COUNT(*)` của PostgreSQL:

```java
public interface ProductRepo extends JpaRepository<Product, Long> {
    // ... giữ nguyên các hàm findByProductIdWithLock, findByProductCodeWithLock

    @EntityGraph(attributePaths = {"productType"})
    Page<Product> findByIsActiveTrue(Pageable pageable);

    // Kết hợp tìm kiếm theo tên sản phẩm + phân trang + sắp xếp
    @EntityGraph(attributePaths = {"productType"})
    Page<Product> findByIsActiveTrueAndProdNameContainingIgnoreCase(String keyword, Pageable pageable);
}
```

### Bước 3: Xử lý `PageRequest` và Whitelist trường `Sort` trong `ProductServiceImpl.java`
Nếu client truyền `?sortBy=tenCotLinhTinh`, Spring Data JPA sẽ ném `PropertyReferenceException` làm rơi xuống lỗi hệ thống `500`. Bạn nên kiểm tra `sortBy` qua một danh sách trắng (`Set`) và ném `GeneralException` (`400 Bad Request`):

```java
private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
        "prodId", "prodCode", "prodName", "price", "stock"
);

public PageResponseDTO<ProductResponseDTO> getProductsPaged(
        int page, int size, String sortBy, String sortDir, String keyword) {

    // 1. Validate trang, kích thước và tên cột sắp xếp
    int pageIndex = Math.max(page - 1, 0);
    int pageSize = Math.min(Math.max(size, 1), 100); // Giới hạn tối đa 100 item/trang để tránh quá tải RAM

    if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
        throw new GeneralException("Trường sắp xếp không hợp lệ: " + sortBy);
    }

    // 2. Tạo đối tượng Sort và Pageable
    Sort.Direction direction = "desc".equalsIgnoreCase(sortDir)
            ? Sort.Direction.DESC
            : Sort.Direction.ASC;
    Pageable pageable = PageRequest.of(pageIndex, pageSize, Sort.by(direction, sortBy));

    // 3. Truy vấn DB
    Page<Product> productPage = (keyword != null && !keyword.isBlank())
            ? productRepo.findByIsActiveTrueAndProdNameContainingIgnoreCase(keyword.trim(), pageable)
            : productRepo.findByIsActiveTrue(pageable);

    // 4. Map sang PageResponseDTO
    List<ProductResponseDTO> items = productPage.getContent().stream()
            .map(productMapper::toProductResponseDTO)
            .toList();

    return PageResponseDTO.<ProductResponseDTO>builder()
            .items(items)
            .page(productPage.getNumber() + 1)
            .size(productPage.getSize())
            .totalElements(productPage.getTotalElements())
            .totalPages(productPage.getTotalPages())
            .hasNext(productPage.hasNext())
            .hasPrevious(productPage.hasPrevious())
            .build();
}
```

### Bước 4: Mở endpoint trên `ProductController.java`

```java
@GetMapping("/paged")
@PreAuthorize("hasAuthority('product:read')")
public ResponseEntity<PageResponseDTO<ProductResponseDTO>> getProductsPaged(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "prodId") String sortBy,
        @RequestParam(defaultValue = "asc") String sortDir,
        @RequestParam(required = false) String keyword) {

    return ResponseEntity.ok(productServices.getProductsPaged(page, size, sortBy, sortDir, keyword));
}
```

Ví dụ URL gọi thử:
`GET /api/v1/product/paged?page=1&size=5&sortBy=price&sortDir=desc&keyword=ban`

---

## 3. Custom Paging bằng `LIMIT` / `OFFSET`

Khi Frontend truyền trực tiếp `?limit=10&offset=15` (vị trí `offset` lẻ không chia hết cho `limit`, nên không dùng `PageRequest.of(page, size)` thông thường được) hoặc khi bạn cần viết câu SQL báo cáo phức tạp trên PostgreSQL, có **2 cách triển khai chuẩn**:

### Cách A: Tự viết `OffsetBasedPageRequest` (Tái sử dụng được toàn bộ `JpaRepository`)
Tạo một class implement interface `Pageable` của Spring Data. Nhờ đó, bạn vẫn dùng được mọi hàm có sẵn trong `ProductRepo` (`@EntityGraph`, `Sort`, `Page<T>`) mà truyền thẳng `offset` và `limit` vào:

```java
package com.java.spring_boot_practice.Configs;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class OffsetBasedPageRequest implements Pageable {
    private final long offset;
    private final int limit;
    private final Sort sort;

    public OffsetBasedPageRequest(long offset, int limit, Sort sort) {
        if (offset < 0) throw new IllegalArgumentException("Offset must not be less than zero!");
        if (limit < 1) throw new IllegalArgumentException("Limit must not be less than one!");
        this.offset = offset;
        this.limit = limit;
        this.sort = (sort == null) ? Sort.unsorted() : sort;
    }

    @Override
    public int getPageNumber() {
        return (int) (offset / limit);
    }

    @Override
    public int getPageSize() {
        return limit;
    }

    @Override
    public long getOffset() {
        return offset;
    }

    @Override
    public Sort getSort() {
        return sort;
    }

    @Override
    public Pageable next() {
        return new OffsetBasedPageRequest(getOffset() + getPageSize(), getPageSize(), getSort());
    }

    @Override
    public Pageable previousOrFirst() {
        return hasPrevious()
                ? new OffsetBasedPageRequest(Math.max(0, getOffset() - getPageSize()), getPageSize(), getSort())
                : first();
    }

    @Override
    public Pageable first() {
        return new OffsetBasedPageRequest(0, getPageSize(), getSort());
    }

    @Override
    public Pageable withPage(int pageNumber) {
        return new OffsetBasedPageRequest((long) pageNumber * getPageSize(), getPageSize(), getSort());
    }

    @Override
    public boolean hasPrevious() {
        return offset > 0;
    }
}
```

Trong Service, bạn khởi tạo:
```java
Pageable pageable = new OffsetBasedPageRequest(offset, limit, Sort.by(direction, sortBy));
Page<Product> result = productRepo.findByIsActiveTrue(pageable);
```

### Cách B: Native SQL Query trực tiếp với `LIMIT :limit OFFSET :offset` trên PostgreSQL
Dùng cách này khi câu truy vấn có `JOIN` nhiều bảng, `GROUP BY`, tính tổng doanh thu hoặc dùng hàm đặc thù của PostgreSQL.

> **Lưu ý bảo mật và kỹ thuật với Native SQL:**
> * **Không thể truyền tên cột vào `ORDER BY :sortBy`:** PostgreSQL sẽ hiểu `:sortBy` là một chuỗi hằng số (string literal) chứ không phải tên cột, dẫn đến câu lệnh không hề sắp xếp.
> * **Không cộng chuỗi trực tiếp từ input người dùng:** Sẽ dính lỗ hổng **SQL Injection**. Thay vào đó, hãy dùng `CASE WHEN` ngay trong SQL hoặc ánh xạ tên cột qua `Map` whitelist.

**Ví dụ trong `ProductRepo.java` (trả về Interface Projection để lấy luôn tên loại sản phẩm trong 1 query duy nhất):**

```java
public interface ProductSummaryProjection {
    String getProdCode();
    String getProdName();
    Integer getStock();
    BigDecimal getPrice();
    String getProdTypeName();
}

// Trong ProductRepo:
@Query(value = """
        SELECT p.prod_code AS prodCode,
               p.prod_name AS prodName,
               p.stock AS stock,
               p.price AS price,
               pt.prod_type AS prodTypeName
        FROM product p
        LEFT JOIN product_type pt ON p.prod_type_id = pt.prod_type_id
        WHERE p.is_active = true
          AND (:keyword IS NULL OR p.prod_name ILIKE CONCAT('%', :keyword, '%'))
        ORDER BY
            CASE WHEN :sortBy = 'price' AND :sortDir = 'asc'  THEN p.price END ASC,
            CASE WHEN :sortBy = 'price' AND :sortDir = 'desc' THEN p.price END DESC,
            CASE WHEN :sortBy = 'name'  AND :sortDir = 'asc'  THEN p.prod_name END ASC,
            CASE WHEN :sortBy = 'name'  AND :sortDir = 'desc' THEN p.prod_name END DESC,
            p.prod_id ASC
        LIMIT :limit OFFSET :offset
        """, nativeQuery = true)
List<ProductSummaryProjection> searchProductsNative(
        @Param("keyword") String keyword,
        @Param("sortBy") String sortBy,
        @Param("sortDir") String sortDir,
        @Param("limit") int limit,
        @Param("offset") long offset);

@Query(value = """
        SELECT COUNT(*)
        FROM product p
        WHERE p.is_active = true
          AND (:keyword IS NULL OR p.prod_name ILIKE CONCAT('%', :keyword, '%'))
        """, nativeQuery = true)
long countProductsNative(@Param("keyword") String keyword);
```

### Mẹo tối ưu hiệu năng cho dữ liệu lớn (Keyset / Cursor Pagination)
Khi bảng có hàng triệu dòng, `OFFSET 500000` sẽ chậm vì PostgreSQL vẫn phải quét và đếm bỏ qua 500.000 dòng đầu tiên trước khi lấy dữ liệu. Với các luồng danh sách lớn, doanh nghiệp thường chuyển sang **Keyset / Cursor Pagination** dùng điều kiện:

```sql
WHERE prod_id > :lastSeenId
ORDER BY prod_id ASC
LIMIT :limit
```

Cách này giúp tốc độ truy vấn luôn giữ ở mức $O(\log N)$ nhờ tận dụng trực tiếp B-Tree Index của khóa chính.