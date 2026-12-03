/* DentaFlow Swing - danh mục ban đầu. Chạy sau file 01.
   Chỉ thêm mã còn thiếu; không cập nhật, xóa hay tạo hồ sơ/lịch khám giả.
   Đơn giá dưới đây là dữ liệu mẫu cho đồ án, nhóm điều chỉnh qua Quản lý dịch vụ.
   Không chứa tài khoản/mật khẩu mặc định. Không cần SQLCMD Mode.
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

BEGIN TRY
    IF DB_NAME() <> N'DENTAFLOW_SWING_DB'
        THROW 51100, N'Không đúng database DENTAFLOW_SWING_DB.', 1;
    IF OBJECT_ID(N'dbo.PhongKham',N'U') IS NULL OR OBJECT_ID(N'dbo.DichVu',N'U') IS NULL
        THROW 51101, N'Chưa có bảng PhongKham/DichVu. Chạy file 01 trước.', 1;

    BEGIN TRANSACTION;
    -- Dùng tên để nhận diện phòng hiện có. SQL Server cấp mã cho phòng mới.
    IF OBJECT_ID(N'dbo.SeqPhongKham',N'SO') IS NULL
        THROW 51102, N'Cần chuẩn hóa mã phòng bằng migration 17 trước khi bổ sung danh mục.', 1;
    IF NOT EXISTS (SELECT 1 FROM dbo.PhongKham WHERE tenPhong=N'Phòng khám 01')
        INSERT dbo.PhongKham(tenPhong) VALUES (N'Phòng khám 01');
    IF NOT EXISTS (SELECT 1 FROM dbo.PhongKham WHERE tenPhong=N'Phòng khám 02')
        INSERT dbo.PhongKham(tenPhong) VALUES (N'Phòng khám 02');

    -- Thời lượng dự kiến theo danh mục; Quản lý có thể điều chỉnh trên GUI.
    IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV='DV001')
        INSERT dbo.DichVu(maDV,tenDV,donViTinh,donGia,thoiGianThucHien,moTa)
        VALUES ('DV001',N'Khám răng',N'Lần',150000,15,N'Dịch vụ khám cơ bản; một dòng trong mỗi phiếu khám.');
    IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV='DV002')
        INSERT dbo.DichVu(maDV,tenDV,donViTinh,donGia,thoiGianThucHien,moTa)
        VALUES ('DV002',N'Lấy cao răng',N'Lần',250000,30,N'Lấy cao răng theo lần thực hiện.');
    IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV='DV003')
        INSERT dbo.DichVu(maDV,tenDV,donViTinh,donGia,thoiGianThucHien,moTa)
        VALUES ('DV003',N'Trám răng',N'Răng',450000,30,N'Số lượng là số răng; vị trí ghi trong ghi chú của phiếu.');
    IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV='DV004')
        INSERT dbo.DichVu(maDV,tenDV,donViTinh,donGia,thoiGianThucHien,moTa)
        VALUES ('DV004',N'Nhổ răng',N'Răng',500000,45,N'Đơn giá minh họa cho đồ án.');
    IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV='DV005')
        INSERT dbo.DichVu(maDV,tenDV,donViTinh,donGia,thoiGianThucHien,moTa)
        VALUES ('DV005',N'Điều trị tủy',N'Răng',1200000,90,N'Đơn giá minh họa cho đồ án.');
    COMMIT TRANSACTION;
    PRINT N'Đã bổ sung danh mục còn thiếu. Chưa tạo nhân viên, tài khoản hoặc dữ liệu khám.';
    SELECT maPhong,tenPhong,trangThaiHoatDong FROM dbo.PhongKham ORDER BY maPhong;
    SELECT maDV,tenDV,donViTinh,donGia,thoiGianThucHien,dangApDung FROM dbo.DichVu ORDER BY maDV;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
