USE DENTAFLOW_SWING_DB;
GO
SET XACT_ABORT ON;
BEGIN TRY
    BEGIN TRANSACTION;
    IF OBJECT_ID(N'dbo.PhieuKham', N'U') IS NULL OR OBJECT_ID(N'dbo.NhanVien', N'U') IS NULL
        THROW 51024, N'Chạy bộ script khởi tạo DentaFlow trước khi chạy script 24.', 1;

    IF (OBJECT_ID(N'dbo.Thuoc',N'U') IS NOT NULL AND COL_LENGTH(N'dbo.Thuoc',N'hoatDong') IS NULL)
        OR (OBJECT_ID(N'dbo.DonThuoc',N'U') IS NOT NULL AND COL_LENGTH(N'dbo.DonThuoc',N'lanSua') IS NULL)
        OR (OBJECT_ID(N'dbo.ChiTietDonThuoc',N'U') IS NOT NULL AND COL_LENGTH(N'dbo.ChiTietDonThuoc',N'huongDan') IS NULL)
        OR (OBJECT_ID(N'dbo.AnhXQuang',N'U') IS NOT NULL AND COL_LENGTH(N'dbo.AnhXQuang',N'anhNho') IS NULL)
        OR (OBJECT_ID(N'dbo.AnhXQuang_Rang',N'U') IS NOT NULL AND COL_LENGTH(N'dbo.AnhXQuang_Rang',N'soRang') IS NULL)
        THROW 51025, N'Phát hiện bảng tự mở rộng. Đối chiếu schema và bảo toàn dữ liệu trước khi chạy script 24.', 1;

    IF OBJECT_ID(N'dbo.Thuoc', N'U') IS NULL
        CREATE TABLE dbo.Thuoc (
            maThuoc INT IDENTITY(1,1) PRIMARY KEY,
            tenThuoc NVARCHAR(160) COLLATE Latin1_General_100_CI_AI NOT NULL,
            hoatChat NVARCHAR(160) COLLATE Latin1_General_100_CI_AI NULL,
            hamLuong NVARCHAR(60) COLLATE Latin1_General_100_CI_AI NOT NULL,
            donVi VARCHAR(12) NOT NULL CHECK(donVi IN ('VIEN','GOI','CHAI','ONG','TUYP','LO')),
            ghiChu NVARCHAR(1000) NULL,
            hoatDong BIT NOT NULL DEFAULT 1,
            CONSTRAINT UQ_Thuoc_DanhMuc UNIQUE(tenThuoc, hamLuong, donVi),
            CHECK(LEN(tenThuoc)>0 AND LEN(hamLuong)>0)
        );

    IF OBJECT_ID(N'dbo.DonThuoc', N'U') IS NULL
        CREATE TABLE dbo.DonThuoc (
            maDon INT IDENTITY(1,1) PRIMARY KEY,
            maPhieuKham VARCHAR(20) NOT NULL UNIQUE REFERENCES dbo.PhieuKham(maPhieuKham),
            maNhaSi VARCHAR(20) NOT NULL REFERENCES dbo.NhanVien(maNV),
            ngayKe DATETIME2(0) NOT NULL,
            loiDan NVARCHAR(2000) NULL,
            lanSua INT NOT NULL DEFAULT 1,
            lucPhatHanh DATETIME2(0) NULL,
            duLieuPhatHanh NVARCHAR(MAX) NULL,
            daBo BIT NOT NULL DEFAULT 0
        );

    IF COL_LENGTH(N'dbo.DonThuoc', N'duLieuPhatHanh') IS NULL
        ALTER TABLE dbo.DonThuoc ADD duLieuPhatHanh NVARCHAR(MAX) NULL;

    IF OBJECT_ID(N'dbo.ChiTietDonThuoc', N'U') IS NULL
        CREATE TABLE dbo.ChiTietDonThuoc (
            maDon INT NOT NULL REFERENCES dbo.DonThuoc(maDon),
            thuTu INT NOT NULL CHECK(thuTu > 0),
            maThuoc INT NULL REFERENCES dbo.Thuoc(maThuoc),
            tenThuoc NVARCHAR(160) NOT NULL,
            hamLuong NVARCHAR(60) NULL,
            donVi NVARCHAR(20) NOT NULL,
            soLuong INT NOT NULL CHECK(soLuong > 0),
            soNgay INT NULL CHECK(soNgay > 0),
            huongDan NVARCHAR(1000) NOT NULL CHECK(LEN(huongDan)>0),
            PRIMARY KEY (maDon, thuTu)
        );

    IF OBJECT_ID(N'dbo.AnhXQuang', N'U') IS NULL
        CREATE TABLE dbo.AnhXQuang (
            maAnh INT IDENTITY(1,1) PRIMARY KEY,
            maPhieuKham VARCHAR(20) NOT NULL REFERENCES dbo.PhieuKham(maPhieuKham),
            maNguoiTai VARCHAR(20) NOT NULL REFERENCES dbo.NhanVien(maNV),
            tenAnh NVARCHAR(160) NOT NULL CHECK(LEN(tenAnh)>0),
            loai VARCHAR(15) NOT NULL CHECK(loai IN ('TOAN_CANH','CAN_CHOP','KHAC')),
            phamVi VARCHAR(16) NOT NULL CHECK(phamVi IN ('TOAN_HAM','HAM_TREN','HAM_DUOI','THEO_RANG','CHUA_RO')),
            ngayChup DATE NULL,
            lucTai DATETIME2(0) NOT NULL,
            tenTep NVARCHAR(260) NOT NULL,
            mime VARCHAR(12) NOT NULL CHECK(mime IN ('image/jpeg','image/png')),
            duLieu VARBINARY(MAX) NOT NULL CHECK(DATALENGTH(duLieu) BETWEEN 1 AND 10485760),
            anhNho VARBINARY(MAX) NOT NULL,
            ghiChu NVARCHAR(1000) NULL,
            daBo BIT NOT NULL DEFAULT 0
        );

    IF OBJECT_ID(N'dbo.AnhXQuang_Rang', N'U') IS NULL
        CREATE TABLE dbo.AnhXQuang_Rang (
            maAnh INT NOT NULL REFERENCES dbo.AnhXQuang(maAnh),
            soRang TINYINT NOT NULL CHECK (soRang BETWEEN 11 AND 18 OR soRang BETWEEN 21 AND 28 OR soRang BETWEEN 31 AND 38 OR soRang BETWEEN 41 AND 48),
            PRIMARY KEY (maAnh, soRang)
        );

    IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.AnhXQuang') AND name='IX_AnhXQuang_Phieu')
        CREATE INDEX IX_AnhXQuang_Phieu ON dbo.AnhXQuang(maPhieuKham, daBo, lucTai);
    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO
