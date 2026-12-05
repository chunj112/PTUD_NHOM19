package iuh.se.nhom19.utils.printing;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.Normalizer;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import iuh.se.nhom19.bus.khambenh.DonThuocBUS.ChungTu;

public final class InDonThuoc {
    private static final float LE=30;
    private static final DateTimeFormatter NGAY=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final PDDocument doc;
    private final PDType0Font font;
    private final PDRectangle kho;
    private final ChungTu chungTu;
    private final float rong;
    private PDPageContentStream but;
    private float y;
    private String maBNIn;

    public record PhongKham(String ten,String diaChi,String dienThoai) {
        public boolean dayDu() {
            return ten!=null&&!ten.isBlank()&&diaChi!=null&&!diaChi.isBlank()&&dienThoai!=null&&!dienThoai.isBlank();
        }
    }

    private InDonThuoc(PDDocument doc,PDType0Font font,PDRectangle kho,ChungTu chungTu) {
        this.doc=doc;this.font=font;this.kho=kho;this.chungTu=chungTu;rong=kho.getWidth()-2*LE;
    }

    public static PhongKham cauHinh() throws IOException {
        var p=new Properties();
        try(var stream=taiNguyen("phongkham.properties");var vao=new InputStreamReader(stream,StandardCharsets.UTF_8)){
            p.load(vao);
        }
        return new PhongKham(p.getProperty("ten"),p.getProperty("diaChi"),p.getProperty("dienThoai"));
    }

    public static String luuThongTinIn(ChungTu ct,PhongKham pk) throws IOException {
        if(ct.don()==null||ct.don().cacThuoc().isEmpty()||ct.don().daBo())
            throw new IllegalArgumentException("Chỉ in đơn thuốc đã lưu.");
        if(ct.don().duLieuPhatHanh()!=null)return ct.don().duLieuPhatHanh();
        if(!pk.dayDu())throw new IllegalArgumentException("Bổ sung tên, địa chỉ và hotline trong cấu hình phòng khám.");
        var bn=ct.phieu().getBenhNhan();
        var p=new Properties();
        p.setProperty("coSo",pk.ten());p.setProperty("dcCoSo",pk.diaChi());p.setProperty("dtCoSo",pk.dienThoai());
        p.setProperty("maBN",bn.getMaBN());p.setProperty("tenBN",bn.getHoTen());
        p.setProperty("gioiTinh",bn.isGioiTinh()?"Nam":"Nữ");
        p.setProperty("ngaySinh",Objects.toString(bn.getNgaySinh(),""));
        p.setProperty("dcBN",Objects.toString(bn.getDiaChi(),""));
        p.setProperty("dtBN",Objects.toString(bn.getSoDienThoai(),""));
        p.setProperty("chanDoan",Objects.toString(ct.phieu().getChanDoan(),""));
        String dieuTri=String.join(", ",ct.phieu().getDanhSachDichVu().stream()
                .filter(dv->dv.isDaThucHien()&&!dv.dangChoPhacDo()).map(dv->dv.getDichVu().getTenDV()).distinct().toList());
        String ghiChu=Objects.toString(ct.phieu().getGhiChu(),"").strip();
        if(!ghiChu.isEmpty())dieuTri=dieuTri.isEmpty()?ghiChu:dieuTri+"\\n"+ghiChu;
        p.setProperty("dieuTri",dieuTri);p.setProperty("nhaSi",ct.don().tenNhaSi());
        try(var ra=new ByteArrayOutputStream()){
            p.storeToXML(ra,null,StandardCharsets.UTF_8);return ra.toString(StandardCharsets.UTF_8);
        }
    }

    public static byte[] tao(ChungTu ct,PhongKham pk,boolean a4) throws IOException {
        return tao(ct,luuThongTinIn(ct,pk),a4);
    }

