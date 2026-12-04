/* 19 | LƯU TÊN VÀ ĐƠN VỊ DỊCH VỤ KHI CHỐT PHIẾU KHÁM */
USE [DENTAFLOW_SWING_DB];
GO
SET XACT_ABORT ON;
SET NOCOUNT ON;

BEGIN TRY
    BEGIN TRANSACTION;
    IF OBJECT_ID(N'dbo.ChiTietPhieuKham', N'U') IS NULL
        THROW 50001, N'Không tìm thấy bảng ChiTietPhieuKham.', 1;

    IF COL_LENGTH('dbo.ChiTietPhieuKham', 'tenDichVuKhiKham') IS NULL
        ALTER TABLE dbo.ChiTietPhieuKham ADD tenDichVuKhiKham NVARCHAR(150) NULL;

    IF COL_LENGTH('dbo.ChiTietPhieuKham', 'donViKhiKham') IS NULL
        ALTER TABLE dbo.ChiTietPhieuKham ADD donViKhiKham NVARCHAR(30) NULL;

    -- Phiếu cũ chưa lưu tên và đơn vị tiếp tục đọc danh mục khi xem.
    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO
