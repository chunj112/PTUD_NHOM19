SET XACT_ABORT ON;

IF OBJECT_ID(N'dbo.HoSoBenhAn', N'U') IS NULL OR COL_LENGTH(N'dbo.BuoiDieuTri', N'noiDungTheoDoi') IS NULL
    THROW 51020, N'Chọn đúng cơ sở dữ liệu DentaFlow và chạy script 19 trước.', 1;

IF @@TRANCOUNT <> 0
    THROW 51021, N'Kết thúc giao dịch đang mở trước khi chạy script 20.', 1;

BEGIN TRY
    BEGIN TRANSACTION;

    IF COL_LENGTH(N'dbo.HoSoBenhAn', N'thuocDangDung') IS NULL
        ALTER TABLE dbo.HoSoBenhAn ADD thuocDangDung NVARCHAR(2000) NULL;

    IF COL_LENGTH(N'dbo.HoSoBenhAn', N'tinhTrangDacBiet') IS NULL
        ALTER TABLE dbo.HoSoBenhAn ADD tinhTrangDacBiet NVARCHAR(2000) NULL;

    IF COL_LENGTH(N'dbo.HoSoBenhAn', N'tienSuNhaKhoa') IS NULL
        ALTER TABLE dbo.HoSoBenhAn ADD tienSuNhaKhoa NVARCHAR(2000) NULL;

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
