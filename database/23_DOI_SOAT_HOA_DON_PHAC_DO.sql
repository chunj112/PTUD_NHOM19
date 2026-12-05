/* Chạy trước 21 để lưu số liệu gốc và sau 22 để đối soát. Chỉ đọc dữ liệu. */
SELECT DB_NAME() AS databaseHienTai;

IF OBJECT_ID('dbo.HoaDon','U') IS NULL OR OBJECT_ID('dbo.ThanhToan','U') IS NULL
    THROW 52301,N'Chọn đúng database DentaFlow.',1;

SELECT COUNT_BIG(*) AS soHoaDonTheoPhieu FROM dbo.HoaDon WHERE maPhieuKham IS NOT NULL;
SELECT COUNT_BIG(*) AS soGiaoDichTheoPhieu,
       COALESCE(SUM(CASE WHEN t.trangThaiThanhToan='DA_THANH_TOAN' THEN t.soTien END),0) AS daThuTheoPhieu,
       MIN(t.ngayThanhToan) AS somNhat,MAX(t.ngayThanhToan) AS muonNhat
FROM dbo.ThanhToan t JOIN dbo.HoaDon h ON h.maHD=t.maHD WHERE h.maPhieuKham IS NOT NULL;

IF COL_LENGTH('dbo.HoaDon','loaiHoaDon') IS NULL RETURN;

EXEC(N'
SELECT tenDV,phamViRang,donViTinh,donGia,dangApDung
FROM dbo.DichVu WHERE nhomDichVu=''CHINH_NHA'' ORDER BY tenDV;

WITH SoDu AS(
    SELECT h.maHD,h.maKHDT,h.loaiHoaDon,h.trangThai,
       COALESCE((SELECT SUM(ct.thanhTien) FROM dbo.ChiTietHoaDon ct
                 WHERE ct.maHD=h.maHD AND ct.maDieuChinhBo IS NULL),0)
       +COALESCE((SELECT SUM(ck.soLuong*ck.donGiaApDung) FROM dbo.ChiTietHoaDonKeHoach ck
                  WHERE ck.maHD=h.maHD),0) AS giaTri,
       COALESCE((SELECT SUM(t.soTien) FROM dbo.ThanhToan t
                 WHERE t.maHD=h.maHD AND t.trangThaiThanhToan=''DA_THANH_TOAN''),0) AS daThu
    FROM dbo.HoaDon h
)
SELECT d.maHD,d.loaiHoaDon,d.trangThai,d.giaTri,d.daThu
FROM SoDu d LEFT JOIN dbo.KeHoachDieuTri k ON k.maKHDT=d.maKHDT
WHERE d.loaiHoaDon=''PHAC_DO'' AND (
    k.thuTheoHoaDonTong<>1 OR k.tongGiaTriThoaThuan IS NULL
    OR k.tongGiaTriThoaThuan<>d.giaTri OR d.giaTri<=0 OR d.daThu>d.giaTri
    OR d.trangThai<>CASE WHEN d.daThu=d.giaTri THEN ''DA_THANH_TOAN''
        WHEN d.daThu=0 THEN ''CHUA_THANH_TOAN'' ELSE ''THANH_TOAN_MOT_PHAN'' END
);

SELECT q.maKhoanThu,q.maKHDT FROM dbo.KhoanThuKeHoach q JOIN dbo.KeHoachDieuTri k ON k.maKHDT=q.maKHDT
WHERE k.thuTheoHoaDonTong=1;
');
