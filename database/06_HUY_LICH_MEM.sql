/* Nâng cấp trạng thái lịch hẹn, giữ bản ghi và dịch vụ dự kiến khi hủy.
   Chạy toàn bộ bằng SSMS trên DENTAFLOW_SWING_DB sau khi sao lưu.
   File chỉ sửa CHECK trạng thái. Mọi lỗi đều rollback transaction.
*/
USE [DENTAFLOW_SWING_DB];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
IF DB_NAME()<>N'DENTAFLOW_SWING_DB' OR @@TRANCOUNT<>0
    THROW 51700, N'Chọn đúng database và kết thúc transaction hiện tại trước khi nâng cấp.', 1;
IF OBJECT_ID(N'dbo.LichHen',N'U') IS NULL OR COL_LENGTH('dbo.LichHen','trangThai') IS NULL
    THROW 51701, N'Chưa có bảng LichHen hoặc cột trangThai.', 1;

BEGIN TRY
    BEGIN TRANSACTION;
    DECLARE @khoa INT;
    EXEC @khoa=sys.sp_getapplock @Resource=N'DentaFlow:GhiNghiepVu',
        @LockMode='Exclusive',@LockOwner='Transaction',@LockTimeout=15000;
    IF @khoa<0 THROW 51702, N'Dữ liệu đang được ghi. Đóng ứng dụng rồi thử lại.', 1;
    -- Dừng khi gặp trạng thái lạ để người quản trị xác minh dữ liệu.
    IF EXISTS(SELECT 1 FROM dbo.LichHen WITH(TABLOCKX,HOLDLOCK)
        WHERE trangThai IS NULL OR trangThai NOT IN ('CHO_XAC_NHAN','DA_XAC_NHAN','DA_DEN','DA_HUY'))
        THROW 51703, N'Có trạng thái lịch chưa hỗ trợ. Cần xác minh trước khi nâng cấp.', 1;

    IF OBJECT_ID(N'dbo.CK_LichHen_TrangThai',N'C') IS NOT NULL
        ALTER TABLE dbo.LichHen DROP CONSTRAINT CK_LichHen_TrangThai;
    ALTER TABLE dbo.LichHen WITH CHECK ADD CONSTRAINT CK_LichHen_TrangThai
        CHECK (trangThai IN ('CHO_XAC_NHAN','DA_XAC_NHAN','DA_DEN','DA_HUY'));
    ALTER TABLE dbo.LichHen WITH CHECK CHECK CONSTRAINT CK_LichHen_TrangThai;

    COMMIT TRANSACTION;
    SELECT name,definition,is_disabled,is_not_trusted FROM sys.check_constraints
        WHERE parent_object_id=OBJECT_ID('dbo.LichHen') AND name='CK_LichHen_TrangThai';
    SELECT trangThai,COUNT_BIG(*) AS soLich FROM dbo.LichHen GROUP BY trangThai;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
