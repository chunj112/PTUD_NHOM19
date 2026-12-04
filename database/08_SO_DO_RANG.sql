USE [DENTAFLOW_SWING_DB];
GO
SET XACT_ABORT ON;
IF @@TRANCOUNT<>0 THROW 51790,N'Kết thúc transaction đang mở trước khi chạy migration.',1;
BEGIN TRY
 BEGIN TRAN;
 IF OBJECT_ID('dbo.TinhTrangRang','U') IS NULL
 CREATE TABLE dbo.TinhTrangRang(
  maPhieuKham varchar(20) NOT NULL REFERENCES dbo.PhieuKham(maPhieuKham),
  soRangFDI int NOT NULL CHECK(soRangFDI/10 BETWEEN 1 AND 4 AND soRangFDI%10 BETWEEN 1 AND 8),
  matRang nvarchar(100) NULL,tinhTrang nvarchar(40) NOT NULL
   CHECK(tinhTrang IN(N'Bình thường',N'Sâu răng',N'Đã trám',N'Mất răng',N'Cần điều trị tủy',N'Khác')),
  giaiDoan nvarchar(30) NOT NULL CHECK(giaiDoan IN(N'Ghi nhận',N'Dự kiến điều trị',N'Đã điều trị')),
  ghiChu nvarchar(2000) NULL,thoiDiemGhiNhan datetime2 NOT NULL DEFAULT SYSDATETIME(),
  maNV varchar(20) NOT NULL REFERENCES dbo.NhanVien(maNV),
  CONSTRAINT PK_TinhTrangRang PRIMARY KEY(maPhieuKham,soRangFDI)
 );
 IF OBJECT_ID('dbo.ChiTietPhieuKhamRang','U') IS NULL
 CREATE TABLE dbo.ChiTietPhieuKhamRang(
  maCTPK varchar(20) NOT NULL REFERENCES dbo.ChiTietPhieuKham(maCTPK) ON DELETE CASCADE,
  soRangFDI int NOT NULL CHECK(soRangFDI/10 BETWEEN 1 AND 4 AND soRangFDI%10 BETWEEN 1 AND 8),
  CONSTRAINT PK_CTPKRang PRIMARY KEY(maCTPK,soRangFDI)
 );
 COMMIT;
 SELECT name FROM sys.tables WHERE name IN('TinhTrangRang','ChiTietPhieuKhamRang');
END TRY
BEGIN CATCH
 IF XACT_STATE()<>0 ROLLBACK;
 THROW;
END CATCH;
