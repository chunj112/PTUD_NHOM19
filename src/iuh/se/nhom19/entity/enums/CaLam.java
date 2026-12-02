package iuh.se.nhom19.entity.enums;

import java.time.LocalTime;

public enum CaLam {
    SANG("Ca sáng", LocalTime.of(8, 0), LocalTime.NOON),
    CHIEU("Ca chiều", LocalTime.of(14, 30), LocalTime.of(23, 59));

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

    @Override
    public String toString() {
        return tenHienThi;
    }
}                                                                                   
