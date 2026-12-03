/* 05 | DỮ LIỆU NỀN CHO PHÒNG VÀ DỊCH VỤ
   Chạy sau file 04 bằng SSMS. Chỉ thêm danh mục còn thiếu.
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
    THROW 52050, N'Chọn đúng database tạo mới và kết thúc transaction đang mở.', 1;

IF OBJECT_ID(N'dbo.SeqPhongKham', N'SO') IS NULL
   OR COL_LENGTH(N'dbo.DichVu', N'phamViRang') IS NULL
   OR OBJECT_ID(N'dbo.ThanhToan', N'U') IS NULL
    THROW 52051, N'Cần tạo xong schema bằng các file 01–04 trước khi nạp danh mục.', 1;

BEGIN TRY
    BEGIN TRANSACTION;

    -- 05.1. Ba phòng điều trị và bàn lễ tân
    INSERT dbo.PhongKham(maPhong, tenPhong)
    SELECT p.maPhong, p.tenPhong
    FROM (VALUES ('PK001',N'Phòng khám 01'), ('PK002',N'Phòng khám 02'),
                 ('PK003',N'Phòng khám 03'), ('P001',N'Bàn lễ tân')) p(maPhong, tenPhong)
    WHERE NOT EXISTS (SELECT 1 FROM dbo.PhongKham k WHERE k.maPhong = p.maPhong);

    IF EXISTS (SELECT 1 FROM sys.sequences WHERE object_id = OBJECT_ID(N'dbo.SeqPhongKham')
               AND CONVERT(INT, current_value) <= 3 AND is_exhausted = 0)
        ALTER SEQUENCE dbo.SeqPhongKham RESTART WITH 4;

    -- 05.2. Danh mục dịch vụ nền. Giá, thời lượng và mô tả lấy từ dữ liệu 02.
    -- Giữ phạm vi răng của danh mục gốc sau migration 12.
    INSERT dbo.DichVu(maDV, tenDV, donViTinh, donGia, thoiGianThucHien, moTa, phamViRang)
    SELECT m.maDV, m.tenDV, m.donViTinh, m.donGia, m.thoiGianThucHien, m.moTa, m.phamViRang
    FROM (VALUES
        ('DV001', N'Khám răng', N'Lần', 150000, 15,
            N'Dịch vụ khám cơ bản; một dòng trong mỗi phiếu khám.', 'KHONG'),
        ('DV002', N'Lấy cao răng', N'Lần', 250000, 30,
            N'Lấy cao răng theo lần thực hiện.', 'HAM_TUY_CHON'),
        ('DV003', N'Trám răng', N'Răng', 450000, 30,
            N'Số lượng là số răng; vị trí ghi trong ghi chú của phiếu.', 'RANG'),
        ('DV004', N'Nhổ răng', N'Răng', 500000, 45,
            N'Đơn giá minh họa cho đồ án.', 'RANG'),
        ('DV005', N'Điều trị tủy', N'Răng', 1200000, 90,
            N'Đơn giá minh họa cho đồ án.', 'KHONG')
    ) m(maDV, tenDV, donViTinh, donGia, thoiGianThucHien, moTa, phamViRang)
    WHERE NOT EXISTS (SELECT 1 FROM dbo.DichVu d WHERE d.maDV = m.maDV);

    COMMIT TRANSACTION;

    -- 05.3. Danh mục đã nạp
    SELECT maPhong, tenPhong, trangThaiHoatDong FROM dbo.PhongKham ORDER BY maPhong;
    SELECT maDV, tenDV, donViTinh, donGia, thoiGianThucHien, phamViRang, dangApDung
    FROM dbo.DichVu ORDER BY maDV;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
