/* Chạy sau 06 trên DB thử nghiệm trước. Không tạo phí từ dịch vụ đăng ký.
   Dữ liệu chi tiết cũ giữ ngữ nghĩa đã thực hiện; không sửa hóa đơn cũ. */
USE [DENTAFLOW_SWING_DB];
GO
SET XACT_ABORT ON;
IF @@TRANCOUNT<>0 THROW 51790,N'Kết thúc transaction đang mở trước khi chạy migration.',1;
BEGIN TRY
 BEGIN TRAN;
 IF OBJECT_ID('dbo.ChiTietPhieuKham','U') IS NULL THROW 51710,N'Thiếu bảng ChiTietPhieuKham.',1;
 IF COL_LENGTH('dbo.ChiTietPhieuKham','daThucHien') IS NULL
  ALTER TABLE dbo.ChiTietPhieuKham ADD daThucHien bit NOT NULL
   CONSTRAINT DF_CTPK_ThucHien DEFAULT(1) WITH VALUES;
 COMMIT;
 SELECT COL_LENGTH('dbo.ChiTietPhieuKham','daThucHien') AS cotDaThucHien;
END TRY
BEGIN CATCH
 IF XACT_STATE()<>0 ROLLBACK;
 THROW;
END CATCH;
