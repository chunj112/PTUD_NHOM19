-- CHỈ cho database đã chạy bản 01 cũ. Bản cài mới chỉ cần 01 rồi 02.
-- Không xóa dữ liệu, không đổi trạng thái khám, không tạo database khác.
-- Chạy bằng SSMS bình thường; không cần SQLCMD Mode. Đọc kết quả đối chiếu cuối file.
USE DENTAFLOW_SWING_DB;
GO
SET XACT_ABORT ON;
SET NOCOUNT ON;
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
SET ANSI_PADDING ON;
SET ANSI_WARNINGS ON;
SET ARITHABORT ON;
SET CONCAT_NULL_YIELDS_NULL ON;
SET NUMERIC_ROUNDABORT OFF;
BEGIN TRY
    BEGIN TRANSACTION;
    DECLARE @ketQua INT;
    EXEC @ketQua=sys.sp_getapplock @Resource=N'DentaFlow:GhiNghiepVu',@LockMode='Exclusive',@LockOwner='Transaction',@LockTimeout=10000;
    IF @ketQua<0 THROW 51410,N'Ứng dụng đang ghi dữ liệu. Đóng ứng dụng rồi thử lại.',1;
    IF EXISTS(SELECT maNhaSi FROM dbo.PhieuKham WHERE trangThaiKham='DANG_KHAM' GROUP BY maNhaSi HAVING COUNT(*)>1)
    BEGIN
        SELECT maPhieuKham,maNhaSi,ngayKham,soThuTu,trangThaiKham FROM dbo.PhieuKham WHERE trangThaiKham='DANG_KHAM' ORDER BY maNhaSi,ngayKham,soThuTu;
        THROW 51411,N'Một Nha sĩ có nhiều phiếu đang khám. Cần xác minh dữ liệu trước; script không tự sửa trạng thái.',1;
    END;
    IF COL_LENGTH('dbo.LichHen','maPC') IS NULL EXEC(N'ALTER TABLE dbo.LichHen ADD maPC VARCHAR(40) NULL');
    IF COL_LENGTH('dbo.PhieuKham','maPC') IS NULL EXEC(N'ALTER TABLE dbo.PhieuKham ADD maPC VARCHAR(40) NULL');
    IF COL_LENGTH('dbo.PhieuKham','thoiDiemBatDau') IS NULL EXEC(N'ALTER TABLE dbo.PhieuKham ADD thoiDiemBatDau DATETIME2(0) NULL');
    IF COL_LENGTH('dbo.PhieuKham','thoiDiemHoanTat') IS NULL EXEC(N'ALTER TABLE dbo.PhieuKham ADD thoiDiemHoanTat DATETIME2(0) NULL');
    -- Chỉ liên kết dữ liệu cũ khi có đúng MỘT ca phù hợp. Không đoán ca từ TOP(1).
    EXEC(N'UPDATE lh SET maPC=a.maPC FROM dbo.LichHen lh CROSS APPLY
        (SELECT MIN(pc.maPC) maPC,COUNT(*) soCa FROM dbo.PhanCong pc WHERE pc.maNV=lh.maNhaSi AND pc.ngayLam=lh.ngayHen AND pc.gioBatDau<=lh.gioBatDau AND pc.gioKetThuc>=lh.gioKetThuc) a WHERE lh.maPC IS NULL AND a.soCa=1');
    EXEC(N'UPDATE pk SET maPC=lh.maPC FROM dbo.PhieuKham pk JOIN dbo.LichHen lh ON lh.maLH=pk.maLH JOIN dbo.PhanCong pc ON pc.maPC=lh.maPC WHERE pk.maPC IS NULL AND pc.maNV=pk.maNhaSi AND pc.ngayLam=pk.ngayKham AND pc.maPhong=pk.maPhong');
    EXEC(N'UPDATE pk SET maPC=a.maPC FROM dbo.PhieuKham pk CROSS APPLY
        (SELECT MIN(pc.maPC) maPC,COUNT(*) soCa FROM dbo.PhanCong pc WHERE pc.maNV=pk.maNhaSi AND pc.ngayLam=pk.ngayKham AND pc.maPhong=pk.maPhong AND CAST(pk.thoiDiemTiepNhan AS time)>=pc.gioBatDau AND CAST(pk.thoiDiemTiepNhan AS time)<pc.gioKetThuc) a WHERE pk.maPC IS NULL AND a.soCa=1');
    IF NOT EXISTS(SELECT 1 FROM sys.foreign_keys WHERE name='FK_LichHen_PhanCong') EXEC(N'ALTER TABLE dbo.LichHen ADD CONSTRAINT FK_LichHen_PhanCong FOREIGN KEY(maPC) REFERENCES dbo.PhanCong(maPC)');
    IF NOT EXISTS(SELECT 1 FROM sys.foreign_keys WHERE name='FK_PhieuKham_PhanCong') EXEC(N'ALTER TABLE dbo.PhieuKham ADD CONSTRAINT FK_PhieuKham_PhanCong FOREIGN KEY(maPC) REFERENCES dbo.PhanCong(maPC)');
    IF NOT EXISTS(SELECT 1 FROM sys.check_constraints WHERE name='CK_PhieuKham_MocKham') EXEC(N'ALTER TABLE dbo.PhieuKham ADD CONSTRAINT CK_PhieuKham_MocKham CHECK((thoiDiemBatDau IS NULL OR thoiDiemBatDau>=thoiDiemTiepNhan) AND (thoiDiemHoanTat IS NULL OR (thoiDiemHoanTat>=thoiDiemTiepNhan AND (thoiDiemBatDau IS NULL OR thoiDiemHoanTat>=thoiDiemBatDau))))');
    IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.PhieuKham') AND name='UX_PhieuKham_MotDangKham') CREATE UNIQUE INDEX UX_PhieuKham_MotDangKham ON dbo.PhieuKham(maNhaSi) WHERE trangThaiKham='DANG_KHAM';
    -- Thời gian phát sinh mới dùng giờ Việt Nam. Không đoán/đổi múi giờ của lịch sử cũ.
    -- Các DEFAULT cũ được giữ; DAO luôn truyền giờ Việt Nam rõ ràng.
    COMMIT TRANSACTION;
    PRINT N'Đã nâng cấp. Không tự gán thời điểm khám cho phiếu lịch sử.';
    EXEC(N'SELECT maLH,ngayHen,maNhaSi FROM dbo.LichHen WHERE maPC IS NULL;
        SELECT maPhieuKham,ngayKham,maNhaSi,maPhong,soThuTu FROM dbo.PhieuKham WHERE maPC IS NULL;');
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
