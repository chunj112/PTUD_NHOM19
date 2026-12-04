USE [DENTAFLOW_SWING_DB];
GO
SET XACT_ABORT ON;
IF @@TRANCOUNT<>0 THROW 51790,N'Kết thúc transaction đang mở trước khi chạy migration.',1;
BEGIN TRY
 BEGIN TRAN;
 IF OBJECT_ID('dbo.KeHoachDieuTri','U') IS NULL
 CREATE TABLE dbo.KeHoachDieuTri(
  maKHDT varchar(40) NOT NULL PRIMARY KEY,maBN varchar(20) NOT NULL REFERENCES dbo.HoSoBenhAn(maBN),
  maNhaSiLap varchar(20) NOT NULL REFERENCES dbo.NhanVien(maNV),maPhieuKhamKhoiTao varchar(20) NULL,
  ten nvarchar(200) NOT NULL CHECK(LEN(LTRIM(RTRIM(ten)))>0),mucTieu nvarchar(2000) NULL,
  ngayLap datetime2 NOT NULL,batDau date NOT NULL,ketThuc date NULL,
  chiPhiDuKien decimal(19,2) NULL CHECK(chiPhiDuKien>=0),
  trangThai varchar(30) NOT NULL CHECK(trangThai IN('NHAP','DANG_THUC_HIEN','TAM_DUNG','HOAN_THANH','DA_HUY')),
  ghiChu nvarchar(2000) NULL,capNhat datetime2 NOT NULL,
  CONSTRAINT CK_KH_Ngay CHECK(ketThuc>=batDau),
  CONSTRAINT UQ_KH_BenhNhan UNIQUE(maKHDT,maBN),
  CONSTRAINT FK_KH_Phieu_BN FOREIGN KEY(maPhieuKhamKhoiTao,maBN) REFERENCES dbo.PhieuKham(maPhieuKham,maBN)
 );
 IF OBJECT_ID('dbo.DotDieuTri','U') IS NULL
 BEGIN
 CREATE TABLE dbo.DotDieuTri(
  maDot varchar(40) NOT NULL PRIMARY KEY,maKHDT varchar(40) NOT NULL REFERENCES dbo.KeHoachDieuTri(maKHDT),
  thuTu int NOT NULL CHECK(thuTu>0),ten nvarchar(200) NOT NULL CHECK(LEN(LTRIM(RTRIM(ten)))>0),noiDung nvarchar(2000) NULL,
  maDV varchar(20) NULL REFERENCES dbo.DichVu(maDV),thoiLuong int NOT NULL CHECK(thoiLuong BETWEEN 1 AND 720),
  tuNgay date NULL,denNgay date NULL,
  trangThai varchar(30) NOT NULL CHECK(trangThai IN('CHUA_LEN_LICH','DA_LEN_LICH','DANG_THUC_HIEN','HOAN_THANH','BO_QUA')),
  maPhieuKhamThucHien varchar(20) NULL REFERENCES dbo.PhieuKham(maPhieuKham),ghiChu nvarchar(2000) NULL,
  chiPhiDuKien decimal(19,2) NULL CHECK(chiPhiDuKien>=0),
  CONSTRAINT CK_Dot_Ngay CHECK(denNgay>=tuNgay),
  CONSTRAINT UQ_Dot_ThuTu UNIQUE(maKHDT,thuTu),
  CONSTRAINT CK_Dot_Phieu CHECK((trangThai IN('DANG_THUC_HIEN','HOAN_THANH') AND maPhieuKhamThucHien IS NOT NULL) OR (trangThai NOT IN('DANG_THUC_HIEN','HOAN_THANH') AND maPhieuKhamThucHien IS NULL))
 );
 CREATE UNIQUE INDEX UX_Dot_Phieu ON dbo.DotDieuTri(maPhieuKhamThucHien) WHERE maPhieuKhamThucHien IS NOT NULL;
 CREATE INDEX IX_KH_BenhNhan ON dbo.KeHoachDieuTri(maBN,ngayLap);
 END;
 COMMIT;
 SELECT name FROM sys.tables WHERE name IN('KeHoachDieuTri','DotDieuTri');
END TRY
BEGIN CATCH
 IF XACT_STATE()<>0 ROLLBACK;
 THROW;
END CATCH;
