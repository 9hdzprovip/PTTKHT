# Employee Hub — Java 17 + Spring Boot + PostgreSQL + React JS

Project quản lý nhân viên gồm:

- **Backend:** Java 17, Spring Boot 3.5.15, Spring Security, JWT, Spring Data JPA, PostgreSQL.
- **Frontend:** React JS, Vite, React Router, Recharts, CSS thuần.
- **Không sử dụng Docker.**
- **Không sử dụng H2.**
- **Không sử dụng TypeScript.**

## 1. Chức năng

### Quản trị viên

- Đăng nhập bằng JWT.
- Dashboard thống kê nhân sự, nghỉ phép, lương, tăng ca, thưởng và phạt.
- Quản lý phòng ban.
- Quản lý chức vụ.
- Quản lý nhân viên.
- Quản lý tài khoản và đặt lại mật khẩu.
- Duyệt hoặc từ chối đơn nghỉ phép.
- Import chấm công từ Excel.
- Quản lý bảng chấm công theo tháng.
- Quản lý thưởng và phạt.
- Tính lương theo tháng.
- Xem lịch sử hoạt động.
- Cập nhật ảnh đại diện.

### Nhân viên

- Xem hồ sơ cá nhân.
- Cập nhật ảnh đại diện.
- Tạo và xóa đơn nghỉ đang chờ duyệt.
- Xem lịch sử lương cá nhân.

## 2. Cấu trúc project

```text
employee-hub-java17-postgresql-reactjs/
├── backend/                     Spring Boot REST API
│   ├── src/main/java/com/employeehub/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── security/
│   │   └── service/
│   ├── src/main/resources/application.yml
│   └── pom.xml
├── frontend/                    React JavaScript + Vite
│   ├── src/api/
│   ├── src/components/
│   ├── src/context/
│   ├── src/pages/
│   ├── src/App.jsx
│   └── src/main.jsx
├── database/
│   ├── create_database.sql
│   └── schema.sql
├── postman_collection.json
├── run-backend.bat
└── run-frontend.bat
```

## 3. Yêu cầu cài đặt

- JDK 17.
- Maven 3.6.3 trở lên.
- PostgreSQL.
- Node.js 20 trở lên.
- npm.

Kiểm tra:

```bash
java -version
mvn -version
node -v
npm -v
```

Dòng `mvn -version` phải hiển thị Java 17 hoặc mới hơn.

## 4. Tạo database PostgreSQL

### Cách 1: pgAdmin

1. Mở pgAdmin.
2. Kết nối PostgreSQL.
3. Nhấn chuột phải vào **Databases** → **Create** → **Database**.
4. Đặt tên database:

```text
employee_hub
```

### Cách 2: chạy SQL

Mở Query Tool trên database `postgres`, sau đó chạy:

```sql
CREATE DATABASE employee_hub
    WITH
    OWNER = postgres
    ENCODING = 'UTF8'
    CONNECTION LIMIT = -1;
```

Script có sẵn tại:

```text
database/create_database.sql
```

Không bắt buộc chạy `schema.sql`, vì Hibernate sẽ tự tạo và cập nhật các bảng bằng `ddl-auto: update`.

## 5. Cấu hình kết nối PostgreSQL

Mở file:

```text
backend/src/main/resources/application.yml
```

Cấu hình mặc định:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/employee_hub
    username: postgres
    password: postgres
```

Thay `password: postgres` bằng mật khẩu PostgreSQL trên máy của bạn.

Cũng có thể truyền biến môi trường mà không sửa source:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
SERVER_PORT
JWT_SECRET
FRONTEND_URL
UPLOAD_DIR
```

Ví dụ PowerShell:

```powershell
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="mat_khau_postgresql_cua_ban"
mvn spring-boot:run
```

## 6. Chạy backend

Mở terminal tại thư mục project:

```bash
cd backend
mvn clean spring-boot:run
```

Hoặc trên Windows chạy:

```text
run-backend.bat
```

Backend chạy tại:

```text
http://localhost:8080
```

Khi chạy lần đầu trên database trống, hệ thống sẽ tự tạo bảng và tự thêm dữ liệu mẫu.

## 7. Chạy frontend

Mở terminal thứ hai:

```bash
cd frontend
npm install
```

Tạo file `.env` từ file mẫu.

Windows CMD:

```bat
copy .env.example .env
```

PowerShell:

```powershell
Copy-Item .env.example .env
```

Sau đó chạy:

```bash
npm run dev
```

Hoặc chạy file:

```text
run-frontend.bat
```

Frontend chạy tại:

```text
http://localhost:5173
```

Nội dung `.env` mặc định:

```env
VITE_API_URL=http://localhost:8080
```

## 8. Tài khoản mẫu

| Vai trò | Tên đăng nhập | Email | Mật khẩu |
|---|---|---|---|
| ADMIN | `admin` | `admin@demo.com` | `123456` |
| EMPLOYEE | `employee1` | `employee1@demo.com` | `123456` |

Có thể đăng nhập bằng username hoặc email.

Dữ liệu mẫu chỉ được tạo khi bảng phòng ban đang trống.

## 9. Một số API chính

```text
POST   /api/auth/login
GET    /api/auth/me

GET    /api/profile
POST   /api/profile/avatar

/api/departments
/api/positions
/api/employees
/api/accounts
/api/leaves
/api/attendance
/api/bonus-penalties
/api/salaries
/api/dashboard
/api/activity-logs
```

Frontend gửi token qua header:

```http
Authorization: Bearer <token>
```

## 10. Import chấm công Excel

1. Đăng nhập bằng tài khoản admin.
2. Mở **Import chấm công**.
3. Chọn tháng và năm.
4. Tải file mẫu Excel.
5. Điền các cột:
   - `Ma_nhan_vien`
   - `Ho_ten`
   - `Ngay_cong_chuan`
   - `Ngay_cong_thuc_te`
   - `Gio_tang_ca`
6. Upload lại file Excel.

Hệ thống tự tính số ngày nghỉ đã được duyệt và số ngày vắng.

## 11. Công thức tính lương

```text
paid_days = working_days + leave_days

daily_salary = base_salary / standard_working_days
hourly_salary = daily_salary / 8
working_salary = daily_salary × paid_days
overtime_salary = overtime_hours × hourly_salary × 1.5

final_salary = working_salary
             + allowance
             + bonus
             + overtime_salary
             - penalty
```

## 12. Lỗi kết nối PostgreSQL thường gặp

### `password authentication failed for user "postgres"`

Mật khẩu trong `application.yml` không giống mật khẩu PostgreSQL trên máy.

### `database "employee_hub" does not exist`

Bạn chưa tạo database `employee_hub`.

### `Connection refused`

PostgreSQL chưa chạy hoặc cổng không phải `5432`.

### Frontend báo lỗi CORS hoặc không gọi được API

Kiểm tra:

```text
Backend:  http://localhost:8080
Frontend: http://localhost:5173
```

Và kiểm tra `VITE_API_URL` trong `frontend/.env`.
