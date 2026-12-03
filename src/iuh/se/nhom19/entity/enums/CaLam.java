package iuh.se.nhom19.entity.enums;

import java.time.LocalTime;

public enum CaLam {
    SANG("Ca sáng", LocalTime.of(8, 0), LocalTime.NOON),
    CHIEU("Ca chiều", LocalTime.of(13, 0), LocalTime.of(17, 0)),
    TOI("Ca tối", LocalTime.of(18, 0), LocalTime.of(22, 0));

    private final String tenHienThi;
    private final LocalTime gioSomNhat;
    private final LocalTime gioMuonNhat;

    CaLam(String tenHienThi, LocalTime gioSomNhat, LocalTime gioMuonNhat) {
        this.tenHienThi = tenHienThi;
        this.gioSomNhat = gioSomNhat;
        this.gioMuonNhat = gioMuonNhat;
    }

    public String getTenHienThi() {
        return tenHienThi;
    }

    public LocalTime getGioSomNhat() {
        return gioSomNhat;
    }

    public LocalTime getGioMuonNhat() {
        return gioMuonNhat;
    }

    public boolean dungKhung(LocalTime batDau, LocalTime ketThuc) {
        return gioSomNhat.equals(batDau) && gioMuonNhat.equals(ketThuc);
    }

    @Override
    public String toString() {
        return tenHienThi;
    }
}                                                                                   
