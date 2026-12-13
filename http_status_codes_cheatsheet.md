# HTTP Status Codes Cheatsheet (Chuẩn RFC 9110)

> **Ghi chú:** Các mã có dấu **★** là những mã phổ biến và quan trọng nhất trong lập trình Web & REST API.

---

## Tổng quan 5 nhóm mã trạng thái

| Nhóm mã | Tên tiếng Anh | Ý nghĩa cốt lõi              | Mẹo ghi nhớ nhanh        |
| :------ | :------------ | :--------------------------- | :----------------------- |
| **1xx** | Informational | Phản hồi thông tin tạm thời  | *"Đang xử lý, chờ chút"* |
| **2xx** | Success       | Yêu cầu thành công           | *"Mọi thứ ổn cả"*        |
| **3xx** | Redirection   | Điều hướng sang địa chỉ khác | *"Đi hướng khác nhé"*    |
| **4xx** | Client Error  | Lỗi từ phía Client           | *"Lỗi của bạn (Client)"* |
| **5xx** | Server Error  | Lỗi từ phía Server           | *"Lỗi của tôi (Server)"* |

---

## 1xx — Informational (Phản hồi thông tin)

| Mã | Tên chuẩn | Giải thích & Ngữ cảnh sử dụng |
| :--- | :--- | :--- |
| **100** | Continue | Server đã nhận phần header của request, client có thể tiếp tục gửi phần body lớn. |
| **101 ★** | Switching Protocols | Server đồng ý chuyển đổi giao thức (ví dụ: nâng cấp từ HTTP sang **WebSocket**). |
| **102** | Processing | *(WebDAV)* Server đã nhận và đang xử lý request nhưng chưa có kết quả cuối cùng, tránh timeout. |
| **103** | Early Hints | Trả về trước một số header (như `Link`) để trình duyệt tải trước tài nguyên (CSS/JS) trong khi server chuẩn bị response chính. |

---

## 2xx — Success (Thành công)

| Mã | Tên chuẩn | Giải thích & Ngữ cảnh sử dụng |
| :--- | :--- | :--- |
| **200 ★** | OK | Request thành công. Dữ liệu trả về tùy thuộc vào phương thức (GET: tài nguyên; POST/PUT: kết quả xử lý). |
| **201 ★** | Created | Request thành công và một tài nguyên mới đã được tạo ra. Thường dùng cho phương thức **POST**. |
| **202 ★** | Accepted | Request đã được chấp nhận để xử lý bất đồng bộ (background job/queue) nhưng chưa hoàn thành ngay. |
| **203** | Non-Authoritative Information | Dữ liệu trả về thành công nhưng đã bị proxy trung gian chỉnh sửa so với bản gốc từ origin server. |
| **204 ★** | No Content | Server xử lý thành công nhưng không trả về nội dung (body rỗng). Rất phổ biến với **DELETE** hoặc **PUT**. |
| **205** | Reset Content | Yêu cầu client làm mới (reset) giao diện hiển thị (ví dụ: xóa trắng form sau khi submit). |
| **206 ★** | Partial Content | Server chỉ gửi một phần dữ liệu theo header `Range`. Dùng khi tải file lớn hoặc streaming video. |
| **207** | Multi-Status | *(WebDAV)* Trả về trạng thái của nhiều thao tác con khác nhau trong cùng một phản hồi XML. |
| **208** | Already Reported | *(WebDAV)* Dùng trong 207 Multi-Status để tránh lặp lại thông tin của các thành viên đã liệt kê trước đó. |
| **226** | IM Used | Server đã thực hiện yêu cầu GET và trả về kết quả đã áp dụng một hoặc nhiều thao tác biến đổi (delta). |

---

## 3xx — Redirection (Điều hướng)

