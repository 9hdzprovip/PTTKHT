# Kiểm tra source

- Backend cấu hình Java 17.
- Backend dùng Spring Boot 3.5.15.
- Chỉ có PostgreSQL driver; không có H2.
- Không có Dockerfile hoặc docker-compose.yml.
- Frontend đã chuyển hoàn toàn sang JavaScript/JSX.
- Không còn file TypeScript `.ts` hoặc `.tsx`.
- `npm install` thực hiện thành công.
- `npm run build` thực hiện thành công bằng Vite.
- Đã quét cú pháp 59 file Java bằng `javac --release 17`; không phát hiện lỗi cú pháp Java.
- Môi trường tạo file không có Maven và không truy cập được Maven Central, nên chưa chạy được `mvn clean package` tại đây.
