---
title: Hướng Dẫn Chi Tiết Cách Viết Unit Test (JUnit 5 + Mockito + AssertJ)
tags:
  - spring-boot
  - unit-test
  - junit5
  - mockito
  - study-notes
project: spring_boot_practice
created: 2026-12-09
---

# Hướng Dẫn Chi Tiết Cách Viết Unit Test Trong Spring Boot

Tài liệu này hướng dẫn từ bản chất đến thực hành cách viết **Unit Test tầng Service** bằng **JUnit 5**, **Mockito** và **AssertJ**, lấy ví dụ trực tiếp từ dự án `spring_boot_practice`.

---

## 1. Unit Test là gì? Phân biệt với Integration Test

**Unit Test (Kiểm thử đơn vị)** là việc kiểm tra **một đơn vị code nhỏ nhất** (thường là 1 hàm trong class `Service`) trong môi trường **cô lập hoàn toàn**:
* Không khởi động Spring Boot / Tomcat.
* Không kết nối PostgreSQL hay Redis thật.
* Mọi thành phần phụ thuộc bên ngoài (`Repository`, `Mapper`, `PasswordEncoder`, `JwtServices`...) đều được **giả lập (mock)**.

| Tiêu chí | Unit Test (`@ExtendWith(MockitoExtension.class)`) | Integration Test (`@SpringBootTest`) |
| :--- | :--- | :--- |
| **Spring Context** | Không khởi động | Nạp toàn bộ Bean, Controller, Security Filter |
| **Database / Redis** | Không cần (dùng `@Mock`) | Cần DB/Redis thật hoặc Testcontainers/H2 |
| **Tốc độ chạy** | Rất nhanh (~vài chục đến vài trăm ms) | Chậm (vài giây đến chục giây) |
| **Mục tiêu chính** | Kiểm tra logic nghiệp vụ (`if/else`, tính toán, trừ kho, ném exception) | Kiểm tra sự khớp nối toàn hệ thống (HTTP, JSON, SQL thật, `@PreAuthorize`) |

---

## 2. Cơ chế phối hợp giữa JUnit 5 và Mockito

Khi chạy lệnh test, 3 thư viện phối hợp như sau:
1. **JUnit 5:** Bộ máy điều phối vòng đời — tìm các hàm `@Test`, tạo mới instance class test cho từng hàm, chạy `@BeforeEach`, thu thập kết quả xanh/đỏ.
2. **Mockito:** Tạo "diễn viên đóng thế" (proxy rỗng bằng ByteBuddy) cho các `@Mock`, tiêm chúng vào class thật gắn `@InjectMocks`, trả về dữ liệu giả theo kịch bản `when(...)` và ghi nhật ký mọi lời gọi hàm để `verify(...)`.
3. **AssertJ:** Thư viện kiểm chứng kết quả với cú pháp đọc như tiếng Anh (`assertThat(a).isEqualTo(b)`, `assertThatThrownBy(...)`).

Cầu nối giữa JUnit 5 và Mockito chính là annotation đặt trên đầu class test:
```java
@ExtendWith(MockitoExtension.class)
```

---

## 3. Quy trình 4 bước để tự viết Unit Test từ con số 0

### Bước 1: Tạo file Test đúng vị trí song song
Code chính nằm ở đâu trong `src/main/java` thì file test đặt đúng package đó trong `src/test/java` và thêm hậu tố `Test`:
* Code chính: `src/main/java/com/java/spring_boot_practice/services/impl/StaffServiceImpl.java`
* File test: `src/test/java/com/java/spring_boot_practice/services/impl/StaffServiceImplTest.java`

### Bước 2: Khai báo `@Mock` và `@InjectMocks`
Quy tắc dễ nhớ:
* **Class đang đem đi test** $\rightarrow$ gắn **`@InjectMocks`**.
* **Tất cả các biến `private final` được tiêm vào constructor của class đó** $\rightarrow$ gắn **`@Mock`**.

