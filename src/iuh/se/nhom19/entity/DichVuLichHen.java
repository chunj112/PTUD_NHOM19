package iuh.se.nhom19.entity;

/** Dịch vụ dự kiến và thời lượng chụp tại lúc đặt; không phải dịch vụ tính tiền. */
public class DichVuLichHen {
    private DichVu dichVu;
    private String tenDV;
    private int thoiLuong;

    public DichVuLichHen() {
    }

    public DichVuLichHen(String maDV, String tenDV, int thoiLuong) {
        this(ThamChieu.dichVu(maDV), tenDV, thoiLuong);
    }

    public DichVuLichHen(DichVu dichVu, String tenDV, int thoiLuong) {
        this.dichVu = dichVu;
        this.tenDV = tenDV;
        this.thoiLuong = thoiLuong;
    }

    public String getMaDV() {
        return ThamChieu.ma(dichVu, DichVu::getMaDV);
    }

    public void setMaDV(String maDV) {
        dichVu = ThamChieu.dichVu(maDV);
    }

    public DichVu getDichVu() { return dichVu; }
    public void setDichVu(DichVu dichVu) { this.dichVu = dichVu; }

    public String getTenDV() {
        return tenDV;
    }

    public void setTenDV(String tenDV) {
        this.tenDV = tenDV;
    }

    public int getThoiLuong() {
        return thoiLuong;
    }

    public void setThoiLuong(int thoiLuong) {
        this.thoiLuong = thoiLuong;
    }

    @Override
    public String toString() {
        return tenDV + " (" + thoiLuong + " phút)";
    }
}
