USE [DENTAFLOW_SWING_DB];
GO
SET XACT_ABORT ON;
IF @@TRANCOUNT<>0 THROW 51790,N'Kết thúc transaction đang mở trước khi chạy migration.',1;
BEGIN TRY
 BEGIN TRAN;
 IF OBJECT_ID('dbo.DotDieuTri','U') IS NULL THROW 51730,N'Chạy migration 09 trước.',1;
 IF OBJECT_ID('dbo.DeXuatTaiKham','U') IS NULL
 BEGIN
 CREATE TABLE dbo.DeXuatTaiKham(
  maDX varchar(40) NOT NULL PRIMARY KEY,maBN varchar(20) NOT NULL REFERENCES dbo.BenhNhan(maBN),
  maPhieuKhamNguon varchar(20) NOT NULL,maNhaSi varchar(20) NOT NULL REFERENCES dbo.NhanVien(maNV),
  maDotDieuTri varchar(40) NULL REFERENCES dbo.DotDieuTri(maDot),tuNgay date NOT NULL,denNgay date NULL,
  thoiLuongDuKien int NOT NULL CHECK(thoiLuongDuKien BETWEEN 1 AND 720),lyDo nvarchar(1000) NOT NULL CHECK(LEN(LTRIM(RTRIM(lyDo)))>0),ghiChu nvarchar(2000) NULL,
  trangThai varchar(20) NOT NULL CHECK(trangThai IN('CHO_DAT_LICH','DA_DAT_LICH','DA_HUY')),thoiDiemTao datetime2 NOT NULL DEFAULT SYSDATETIME(),
  CONSTRAINT CK_DX_Ngay CHECK(denNgay>=tuNgay),
  CONSTRAINT FK_DX_PhieuBN FOREIGN KEY(maPhieuKhamNguon,maBN) REFERENCES dbo.PhieuKham(maPhieuKham,maBN)
 );
 CREATE UNIQUE INDEX UX_DX_Dot ON dbo.DeXuatTaiKham(maDotDieuTri) WHERE maDotDieuTri IS NOT NULL AND trangThai<>'DA_HUY';
 CREATE INDEX IX_DX_BN ON dbo.DeXuatTaiKham(maBN,trangThai,tuNgay);
 END;
 IF OBJECT_ID('dbo.DeXuatTaiKhamDichVu','U') IS NULL
 CREATE TABLE dbo.DeXuatTaiKhamDichVu(
  maDX varchar(40) NOT NULL REFERENCES dbo.DeXuatTaiKham(maDX),maDV varchar(20) NOT NULL REFERENCES dbo.DichVu(maDV),
  tenDuKien nvarchar(150) NOT NULL,thoiLuongDuKien int NOT NULL CHECK(thoiLuongDuKien>0),thuTu int NOT NULL CHECK(thuTu>0),
  CONSTRAINT PK_DXDV PRIMARY KEY(maDX,maDV),CONSTRAINT UQ_DXDV_ThuTu UNIQUE(maDX,thuTu)
 );
 IF COL_LENGTH('dbo.LichHen','maDX') IS NULL
  ALTER TABLE dbo.LichHen ADD maDX varchar(40) NULL CONSTRAINT FK_LichHen_DeXuat REFERENCES dbo.DeXuatTaiKham(maDX);
 -- SQL động để cột vừa thêm được biên dịch sau ALTER TABLE.
 IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.LichHen') AND name='UX_LichHen_DeXuat_HieuLuc')
  EXEC(N'CREATE UNIQUE INDEX UX_LichHen_DeXuat_HieuLuc ON dbo.LichHen(maDX) WHERE maDX IS NOT NULL AND trangThai<>''DA_HUY''');
 COMMIT;
 SELECT name FROM sys.tables WHERE name LIKE 'DeXuatTaiKham%';
END TRY
BEGIN CATCH
 IF XACT_STATE()<>0 ROLLBACK;
 THROW;
END CATCH;
