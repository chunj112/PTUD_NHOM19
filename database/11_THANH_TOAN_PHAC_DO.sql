/* Phương án hai bảng chi tiết chuẩn hóa: giữ nguyên ChiTietHoaDon dịch vụ,
   bổ sung ChiTietHoaDonKeHoach cho khoản thu. Cả hai thuộc cùng HoaDon.
   Không ALTER NULL/drop unique/FK cũ, không dịch vụ giả, không sửa hóa đơn cũ. */
USE [DENTAFLOW_SWING_DB];
GO
SET XACT_ABORT ON;
IF @@TRANCOUNT<>0 THROW 51790,N'Kết thúc transaction đang mở trước khi chạy migration.',1;
BEGIN TRY
 BEGIN TRAN;
 IF OBJECT_ID('dbo.KeHoachDieuTri','U') IS NULL THROW 51740,N'Chạy 09 và 10 trước.',1;
 IF COL_LENGTH('dbo.KeHoachDieuTri','tongGiaTriThoaThuan') IS NULL
 BEGIN
  ALTER TABLE dbo.KeHoachDieuTri ADD tongGiaTriThoaThuan decimal(19,2) NULL
   CONSTRAINT CK_KH_GiaThoaThuan CHECK(tongGiaTriThoaThuan>0),
   maNVChotGia varchar(20) NULL CONSTRAINT FK_KH_NVChotGia REFERENCES dbo.NhanVien(maNV),lucChotGia datetime2 NULL;
 END;
 IF OBJECT_ID('dbo.KhoanThuKeHoach','U') IS NULL
 BEGIN
 CREATE TABLE dbo.KhoanThuKeHoach(
  maKhoanThu varchar(40) NOT NULL PRIMARY KEY,maKHDT varchar(40) NOT NULL REFERENCES dbo.KeHoachDieuTri(maKHDT),
  maDotDieuTri varchar(40) NULL REFERENCES dbo.DotDieuTri(maDot),thuTu int NOT NULL CHECK(thuTu>0),
  ten nvarchar(150) NOT NULL CHECK(LEN(LTRIM(RTRIM(ten)))>0),soTien decimal(19,2) NOT NULL CHECK(soTien>0),
  ngayDuKien date NOT NULL,ghiChu nvarchar(2000) NULL,
  CONSTRAINT UQ_KhoanThu_ThuTu UNIQUE(maKHDT,thuTu)
 );
 CREATE INDEX IX_KhoanThu_Ngay ON dbo.KhoanThuKeHoach(maKHDT,ngayDuKien);
 END;
 IF OBJECT_ID('dbo.ChiTietHoaDonKeHoach','U') IS NULL
 CREATE TABLE dbo.ChiTietHoaDonKeHoach(
  maCTHD varchar(20) NOT NULL PRIMARY KEY,maHD varchar(20) NOT NULL REFERENCES dbo.HoaDon(maHD),
  maKhoanThu varchar(40) NOT NULL UNIQUE REFERENCES dbo.KhoanThuKeHoach(maKhoanThu),
  tenDichVu nvarchar(150) NOT NULL CHECK(LEN(LTRIM(RTRIM(tenDichVu)))>0),
  soLuong int NOT NULL CHECK(soLuong=1),donGiaApDung decimal(19,2) NOT NULL CHECK(donGiaApDung>0),
  thanhTien AS CONVERT(decimal(19,2),soLuong*donGiaApDung) PERSISTED
 );
 IF COL_LENGTH('dbo.ChiTietPhieuKham','maKHDTBaoGom') IS NULL
  ALTER TABLE dbo.ChiTietPhieuKham ADD maKHDTBaoGom varchar(40) NULL
   CONSTRAINT FK_CTPK_Goi REFERENCES dbo.KeHoachDieuTri(maKHDT);
 COMMIT;
 SELECT name FROM sys.tables WHERE name IN('KhoanThuKeHoach','ChiTietHoaDonKeHoach');
END TRY
BEGIN CATCH
 IF XACT_STATE()<>0 ROLLBACK;
 THROW;
END CATCH;
