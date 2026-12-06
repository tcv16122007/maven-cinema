# 🎬 Raven Cinema - Movie Ticket Booking System

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.2-green?style=for-the-badge&logo=spring-boot)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.1-brightgreen?style=for-the-badge&logo=thymeleaf)
![SQL Server](https://img.shields.io/badge/SQL_Server-2022-red?style=for-the-badge&logo=microsoft-sql-server)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3-purple?style=for-the-badge&logo=bootstrap)

**Raven Cinema** là một hệ thống đặt vé xem phim trực tuyến toàn diện, được xây dựng với kiến trúc **Monolithic MVC** sử dụng Spring Boot. Dự án mô phỏng quy trình hoạt động thực tế của một cụm rạp chiếu phim hiện đại, từ khâu xem phim, chọn ghế, thanh toán cho đến quản lý vận hành và soát vé.

---

## ✨ Tính năng nổi bật (Features)

Hệ thống được thiết kế với 4 phân quyền (Roles) rõ ràng:

### 1. Khách vãng lai (Guest)
- Xem danh sách phim đang chiếu, sắp chiếu.
- Xem chi tiết phim, trailer và lịch chiếu (chia theo ngày & phòng).
- Tìm kiếm rạp chiếu gần nhất (tích hợp bản đồ).
- Gửi yêu cầu hỗ trợ (Support Ticket).

### 2. Khách hàng (Customer)
- Đăng ký / Đăng nhập / Đăng xuất.
- **Đặt vé trực quan:** Chọn suất chiếu, chọn ghế trên sơ đồ (Ghế thường, Ghế VIP, Ghế Couple).
- **Thanh toán QR Code:** Tự động tạo mã VietQR thanh toán.
- Quản lý vé cá nhân: Xem lịch sử, Hủy vé (chờ hoàn tiền).

### 3. Nhân viên (Staff)
- **Quầy vé:** Tra cứu vé theo mã vé, tên khách hàng.
- **Check-in:** Soát vé cho khách vào rạp (chuyển trạng thái "Đã vào rạp").
- **Hoàn tiền:** Xác nhận hoàn tiền cho các vé khách đã hủy.

### 4. Quản trị viên (Admin)
- **Dashboard thống kê:** Doanh thu, tổng số vé, tổng người dùng, phim.
- **Quản lý Phim & Thể loại:** Thêm/Sửa/Xóa phim (Upload poster).
- **Quản lý Phòng chiếu:** Thiết lập sức chứa (Ghế).
- **Quản lý Suất chiếu thông minh:** 
  - Chống trùng lịch phòng.
  - **Auto-Schedule:** Tự động lấp đầy lịch chiếu (tính toán thời gian dọn dẹp, tự động né lịch trùng).
- **Quản lý Vé & Người dùng:** Xem toàn bộ vé, khóa/mở khóa tài khoản.

---

## 🛠 Công nghệ sử dụng (Tech Stack)

- **Backend:** Java 21, Spring Boot 4.x, Spring MVC, Spring Data JPA (Hibernate), Spring Security.
- **Frontend:** Thymeleaf Template Engine, Bootstrap 5, HTML5/CSS3, Vanilla JavaScript.
- **Database:** Microsoft SQL Server 2022 (chạy qua Docker hoặc SQL Server Express).
- **Thư viện bổ trợ:** Lombok, Leaflet.js (Bản đồ), VietQR API.
- **Công cụ:** Maven, VS Code / IntelliJ IDEA.

---

## 📂 Cấu trúc thư mục (Project Structure)

```text
maven-cinema/
├── src/main/java/com/asm/maven_cinema/
│   ├── config/          # Cấu hình Security, DataSeeder, GlobalController
│   ├── controller/      # Xử lý Request (Customer, Admin, Staff)
│   ├── entity/          # Các thực thể CSDL (User, Movie, Ticket...)
│   ├── enums/           # Các hằng số trạng thái (TicketStatus, Role...)
│   ├── repository/      # Interface Spring Data JPA
│   ├── dto/             # Data Transfer Objects
│   └── MavenCinemaApplication.java
├── src/main/resources/
│   ├── static/          # CSS, JS, Images
│   ├── templates/       # Giao diện Thymeleaf (admin/, customer/, auth/, fragments/)
│   └── application.yml  # File cấu hình Database & Server
└── pom.xml              # Quản lý dependency Maven