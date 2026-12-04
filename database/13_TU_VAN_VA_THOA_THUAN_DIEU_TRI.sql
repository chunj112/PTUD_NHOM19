/* V4. Áp dụng sau 12. Dữ liệu cũ giữ quy tắc cũ, phác đồ mới có mã gói và thỏa thuận. */
USE [DENTAFLOW_SWING_DB];
GO
SET XACT_ABORT ON;
IF @@TRANCOUNT<>0 THROW 51830,N'Kết thúc transaction đang mở trước khi nâng cấp.',1;
BEGIN TRY
    BEGIN TRAN;
    IF OBJECT_ID('dbo.DotDieuTriDichVu','U') IS NULL
        OR COL_LENGTH('dbo.KeHoachDieuTri','tongGiaTriThoaThuan') IS NULL
        THROW 51831,N'Cần chạy các script 09–12 trước.',1;

    IF OBJECT_ID('dbo.GoiDieuTri','U') IS NULL
        CREATE TABLE dbo.GoiDieuTri(
            maGoi varchar(40) NOT NULL PRIMARY KEY,
            ten nvarchar(150) NOT NULL CHECK(LEN(LTRIM(RTRIM(ten)))>0),
            gia decimal(19,2) NULL CHECK(gia>0 AND gia=FLOOR(gia)),
            ghiChu nvarchar(1000) NULL,
            dangApDung bit NOT NULL,
            maNVCapNhat varchar(20) NOT NULL REFERENCES dbo.NhanVien(maNV),
            capNhat datetime2(0) NOT NULL
        );
    IF OBJECT_ID('dbo.GoiDieuTriDichVu','U') IS NULL
        CREATE TABLE dbo.GoiDieuTriDichVu(
            maGoi varchar(40) NOT NULL REFERENCES dbo.GoiDieuTri(maGoi),
            maDV varchar(20) NOT NULL REFERENCES dbo.DichVu(maDV),
            CONSTRAINT PK_GoiDieuTriDichVu PRIMARY KEY(maGoi,maDV)
        );
    IF OBJECT_ID('dbo.KeHoachDichVuGoi','U') IS NULL
        CREATE TABLE dbo.KeHoachDichVuGoi(
            maKHDT varchar(40) NOT NULL REFERENCES dbo.KeHoachDieuTri(maKHDT),
            maDV varchar(20) NOT NULL REFERENCES dbo.DichVu(maDV),
            CONSTRAINT PK_KeHoachDichVuGoi PRIMARY KEY(maKHDT,maDV)
        );

    IF COL_LENGTH('dbo.KeHoachDieuTri','maGoiDieuTri') IS NULL
    BEGIN
        ALTER TABLE dbo.KeHoachDieuTri ADD
            maGoiDieuTri varchar(40) NULL CONSTRAINT FK_KH_GoiDieuTri REFERENCES dbo.GoiDieuTri(maGoi),
            phamViDieuTri nvarchar(160) NULL,
            chanDoanLienQuan nvarchar(2000) NULL,
            benhNhanDongY bit NULL,
            ghiChuThoaThuan nvarchar(2000) NULL,
            maNVTuvan varchar(20) NULL CONSTRAINT FK_KH_NVTuvan REFERENCES dbo.NhanVien(maNV),
            lucTuVan datetime2(0) NULL;
        DECLARE @ck sysname, @sql nvarchar(4000);
        SELECT @ck=cc.name FROM sys.check_constraints cc
        WHERE cc.parent_object_id=OBJECT_ID('dbo.KeHoachDieuTri','U')
          AND cc.definition LIKE '%NHAP%' AND cc.definition LIKE '%DA_HUY%';
        IF @ck IS NOT NULL
        BEGIN
            SET @sql=N'ALTER TABLE dbo.KeHoachDieuTri DROP CONSTRAINT '+QUOTENAME(@ck);
            EXEC sys.sp_executesql @sql;
        END;
        ALTER TABLE dbo.KeHoachDieuTri WITH CHECK ADD CONSTRAINT CK_KH_TrangThaiV4
            CHECK(trangThai IN('NHAP','CHO_XAC_NHAN_CHI_PHI','DANG_THUC_HIEN','TAM_DUNG','HOAN_THANH','DA_HUY'));
        EXEC(N'ALTER TABLE dbo.KeHoachDieuTri WITH CHECK ADD CONSTRAINT CK_KH_ThoaThuanV4 CHECK(
            maGoiDieuTri IS NULL OR trangThai NOT IN (''DANG_THUC_HIEN'',''TAM_DUNG'',''HOAN_THANH'')
            OR (benhNhanDongY IS NOT NULL AND benhNhanDongY=1 AND tongGiaTriThoaThuan IS NOT NULL
                AND maNVChotGia IS NOT NULL AND lucChotGia IS NOT NULL))');
        CREATE INDEX IX_KH_ChoTuVan ON dbo.KeHoachDieuTri(trangThai,ngayLap);
    END;
    IF COL_LENGTH('dbo.DotDieuTri','soBuoiDuKien') IS NULL
        ALTER TABLE dbo.DotDieuTri ADD
            phamViDieuTri nvarchar(160) NULL,
            soBuoiDuKien smallint NOT NULL CONSTRAINT DF_Dot_SoBuoiV4 DEFAULT(1)
                CONSTRAINT CK_Dot_SoBuoiV4 CHECK(soBuoiDuKien BETWEEN 1 AND 30),
            soTienDeXuat decimal(19,2) NULL CONSTRAINT CK_Dot_TienDeXuatV4
                CHECK(soTienDeXuat>0 AND soTienDeXuat=FLOOR(soTienDeXuat));
    COMMIT;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK;
    THROW;
END CATCH;
