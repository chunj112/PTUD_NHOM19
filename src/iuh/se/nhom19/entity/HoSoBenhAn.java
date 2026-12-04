package iuh.se.nhom19.entity;

import java.time.*;

public class HoSoBenhAn {
    private String maHSBA;
    private BenhNhan benhNhan;
    private String tienSuBenh;
    private String tienSuDiUng;
    private String ghiChuCanhBao;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhatGanNhat;
    private int soLanKham;

    public HoSoBenhAn() {
    }

    public HoSoBenhAn(String maHSBA, BenhNhan benhNhan, String tienSuBenh, String tienSuDiUng,
			String ghiChuCanhBao, LocalDateTime ngayTao, LocalDateTime ngayCapNhatGanNhat, int soLanKham) {
		this.maHSBA = maHSBA;
		this.benhNhan = benhNhan;
		this.tienSuBenh = tienSuBenh;
		this.tienSuDiUng = tienSuDiUng;
		this.ghiChuCanhBao = ghiChuCanhBao;
		this.ngayTao = ngayTao;
		this.ngayCapNhatGanNhat = ngayCapNhatGanNhat;
		this.soLanKham = soLanKham;
	}
    
    public String getMaHSBA() {
        return maHSBA;
    }

    public void setMaHSBA(String maHSBA) {
        this.maHSBA = maHSBA;
    }

    public BenhNhan getBenhNhan() {
        return benhNhan;
    }

    public void setBenhNhan(BenhNhan benhNhan) {
        this.benhNhan = benhNhan;
    }

    public String getTienSuBenh() {
        return tienSuBenh;
    }

    public void setTienSuBenh(String tienSuBenh) {
        this.tienSuBenh = tienSuBenh;
    }

    public String getTienSuDiUng() {
        return tienSuDiUng;
    }

    public void setTienSuDiUng(String tienSuDiUng) {
        this.tienSuDiUng = tienSuDiUng;
    }

    public String getGhiChuCanhBao() {
        return ghiChuCanhBao;
    }

    public void setGhiChuCanhBao(String ghiChuCanhBao) {
        this.ghiChuCanhBao = ghiChuCanhBao;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public LocalDateTime getNgayCapNhatGanNhat() {
        return ngayCapNhatGanNhat;
    }

    public void setNgayCapNhatGanNhat(LocalDateTime ngayCapNhatGanNhat) {
        this.ngayCapNhatGanNhat = ngayCapNhatGanNhat;
    }

    public int getSoLanKham() {
        return soLanKham;
    }

    public void setSoLanKham(int so) {
        soLanKham = so;
    }
}
