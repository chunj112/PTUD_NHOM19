/* Chạy sau 18 trong database đang chọn. NULL giữ nguyên ý nghĩa của các buổi cũ. */
SET XACT_ABORT ON;
IF COL_LENGTH('dbo.KeHoachDieuTri','thuTheoDichVu') IS NULL
    THROW 51901,N'Chọn đúng database và chạy script 18 trước.',1;
IF @@TRANCOUNT <> 0
    THROW 51902,N'Kết thúc giao dịch đang mở trước khi chạy script 19.',1;
BEGIN TRY
    BEGIN TRANSACTION;
    IF COL_LENGTH('dbo.BuoiDieuTri','noiDungTheoDoi') IS NULL
        ALTER TABLE dbo.BuoiDieuTri ADD noiDungTheoDoi nvarchar(1000) NULL,
            daKiemTra bit NULL, ketQuaTheoDoi nvarchar(1000) NULL;
    IF OBJECT_ID('dbo.BuoiDieuTriTheoDoi','U') IS NULL
        CREATE TABLE dbo.BuoiDieuTriTheoDoi(
            maBuoi varchar(40) NOT NULL REFERENCES dbo.BuoiDieuTri(maBuoi),
            maDV varchar(20) NOT NULL REFERENCES dbo.DichVu(maDV),
            rang int NOT NULL CHECK(rang=0 OR (rang/10 BETWEEN 1 AND 4 AND rang%10 BETWEEN 1 AND 8)),
            PRIMARY KEY(maBuoi,maDV,rang)
        );
    COMMIT;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK;
    THROW;
END CATCH;
