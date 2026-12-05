package iuh.se.nhom19.gui.common.navigation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.*;
import iuh.se.nhom19.bus.baocao.DashboardBUS.*;
import iuh.se.nhom19.entity.enums.ChucVu;
import iuh.se.nhom19.entity.enums.TrangThaiKham;
import iuh.se.nhom19.entity.nhansu.NhanVien;
import iuh.se.nhom19.entity.taikhoan.TaiKhoan;
import iuh.se.nhom19.gui.common.theme.GiaoDienChung;
import iuh.se.nhom19.utils.security.PhienDangNhap;
import static iuh.se.nhom19.gui.letan.lichhen.KiemThuRedesignLichHen.*;

public final class KiemThuDashboard {
    public static void main(String[] args) throws Exception {
        System.setOut(new java.io.PrintStream(System.out,true,java.nio.charset.StandardCharsets.UTF_8));
        kiemTraBienDong();
        if(!java.awt.GraphicsEnvironment.isHeadless())kiemTraRefresh();
        System.out.println("HOÀN TẤT kiểm tra Dashboard");
        System.exit(0);
    }

    private static void kiemTraBienDong(){
        xet("15","10","5","50.0");
        xet("7","10","-3","-30.0");
        xet("10","10","0","0.0");
        xet("5","0","5",null);
        xet("0","0","0",null);
        xet("5",null,null,null);
        xet("4850000","5700000","-850000","-14.9");
    }

    private static void xet(String nay,String qua,String chenh,String phanTram){
        var k=BienDong.tinh(tien(nay),tien(qua));
        ok(java.util.Objects.equals(tien(chenh),k.chenhLech())&&java.util.Objects.equals(tien(phanTram),k.phanTram()),
                "So sánh "+nay+" với "+qua);
    }

    private static BigDecimal tien(String s){return s==null?null:new BigDecimal(s);}

    private static void kiemTraRefresh()throws Exception{
        var nv=new NhanVien();
        nv.setMaNV("NV-QA");nv.setHoTen("Nha sĩ kiểm thử");nv.setChucVu(ChucVu.NHA_SI);
        var p=new PhienDangNhap();
        p.batDau(new TaiKhoan("TK-QA",nv.getMaNV(),null,true,nv));
        var luot=new Luot("PK-QA",1,"Bệnh nhân mẫu",30,"Khám",nv.getMaNV(),nv.getHoTen(),"PK01",TrangThaiKham.DANG_KHAM);
        var data=new DuLieu(ChucVu.NHA_SI,nv.getHoTen(),LocalDate.of(2026,12,5),List.of(
                new KPI(ChiSo.DANG_KHAM,BigDecimal.ONE,BienDong.tinh(BigDecimal.ONE,null),Moc.TRANG_THAI)),
                new NhaSi(List.of(luot),List.of(),List.of(),List.of()));
        var lan=new AtomicInteger();
        var cho=new CountDownLatch(1);
        var action=new AtomicReference<DashboardGUI.Lenh>();
        var frame=edt(()->{GiaoDienChung.caiDat();return new JFrame();});
        var ui=edt(()->new DashboardGUI(p,()->{
            if(SwingUtilities.isEventDispatchThread())throw new AssertionError("Truy vấn chạy trên EDT");
            if(lan.incrementAndGet()==1&&!cho.await(5,TimeUnit.SECONDS))throw new IllegalStateException("Test timeout");
            if(lan.get()==2)throw new java.sql.SQLException("QA");
            return data;
        },action::set));
        try{
            edt(()->{frame.setContentPane(ui);frame.setSize(1050,670);frame.setVisible(true);return null;});
            waitFor(()->lan.get()==1);
            edt(()->{
                var nut=(JButton)get(ui,"lamMoi");
                ok(!nut.isEnabled()&&((javax.swing.Timer)get(ui,"nhip")).isRunning(),"Đang tải trong worker và timer chỉ chạy khi hiển thị");
                nut.doClick(0);
                ok(lan.get()==1,"Nút làm mới không tạo truy vấn chồng");
                return null;
            });
            cho.countDown();
            waitFor(()->get(ui,"dangHien")==data);
            edt(()->{
                nutTheoTen(ui,"Tiếp tục khám").doClick(0);
                ok(action.get().dich()==DashboardGUI.Dich.TIEP_TUC&&"PK-QA".equals(action.get().maPhieu()),
                    "Tiếp tục khám gửi đúng mã phiếu");
                ((JButton)get(ui,"lamMoi")).doClick(0);return null;
            });
            waitFor(()->((JLabel)get(ui,"trangThai")).getText().contains("Dữ liệu lần cuối"));
            edt(()->{
                ok(get(ui,"dangHien")==data,"Lỗi tải giữ dữ liệu còn hợp lệ");
                ((JButton)get(ui,"lamMoi")).doClick(0);
                return null;
            });
            waitFor(()->lan.get()==3&&((JButton)get(ui,"lamMoi")).isEnabled());
            edt(()->{
                frame.setContentPane(new JPanel());
                ok(!((javax.swing.Timer)get(ui,"nhip")).isRunning(),"Rời màn hình dừng timer");
                return null;
            });
        }finally{cho.countDown();edt(()->{frame.dispose();return null;});}
    }
}
