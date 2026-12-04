/* Sau 16. Phân biệt dịch vụ theo dõi được bao gồm với nhóm răng chưa cấu hình giá. */
USE [DENTAFLOW_SWING_DB];
GO
SET XACT_ABORT ON;
IF @@TRANCOUNT<>0 THROW 51870,N'Kết thúc transaction đang mở trước khi chạy 17.',1;
BEGIN TRY
    BEGIN TRAN;
    IF COL_LENGTH('dbo.BuoiDieuTri','maBuoi') IS NULL
        THROW 51871,N'Cần chạy script 15 và 16 trước.',1;
    IF COL_LENGTH('dbo.DichVu','theoDoiTrongPhacDo') IS NULL
        ALTER TABLE dbo.DichVu ADD theoDoiTrongPhacDo bit NOT NULL CONSTRAINT DF_DV_TheoDoi DEFAULT(0);
    IF NOT EXISTS(SELECT 1 FROM sys.check_constraints
        WHERE parent_object_id=OBJECT_ID('dbo.DotDieuTriDichVu') AND name='CK_DTDV_GiaVND')
    BEGIN
        IF EXISTS(SELECT 1 FROM sys.check_constraints WHERE parent_object_id=OBJECT_ID('dbo.DotDieuTriDichVu')
                AND name='CK_DTDV_DonGiaBaoGia')
            ALTER TABLE dbo.DotDieuTriDichVu DROP CONSTRAINT CK_DTDV_DonGiaBaoGia;
        ALTER TABLE dbo.DotDieuTriDichVu WITH CHECK ADD CONSTRAINT CK_DTDV_GiaVND
            CHECK(donGiaBaoGia>=0 AND donGiaBaoGia=FLOOR(donGiaBaoGia));
    END;
    COMMIT;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK;
    THROW;
END CATCH;
