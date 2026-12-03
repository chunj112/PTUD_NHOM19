/* 04 | KHOẢN THU, HÓA ĐƠN VÀ THANH TOÁN
   Chạy sau file 03 trong thư mục tao_moi bằng SSMS.
*/
USE [DENTAFLOW_SWING_DB];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
SET ANSI_PADDING ON;
SET ANSI_WARNINGS ON;
SET ARITHABORT ON;
SET CONCAT_NULL_YIELDS_NULL ON;
SET NUMERIC_ROUNDABORT OFF;

IF DB_NAME() <> N'DENTAFLOW_SWING_DB' OR @@TRANCOUNT <> 0
    THROW 52040, N'Chọn đúng database tạo mới và kết thúc transaction đang mở.', 1;
IF OBJECT_ID(N'dbo.ChiTietPhieuKham', N'U') IS NULL
   OR OBJECT_ID(N'dbo.DeXuatTaiKhamDichVu', N'U') IS NULL
    THROW 52041, N'Thiếu cấu trúc từ file 03. Chạy lần lượt theo số thứ tự.', 1;

BEGIN TRY
    BEGIN TRANSACTION;

    -- 04.1. Khoản thu phân bổ theo phác đồ
    CREATE TABLE dbo.KhoanThuKeHoach (
        maKhoanThu VARCHAR(40) NOT NULL PRIMARY KEY,
        maKHDT VARCHAR(40) NOT NULL REFERENCES dbo.KeHoachDieuTri(maKHDT),
        maDotDieuTri VARCHAR(40) NULL REFERENCES dbo.DotDieuTri(maDot),
        thuTu INT NOT NULL CHECK (thuTu > 0),
        ten NVARCHAR(150) NOT NULL CHECK (LEN(LTRIM(RTRIM(ten))) > 0),
        soTien DECIMAL(19,2) NOT NULL CHECK (soTien > 0),
        ngayDuKien DATE NOT NULL,
        ghiChu NVARCHAR(2000) NULL,
        CONSTRAINT UQ_KhoanThu_ThuTu UNIQUE (maKHDT, thuTu)
    );
    CREATE INDEX IX_KhoanThu_Ngay ON dbo.KhoanThuKeHoach(maKHDT, ngayDuKien);

    -- 04.2. Hóa đơn theo phiếu khám
    CREATE TABLE dbo.HoaDon (
        maHD VARCHAR(20) NOT NULL,
        maPhieuKham VARCHAR(20) NOT NULL,
        maBN VARCHAR(20) NOT NULL,
        maNVLap VARCHAR(20) NOT NULL,
        ngayLap DATETIME2(0) NOT NULL CONSTRAINT DF_HoaDon_NgayLap DEFAULT (DATEADD(HOUR,7,SYSUTCDATETIME())),
        ghiChu NVARCHAR(2000) NULL,
        trangThai VARCHAR(25) NOT NULL CONSTRAINT DF_HoaDon_TrangThai DEFAULT ('CHUA_THANH_TOAN'),
        CONSTRAINT PK_HoaDon PRIMARY KEY (maHD),
        CONSTRAINT UQ_HoaDon_PhieuKham UNIQUE (maPhieuKham),
        -- Hóa đơn phải đúng bệnh nhân của phiếu khám.
        CONSTRAINT FK_HoaDon_Phieu_BenhNhan FOREIGN KEY (maPhieuKham,maBN)
            REFERENCES dbo.PhieuKham(maPhieuKham,maBN),
        CONSTRAINT FK_HoaDon_NhanVien FOREIGN KEY (maNVLap) REFERENCES dbo.NhanVien(maNV),
        CONSTRAINT CK_HoaDon_TrangThai CHECK (trangThai IN ('CHUA_THANH_TOAN','DA_THANH_TOAN'))
    );
    CREATE INDEX IX_HoaDon_Ngay_TrangThai ON dbo.HoaDon(ngayLap, trangThai);

    -- 04.3. Chi tiết dịch vụ ngoài phác đồ
    CREATE TABLE dbo.ChiTietHoaDon (
        maCTHD VARCHAR(20) NOT NULL,
        maHD VARCHAR(20) NOT NULL,
        maCTPK VARCHAR(20) NOT NULL,
        tenDichVu NVARCHAR(150) NOT NULL, -- Chụp lại tên, số lượng, giá khi lập hóa đơn.
        soLuong INT NOT NULL,
        donGiaApDung DECIMAL(19,2) NOT NULL,
        thanhTien AS CONVERT(DECIMAL(19,2),soLuong * donGiaApDung) PERSISTED,
        CONSTRAINT PK_ChiTietHoaDon PRIMARY KEY (maCTHD),
        CONSTRAINT FK_CTHD_HoaDon FOREIGN KEY (maHD) REFERENCES dbo.HoaDon(maHD),
        CONSTRAINT FK_CTHD_ChiTietPhieu FOREIGN KEY (maCTPK) REFERENCES dbo.ChiTietPhieuKham(maCTPK),
        CONSTRAINT UQ_CTHD_ChiTietPhieu UNIQUE (maCTPK),
        CONSTRAINT CK_CTHD_Ten CHECK (LEN(LTRIM(RTRIM(tenDichVu))) > 0),
        CONSTRAINT CK_CTHD_SoLuong CHECK (soLuong > 0),
        CONSTRAINT CK_CTHD_Gia CHECK (donGiaApDung >= 0)
    );
    CREATE INDEX IX_CTHD_HoaDon ON dbo.ChiTietHoaDon(maHD);

    -- 04.4. Chi tiết khoản thu phác đồ
    CREATE TABLE dbo.ChiTietHoaDonKeHoach (
        maCTHD VARCHAR(20) NOT NULL PRIMARY KEY,
        maHD VARCHAR(20) NOT NULL REFERENCES dbo.HoaDon(maHD),
        maKhoanThu VARCHAR(40) NOT NULL UNIQUE REFERENCES dbo.KhoanThuKeHoach(maKhoanThu),
        tenDichVu NVARCHAR(150) NOT NULL CHECK (LEN(LTRIM(RTRIM(tenDichVu))) > 0),
        soLuong INT NOT NULL CHECK (soLuong = 1),
        donGiaApDung DECIMAL(19,2) NOT NULL CHECK (donGiaApDung > 0),
        thanhTien AS CONVERT(DECIMAL(19,2), soLuong * donGiaApDung) PERSISTED
    );

    -- 04.5. Giao dịch thanh toán hóa đơn
    CREATE TABLE dbo.ThanhToan (
        maThanhToan VARCHAR(20) NOT NULL,
        maHD VARCHAR(20) NOT NULL,
        ngayThanhToan DATETIME2(0) NULL, -- Chưa nhận tiền thì chưa có ngày thanh toán.
        phuongThucThanhToan VARCHAR(20) NOT NULL,
        maGiaoDich VARCHAR(100) NULL, -- Form hiện tại không nhập trường này.
        trangThaiThanhToan VARCHAR(25) NOT NULL CONSTRAINT DF_ThanhToan_TrangThai DEFAULT ('CHO_THANH_TOAN'),
        soTien DECIMAL(19,2) NOT NULL,
        CONSTRAINT PK_ThanhToan PRIMARY KEY (maThanhToan),
        CONSTRAINT FK_ThanhToan_HoaDon FOREIGN KEY (maHD) REFERENCES dbo.HoaDon(maHD),
        CONSTRAINT CK_ThanhToan_PhuongThuc CHECK (phuongThucThanhToan IN ('TIEN_MAT','CHUYEN_KHOAN')),
        CONSTRAINT CK_ThanhToan_TrangThai CHECK (trangThaiThanhToan IN ('CHO_THANH_TOAN','DA_THANH_TOAN')),
        CONSTRAINT CK_ThanhToan_SoTien CHECK (soTien >= 0),
        CONSTRAINT CK_ThanhToan_Ngay CHECK (
            (trangThaiThanhToan = 'CHO_THANH_TOAN' AND ngayThanhToan IS NULL)
            OR (trangThaiThanhToan = 'DA_THANH_TOAN' AND ngayThanhToan IS NOT NULL))
    );
    -- Một hóa đơn chỉ có tối đa một giao dịch đã thanh toán.
    CREATE UNIQUE INDEX UX_ThanhToan_HoaDon_DaTra ON dbo.ThanhToan(maHD)
        WHERE trangThaiThanhToan = 'DA_THANH_TOAN';

    COMMIT TRANSACTION;
    PRINT N'Đã tạo khoản thu, hóa đơn và thanh toán. Tiếp tục với file 05.';
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