```java
@ExtendWith(MockitoExtension.class)
class StaffServiceImplTest {

    @Mock private UserRepo userRepo;
    @Mock private DepartmentRepo departmentRepo;
    @Mock private StaffRepo staffRepo;
    @Mock private StaffMapper staffMapper;

    @InjectMocks
    private StaffServiceImpl staffService;
}
```
> **Cách hoạt động:** Mockito tự tạo object thật `new StaffServiceImpl(userRepo, departmentRepo, staffRepo, staffMapper)` với 4 tham số là 4 object giả.

### Bước 3: Đọc code thật để liệt kê toàn bộ Test Case
Mở hàm cần test lên và **đếm mọi nhánh `if`, `else`, `orElseThrow`**. Mỗi nhánh rẽ là ít nhất 1 test case:
1. **Happy Path (Luồng thành công):** Mọi điều kiện đều hợp lệ, chạy trơn tru từ đầu đến cuối.
2. **Unhappy Path (Luồng lỗi):** Không tìm thấy dữ liệu (`Optional.empty()`), sai mật khẩu, hết tồn kho...
3. **Edge Case (Trường hợp biên):** Dữ liệu bị xóa mềm (`isActive = false`), danh sách rỗng, số lượng trùng lặp cần gộp...

**Quy ước đặt tên hàm test (tự giải thích được mục đích):**
`tenHam_KetQuaMongDoi_KhiDieuKien`
* `getByStaffCode_ReturnsDto_WhenStaffIsActive`
* `getByStaffCode_ThrowsNotFound_WhenStaffIsInactive`
* `placeOrder_ThrowsGeneralException_WhenStockIsInsufficient`

### Bước 4: Viết từng `@Test` theo mô hình AAA (Arrange – Act – Assert)
Mỗi hàm test chia rõ 3 đoạn tách nhau bằng dòng trống:
1. **Arrange (Chuẩn bị):** Tạo dữ liệu đầu vào (DTO, Entity) và mớm kịch bản cho `@Mock` bằng `when(...).thenReturn(...)`.
2. **Act (Thực thi):** Gọi đúng 1 hàm thật trên `@InjectMocks`.
3. **Assert (Kiểm chứng):** Kiểm tra giá trị trả về / trạng thái biến đổi (`assertThat`) và kiểm tra tương tác với Mock (`verify`).

---

## 4. Từ điển cú pháp cốt lõi (Dùng cho 90% mọi bài test)

### 4.1. Mớm kịch bản (Stubbing)
* **Trả về giá trị cố định:**
  ```java
  when(staffRepo.findByStaffCode("NV01")).thenReturn(Optional.of(activeStaff));
  ```
* **Trả về chính object được truyền vào `save()`** (rất hay dùng khi Service tự `new` object bên trong hàm):
  ```java
  when(orderRepo.save(any(Eorder.class))).thenAnswer(inv -> inv.getArgument(0));
  ```
* **Ép hàm ném Exception:**
  ```java
  when(jwtServices.parseAndVerifyRefreshToken("bad")).thenThrow(new UnauthorizedException("Invalid"));
  ```

### 4.2. Kiểm chứng kết quả (AssertJ)
* **Kiểm tra giá trị thông thường:**
  ```java
  assertThat(result).isNotNull();
  assertThat(result.getStaffCode()).isEqualTo("NV01");
  assertThat(activeStaff.getIsActive()).isFalse();
  ```
* **So sánh tiền tệ `BigDecimal`** (luôn dùng `isEqualByComparingTo` để tránh lỗi `100.0` khác `100.00`):
  ```java
  assertThat(total).isEqualByComparingTo("24500000");
  ```
* **Kiểm tra ném Exception** (Act nằm luôn trong lambda):
  ```java
  assertThatThrownBy(() -> staffService.getByStaffCode("NV99"))
          .isInstanceOf(ResourceNotFoundException.class)
          .hasMessageContaining("NV99");
  ```

