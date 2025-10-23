# 🔗 TinyURL Service (Spring Boot)

A simple URL shortening service built with Spring Boot — supporting custom aliases, expiration rules, traceable requests, and clean architecture.

---

## 🚀 Features

- ✅ Shorten long URLs with generated or custom aliases
- ✅ Expiration support:
    - By datetime (`expiresAt`)
    - By number of clicks (`maxClicks`)
- ✅ Optional manual expiration toggle (`expired = true`)
- ✅ Full redirect with preview if expired
- ✅ Unique shortCode via Base62 and conflict checking
- ✅ Clean, consistent API response format
- ✅ Request tracing with OpenTelemetry (`traceId`, `requestId`)
- ✅ Liquibase integration for DB migration

---

## 📦 Tech Stack

- Spring Boot 3+
- Spring Data JPA
- H2 / PostgreSQL (configurable)
- Liquibase
- OpenTelemetry (optional agent support)
- Maven
- Java 17+

---

## 📁 Project Structure

```text
.
├── HELP.md
├── README.md
├── mvnw
├── mvnw.cmd
├── pom.xml
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── demo
│   │   │           └── tinyurl
│   │   │               ├── TinyurlApplication.java
│   │   │               ├── common
│   │   │               │   ├── context
│   │   │               │   ├── exception
│   │   │               │   ├── filter
│   │   │               │   └── response
│   │   │               ├── controller
│   │   │               ├── entity
│   │   │               ├── model
│   │   │               ├── repository
│   │   │               ├── service
│   │   │               │   └── impl
│   │   │               └── util
│   │   └── resources
│   │       ├── application.properties
│   │       └── db
│   │           ├── changelog
│   └── test
│       └── java
│           └── com
│               └── demo
│                   └── tinyurl
│                       └── TinyurlApplicationTests.java
└── structure.txt

27 directories, 28 files

Dưới đây là danh sách các tính năng nâng cao (advanced features) mà bạn có thể tích hợp vào hệ thống TinyURL Application để nâng cấp từ một hệ thống rút gọn URL đơn giản thành một sản phẩm mạnh mẽ, chuyên nghiệp hơn:

✅ 1. Expiration Time (Thời gian hết hạn)
Cho phép user cấu hình thời gian hết hạn của short URL (theo ngày hoặc số lần click).

Tự động xoá hoặc vô hiệu hóa sau khi hết hạn.

🔹 DB Schema thêm:
java
Copy
private LocalDateTime expiresAt;
private Integer maxClicks; // optional
private Integer clickCount = 0;
✅ 2. Custom Alias (Short Code tùy chỉnh)
Cho phép người dùng nhập shortCode tùy ý (vd: /my-blog, /sale2025)

Kiểm tra trùng lặp trước khi lưu.

✅ 3. Click Tracking / Analytics
Ghi nhận mỗi lần truy cập:

Thời gian

IP address

User-Agent

Location (nếu có thể)

Cho phép xem thống kê lượt truy cập theo ngày/tháng.

🔹 Table: url_click_log
sql
Copy
CREATE TABLE url_click_log (
    id SERIAL PRIMARY KEY,
    short_code VARCHAR NOT NULL,
    access_time TIMESTAMP,
    user_agent TEXT,
    ip_address TEXT
);
✅ 4. QR Code Generation
Tự động tạo mã QR tương ứng với short URL.

Cho phép tải xuống hoặc hiển thị.

✅ 5. API Rate Limiting / Throttling
Giới hạn số lượng yêu cầu rút gọn từ cùng 1 IP trong một khoảng thời gian (ví dụ: 100 req/hour)

Bảo vệ chống spam abuse hoặc tấn công DDoS.

✅ 6. Private URLs / Password-Protected URLs
Cho phép thiết lập password để truy cập URL.

Hiển thị trang nhập mật khẩu khi redirect.

✅ 7. Preview Page Before Redirect (Safety Page)
Hiển thị trước thông tin URL thật (original URL, domain, ngày tạo) để người dùng xác nhận trước khi redirect.

Chống phishing.

✅ 8. Browser Extension hoặc Bookmarklet
Cho phép người dùng rút gọn URL trực tiếp từ trình duyệt.

✅ 9. Bulk URL Shortening (Tạo hàng loạt)
Cho phép upload file CSV chứa danh sách URL để rút gọn hàng loạt.

Trả về danh sách short URLs tương ứng.

✅ 10. Integration with Google Analytics or UTM Tracking
Gắn thêm các tham số UTM tự động để theo dõi traffic nguồn từ URL rút gọn.

✅ 11. Admin Dashboard
Quản lý tất cả short URLs

Xem báo cáo, lượt click, lượt truy cập theo IP

Xoá URL vi phạm / report spam

✅ 12. User Authentication & URL Ownership
Mỗi người dùng có thể đăng ký và đăng nhập.

Chỉ chủ sở hữu có quyền sửa hoặc xoá URL của họ.

Dashboard cá nhân để xem các link đã tạo.

✅ 13. Soft Delete & Archiving
Không xoá hẳn, chỉ đánh dấu đã xoá (isDeleted = true)

Cho phép khôi phục URL trong thời gian giới hạn