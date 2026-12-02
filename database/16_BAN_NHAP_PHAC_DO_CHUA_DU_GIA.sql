/* Sau 15. Cho phép lưu phạm vi và số lượng trên dòng bản nháp chưa đủ giá. */
USE [DENTAFLOW_SWING_DB];
GO
SET XACT_ABORT ON;
IF @@TRANCOUNT<>0 THROW 51860,N'Kết thúc transaction đang mở trước khi chạy 16.',1;
BEGIN TRY
    BEGIN TRAN;
    IF COL_LENGTH('dbo.BuoiDieuTri','maBuoi') IS NULL
        THROW 51861,N'Cần chạy script 15 trước.',1;
    IF NOT EXISTS(SELECT 1 FROM sys.check_constraints
        WHERE parent_object_id=OBJECT_ID('dbo.DotDieuTriDichVu') AND name='CK_DTDV_BaoGiaHoacNhap')
    BEGIN
        ALTER TABLE dbo.DotDieuTriDichVu WITH CHECK ADD CONSTRAINT CK_DTDV_BaoGiaHoacNhap CHECK(
            (donGiaBaoGia IS NULL AND tenBaoGia IS NULL AND donViBaoGia IS NULL AND soLuongBaoGia IS NULL
                AND phamViBaoGia IS NULL AND rangBaoGia IS NULL AND hamBaoGia IS NULL)
            OR (tenBaoGia IS NOT NULL AND donViBaoGia IS NOT NULL AND soLuongBaoGia IS NOT NULL
                AND phamViBaoGia IS NOT NULL));
    END;
    IF EXISTS(SELECT 1 FROM sys.check_constraints
        WHERE parent_object_id=OBJECT_ID('dbo.DotDieuTriDichVu') AND name='CK_DTDV_BaoGiaDayDu')
        ALTER TABLE dbo.DotDieuTriDichVu DROP CONSTRAINT CK_DTDV_BaoGiaDayDu;
    COMMIT;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK;
    THROW;
END CATCH;
