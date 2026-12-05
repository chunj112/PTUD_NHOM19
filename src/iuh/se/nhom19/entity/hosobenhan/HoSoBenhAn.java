package iuh.se.nhom19.entity.hosobenhan;

import java.time.*;
import iuh.se.nhom19.entity.benhnhan.BenhNhan;

public class HoSoBenhAn {
    private String maHSBA;
    private BenhNhan benhNhan;
    private String tienSuBenh;
    private String tienSuDiUng;
    private String ghiChuCanhBao;
    private String thuocDangDung;
    private String tinhTrangDacBiet;
    private String tienSuNhaKhoa;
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

    public String getThuocDangDung() { return thuocDangDung; }

    public void setThuocDangDung(String thuocDangDung) { this.thuocDangDung=thuocDangDung; }

    public String getTinhTrangDacBiet() { return tinhTrangDacBiet; }

    public void setTinhTrangDacBiet(String tinhTrangDacBiet) { this.tinhTrangDacBiet=tinhTrangDacBiet; }

    public String getTienSuNhaKhoa() { return tienSuNhaKhoa; }

    public void setTienSuNhaKhoa(String tienSuNhaKhoa) { this.tienSuNhaKhoa=tienSuNhaKhoa; }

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