| Mã | Tên chuẩn | Giải thích & Ngữ cảnh sử dụng |
| :--- | :--- | :--- |
| **300** | Multiple Choices | Request có nhiều lựa chọn phản hồi khả dĩ (nhiều định dạng file hoặc ngôn ngữ) để client chọn. |
| **301 ★** | Moved Permanently | Tài nguyên chuyển sang URL mới **vĩnh viễn**. Trình duyệt lưu cache và SEO chuyển điểm sang URL mới. |
| **302 ★** | Found | Tài nguyên chuyển sang URL mới **tạm thời**. Trình duyệt thường tự đổi phương thức POST thành GET. |
| **303** | See Other | Điều hướng client sang URL khác và bắt buộc dùng phương thức **GET** (thường dùng sau khi submit form POST). |
| **304 ★** | Not Modified | Tài nguyên không thay đổi từ lần cuối tải về (dựa vào `ETag` / `Last-Modified`). Client dùng bản cache. |
| **305** | Use Proxy | *(Đã lỗi thời / Deprecated)* Yêu cầu truy cập tài nguyên thông qua một proxy được chỉ định. |
| **307 ★** | Temporary Redirect | Điều hướng **tạm thời** giống 302, nhưng **giữ nguyên phương thức HTTP** (POST vẫn là POST). |
| **308 ★** | Permanent Redirect | Điều hướng **vĩnh viễn** giống 301, nhưng **giữ nguyên phương thức HTTP** và body của request ban đầu. |

---

## 4xx — Client Error (Lỗi phía Client)

| Mã | Tên chuẩn | Giải thích & Ngữ cảnh sử dụng |
| :--- | :--- | :--- |
| **400 ★** | Bad Request | Server không thể xử lý request do lỗi từ phía client (sai cú pháp JSON, thiếu tham số bắt buộc). |
| **401 ★** | Unauthorized | **Chưa xác thực (Unauthenticated)**. Client chưa đăng nhập hoặc token/API key bị thiếu, sai, hết hạn. |
| **402** | Payment Required | Dành riêng cho hệ thống thanh toán kỹ thuật số (một số API dùng khi hết hạn mức gói trả phí). |
| **403 ★** | Forbidden | **Không có quyền truy cập**. Server biết bạn là ai (đã đăng nhập), nhưng bạn bị cấm truy cập tài nguyên này. |
| **404 ★** | Not Found | Server không tìm thấy tài nguyên theo URL được yêu cầu. |
| **405 ★** | Method Not Allowed | URL tồn tại nhưng không hỗ trợ phương thức HTTP đang dùng (ví dụ: gọi `DELETE` lên endpoint chỉ cho `GET`). |
| **406** | Not Acceptable | Server không thể trả về định dạng dữ liệu phù hợp với header `Accept` mà client yêu cầu. |
| **407** | Proxy Authentication Required | Giống lỗi 401, nhưng việc xác thực phải được thực hiện với máy chủ Proxy trung gian trước. |
| **408** | Request Timeout | Server đóng kết nối vì client mất quá nhiều thời gian để gửi hoàn chỉnh request. |
| **409 ★** | Conflict | Request xung đột với trạng thái hiện tại của server (ví dụ: đăng ký trùng email đã tồn tại). |
| **410** | Gone | Tài nguyên đã bị xóa **vĩnh viễn** khỏi server và sẽ không quay trở lại. |
| **411** | Length Required | Server từ chối request vì thiếu header `Content-Length` bắt buộc. |
| **412** | Precondition Failed | Một hoặc nhiều điều kiện trong header request (như `If-Match`) không được đáp ứng trên server. |
| **413 ★** | Content Too Large | Kích thước payload (ví dụ: file upload) vượt quá giới hạn tối đa mà server cho phép. |
| **414** | URI Too Long | Đường dẫn URL quá dài so với khả năng xử lý của server (do truyền quá nhiều query parameters). |
| **415 ★** | Unsupported Media Type | Định dạng dữ liệu gửi lên không được hỗ trợ (ví dụ: gửi XML lên API chỉ nhận `application/json`). |
| **416** | Range Not Satisfiable | Khoảng byte yêu cầu trong header `Range` nằm ngoài kích thước thực tế của tài nguyên. |
| **417** | Expectation Failed | Server không thể đáp ứng yêu cầu được nêu trong header `Expect` của request. |
| **418** | I'm a teapot | Mã trò đùa Cá tháng Tư (RFC 2324): Server từ chối pha cà phê vì nó là một ấm trà. |
| **421** | Misdirected Request | Request được gửi tới một server không có khả năng tạo phản hồi cho tổ hợp scheme và authority đó. |
| **422 ★** | Unprocessable Content | Cú pháp JSON đúng nhưng **lỗi logic/validation dữ liệu** (ví dụ: email sai định dạng, tuổi là số âm). |
| **423** | Locked | *(WebDAV)* Tài nguyên đang được truy cập hiện bị khóa. |
| **424** | Failed Dependency | *(WebDAV)* Request thất bại do phụ thuộc vào một request khác đã thất bại trước đó. |
| **425** | Too Early | Server từ chối xử lý request có nguy cơ bị tấn công phát lại (replay attack) qua TLS Early Data. |
| **426** | Upgrade Required | Server từ chối giao thức hiện tại và yêu cầu client nâng cấp lên giao thức mới qua header `Upgrade`. |
| **428** | Precondition Required | Server yêu cầu request phải có điều kiện đi kèm (như `If-Match`) để tránh xung đột ghi đè dữ liệu. |
| **429 ★** | Too Many Requests | **Rate Limiting**: Client đã gửi quá nhiều request trong thời gian ngắn. Thường kèm header `Retry-After`. |
| **431** | Request Header Fields Too Large | Tổng kích thước các trường HTTP Header (thường do Cookie quá lớn) vượt ngưỡng cho phép. |
| **451** | Unavailable For Legal Reasons | Tài nguyên bị chặn vì lý do pháp lý, bản quyền hoặc kiểm duyệt theo yêu cầu của cơ quan chức năng. |

