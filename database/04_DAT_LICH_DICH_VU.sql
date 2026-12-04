/* Nâng cấp DB đang có: nhiều dịch vụ dự kiến + thời lượng linh hoạt + Lễ tân không cần phòng.
   Chạy bằng SSMS, không cần SQLCMD Mode. Đóng ứng dụng và sao lưu DB trước khi chạy.
   Không xóa dữ liệu, không tạo DB mới, không sửa giờ/trạng thái lịch đã lưu.
   Lịch cũ chưa có dịch vụ dự kiến vẫn giữ nguyên khoảng giờ; khi sửa lịch, chọn dịch vụ.
   Bản cài mới dùng 01 + 02 đã đồng bộ, không bắt buộc chạy 04.
*/
USE DENTAFLOW_SWING_DB;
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
IF @@TRANCOUNT<>0 THROW 51700,N'Đóng transaction đang mở trước khi nâng cấp.',1;
IF OBJECT_ID(N'dbo.LichHen',N'U') IS NULL OR COL_LENGTH('dbo.LichHen','maPC') IS NULL
    THROW 51701,N'Cần schema 01 mới hoặc nâng cấp 03 trước.',1;
BEGIN TRY
    BEGIN TRANSACTION;
    DECLARE @k INT;
    EXEC @k=sys.sp_getapplock @Resource=N'DentaFlow:GhiNghiepVu',@LockMode='Exclusive',@LockOwner='Transaction',@LockTimeout=10000;
    IF @k<0 THROW 51702,N'Ứng dụng đang ghi; đóng ứng dụng rồi thử lại.',1;
    IF EXISTS(SELECT 1 FROM sys.columns WHERE object_id=OBJECT_ID('dbo.PhanCong') AND name='maPhong' AND is_nullable=0)
    BEGIN
        IF EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.PhanCong') AND name='IX_PhanCong_Phong_Ngay')
            DROP INDEX IX_PhanCong_Phong_Ngay ON dbo.PhanCong;
        ALTER TABLE dbo.PhanCong ALTER COLUMN maPhong VARCHAR(20) NULL;
        CREATE INDEX IX_PhanCong_Phong_Ngay ON dbo.PhanCong(maPhong,ngayLam,caLam);
    END;
    IF OBJECT_ID(N'dbo.CK_LichHen_Gio',N'C') IS NOT NULL
        ALTER TABLE dbo.LichHen DROP CONSTRAINT CK_LichHen_Gio;
    ALTER TABLE dbo.LichHen WITH CHECK ADD CONSTRAINT CK_LichHen_Gio CHECK
        (gioBatDau<gioKetThuc AND DATEDIFF(SECOND,gioBatDau,gioKetThuc)%60=0);

    IF OBJECT_ID(N'dbo.LichHenDichVu',N'U') IS NULL
    BEGIN
        CREATE TABLE dbo.LichHenDichVu (
            maLH VARCHAR(30) NOT NULL,
            maDV VARCHAR(20) NOT NULL,
            tenDuKien NVARCHAR(150) NOT NULL,
            thoiLuongDuKien INT NOT NULL,
            thuTu INT NOT NULL,
            CONSTRAINT PK_LichHenDichVu PRIMARY KEY (maLH,maDV),
            CONSTRAINT FK_LHDV_LichHen FOREIGN KEY (maLH) REFERENCES dbo.LichHen(maLH) ON DELETE CASCADE,
            CONSTRAINT FK_LHDV_DichVu FOREIGN KEY (maDV) REFERENCES dbo.DichVu(maDV),
            CONSTRAINT CK_LHDV_ThoiLuong CHECK (thoiLuongDuKien>0),
            CONSTRAINT CK_LHDV_ThuTu CHECK (thuTu>0)
        );
        -- Chỉ cập nhật một lần các dịch vụ nền còn thời lượng mặc định cũ 45 phút.
        -- Không thay tên, giá, trạng thái và không ghi đè thời lượng đã tùy chỉnh khác 45.
        UPDATE dbo.DichVu SET thoiGianThucHien=CASE maDV
            WHEN 'DV001' THEN 15 WHEN 'DV002' THEN 30 WHEN 'DV003' THEN 30 WHEN 'DV004' THEN 45 WHEN 'DV005' THEN 90 END
        WHERE thoiGianThucHien=45 AND
            ((maDV='DV001' AND tenDV=N'Khám răng') OR (maDV='DV002' AND tenDV=N'Lấy cao răng')
            OR (maDV='DV003' AND tenDV=N'Trám răng') OR (maDV='DV004' AND tenDV=N'Nhổ răng')
            OR (maDV='DV005' AND tenDV=N'Điều trị tủy'));
    END;
    COMMIT;
    SELECT N'Đã nâng cấp đặt lịch theo tổng thời lượng dịch vụ. Lịch cũ được giữ nguyên.' ketQua;
    SELECT maDV,tenDV,thoiGianThucHien FROM dbo.DichVu ORDER BY maDV;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK;
    THROW;
END CATCH;