    public static byte[] tao(ChungTu ct,String duLieu,boolean a4) throws IOException {
        if(ct.don()==null||ct.don().cacThuoc().isEmpty()||ct.don().daBo())
            throw new IllegalArgumentException("Chỉ in đơn thuốc đã lưu.");
        var thongTin=new Properties();
        try(var in=new ByteArrayInputStream(duLieu.getBytes(StandardCharsets.UTF_8))){thongTin.loadFromXML(in);}
        try(var doc=new PDDocument();var stream=taiNguyen("Inter.ttf");var ra=new ByteArrayOutputStream()) {
            doc.getDocumentInformation().setTitle("Đơn thuốc "+ct.don().maHienThi());
            var ve=new InDonThuoc(doc,PDType0Font.load(doc,stream),a4?PDRectangle.A4:PDRectangle.A5,ct);
            try { ve.veNoiDung(thongTin); } finally { if(ve.but!=null)ve.but.close(); }
            ve.danhSo();
            doc.save(ra);return ra.toByteArray();
        }
    }

    private static InputStream taiNguyen(String ten) throws IOException {
        var tao=InDonThuoc.class.getResourceAsStream("/common/"+ten);
        if(tao!=null)return tao;
        return Files.newInputStream(Path.of("resources","common",ten));
    }

    private void veNoiDung(Properties p) throws IOException {
        var d=chungTu.don();
        maBNIn=p.getProperty("maBN");
        trang(false);
        doan(p.getProperty("coSo"),12,true,0);
        doan("Địa chỉ: "+p.getProperty("dcCoSo"),9,false,0);
        doan("Điện thoại: "+p.getProperty("dtCoSo"),9,false,0);
        y-=10;
        String title="ĐƠN THUỐC";
        chu(title,(kho.getWidth()-doRong(title,19))/2,y,19,true);y-=26;
        doan("Mã BN: "+p.getProperty("maBN")+"   ·   Phiếu: "+d.maPhieu()+"   ·   Đơn: "+d.maHienThi(),9,false,0);
        doan("Họ và tên: "+p.getProperty("tenBN"),11,true,0);
        String nhan="Giới tính: "+p.getProperty("gioiTinh");
        if(!p.getProperty("ngaySinh","").isBlank()){
            var ngay=java.time.LocalDate.parse(p.getProperty("ngaySinh"));
            nhan+="   ·   Ngày sinh: "+ngay.format(NGAY);
            if(!d.ngayKe().toLocalDate().isBefore(ngay))
                nhan+="   ·   Tuổi: "+Period.between(ngay,d.ngayKe().toLocalDate()).getYears();
        }
        doan(nhan,9,false,0);
        coNoiDung("Địa chỉ",p.getProperty("dcBN"));coNoiDung("Điện thoại",p.getProperty("dtBN"));
        coNoiDung("Chẩn đoán",p.getProperty("chanDoan"));coNoiDung("Điều trị",p.getProperty("dieuTri"));
        y-=5;ke();
        int stt=0;
        for(var t:d.cacThuoc()){
            String ten=++stt+". "+t.ten()+(t.hamLuong()==null||t.hamLuong().isBlank()?"":" - "+t.hamLuong());
            String sl=t.soLuong()+" "+t.donVi();
            var tenDong=xuongDong(ten,10,rong-Math.max(58,doRong(sl,9)+12));
            String chiDinh=t.huongDan()+(t.soNgay()==null?"":"\nSố ngày sử dụng: "+t.soNgay());
            var huongDan=xuongDong(chiDinh,9,rong-12);
            float can=tenDong.size()*14f+huongDan.size()*13f+7;
            if(can<=kho.getHeight()-110)damBao(can);
            damBao(20);
            chu(sl,kho.getWidth()-LE-doRong(sl,9),y,9,false);
            for(String dong:tenDong){damBao(14);chu(dong,LE,y,10,true);y-=14;}
            for(String dong:huongDan){damBao(13);chu(dong,LE+12,y,9,false);y-=13;}
            y-=7;
        }
        damBao(26);ke();
        if(d.loiDan()!=null&&!d.loiDan().isBlank()){
            doan("Lời dặn của nha sĩ",10,true,0);doan(d.loiDan(),10,false,0);
        }
        damBao(110);y-=12;
        chu("Ngày kê: "+d.ngayKe().format(NGAY),LE+rong/2,y,9,false);y-=18;
        chu("NGƯỜI NHẬN ĐƠN THUỐC",LE,y,9,true);
        chu("NHA SĨ KÊ ĐƠN",LE+rong/2,y,9,true);y-=15;
        chu("(Ký và ghi rõ họ tên)",LE,y,8,false);
        chu("(Ký và ghi rõ họ tên)",LE+rong/2,y,8,false);y-=34;
        doan(p.getProperty("nhaSi"),10,true,rong/2);
    }

