---
title: Lộ Trình Đào Tạo Intern Java Back-end (11 Tuần)
type: goal-tracker
tags:
  - intern-java
  - roadmap
  - goals
  - checklist
created: 2026-12-08
---
# Thông tin
## Họ và tên: Đặng Huy Phong
### Thời gian bắt đầu: `30/10/2026`
### Thời gian kết thúc: `30/1/2027`
# Lộ Trình Đào Tạo Intern Java Back-end (11 Tuần)

## Tổng Quan Lộ Trình

| Giai đoạn | Tuần | Nội dung chính |
| :--- | :---: | :--- |
| **1. SQL** | 1 - 3 | Thiết kế CSDL, truy vấn, tổng hợp và tối ưu |
| **2. Java & Back-end** | 4 - 10 | Java core, Maven/Gradle, Spring Boot, JPA, nâng cao |
| **3. Git** | 11 | Quản lý mã nguồn và quy trình phối hợp team |

> **Dự án xuyên suốt:** Hệ thống Quản lý đơn hàng (**E-commerce Mini**) sử dụng **PostgreSQL** — thiết kế CSDL ở Giai đoạn 1, xây RESTful API trên chính schema đó ở Giai đoạn 2, và phát triển tiếp theo quy trình Git ở Giai đoạn 3.

---

## Giai Đoạn 1: SQL (Tuần 1 - 3)

### Tuần 1: Đọc dữ liệu và thiết kế cấu trúc
- [x] Khái niệm RDBMS, bảng, dòng, cột, quan hệ. ✅ 2026-12-08
- [x] `SELECT`, `WHERE`, `ORDER BY`, `LIMIT/OFFSET`, `DISTINCT`, `LIKE`, `IN`, `BETWEEN`, alias. ✅ 2026-12-08
- [x] Kiểu dữ liệu và cách chọn: số, chuỗi, ngày giờ, boolean; tiền tệ dùng `DECIMAL`, không dùng `FLOAT`. ✅ 2026-12-08
- [x] Khoá: `PRIMARY KEY`, `UNIQUE`, composite key và surrogate key; `FOREIGN KEY` với `ON DELETE` / `ON UPDATE`; quan hệ n-n tách thành bảng trung gian. ✅ 2026-12-08
- [x] Ràng buộc `NOT NULL`, `CHECK`, `DEFAULT`. ✅ 2026-12-08
- [x] Chuẩn hoá 1NF - 2NF - 3NF; denormalize có chủ đích, snapshot giá tại thời điểm mua. ✅ 2026-12-08
- [x] `CREATE TABLE`, `ALTER TABLE`; naming convention nhất quán; vẽ ERD. ✅ 2026-12-08

### Tuần 2: Truy vấn dữ liệu
- [x] `INSERT`, `UPDATE`, `DELETE`. ✅ 2026-12-08
- [x] `NULL` và logic ba trạng thái: `IS NULL`, bẫy `NOT IN` với `NULL`, `COALESCE`. ✅ 2026-12-08
- [x] `INNER JOIN`, `LEFT JOIN`, `RIGHT JOIN`, `FULL OUTER JOIN`, self-join, `JOIN` nhiều bảng; bẫy đặt điều kiện ở `WHERE` so với ở `ON`. ✅ 2026-12-08
- [x] `EXISTS` / `NOT EXISTS`; toán tử tập hợp `UNION` vs `UNION ALL`, `INTERSECT`, `EXCEPT`. ✅ 2026-12-08

### Tuần 3: Tổng hợp, tối ưu và mở rộng
- [x] Hàm tổng hợp `COUNT`, `SUM`, `AVG`, `MIN`, `MAX`; `COUNT(*)` vs `COUNT(cột)`; `GROUP BY`, `HAVING`; thứ tự thực thi câu `SELECT`. ✅ 2026-12-08
- [x] Hàm ngày tháng và truy vấn báo cáo theo thời gian. ✅ 2026-12-08
- [x] Sub-query (trong `SELECT` / `FROM` / `WHERE`) và CTE (`WITH`). ✅ 2026-12-08
- [x] Index: B-Tree, selectivity, composite index và left-most prefix rule, các trường hợp index không được dùng; đọc `EXPLAIN`. ✅ 2026-12-08
- [x] Transaction và ACID; View; Stored Procedure. ✅ 2026-12-08

### Bài tập Giai đoạn 1 (E-commerce Mini - Database)
- [x] Vẽ ERD toàn hệ thống (khách hàng & địa chỉ giao hàng, danh mục & sản phẩm, đơn hàng nhiều dòng có snapshot giá, trạng thái đơn, thanh toán, vận chuyển). ✅ 2026-12-08
- [x] Viết script tạo bảng đầy đủ ràng buộc và dữ liệu mẫu. ✅ 2026-12-08
- [x] Bộ câu truy vấn nghiệp vụ và báo cáo (`JOIN`, tổng hợp, sub-query/CTE). ✅ 2026-12-08
- [x] Tạo Index kèm chứng minh hiệu quả bằng `EXPLAIN`. ✅ 2026-12-08
- [x] Viết View, Stored Procedure và một transaction cho luồng đặt hàng. ✅ 2026-12-08

---

## Giai Đoạn 2: Java & Back-end (Tuần 4 - 10)

