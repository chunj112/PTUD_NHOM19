/* Chuẩn hóa mã phòng PK001–PK999 và tự cấp mã khi INSERT không truyền maPhong.
   Áp dụng cho DB đang dùng sau khi đóng ứng dụng và sao lưu. Có thể chạy lại.
   Kết quả cuối liệt kê mã phòng cũ và mã mới của lần chạy. */
USE [DENTAFLOW_SWING_DB];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME()<>N'DENTAFLOW_SWING_DB' OR @@TRANCOUNT<>0
    THROW 51970,N'Cần đúng database DENTAFLOW_SWING_DB và không có transaction đang mở.',1;
IF OBJECT_ID(N'dbo.FK_PhanCong_PhongKham',N'F') IS NULL
   OR OBJECT_ID(N'dbo.FK_PhieuKham_Phong',N'F') IS NULL
    THROW 51971,N'Không tìm thấy khóa ngoại phòng khám của phân công và phiếu khám.',1;

DECLARE @Ma TABLE (maCu VARCHAR(20) PRIMARY KEY, maMoi VARCHAR(20) NOT NULL UNIQUE);
BEGIN TRY
    BEGIN TRANSACTION;
    DECLARE @khoa INT;
    EXEC @khoa=sys.sp_getapplock @Resource=N'DentaFlow:GhiNghiepVu', @LockMode='Exclusive',
        @LockOwner='Transaction', @LockTimeout=10000;
    IF @khoa<0 THROW 51972,N'Dữ liệu đang được cập nhật. Hãy đóng ứng dụng rồi chạy lại.',1;

    DECLARE @soPhong INT;
    SELECT @soPhong=COUNT(*) FROM dbo.PhongKham WITH (TABLOCKX,HOLDLOCK);
    IF @soPhong>999 THROW 51973,N'Định dạng PKXXX chỉ hỗ trợ tối đa 999 mã phòng khác nhau.',1;
    IF EXISTS (SELECT 1 FROM sys.foreign_keys
               WHERE referenced_object_id=OBJECT_ID(N'dbo.PhongKham')
                 AND object_id NOT IN (OBJECT_ID(N'dbo.FK_PhanCong_PhongKham'),OBJECT_ID(N'dbo.FK_PhieuKham_Phong')))
        THROW 51974,N'Có bảng ngoài schema chuẩn đang tham chiếu phòng khám. Cần kiểm tra trước khi đổi mã.',1;

    -- Giữ mã hợp lệ. Các biến thể như PK01 ưu tiên giữ số 1 nếu còn trống.
    INSERT @Ma(maCu,maMoi)
    SELECT maPhong,maPhong FROM dbo.PhongKham
    WHERE DATALENGTH(maPhong)=5 AND maPhong COLLATE Latin1_General_100_BIN2 LIKE 'PK[0-9][0-9][0-9]'
      AND maPhong<>'PK000';

    ;WITH UngVien AS (
        SELECT p.maPhong,t.so,
               ROW_NUMBER() OVER (PARTITION BY t.so ORDER BY DATALENGTH(p.maPhong),p.maPhong) AS uuTien
        FROM dbo.PhongKham p CROSS APPLY (VALUES(TRY_CONVERT(INT,SUBSTRING(p.maPhong,3,18)))) t(so)
        WHERE LEFT(p.maPhong,2)='PK' AND t.so BETWEEN 1 AND 999
          AND NOT EXISTS (SELECT 1 FROM @Ma m WHERE m.maCu=p.maPhong)
    )
    INSERT @Ma(maCu,maMoi)
    SELECT u.maPhong,m.maMoi FROM UngVien u
    CROSS APPLY (VALUES('PK'+RIGHT('000'+CONVERT(VARCHAR(3),u.so),3))) m(maMoi)
    WHERE u.uuTien=1 AND NOT EXISTS (SELECT 1 FROM @Ma x WHERE x.maMoi=m.maMoi);

    DECLARE @so INT=1,@cu VARCHAR(20),@moi VARCHAR(20);
    WHILE 1=1
    BEGIN
        SET @cu=NULL;
        SELECT TOP(1) @cu=p.maPhong FROM dbo.PhongKham p
        WHERE NOT EXISTS (SELECT 1 FROM @Ma m WHERE m.maCu=p.maPhong)
        ORDER BY p.maPhong;
        IF @cu IS NULL BREAK;

        SET @moi='PK'+RIGHT('000'+CONVERT(VARCHAR(3),@so),3);
        WHILE EXISTS (SELECT 1 FROM @Ma WHERE maMoi=@moi)
        BEGIN
            SET @so+=1;
            SET @moi='PK'+RIGHT('000'+CONVERT(VARCHAR(3),@so),3);
        END;
        INSERT @Ma VALUES (@cu,@moi);
    END;

    -- Chỉ giữ ánh xạ cần cập nhật. So sánh cả độ dài và chữ hoa/thường.
    DECLARE @Doi TABLE (maCu VARCHAR(20) PRIMARY KEY, maMoi VARCHAR(20) NOT NULL UNIQUE);
    INSERT @Doi
    SELECT maCu,maMoi FROM @Ma
    WHERE DATALENGTH(maCu)<>DATALENGTH(maMoi)
       OR maCu COLLATE Latin1_General_100_BIN2<>maMoi COLLATE Latin1_General_100_BIN2;

    IF OBJECT_ID(N'dbo.CK_PhongKham_Ma',N'C') IS NOT NULL
        ALTER TABLE dbo.PhongKham DROP CONSTRAINT CK_PhongKham_Ma;
    IF EXISTS (SELECT 1 FROM @Doi)
    BEGIN
        ALTER TABLE dbo.PhanCong NOCHECK CONSTRAINT FK_PhanCong_PhongKham;
        ALTER TABLE dbo.PhieuKham NOCHECK CONSTRAINT FK_PhieuKham_Phong;

        UPDATE p SET maPhong=m.maMoi FROM dbo.PhongKham p JOIN @Doi m ON m.maCu=p.maPhong;
        UPDATE c SET maPhong=m.maMoi FROM dbo.PhanCong c JOIN @Doi m ON m.maCu=c.maPhong;
        UPDATE k SET maPhong=m.maMoi FROM dbo.PhieuKham k JOIN @Doi m ON m.maCu=k.maPhong;
    END;
    ALTER TABLE dbo.PhongKham WITH CHECK ADD CONSTRAINT CK_PhongKham_Ma CHECK (
        DATALENGTH(maPhong)=5 AND maPhong COLLATE Latin1_General_100_BIN2 LIKE 'PK[0-9][0-9][0-9]'
        AND maPhong<>'PK000');
    ALTER TABLE dbo.PhanCong WITH CHECK CHECK CONSTRAINT FK_PhanCong_PhongKham;
    ALTER TABLE dbo.PhieuKham WITH CHECK CHECK CONSTRAINT FK_PhieuKham_Phong;

    DECLARE @cao INT=(SELECT ISNULL(MAX(CONVERT(INT,RIGHT(maMoi,3))),0) FROM @Ma);
    DECLARE @keTiep INT=CASE WHEN @cao=999 THEN 999 ELSE @cao+1 END;
    DECLARE @capNhat BIT=0,@sql NVARCHAR(400);
    IF OBJECT_ID(N'dbo.SeqPhongKham',N'SO') IS NULL
    BEGIN
        SET @sql=N'CREATE SEQUENCE dbo.SeqPhongKham AS INT START WITH '+CONVERT(NVARCHAR(3),@keTiep)
            +N' INCREMENT BY 1 MINVALUE 1 MAXVALUE 999 NO CYCLE NO CACHE;';
        EXEC sys.sp_executesql @sql;
        SET @capNhat=1;
    END
    ELSE
    BEGIN
        IF EXISTS (SELECT 1 FROM sys.sequences WHERE object_id=OBJECT_ID(N'dbo.SeqPhongKham')
                   AND (CONVERT(INT,increment)<>1 OR CONVERT(INT,minimum_value)<>1
                        OR CONVERT(INT,maximum_value)<>999 OR is_cycling=1))
            THROW 51975,N'Sequence phòng hiện tại không dùng dải tăng từ 1 đến 999.',1;
        IF EXISTS (SELECT 1 FROM sys.sequences WHERE object_id=OBJECT_ID(N'dbo.SeqPhongKham')
                   AND is_exhausted=0 AND CONVERT(INT,current_value)<=@cao)
        BEGIN
            SET @sql=N'ALTER SEQUENCE dbo.SeqPhongKham RESTART WITH '+CONVERT(NVARCHAR(3),@keTiep)+N';';
            EXEC sys.sp_executesql @sql;
            SET @capNhat=1;
        END;
    END;
    -- Dùng hết giá trị cuối nếu PK999 đã tồn tại, để lần cấp mới không đụng mã cũ.
    IF @cao=999 AND @capNhat=1
        EXEC sys.sp_executesql N'DECLARE @giaTri INT; SET @giaTri=NEXT VALUE FOR dbo.SeqPhongKham;';

    DECLARE @macDinh SYSNAME;
    SELECT @macDinh=d.name FROM sys.default_constraints d JOIN sys.columns c
        ON c.object_id=d.parent_object_id AND c.column_id=d.parent_column_id
    WHERE d.parent_object_id=OBJECT_ID(N'dbo.PhongKham') AND c.name=N'maPhong';
    IF @macDinh IS NOT NULL
    BEGIN
        SET @sql=N'ALTER TABLE dbo.PhongKham DROP CONSTRAINT '+QUOTENAME(@macDinh)+N';';
        EXEC sys.sp_executesql @sql;
    END;
    EXEC sys.sp_executesql N'ALTER TABLE dbo.PhongKham ADD CONSTRAINT DF_PhongKham_Ma
        DEFAULT (''PK''+RIGHT(''000''+CONVERT(VARCHAR(3),NEXT VALUE FOR dbo.SeqPhongKham),3)) FOR maPhong;';
    COMMIT;

    SELECT d.maCu,d.maMoi,p.tenPhong FROM @Doi d JOIN dbo.PhongKham p ON p.maPhong=d.maMoi ORDER BY d.maMoi;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK;
    THROW;
END CATCH;
