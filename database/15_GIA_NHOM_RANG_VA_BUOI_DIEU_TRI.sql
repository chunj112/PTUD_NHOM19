/* Nâng cấp sau 14. Không nạp bảng giá mẫu hoặc suy diễn buổi cho phác đồ lịch sử. */
USE [DENTAFLOW_SWING_DB];
GO
SET XACT_ABORT ON;
IF @@TRANCOUNT<>0 THROW 51850,N'Kết thúc transaction đang mở trước khi chạy 15.',1;
BEGIN TRY
    BEGIN TRAN;
    IF COL_LENGTH('dbo.KeHoachDieuTri','tinhTheoDonVi') IS NULL
        THROW 51851,N'Cần chạy script 14 trước.',1;
    IF COL_LENGTH('dbo.DichVu','giaTheoNhomRang') IS NULL
        ALTER TABLE dbo.DichVu ADD giaTheoNhomRang bit NOT NULL CONSTRAINT DF_DV_GiaNhomRang DEFAULT(0);
    IF OBJECT_ID('dbo.GiaDichVuNhomRang','U') IS NULL
        CREATE TABLE dbo.GiaDichVuNhomRang(
            maDV varchar(20) NOT NULL REFERENCES dbo.DichVu(maDV),
            nhom varchar(15) NOT NULL CHECK(nhom IN ('CUA','NANH','TIEN_HAM','HAM_LON')),
            donGia decimal(19,2) NOT NULL CHECK(donGia>0 AND donGia=FLOOR(donGia)),
            dangApDung bit NOT NULL,
            capNhatLuc datetime2 NOT NULL,
            CONSTRAINT PK_GiaDichVuNhomRang PRIMARY KEY(maDV,nhom)
        );
    IF COL_LENGTH('dbo.ChiTietPhieuKham','nhomRangApDung') IS NULL
        ALTER TABLE dbo.ChiTietPhieuKham ADD nhomRangApDung varchar(15) NULL
            CONSTRAINT CK_CTPK_NhomRang CHECK(nhomRangApDung IN ('CUA','NANH','TIEN_HAM','HAM_LON'));
    IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.ChiTietPhieuKham') AND name='UX_CTPK_Phieu_DV_Nhom')
    BEGIN
        EXEC(N'CREATE UNIQUE INDEX UX_CTPK_Phieu_DV_Nhom ON dbo.ChiTietPhieuKham(maPhieuKham,maDV,nhomRangApDung)');
        IF EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.ChiTietPhieuKham') AND name='UQ_CTPK_Phieu_DichVu')
            ALTER TABLE dbo.ChiTietPhieuKham DROP CONSTRAINT UQ_CTPK_Phieu_DichVu;
    END;
    IF COL_LENGTH('dbo.KeHoachDieuTri','choDuyetNgoaiLe') IS NULL
        ALTER TABLE dbo.KeHoachDieuTri ADD choDuyetNgoaiLe bit NOT NULL CONSTRAINT DF_KH_DuyetNgoaiLe DEFAULT(0),
            maNVDuyetNgoaiLe varchar(20) NULL REFERENCES dbo.NhanVien(maNV), lucDuyetNgoaiLe datetime2 NULL;
    IF COL_LENGTH('dbo.DotDieuTriDichVu','lyDoNgoaiLe') IS NULL
        ALTER TABLE dbo.DotDieuTriDichVu ADD lyDoNgoaiLe nvarchar(1000) NULL;
    IF OBJECT_ID('dbo.DotBaoGiaRang','U') IS NULL
        CREATE TABLE dbo.DotBaoGiaRang(
            maDot varchar(40) NOT NULL, maDV varchar(20) NOT NULL,
            rang smallint NOT NULL CHECK(rang/10 BETWEEN 1 AND 4 AND rang%10 BETWEEN 1 AND 8),
            donGia decimal(19,2) NOT NULL CHECK(donGia>0 AND donGia=FLOOR(donGia)),
            CONSTRAINT PK_DotBaoGiaRang PRIMARY KEY(maDot,maDV,rang),
            CONSTRAINT FK_DotBaoGiaRang_Dong FOREIGN KEY(maDot,maDV) REFERENCES dbo.DotDieuTriDichVu(maDot,maDV)
        );
    IF OBJECT_ID('dbo.BuoiDieuTri','U') IS NULL
        CREATE TABLE dbo.BuoiDieuTri(
            maBuoi varchar(40) NOT NULL PRIMARY KEY,
            maDot varchar(40) NOT NULL REFERENCES dbo.DotDieuTri(maDot),
            thuTu int NOT NULL CHECK(thuTu>0),
            ten nvarchar(150) NOT NULL CHECK(LEN(LTRIM(RTRIM(ten)))>0),
            noiDung nvarchar(1000) NULL,
            thoiLuong int NOT NULL CHECK(thoiLuong BETWEEN 1 AND 720),
            tuNgay date NULL, denNgay date NULL,
            ghiChu nvarchar(1000) NULL,
            ganPhieuKhoiTao bit NOT NULL,
            maPhieuKham varchar(20) NULL REFERENCES dbo.PhieuKham(maPhieuKham),
            CONSTRAINT CK_Buoi_Ngay CHECK(denNgay IS NULL OR tuNgay IS NOT NULL AND denNgay>=tuNgay),
            CONSTRAINT UQ_Buoi_Dot_ThuTu UNIQUE(maDot,thuTu)
        );
    IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.BuoiDieuTri') AND name='UX_Buoi_Phieu')
        CREATE UNIQUE INDEX UX_Buoi_Phieu ON dbo.BuoiDieuTri(maPhieuKham) WHERE maPhieuKham IS NOT NULL;
    IF OBJECT_ID('dbo.BuoiDieuTriDichVu','U') IS NULL
        CREATE TABLE dbo.BuoiDieuTriDichVu(
            maBuoi varchar(40) NOT NULL REFERENCES dbo.BuoiDieuTri(maBuoi),
            maDV varchar(20) NOT NULL REFERENCES dbo.DichVu(maDV),
            CONSTRAINT PK_BuoiDieuTriDichVu PRIMARY KEY(maBuoi,maDV)
        );
    IF COL_LENGTH('dbo.DeXuatTaiKham','maBuoi') IS NULL
        ALTER TABLE dbo.DeXuatTaiKham ADD maBuoi varchar(40) NULL REFERENCES dbo.BuoiDieuTri(maBuoi),
            ngayTaoDeXuat datetime2 NULL;
    IF COL_LENGTH('dbo.LichHen','maBuoiDieuTri') IS NULL
        ALTER TABLE dbo.LichHen ADD maBuoiDieuTri varchar(40) NULL REFERENCES dbo.BuoiDieuTri(maBuoi);
    IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.LichHen') AND name='UX_Lich_Buoi_HieuLuc')
        EXEC(N'CREATE UNIQUE INDEX UX_Lich_Buoi_HieuLuc ON dbo.LichHen(maBuoiDieuTri)
            WHERE maBuoiDieuTri IS NOT NULL AND trangThai<>''DA_HUY''');
    IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.DeXuatTaiKham') AND name='UX_DX_Buoi')
    BEGIN
        IF EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.DeXuatTaiKham') AND name='UX_DX_Dot_Cho')
            DROP INDEX UX_DX_Dot_Cho ON dbo.DeXuatTaiKham;
        EXEC(N'CREATE UNIQUE INDEX UX_DX_Dot_Cho ON dbo.DeXuatTaiKham(maDotDieuTri)
            WHERE maDotDieuTri IS NOT NULL AND maBuoi IS NULL AND trangThai=''CHO_DAT_LICH''');
        EXEC(N'CREATE UNIQUE INDEX UX_DX_Buoi ON dbo.DeXuatTaiKham(maBuoi)
            WHERE maBuoi IS NOT NULL AND trangThai<>''DA_HUY''');
    END;
    -- Lịch đã hủy được giữ. Trạng thái cần đặt lại được suy ra từ lịch sử hủy.
    COMMIT;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK;
    THROW;
END CATCH;