    private void coNoiDung(String nhan,String giaTri) throws IOException {
        if(giaTri!=null&&!giaTri.isBlank())doan(nhan+": "+giaTri,9,false,0);
    }

    private void trang(boolean tiep) throws IOException {
        if(but!=null)but.close();
        var p=new PDPage(kho);doc.addPage(p);
        but=new PDPageContentStream(doc,p);
        y=kho.getHeight()-LE;
        if(tiep){
            doan("ĐƠN THUỐC · "+chungTu.don().maHienThi()+" · "+maBNIn,10,true,0);
            doan("Phiếu "+chungTu.don().maPhieu()+" · "+chungTu.don().ngayKe().format(NGAY),9,false,0);
            ke();
        }
    }
    private void damBao(float cao) throws IOException { if(y-cao<LE+14)trang(true); }
    private void ke() throws IOException {
        but.setLineWidth(.5f);but.moveTo(LE,y);but.lineTo(kho.getWidth()-LE,y);but.stroke();y-=15;
    }
    private void doan(String text,float co,boolean dam,float leTrai) throws IOException {
        for(String line:xuongDong(text,co,rong-leTrai)){
            damBao(co+4);chu(line,LE+leTrai,y,co,dam);y-=co+4;
        }
    }
    private List<String> xuongDong(String text,float co,float gioiHan) throws IOException {
        var ds=new ArrayList<String>();
        String sach=Normalizer.normalize(Objects.toString(text,""),Normalizer.Form.NFC);
        for(String doan:sach.split("\\R",-1)){
            String dong="";
            for(String tu:doan.strip().split("\\s+")){
                String moi=dong.isEmpty()?tu:dong+" "+tu;
                if(doRong(moi,co)<=gioiHan){dong=moi;continue;}
                if(!dong.isEmpty())ds.add(dong);
                dong="";
                for(int cp:tu.codePoints().toArray()){
                    String kyTu=new String(Character.toChars(cp));
                    if(!dong.isEmpty()&&doRong(dong+kyTu,co)>gioiHan){ds.add(dong);dong="";}
                    dong+=kyTu;
                }
            }
            ds.add(dong);
        }
        return ds;
    }
    private float doRong(String chu,float co) throws IOException {return font.getStringWidth(chu)*co/1000;}
    private void chu(String text,float x,float baseline,float co,boolean dam) throws IOException {
        if(text.isEmpty())return;
        but.beginText();but.setFont(font,co);but.newLineAtOffset(x,baseline);
        if(dam){but.setLineWidth(.2f);but.setRenderingMode(org.apache.pdfbox.pdmodel.graphics.state.RenderingMode.FILL_STROKE);}
        but.showText(text);
        if(dam)but.setRenderingMode(org.apache.pdfbox.pdmodel.graphics.state.RenderingMode.FILL);
        but.endText();
    }
    private void danhSo() throws IOException {
        int so=doc.getNumberOfPages();
        for(int i=0;i<so;i++){
            try(var stream=new PDPageContentStream(doc,doc.getPage(i),PDPageContentStream.AppendMode.APPEND,true,true)){
                but=stream;
                chu("Trang "+(i+1)+"/"+so,kho.getWidth()-LE-43,18,8,false);
            }
        }
        but=null;
    }

    public static void xuat(byte[] pdf,Path dich) throws IOException {
        var tep=dich.toAbsolutePath();
        if(!Files.isDirectory(tep.getParent()))throw new IOException("Thư mục lưu không tồn tại.");
        var tam=Files.createTempFile(tep.getParent(),".dentaflow-dt-", ".tmp");
        try {
            Files.write(tam,pdf);
            Files.move(tam,tep,StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(tam); }
    }
}
