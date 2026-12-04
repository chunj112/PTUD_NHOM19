/* Nâng cấp mã bệnh nhân: BN + yyMM + số tăng trong tháng (ít nhất 4 chữ số).
   Đóng ứng dụng và sao lưu trước khi chạy bằng SSMS; không cần SQLCMD Mode.
   Không tạo/xóa bệnh nhân. Giữ nguyên mã HSBA, phiếu khám, lịch hẹn và hóa đơn.
   @ThucHien = 0: xem mapping rồi ROLLBACK; = 1: áp dụng và COMMIT.
   Chạy lại không đổi những mã đã có định dạng mới, không giảm bộ đếm.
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

DECLARE @ThucHien BIT = 0;
IF DB_NAME() <> N'DENTAFLOW_SWING_DB' OR @@TRANCOUNT <> 0
    THROW 51600, N'Chọn đúng DENTAFLOW_SWING_DB và kết thúc transaction trước khi chạy.', 1;

BEGIN TRY
    BEGIN TRANSACTION;
    -- Cùng khóa với BUS, ngăn tiếp nhận/lập hóa đơn trong lúc chuyển mã.
    DECLARE @khoa INT;
    EXEC @khoa = sys.sp_getapplock @Resource=N'DentaFlow:GhiNghiepVu',
        @LockMode='Exclusive', @LockOwner='Transaction', @LockTimeout=15000;
    IF @khoa < 0 THROW 51601, N'Ứng dụng đang ghi dữ liệu. Đóng ứng dụng rồi chạy lại.', 1;

    IF OBJECT_ID('dbo.BoDemTheoNgay') IS NULL OR OBJECT_ID('dbo.HoSoBenhAn') IS NULL
        THROW 51602, N'Database chưa có cấu trúc Swing cần thiết.', 1;
    -- Dừng để review nếu có trigger hoặc liên kết maBN khác ngoài cấu trúc đã biết.
    IF EXISTS (SELECT 1 FROM sys.triggers WHERE is_disabled=0 AND parent_id IN
        (OBJECT_ID('dbo.BenhNhan'),OBJECT_ID('dbo.HoSoBenhAn'),OBJECT_ID('dbo.LichHen'),
         OBJECT_ID('dbo.PhieuKham'),OBJECT_ID('dbo.HoaDon'),OBJECT_ID('dbo.BoDemTheoNgay')))
        THROW 51603, N'Có trigger đang bật trên bảng cần chuyển mã. Cần review trước.', 1;
    IF EXISTS (SELECT 1 FROM sys.foreign_key_columns k
        JOIN sys.columns p ON p.object_id=k.parent_object_id AND p.column_id=k.parent_column_id
        JOIN sys.columns r ON r.object_id=k.referenced_object_id AND r.column_id=k.referenced_column_id
        WHERE (p.name='maBN' OR r.name='maBN') AND k.constraint_object_id NOT IN
        (OBJECT_ID('dbo.FK_HSBA_BenhNhan'),OBJECT_ID('dbo.FK_LichHen_BenhNhan'),
         OBJECT_ID('dbo.FK_PhieuKham_HoSo'),OBJECT_ID('dbo.FK_HoaDon_Phieu_BenhNhan')))
        THROW 51604, N'Có khóa ngoại maBN chưa được hỗ trợ. Không tự bỏ qua liên kết.', 1;
    IF (SELECT COUNT(*) FROM sys.foreign_keys WHERE name IN
        ('FK_HSBA_BenhNhan','FK_LichHen_BenhNhan','FK_PhieuKham_HoSo','FK_HoaDon_Phieu_BenhNhan')
        AND is_disabled=0 AND is_not_trusted=0) <> 4
        THROW 51605, N'Thiếu khóa ngoại hoặc khóa đang tắt/chưa được kiểm tra.', 1;

    -- Khóa bảng trong transaction để bảo vệ cả khi có người sửa trực tiếp bằng SSMS.
    DECLARE @soBN BIGINT, @soHS BIGINT, @soLH BIGINT, @soPK BIGINT, @soHD BIGINT, @soDem BIGINT;
    SELECT @soDem=COUNT_BIG(*) FROM dbo.BoDemTheoNgay WITH(TABLOCKX,HOLDLOCK);
    SELECT @soBN=COUNT_BIG(*) FROM dbo.BenhNhan WITH(TABLOCKX,HOLDLOCK);
    SELECT @soHS=COUNT_BIG(*) FROM dbo.HoSoBenhAn WITH(TABLOCKX,HOLDLOCK);
    SELECT @soLH=COUNT_BIG(*) FROM dbo.LichHen WITH(TABLOCKX,HOLDLOCK);
    SELECT @soPK=COUNT_BIG(*) FROM dbo.PhieuKham WITH(TABLOCKX,HOLDLOCK);
    SELECT @soHD=COUNT_BIG(*) FROM dbo.HoaDon WITH(TABLOCKX,HOLDLOCK);

    CREATE TABLE #BenhNhanCu (maCu VARCHAR(20) PRIMARY KEY, thang DATE NOT NULL);
    -- Tháng mã mới lấy từ ngày tạo hồ sơ, tuyệt đối không lấy ngày sinh/ngày khám.
    -- Dữ liệu đã theo chuẩn mới được giữ ổn định khi chạy lại script.
    INSERT #BenhNhanCu(maCu,thang)
        SELECT b.maBN,DATEFROMPARTS(YEAR(h.ngayTao),MONTH(h.ngayTao),1)
        FROM dbo.BenhNhan b JOIN dbo.HoSoBenhAn h ON h.maBN=b.maBN
        WHERE NOT (LEN(b.maBN) BETWEEN 10 AND 20 AND LEFT(b.maBN,2)='BN'
            AND SUBSTRING(b.maBN,3,18) NOT LIKE '%[^0-9]%'
            AND SUBSTRING(b.maBN,5,2) BETWEEN '01' AND '12'
            AND TRY_CONVERT(BIGINT,SUBSTRING(b.maBN,7,14))>0);
    IF EXISTS (SELECT 1 FROM dbo.BenhNhan b LEFT JOIN dbo.HoSoBenhAn h ON h.maBN=b.maBN
        WHERE h.ngayTao IS NULL)
        THROW 51606, N'Bệnh nhân thiếu ngày tạo hồ sơ. Cần xác minh tháng cấp mã trước.', 1;

    CREATE TABLE #DoiMa (maCu VARCHAR(20) PRIMARY KEY, maMoi VARCHAR(20) UNIQUE NOT NULL,
        thang DATE NOT NULL, soMoi INT NOT NULL);
    ;WITH XepSo AS (
        SELECT c.maCu,c.thang,
            ROW_NUMBER() OVER(PARTITION BY c.thang ORDER BY
                TRY_CONVERT(BIGINT,SUBSTRING(c.maCu,3,18)),c.maCu) AS thuTu,
            CASE WHEN ISNULL(d.soCuoi,0)>ISNULL(m.soLonNhat,0)
                THEN ISNULL(d.soCuoi,0) ELSE ISNULL(m.soLonNhat,0) END AS soGoc
        FROM #BenhNhanCu c
        LEFT JOIN dbo.BoDemTheoNgay d ON d.loaiSo='BENH_NHAN_THANG' AND d.ngay=c.thang
        OUTER APPLY (SELECT MAX(TRY_CONVERT(INT,SUBSTRING(b.maBN,7,14))) AS soLonNhat
            FROM dbo.BenhNhan b WHERE LEFT(b.maBN,6)='BN'+SUBSTRING(CONVERT(CHAR(8),c.thang,112),3,4)
                AND LEN(b.maBN)>=10 AND SUBSTRING(b.maBN,3,18) NOT LIKE '%[^0-9]%') m
    )
    INSERT #DoiMa(maCu,maMoi,thang,soMoi)
        SELECT maCu,'BN'+SUBSTRING(CONVERT(CHAR(8),thang,112),3,4)
            +CASE WHEN soGoc+thuTu<10000 THEN RIGHT('0000'+CAST(soGoc+thuTu AS VARCHAR(14)),4)
                ELSE CAST(soGoc+thuTu AS VARCHAR(14)) END, thang,soGoc+thuTu
        FROM XepSo;
    IF EXISTS(SELECT 1 FROM #DoiMa m JOIN dbo.BenhNhan b ON b.maBN=m.maMoi)
        THROW 51607, N'Mã mới bị trùng. Không ghi đè bệnh nhân đang có.', 1;

    -- Thay CHECK trước, chỉ tạm ngắt đúng bốn FK trong cùng transaction.
    ALTER TABLE dbo.BoDemTheoNgay DROP CONSTRAINT CK_BoDemTheoNgay_Loai;
    ALTER TABLE dbo.BoDemTheoNgay WITH CHECK ADD CONSTRAINT CK_BoDemTheoNgay_Loai
        CHECK (loaiSo IN ('LICH_HEN','STT_KHAM','BENH_NHAN_THANG'));
    ALTER TABLE dbo.BenhNhan DROP CONSTRAINT CK_BenhNhan_Ma;
    ALTER TABLE dbo.HoaDon NOCHECK CONSTRAINT FK_HoaDon_Phieu_BenhNhan;
    ALTER TABLE dbo.PhieuKham NOCHECK CONSTRAINT FK_PhieuKham_HoSo;
    ALTER TABLE dbo.LichHen NOCHECK CONSTRAINT FK_LichHen_BenhNhan;
    ALTER TABLE dbo.HoSoBenhAn NOCHECK CONSTRAINT FK_HSBA_BenhNhan;

    UPDATE b SET maBN=m.maMoi FROM dbo.BenhNhan b JOIN #DoiMa m ON m.maCu=b.maBN;
    UPDATE h SET maBN=m.maMoi FROM dbo.HoSoBenhAn h JOIN #DoiMa m ON m.maCu=h.maBN;
    UPDATE l SET maBN=m.maMoi FROM dbo.LichHen l JOIN #DoiMa m ON m.maCu=l.maBN;
    UPDATE p SET maBN=m.maMoi FROM dbo.PhieuKham p JOIN #DoiMa m ON m.maCu=p.maBN;
    UPDATE h SET maBN=m.maMoi FROM dbo.HoaDon h JOIN #DoiMa m ON m.maCu=h.maBN;

    ALTER TABLE dbo.BenhNhan WITH CHECK ADD CONSTRAINT CK_BenhNhan_Ma CHECK (
        LEN(maBN) BETWEEN 10 AND 20 AND LEFT(maBN,2)='BN'
        AND SUBSTRING(maBN,3,18) NOT LIKE '%[^0-9]%'
        AND SUBSTRING(maBN,5,2) BETWEEN '01' AND '12'
        AND TRY_CONVERT(BIGINT,SUBSTRING(maBN,7,14))>0);
    ALTER TABLE dbo.HoSoBenhAn WITH CHECK CHECK CONSTRAINT FK_HSBA_BenhNhan;
    ALTER TABLE dbo.LichHen WITH CHECK CHECK CONSTRAINT FK_LichHen_BenhNhan;
    ALTER TABLE dbo.PhieuKham WITH CHECK CHECK CONSTRAINT FK_PhieuKham_HoSo;
    ALTER TABLE dbo.HoaDon WITH CHECK CHECK CONSTRAINT FK_HoaDon_Phieu_BenhNhan;

    -- Đồng bộ tháng cũ/mới; chỉ tăng, không reset khi đã xóa một bệnh nhân.
    CREATE TABLE #SoThang (thang DATE PRIMARY KEY, soCuoi INT NOT NULL);
    INSERT #SoThang(thang,soCuoi)
        SELECT DATEFROMPARTS(2000+CONVERT(INT,SUBSTRING(maBN,3,2)),CONVERT(INT,SUBSTRING(maBN,5,2)),1),
            MAX(CONVERT(INT,SUBSTRING(maBN,7,14)))
        FROM dbo.BenhNhan GROUP BY SUBSTRING(maBN,3,2),SUBSTRING(maBN,5,2);
    UPDATE d SET soCuoi=s.soCuoi FROM dbo.BoDemTheoNgay d JOIN #SoThang s ON s.thang=d.ngay
        WHERE d.loaiSo='BENH_NHAN_THANG' AND d.soCuoi<s.soCuoi;
    INSERT dbo.BoDemTheoNgay(loaiSo,ngay,soCuoi)
        SELECT 'BENH_NHAN_THANG',s.thang,s.soCuoi FROM #SoThang s
        WHERE NOT EXISTS(SELECT 1 FROM dbo.BoDemTheoNgay d WHERE d.loaiSo='BENH_NHAN_THANG' AND d.ngay=s.thang);

    IF @soBN<>(SELECT COUNT_BIG(*) FROM dbo.BenhNhan) OR @soHS<>(SELECT COUNT_BIG(*) FROM dbo.HoSoBenhAn)
        OR @soLH<>(SELECT COUNT_BIG(*) FROM dbo.LichHen) OR @soPK<>(SELECT COUNT_BIG(*) FROM dbo.PhieuKham)
        OR @soHD<>(SELECT COUNT_BIG(*) FROM dbo.HoaDon)
        THROW 51608, N'Số lượng bản ghi thay đổi ngoài dự kiến. Rollback toàn bộ.', 1;
    SELECT m.maCu,m.maMoi,b.hoTen,m.thang,m.soMoi FROM #DoiMa m JOIN dbo.BenhNhan b ON b.maBN=m.maMoi
        ORDER BY m.thang,m.soMoi;
    SELECT loaiSo,ngay,soCuoi FROM dbo.BoDemTheoNgay WHERE loaiSo='BENH_NHAN_THANG' ORDER BY ngay;
    DROP TABLE #SoThang;
    DROP TABLE #DoiMa;
    DROP TABLE #BenhNhanCu;
    IF @ThucHien=1
    BEGIN
        COMMIT TRANSACTION;
        SELECT N'Đã đổi mã và kiểm tra lại toàn bộ khóa ngoại.' AS ketQua;
    END
    ELSE
    BEGIN
        ROLLBACK TRANSACTION;
        SELECT N'CHẠY THỬ: đã rollback, dữ liệu và cấu trúc chưa thay đổi.' AS ketQua;
    END;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