### Tuần 4: Java core và package manager
- [x] Chuỗi, mảng, collection (`List`, `Set`, `Map`), toán tử. ✅ 2026-12-08
- [x] OOP: đóng gói, kế thừa, đa hình, trừu tượng; `interface` vs `abstract class`; overload vs override. ✅ 2026-12-08
- [x] Xử lý ngoại lệ: `try/catch/finally`, `try-with-resources`, checked vs unchecked, custom exception. ✅ 2026-12-08
- [x] Làm việc với file: `File`, `BufferedReader`, `java.nio.file`. ✅ 2026-12-08
- [x] Java 8: Lambda, Stream API, `Optional`, method reference, functional interface. ✅ 2026-12-08
- [x] Maven: `pom.xml`, dependency và scope, parent POM, vòng đời build, Maven Wrapper. ✅ 2026-12-08
- [x] Gradle: `build.gradle`, khai báo dependency, `./gradlew build`. ✅ 2026-12-08

### Tuần 5: Spring Boot - nền tảng
- [x] Spring Boot vs Spring thuần; Spring Initializr, starter, embedded server, `application.properties` / `.yml`. ✅ 2026-12-08
- [x] Luồng đi của request: HTTP request qua `DispatcherServlet`, Controller, Service, Repository và đường về. ✅ 2026-12-08
- [x] Dependency Injection và IoC: constructor/setter/field injection, `@Autowired`, circular dependency. ✅ 2026-12-08

### Tuần 6: Bean và cấu trúc dự án
- [x] Bean và `ApplicationContext`: cách container tạo và quản lý object. ✅ 2026-12-08
- [x] Vòng đời bean, các loại bean (scope), component scan: `@Component`, `@Service`, `@Repository`, `@Configuration`, `@Bean`. ✅ 2026-12-08
- [x] Cấu trúc dự án: phân tầng Controller - Service - Repository; phân biệt Entity và DTO. ✅ 2026-12-08

### Tuần 7: Tầng web
- [x] Xử lý request trong Controller: `@RestController`, mapping HTTP method, `@PathVariable`, `@RequestParam`, `@RequestBody`. ✅ 2026-12-08
- [x] REST API trả JSON, `ResponseEntity` và HTTP status code, quy ước đặt endpoint. ✅ 2026-12-08
- [x] Xử lý ngoại lệ tập trung: `@ControllerAdvice`, `@ExceptionHandler`, exception nghiệp vụ, response lỗi thống nhất. ✅ 2026-12-08
- [x] Validation: Bean Validation (`@Valid`, `@NotNull`, `@Size`), custom validator cho ràng buộc nghiệp vụ. ✅ 2026-12-08

### Tuần 8: JPA và công cụ đi kèm
- [x] JDBC thuần (`Connection`, `Statement`, `ResultSet`) làm nền trước khi vào JPA. ✅ 2026-12-08
- [x] Cấu hình datasource PostgreSQL, Hibernate là JPA provider. ✅ 2026-12-08
- [x] Map entity (`@Entity`, `@Id`, `@GeneratedValue`, `@Column`) và quan hệ `@OneToMany` / `@ManyToOne` / `@ManyToMany`. ✅ 2026-12-08
- [x] `JpaRepository`: CRUD cơ bản, query creation từ tên method, `@Query`; sort và paging (`Pageable`, `Sort`, `Page<T>`), custom paging bằng skip và limit. ✅ 2026-12-08
- [x] Logger (SLF4J + Logback, các log level), Lombok, DevTools, Swagger. ✅ 2026-12-08

### Tuần 9: Bài tập
- [ ] Dành toàn bộ tuần thực hiện bài tập lớn Giai đoạn 2.

### Tuần 10: Nâng cao
- [ ] Template engine: trả về HTML từ server, Thymeleaf (`th:text`, `th:each`, `th:if`, `Model`), JSP.
- [x] Unit testing: JUnit 5, Mockito, test tầng Service. ✅ 2026-12-08
- [x] Spring Security: hash password bằng BCrypt, phát hành và kiểm tra JWT, bảo vệ endpoint và phân quyền theo role. ✅ 2026-12-08
- [ ] Gửi mail: `spring-boot-starter-mail`, `JavaMailSender`, cấu hình SMTP, mail HTML theo template.

### Bài tập Giai đoạn 2 (E-commerce Mini - RESTful API)
- [x] Xây cấu trúc 3 lớp Controller - Service - Repository, kết nối PostgreSQL qua JPA trên schema Giai đoạn 1. ✅ 2026-12-08
- [x] CRUD sản phẩm và khách hàng, có validation và xử lý ngoại lệ tập trung. ✅ 2026-12-08
- [x] API danh sách có phân trang và sắp xếp. ✅ 2026-12-08
- [x] Logic đặt hàng: tạo đơn nhiều dòng, trừ tồn kho, báo lỗi khi không đủ hàng. ✅ 2026-12-08
- [x] Tài liệu API chạy được trên Swagger hoặc Postman. ✅ 2026-12-08
- [x] Unit test cho các nghiệp vụ chính ở tầng Service. ✅ 2026-12-08

---

## Giai Đoạn 3: Git (Tuần 11)

### Tuần 11: Quản lý mã nguồn và phối hợp team
- [ ] Khởi tạo repo, `add`, `commit`, `push`, `pull`; quản lý nhánh `feature` / `develop` / `main`.
- [ ] Quy trình Pull Request và code review; xử lý merge conflict; `rebase` so với `merge`.
- [ ] `.gitignore`: loại bỏ file rác và file cấu hình nhạy cảm.
- [ ] Conventional Commits: `feat`, `fix`, `refactor`.

### Bài tập Giai đoạn 3 (Quy trình Git thực tế)
- [ ] Tạo branch `feature/discount-logic`, làm tính năng giảm giá 10% cho đơn trên 1 triệu.
- [ ] Tạo Pull Request để mentor review; xử lý conflict do người khác sửa cùng dòng code trên `main`.
- [ ] Giữ lịch sử commit sạch, đặt tên theo chuẩn Conventional Commits.