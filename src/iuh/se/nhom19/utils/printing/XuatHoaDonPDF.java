package iuh.se.nhom19.utils.printing;

import java.awt.Color;
import java.io.IOException;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.*;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import iuh.se.nhom19.entity.khambenh.PhieuKham;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.thanhtoan.ChiTietHoaDon;
import iuh.se.nhom19.entity.thanhtoan.HoaDon;
import iuh.se.nhom19.utils.time.ThoiGian;

/** Xuất bản chụp hóa đơn đã lưu; không ghi hoặc đổi trạng thái SQL. */
public final class XuatHoaDonPDF {
    private static final float LE = 42, RONG = PDRectangle.A4.getWidth() - 84;
    private static final Color XANH = new Color(8, 126, 145);
    private final PDDocument taiLieu;
    private final PDFont phong;
    private PDPageContentStream but;
    private float y;
    private String maHoaDon;
    private PDImageXObject logo;

    private XuatHoaDonPDF(PDDocument taiLieu, PDFont phong) {
        this.taiLieu = taiLieu;
        this.phong = phong;
    }

    public static void luu(HoaDon hoaDon, Path dich) throws IOException {
        if (hoaDon == null || hoaDon.getChiTiet().isEmpty())
            throw new IllegalArgumentException("Chọn hóa đơn đã được lập và có dịch vụ.");
        Path tuyetDoi = dich.toAbsolutePath();
        Path tam = Files.createTempFile(tuyetDoi.getParent(), ".dentaflow-", ".pdf");
        // Ghi xong mới thay file đích để tránh làm hỏng hóa đơn cũ khi xuất bị lỗi.
        try {
            try (PDDocument taiLieu = new PDDocument()) {
                PDFont phong = PDType0Font.load(taiLieu, timTaiNguyen("Inter.ttf").toFile());
                taiLieu.getDocumentInformation().setTitle("Hóa đơn " + hoaDon.getMaHD());
                taiLieu.getDocumentInformation().setAuthor("DentaFlow - Nhóm 19");
                XuatHoaDonPDF banIn = new XuatHoaDonPDF(taiLieu, phong);
                banIn.logo = PDImageXObject.createFromFileByContent(timTaiNguyen("dentaflow-logo.png").toFile(), taiLieu);
                try {
                    banIn.veHoaDon(hoaDon);
                } finally {
                    if (banIn.but != null)
                        banIn.but.close();
                }
                taiLieu.save(tam.toFile());
            }
            Files.move(tam, tuyetDoi, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tam);
        }
    }

    private static Path timTaiNguyen(String tenTep) throws IOException {
        try {
            Path goc = Path.of(XuatHoaDonPDF.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            for (int i = 0; goc != null && i < 6; i++, goc = goc.getParent()) {
                Path tep = goc.resolve("resources/common/" + tenTep);
                if (Files.isRegularFile(tep))
                    return tep;
            }
        } catch (java.net.URISyntaxException loi) {
            throw new IOException("Không xác định được thư mục tài nguyên PDF.", loi);
        }
        Path tep = Path.of("resources/common/" + tenTep);
        if (!Files.isRegularFile(tep))
            throw new IOException("Thiếu resources/common/" + tenTep + " để xuất PDF.");
        return tep;
    }

    private void trangMoi(String ma) throws IOException {
        if (but != null)
            but.close();
        PDPage trang = new PDPage(PDRectangle.A4);
        taiLieu.addPage(trang);
        but = new PDPageContentStream(taiLieu, trang);
        maHoaDon = ma;
        but.drawImage(logo, LE - 12, 750, 70, 70);
        chu("DentaFlow Dental Clinic", LE + 60, 778, 20, XANH);
        y = 742;
        dong("Địa chỉ: 12 Nguyễn Văn Bảo, Phường 4, Q. Gò Vấp, TP. HCM.", 10);
        dong("Hotline: 0947012480", 10);
        dong("Thời gian: Sáng: 8h00 - 12h30 / Chiều: 13h30 - 17h00", 10);
        keNgang(y + 2);
        y -= 25;
        chu("HÓA ĐƠN DỊCH VỤ", LE, y, 16, Color.BLACK);
        y -= 22;
        chu("Mã hóa đơn: " + ma, LE, y, 10, Color.DARK_GRAY);
        chu("DentaFlow  |  " + ma + "  |  Trang " + taiLieu.getNumberOfPages(), LE, 26, 9, Color.GRAY);
        y -= 28;
    }

    private void veHoaDon(HoaDon h) throws IOException {
        trangMoi(h.getMaHD());
        chu("Ngày lập: " + h.getNgayLap().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), LE, y, 11, Color.DARK_GRAY);
        chu("Giờ lập: " + h.getNgayLap().format(DateTimeFormatter.ofPattern("HH:mm")), LE + 300, y, 11, Color.DARK_GRAY);
        y -= 20;
        dong("Bệnh nhân: " + h.getBenhNhan().getHoTen() + "  |  " + h.getBenhNhan().getMaBN(), 11);
        if(h.laHoaDonPhacDo())dong("Phác đồ: "+h.getTenPhacDo(),11);
        else dong("Phiếu khám: " + h.getMaPhieuKham(), 11);
        NhanVien leTan = h.getNhanVienLap();
        dong("Lễ tân: " + hienThi(leTan.getHoTen()) + " (" + leTan.getMaNV() + ")", 11);
        PhieuKham phieu = h.getPhieuKham();
        if(!h.laHoaDonPhacDo()){
            dong("Nha sĩ điều trị: " + hienThi(phieu == null || phieu.getNhaSi() == null
                    ? null : phieu.getNhaSi().getHoTen()), 11);
            dong("Chẩn đoán: " + hienThi(phieu == null ? null : phieu.getChanDoan()), 11);
        }
        y -= 12;
        if (y < 125)
            trangMoi(h.getMaHD());
        tieuDeBang();
        int stt = 0;
        for (ChiTietHoaDon ct : h.getChiTiet()) {
            String dichVu=h.laHoaDonPhacDo()?ct.getTenDichVu()+(ct.getPhamVi()==null?"":" · "+ct.getPhamVi())
                    :ct.getNguon()+": "+ct.getTenDichVu();
            List<String> ten = tachDong(dichVu, 205, 10);
            int viTri = 0;
            stt++;
            while (viTri < ten.size()) {
                if (y < 92) {
                    trangMoi(h.getMaHD());
                    tieuDeBang();
                }
                int soDong = Math.min(ten.size() - viTri, Math.max(1, (int) ((y - 65) / 15) - 1));
                float cao = Math.max(30, soDong * 15 + 12);
                if (viTri == 0) {
                    chu(String.valueOf(stt), LE + 7, y - 18, 10, Color.BLACK);
                    phai(String.valueOf(ct.getSoLuong()), LE + 300, y - 18, 10);
                    phai(ThoiGian.tien(ct.getDonGiaApDung()), LE + 400, y - 18, 9);
                    phai(ThoiGian.tien(ct.tinhThanhTien()), LE + RONG - 7, y - 18, 9);
                }
                for (int i = 0; i < soDong; i++)
                    chu(ten.get(viTri + i), LE + 38, y - 18 - i * 15, 10, Color.BLACK);
                y -= cao;
                keNgang(y);
                viTri += soDong;
            }
        }
        if (y < (h.laHoaDonPhacDo()?175:140))
            trangMoi(h.getMaHD());
        y -= 28;
        chu("TỔNG CỘNG", LE, y, 13, XANH);
        phai(ThoiGian.tien(h.tinhTongTien()), LE + RONG - 7, y, 13);
        y -= 28;
        if(h.laHoaDonPhacDo()){
            dong("Đã thanh toán: "+ThoiGian.tien(h.getDaThu()),11);
            dong("Còn phải trả: "+ThoiGian.tien(h.getConLai()),11);
            y-=10;
        }
        dong("Cảm ơn quý khách đã sử dụng dịch vụ nha khoa.", 10);
    }

