# FashionStore

Website bán hàng thời trang xây dựng bằng React (Vite), Spring Boot 4, Java 17 và SQL Server. Docker chạy frontend React/Nginx, backend Spring Boot REST/Thymeleaf và database SQL Server trong các container riêng. Nginx proxy các request backend cùng origin.

## Yêu cầu

- Git (nếu clone từ repository).
- Java JDK 17.
- Node.js 20 trở lên và npm (để chạy giao diện khi phát triển).
- SQL Server 2022 và SQL Server Management Studio (SSMS), hoặc Docker Desktop.
- Có thể dùng Maven Wrapper đi kèm (`mvnw.cmd`), không cần cài Maven riêng.

## Cách 1: Chạy bằng Docker Compose

Compose build và chạy ba container riêng: frontend React/Nginx, backend Spring Boot, và SQL Server. Frontend dùng cổng host `5173`, backend cổng `8081`, SQL Server cổng `1434`.

1. Tạo file `.env.react-spa` ở thư mục gốc (cùng cấp `compose.yaml`) với mật khẩu riêng cho SQL Server mới:

   ```env
   DB_PASSWORD=Strong_Password_123!
   ```

   Dùng mật khẩu đủ mạnh theo yêu cầu SQL Server. File này đã được thêm vào `.gitignore`.

2. Mở PowerShell tại thư mục dự án và chạy:

   ```powershell
   docker compose --env-file .env.react-spa up --build -d --remove-orphans
   ```

   Sau mỗi lần chỉnh sửa dự án, chạy lại lệnh trên để build và khởi động lại toàn bộ dịch vụ. Lần đầu có thể mất vài phút để tải image và build.

3. Mở frontend tại [http://localhost:5173](http://localhost:5173), backend REST API tại [http://localhost:8081](http://localhost:8081). Dừng stack bằng `docker compose --env-file .env.react-spa down`.

Compose giữ dữ liệu database và ảnh tải lên trong Docker volumes. Muốn xóa cả dữ liệu đã lưu, dùng `docker compose down -v`.

## Cách 2: Chạy ứng dụng trực tiếp

### 1. Tạo database

Khởi động SQL Server, bật TCP/IP cổng `1434` (hoặc cập nhật cổng trong `application.properties`), sau đó mở `database/schema.sql` bằng SSMS và thực thi toàn bộ script. Script sẽ tạo database `FashionStoreDB`, các bảng, dữ liệu mẫu và quy tắc trạng thái đơn hàng.

Tài khoản kết nối mặc định của ứng dụng là `sa`. Nếu SQL Server dùng tài khoản khác, cập nhật username trong `src/main/resources/application.properties`.

### 2. Cấu hình kết nối

Đặt biến môi trường `DB_PASSWORD` bằng mật khẩu SQL Server trước khi chạy ứng dụng. Ví dụ trong PowerShell:

```powershell
$env:DB_PASSWORD = "Strong_Password_123!"
```

Ứng dụng đọc cấu hình kết nối từ `src/main/resources/application.properties`. Hibernate được cấu hình `ddl-auto=none`, do đó cần tạo database trước khi khởi động.

### 3. Khởi động

Tại thư mục gốc dự án, chạy:

```powershell
.\mvnw.cmd spring-boot:run
```

Hoặc trong Eclipse: import project dưới dạng Maven project, cấu hình biến môi trường `DB_PASSWORD` cho Run Configuration, rồi chạy `com.fashionstore.FashionStoreApplication`.

Để chạy Vite dev server trên cổng 5173 thay frontend container, dừng riêng frontend trước:

```powershell
docker compose --env-file .env.react-spa stop frontend
```

Sau đó chạy:

```powershell
cd frontend
npm install
npm run dev
```

Mở [http://localhost:5173](http://localhost:5173). Vite chuyển tiếp `/api/**` đến backend trên cổng 8081. Đặt `VNPAY_RETURN_URL=http://localhost:5173/payment/vnpay/return` nếu cần kiểm tra VNPay ở chế độ phát triển.

## Tài khoản và quyền quản trị

Database mẫu có dữ liệu tài khoản trong `database/schema.sql`. Để dùng tài khoản tự tạo làm admin, đăng ký và xác thực OTP tại `/register`, rồi cập nhật quyền trong SSMS:

```sql
UPDATE [USER]
SET roleId = (SELECT roleId FROM ROLE WHERE roleName = 'ADMIN')
WHERE email = 'email-cua-ban@example.com';
```

Đăng xuất rồi đăng nhập lại để quyền mới có hiệu lực. Khu vực quản trị ở `/admin`.

Để gán vai trò `STAFF`, đăng ký tài khoản trước, sau đó thay email mẫu và chạy riêng đoạn SQL tùy chọn được chú thích ở cuối `database/schema.sql` trong SSMS. Đoạn này không tự chạy khi Docker khởi tạo cơ sở dữ liệu.

## Cấu hình VNPay (không bắt buộc)

Thanh toán VNPay cần thông tin sandbox. Thiết lập các biến môi trường sau trước khi chạy:

```powershell
$env:VNPAY_TMN_CODE = "ma-website"
$env:VNPAY_HASH_SECRET = "chuoi-bi-mat"
```

URL sandbox và URL trả về được cấu hình trong `application.properties` hoặc biến `VNPAY_RETURN_URL`. Khi chạy ở localhost, người dùng có thể quay về trang return; IPN từ VNPay cần website được truy cập từ Internet.

## Tải ảnh sản phẩm

Ảnh admin tải lên được lưu trong thư mục `uploads` mặc định. Docker Compose lưu ảnh trong volume riêng để ảnh vẫn còn sau khi container được tạo lại. Để thay đường dẫn khi chạy trực tiếp, đặt biến môi trường `PRODUCT_IMAGE_DIR`.

## Một số lỗi thường gặp

- **Không kết nối được SQL Server:** kiểm tra dịch vụ SQL Server đang chạy, TCP/IP đã bật, cổng `1433` mở và `DB_PASSWORD` đúng.
- **Không tìm thấy database hoặc bảng:** chạy `database/schema.sql` trên SQL Server trước khi chạy ứng dụng.
- **Cổng 5173, 8081 hoặc 1434 đã được dùng:** đổi ánh xạ cổng trong `compose.yaml` và địa chỉ proxy trong `frontend/vite.config.js`.
- **Lỗi Java version:** kiểm tra `java -version` hiển thị Java 17 và Eclipse đang dùng JDK 17.

## Công nghệ

Java 17 · Spring Boot 4.1.1 · Spring MVC · Spring Security · Spring Data JPA · Thymeleaf · Microsoft SQL Server · Maven
