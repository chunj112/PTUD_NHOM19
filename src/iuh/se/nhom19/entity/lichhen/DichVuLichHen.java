package iuh.se.nhom19.entity.lichhen;

/** Dịch vụ dự kiến và thời lượng chụp tại lúc đặt; không phải dịch vụ tính tiền. */
public class DichVuLichHen {
    private String maDV;
    private String tenDV;
    private int thoiLuong;

    public DichVuLichHen() {
    }

    public DichVuLichHen(String maDV, String tenDV, int thoiLuong) {
        this.maDV = maDV;
        this.tenDV = tenDV;
        this.thoiLuong = thoiLuong;
    }

    public String getMaDV() {
        return maDV;
    }

    public void setMaDV(String maDV) {
        this.maDV = maDV;
    }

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
