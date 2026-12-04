# Thư viện DentaFlow Swing

Các JAR được khai báo trong `.classpath`; thành viên dùng Eclipse chỉ cần Refresh project và Project → Clean. Không cần thêm Maven hoặc đổi cấu trúc project.

| File | Công dụng | Nguồn |
| --- | --- | --- |
| mssql-jdbc-13.6.0.jre11.jar | JDBC SQL Server, thư viện hiện có | Microsoft JDBC Driver |
| pdfbox-app-3.0.8.jar | Xuất hóa đơn PDF, nhúng font tiếng Việt; bản standalone có sẵn các phụ thuộc | https://pdfbox.apache.org/download.html |
| jsvg-2.0.0.jar | Đọc ảnh SVG từ VietQR và vẽ vào BufferedImage cho Swing | https://github.com/weisJ/jsvg |

Đã kiểm tra SHA512 của PDFBox với máy chủ Apache và SHA256 của JSVG với Maven Central khi tải. Các giấy phép được giữ nguyên trong `META-INF/LICENSE` của JAR. Không sửa nội dung JAR.

PDF sử dụng `resources/common/Inter.ttf`, giấy phép đi kèm `Inter-OFL.txt`.


## FlatLaf (redesign 25/11/2026)

`flatlaf-3.7.2.jar` cung cấp Light Look and Feel cho Swing. Đã thêm .classpath và khởi tạo qua GiaoDienChung.caiDat; không dùng Maven/Gradle.

Nguồn chính thức: https://www.formdev.com/flatlaf/ — JAR: https://repo.maven.apache.org/maven2/com/formdev/flatlaf/3.7.2/flatlaf-3.7.2.jar

Đã đối chiếu SHA256 với `.sha256` từ Maven Central: `917AFF3963C88D797D0FD9B9CCBD70F7681C101DF9D11C59E2BC7A3A6C0FABF4`. Giữ nguyên giấy phép Apache 2.0 trong JAR.