### 4.3. Kiểm chứng hành vi tương tác (Mockito Verify & Captor)
* **Xác nhận hàm đã được gọi (bắt buộc khi test hàm `void`):**
  ```java
  verify(staffRepo).save(activeStaff);            // Mặc định kiểm tra gọi đúng 1 lần
  verify(orderRepo, times(1)).save(any());        // Chỉ rõ số lần gọi
  ```
* **Xác nhận hàm KHÔNG bao giờ được gọi** (khi lỗi xảy ra trước đó):
  ```java
  verify(orderRepo, never()).save(any());
  ```
* **Bắt lại object được tạo bên trong hàm để soi chi tiết (`ArgumentCaptor`):**
  ```java
  ArgumentCaptor<Eorder> captor = ArgumentCaptor.forClass(Eorder.class);
  verify(orderRepo).save(captor.capture());
  assertThat(captor.getValue().getOrderDetails()).hasSize(1);
  ```

---

## 5. Ví dụ hoàn chỉnh trên `StaffServiceImplTest.java`

```java
package com.java.spring_boot_practice.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.java.spring_boot_practice.DTOs.requests.StaffRequestDTO;
import com.java.spring_boot_practice.DTOs.responses.StaffResponseDTO;
import com.java.spring_boot_practice.exceptions.ResourceNotFoundException;
import com.java.spring_boot_practice.mappers.StaffMapper;
import com.java.spring_boot_practice.models.Department;
import com.java.spring_boot_practice.models.Staff;
import com.java.spring_boot_practice.models.User;
import com.java.spring_boot_practice.repositories.DepartmentRepo;
import com.java.spring_boot_practice.repositories.StaffRepo;
import com.java.spring_boot_practice.repositories.UserRepo;

@ExtendWith(MockitoExtension.class)
class StaffServiceImplTest {

    @Mock private UserRepo userRepo;
    @Mock private DepartmentRepo departmentRepo;
    @Mock private StaffRepo staffRepo;
    @Mock private StaffMapper staffMapper;

    @InjectMocks
    private StaffServiceImpl staffService;

    private Staff activeStaff;
    private StaffResponseDTO staffResponseDTO;

    // Tự động chạy trước MỖI hàm @Test để đảm bảo dữ liệu mẫu luôn sạch
    @BeforeEach
    void setUp() {
        activeStaff = new Staff();
        activeStaff.setStaffId(1L);
        activeStaff.setStaffCode("NV01");
        activeStaff.setStaffName("Nguyen Van A");
        activeStaff.setIsActive(true);

        staffResponseDTO = new StaffResponseDTO();
        staffResponseDTO.setStaffCode("NV01");
        staffResponseDTO.setStaffName("Nguyen Van A");
        staffResponseDTO.setIsActive(true);
    }

    @Test
    void getByStaffCode_ReturnsDto_WhenStaffIsActive() {
        // Arrange
        when(staffRepo.findByStaffCode("NV01")).thenReturn(Optional.of(activeStaff));
        when(staffMapper.toStaffResponseDTO(activeStaff)).thenReturn(staffResponseDTO);

        // Act
        StaffResponseDTO result = staffService.getByStaffCode("NV01");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getStaffCode()).isEqualTo("NV01");
        verify(staffMapper).toStaffResponseDTO(activeStaff);
    }

    @Test
    void getByStaffCode_ThrowsNotFound_WhenCodeDoesNotExist() {
        // Arrange
        when(staffRepo.findByStaffCode("NV99")).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> staffService.getByStaffCode("NV99"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("NV99");

        verify(staffMapper, never()).toStaffResponseDTO(any());
    }

    @Test
    void getByStaffCode_ThrowsNotFound_WhenStaffIsInactive() {
        // Arrange
        activeStaff.setIsActive(false);
        when(staffRepo.findByStaffCode("NV01")).thenReturn(Optional.of(activeStaff));

        // Act & Assert
        assertThatThrownBy(() -> staffService.getByStaffCode("NV01"))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(staffMapper, never()).toStaffResponseDTO(any());
    }

    @Test
    void createStaff_Success_LinksUserAndDepartmentAndSaves() {
        // Arrange
        StaffRequestDTO req = new StaffRequestDTO();
        req.setStaffCode("NV02");
        req.setStaffName("Tran Thi B");
        req.setUserId(10L);
        req.setDepartmentId(20L);

        User user = new User();
        user.setUserId(10L);

        Department dept = new Department();
        dept.setDepartmentId(20L);

        Staff mappedStaff = new Staff();
        mappedStaff.setStaffCode("NV02");

        when(userRepo.findById(10L)).thenReturn(Optional.of(user));
        when(staffMapper.toStaff(req)).thenReturn(mappedStaff);
        when(departmentRepo.findByDepartmentId(20L)).thenReturn(Optional.of(dept));
        when(staffRepo.save(mappedStaff)).thenReturn(mappedStaff);
        when(staffMapper.toStaffResponseDTO(mappedStaff)).thenReturn(staffResponseDTO);

        // Act
        StaffResponseDTO result = staffService.createStaff(req);

        // Assert
        assertThat(result).isNotNull();
        assertThat(mappedStaff.getUser()).isSameAs(user);
        assertThat(mappedStaff.getDepartment()).isSameAs(dept);
        verify(staffRepo).save(mappedStaff);
    }

    @Test
    void deleteStaff_SetsIsActiveFalseAndSaves() {
        // Arrange
        when(staffRepo.findByStaffCode("NV01")).thenReturn(Optional.of(activeStaff));

        // Act
        staffService.deleteStaff("NV01");

        // Assert
        assertThat(activeStaff.getIsActive()).isFalse();
        verify(staffRepo).save(activeStaff);
    }
}
```

