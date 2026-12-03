package iuh.se.nhom19.connectDB;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.Locale;
import java.util.Set;

public class ConnectDB {
    private static final Set<String> TEN_DATABASE = Set.of(
            "DENTAFLOW_SWING_DB", "DENTAFLOW_SWING_DB_MOI", "DENTAFLOW_SWING_DB_BA_CA");

    public static Connection layKetNoi() throws IOException, SQLException {

        Properties cauHinh = new Properties();

        // Đọc cấu hình từ thư mục gốc của project.
        Path duongDan = Path.of("database.properties");
        // Ưu tiên cấu hình cạnh project đã biên dịch, tránh Eclipse chạy nhầm working
        // directory.
        try {
            Path thuMuc = Path.of(ConnectDB.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            for (int i = 0; i < 4 && thuMuc != null; i++, thuMuc = thuMuc.getParent()) {
                if (Files.exists(thuMuc.resolve(".project")) && Files.exists(thuMuc.resolve("database.properties"))) {
                    duongDan = thuMuc.resolve("database.properties");
                    break;
                }
            }
        } catch (java.net.URISyntaxException loi) {
            throw new IOException("Không xác định được thư mục cấu hình.", loi);
        }

        try (Reader boDoc = Files.newBufferedReader(duongDan, StandardCharsets.UTF_8)) {
            cauHinh.load(boDoc);
        }

        String diaChi = cauHinh.getProperty("url");
        String taiKhoan = cauHinh.getProperty("user");
        String matKhau = cauHinh.getProperty("password");

        if (diaChi == null || diaChi.isBlank() || taiKhoan == null || taiKhoan.isBlank() || matKhau == null
                || matKhau.isBlank()) {
            throw new IOException("Thiếu url, user hoặc password trong database.properties.");
        }

        // Trả kết nối cho DAO sử dụng.
        Connection ketNoi = DriverManager.getConnection(diaChi, taiKhoan, matKhau);
        String catalog = ketNoi.getCatalog();
        if (catalog == null || !TEN_DATABASE.contains(catalog.toUpperCase(Locale.ROOT))) {
            ketNoi.close();
            throw new SQLException("Chọn DENTAFLOW_SWING_DB hoặc catalog DentaFlow đã cài trước đó.");
        }
        return ketNoi;
    }
}