    private void tieuDeBang() throws IOException {
        but.setNonStrokingColor(XANH);
        but.addRect(LE, y - 28, RONG, 28);
        but.fill();
        chu("STT", LE + 7, y - 18, 9, Color.WHITE);
        chu("Dịch vụ", LE + 38, y - 18, 10, Color.WHITE);
        chu("SL", LE + 283, y - 18, 9, Color.WHITE);
        chu("Đơn giá", LE + 350, y - 18, 9, Color.WHITE);
        chu("Thành tiền", LE + 440, y - 18, 9, Color.WHITE);
        y -= 28;
    }

    private void dong(String noiDung, float co) throws IOException {
        for (String dong : tachDong(noiDung, RONG, co)) {
            if (y < 76)
                trangMoi(maHoaDon);
            chu(dong, LE, y, co, Color.DARK_GRAY);
            y -= co + 7;
        }
    }

    private String hienThi(String chu) {
        return chu == null || chu.isBlank() ? "Chưa ghi nhận" : chu.strip();
    }

    private void phai(String noiDung, float canhPhai, float dong, float co) throws IOException {
        float rong = phong.getStringWidth(noiDung) / 1000 * co;
        chu(noiDung, canhPhai - rong, dong, co, Color.BLACK);
    }

    private void chu(String noiDung, float x, float dong, float co, Color mau) throws IOException {
        but.beginText();
        but.setFont(phong, co);
        but.setNonStrokingColor(mau);
        but.newLineAtOffset(x, dong);
        but.showText(noiDung);
        but.endText();
    }

    private void keNgang(float dong) throws IOException {
        but.setStrokingColor(new Color(219, 228, 235));
        but.moveTo(LE, dong);
        but.lineTo(LE + RONG, dong);
        but.stroke();
    }

    private List<String> tachDong(String noiDung, float rong, float co) throws IOException {
        List<String> ds = new ArrayList<>();
        String dong = "";
        String chuoi = java.text.Normalizer.normalize(noiDung == null ? "" : noiDung,
                java.text.Normalizer.Form.NFC).replaceAll("\\s+", " ").strip();
        for (String tu : chuoi.split(" ")) {
            String thu = dong.isEmpty() ? tu : dong + " " + tu;
            if (!dong.isEmpty() && phong.getStringWidth(thu) / 1000 * co > rong) {
                ds.add(dong);
                dong = "";
            }
            // Cả từ dài không có khoảng trắng cũng phải xuống dòng trong cột.
            for (int i = 0; i < tu.length(); i++) {
                String kyTu = tu.substring(i, i + 1);
                String tiep = dong + (i == 0 && !dong.isEmpty() ? " " : "") + kyTu;
                if (!dong.isEmpty() && phong.getStringWidth(tiep) / 1000 * co > rong) {
                    ds.add(dong);
                    dong = kyTu;
                } else {
                    dong = tiep;
                }
            }
        }
        ds.add(dong);
        return ds;
    }
}