---

## 6. Các lỗi thường gặp và cách xử lý nhanh

| Lỗi gặp phải | Nguyên nhân | Cách sửa |
| :--- | :--- | :--- |
| `PotentialStubbingProblem` (Strict stubbing argument mismatch) | Tham số truyền vào lúc `when(...)` khác với tham số code thật gọi (ví dụ mock `"phong"` nhưng request truyền `"admin"`). | Đồng bộ lại dữ liệu đầu vào và dòng `when(...)`. |
| `UnnecessaryStubbingException` | Khai báo `when(...)` cho một hàm nhưng luồng chạy thực tế đã ném lỗi trước đó nên không bao giờ chạm tới dòng mock này. | Xóa dòng `when(...)` thừa đi. |
| `InvalidUseOfMatchersException` | Trộn giá trị thô với `any()` trong cùng 1 lời gọi, ví dụ `repo.search("mac", any())`. | Bọc mọi giá trị thô bằng `eq(...)`: `repo.search(eq("mac"), any())`. |
| Lỗi biên dịch `int` vs `Long` | Truyền `100` thay vì `100L` cho các ID kiểu `Long`. | Thêm hậu tố `L` hoa sau số (`1L`, `100L`). |
| Lỗi `Unknown lifecycle phase` trên PowerShell | Dấu phẩy `,` trong `-Dtest=A,B` bị PowerShell hiểu là toán tử tạo mảng. | Bọc nguyên cụm trong nháy kép: `.\mvnw test "-Dtest=A,B"` hoặc `"-Dtest=*ServiceImplTest"`. |

---

## 7. Checklist tự kiểm tra khi viết xong Unit Test

- [ ] Class test có gắn `@ExtendWith(MockitoExtension.class)` và **không** gắn `@SpringBootTest`?
- [ ] Mỗi hàm `@Test` chỉ kiểm chứng **đúng 1 kịch bản** và độc lập hoàn toàn với các test khác?
- [ ] Đã bao phủ cả **Happy Path** (thành công) lẫn **Unhappy Path** (lỗi / không tìm thấy / hết hàng)?
- [ ] Với các nhánh lỗi, đã dùng `verify(..., never()).save(any())` để chắc chắn không ghi nhầm xuống DB?
- [ ] Với hàm trả về `void` (như `delete`, `logout`), đã kiểm tra sự thay đổi trạng thái object và `verify(...)`?