package iuh.se.nhom19.utils.config;

import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.math.BigDecimal;
import java.util.Properties;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.parser.LoaderContext;
import com.github.weisj.jsvg.parser.resources.ResourcePolicy;
import com.github.weisj.jsvg.view.ViewBox;

/**
 * Quick Link VietQR; xác nhận tiền vẫn do Lễ tân thực hiện. Không cần token.
 */
public final class CauHinhQR {
    private CauHinhQR() {
    }

    public static Path tepLocal() {
        try {
            Path p = Path.of(CauHinhQR.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            for (int i = 0; p != null && i < 6; i++, p = p.getParent())
                if (Files.exists(p.resolve(".project")))
                    return p.resolve("thanhtoan.properties");
        } catch (Exception e) {
            /* Bản đóng gói dùng thư mục làm việc. */}
        return Path.of("thanhtoan.properties").toAbsolutePath();
    }

    public static URI taoDuongDan(String maHD, BigDecimal soTien) throws IOException {
        Properties p = new Properties();
        Path tep = tepLocal();
        if (!Files.isRegularFile(tep))
            throw new IOException(
                    "Chưa cấu hình QR: copy thanhtoan.properties.example thành thanhtoan.properties và điền ngân hàng thụ hưởng.");
        try (Reader doc = Files.newBufferedReader(tep, StandardCharsets.UTF_8)) {
            p.load(doc);
        }
        String bank = p.getProperty("nganHang", "").strip(), stk = p.getProperty("soTaiKhoan", "").strip(),
                ten = p.getProperty("tenThuHuong", "").strip();
        if (!bank.matches("[A-Za-z0-9]{2,20}") || !stk.matches("[0-9]{4,30}") || ten.isBlank())
            throw new IOException("Cấu hình QR chưa hợp lệ: kiểm tra ngân hàng, số tài khoản và tên thụ hưởng.");
        if (soTien.scale() > 0 && soTien.stripTrailingZeros().scale() > 0)
            throw new IOException("QR VND chỉ hỗ trợ số tiền nguyên đồng.");
        if (soTien.signum() <= 0)
            throw new IOException("QR chuyển khoản cần số tiền lớn hơn 0.");
        return URI.create("https://img.vietqr.io/image/" + bank + "-" + stk + "-compact2.png?amount="
                + soTien.toBigIntegerExact() + "&addInfo=" + URLEncoder.encode(maHD, StandardCharsets.UTF_8)
                + "&accountName=" + URLEncoder.encode(ten, StandardCharsets.UTF_8));
    }

    public static BufferedImage taiAnh(String maHD, BigDecimal soTien) throws IOException, InterruptedException {
        URI uri = taoDuongDan(maHD, soTien);
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5))
                .followRedirects(HttpClient.Redirect.NORMAL).build();
        HttpResponse<byte[]> r;
        try {
            r = client.send(HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(12)).GET().build(),
                    HttpResponse.BodyHandlers.ofByteArray());
        } catch (IOException loi) {
            throw new IOException("Không kết nối được VietQR. Kiểm tra Internet rồi thử lại.", loi);
        }
        if (r.statusCode() != 200)
            throw new IOException("Không tải được QR. Kiểm tra Internet và cấu hình ngân hàng.");
        return docAnh(r.body(), r.headers().firstValue("content-type").orElse(""));
    }

    public static BufferedImage docAnh(byte[] duLieu, String loai) throws IOException {
        // VietQR có thể trả SVG dù URL kết thúc .png; ImageIO không tự đọc được SVG.
        if (loai.toLowerCase(java.util.Locale.ROOT).contains("svg")) {
            try {
                var nguCanh = LoaderContext.builder().externalResourcePolicy(ResourcePolicy.DENY_EXTERNAL).build();
                var svg = new SVGLoader().load(new ByteArrayInputStream(duLieu), null, nguCanh);
                if (svg == null)
                    throw new IOException("Không đọc được ảnh SVG của VietQR.");
                double rong = svg.size().width, cao = svg.size().height;
                if (!Double.isFinite(rong) || !Double.isFinite(cao) || rong <= 0 || cao <= 0)
                    throw new IOException("Ảnh QR có kích thước không hợp lệ.");
                double tiLe = 600 / Math.max(rong, cao);
                int w = Math.max(1, (int) Math.round(rong * tiLe));
                int h = Math.max(1, (int) Math.round(cao * tiLe));
                BufferedImage anh = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
                java.awt.Graphics2D ve = anh.createGraphics();
                try {
                    ve.setColor(java.awt.Color.WHITE);
                    ve.fillRect(0, 0, w, h);
                    ve.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                            java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    svg.render(null, ve, new ViewBox(0, 0, w, h));
                } finally {
                    ve.dispose();
                }
                return anh;
            } catch (RuntimeException loi) {
                throw new IOException("Không hiển thị được ảnh SVG của VietQR. Hãy thử tải lại.", loi);
            }
        }
        BufferedImage anh = ImageIO.read(new ByteArrayInputStream(duLieu));
        if (anh == null)
            throw new IOException("Dịch vụ QR chưa trả về ảnh hợp lệ.");
        return anh;
    }
}