---

## 5xx — Server Error (Lỗi phía Server)

| Mã | Tên chuẩn | Giải thích & Ngữ cảnh sử dụng |
| :--- | :--- | :--- |
| **500 ★** | Internal Server Error | Lỗi tổng quát phía server khi gặp ngoại lệ (unhandled exception), bug code hoặc lỗi database. |
| **501** | Not Implemented | Server không hỗ trợ chức năng hoặc phương thức HTTP cần thiết để thực hiện request. |
| **502 ★** | Bad Gateway | Server đóng vai trò Gateway/Reverse Proxy (Nginx, Cloudflare) nhận phản hồi lỗi từ server backend. |
| **503 ★** | Service Unavailable | Server tạm thời không thể phục vụ do đang **quá tải** hoặc đang **bảo trì hệ thống**. |
| **504 ★** | Gateway Timeout | Gateway/Reverse Proxy đã chờ quá thời gian quy định (timeout) nhưng không nhận được phản hồi từ backend. |
| **505** | HTTP Version Not Supported | Server không hỗ trợ phiên bản giao thức HTTP được sử dụng trong request. |
| **506** | Variant Also Negotiates | Lỗi cấu hình nội bộ của server khiến quá trình thương lượng nội dung rơi vào vòng lặp tham chiếu. |
| **507** | Insufficient Storage | *(WebDAV)* Server không còn đủ dung lượng lưu trữ để hoàn tất thao tác được yêu cầu. |
| **508** | Loop Detected | *(WebDAV)* Server phát hiện một vòng lặp vô hạn trong quá trình xử lý request. |
| **510** | Not Extended | Cần có các phần mở rộng (extensions) bổ sung cho request để server có thể thực hiện được. |
| **511** | Network Authentication Required | Client cần xác thực để truy cập mạng (thường gặp ở màn hình đăng nhập Wi-Fi công cộng). |

---

## Mẹo phân biệt nhanh các cặp mã dễ nhầm lẫn

* **401 Unauthorized vs. 403 Forbidden:**
  * **401:** *"Bạn là ai? Hãy đăng nhập trước"* (Chưa xác thực).
  * **403:** *"Tôi biết bạn là ai, nhưng bạn không có quyền vào đây"* (Từ chối phân quyền).
* **301 & 308 vs. 302 & 307:**
  * **301 & 308:** Chuyển hướng **vĩnh viễn**.
  * **302 & 307:** Chuyển hướng **tạm thời**.
  * Cặp **307 & 308** hiện đại hơn vì cam kết **giữ nguyên phương thức HTTP** (POST không bị đổi thành GET).
* **400 Bad Request vs. 422 Unprocessable Content:**
  * **400:** Cú pháp gói tin bị hỏng (ví dụ: JSON thiếu dấu ngoặc).
  * **422:** JSON hợp lệ nhưng dữ liệu vi phạm quy tắc nghiệp vụ (ví dụ: mật khẩu quá ngắn).
* **502 vs. 503 vs. 504:**
  * **502:** Backend sập hoặc trả về phản hồi rác cho Proxy.
  * **503:** Hệ thống đang bảo trì hoặc quá tải.
  * **504:** Backend vẫn chạy nhưng xử lý quá chậm khiến Proxy hết giờ chờ.