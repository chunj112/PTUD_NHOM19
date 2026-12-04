/* Chạy thủ công sau script 13. Phác đồ cũ mặc định giữ cách tính đã lưu. */
USE [DENTAFLOW_SWING_DB];
GO
SET XACT_ABORT ON;
IF @@TRANCOUNT<>0 THROW 51840,N'Kết thúc transaction đang mở trước khi nâng cấp.',1;
BEGIN TRY
    BEGIN TRAN;
    IF COL_LENGTH('dbo.KeHoachDieuTri','maGoiDieuTri') IS NULL
       OR OBJECT_ID('dbo.DotDieuTriDichVu','U') IS NULL
        THROW 51841,N'Cần chạy các script 09–13 trước.',1;

    IF COL_LENGTH('dbo.KeHoachDieuTri','tinhTheoDonVi') IS NULL
        ALTER TABLE dbo.KeHoachDieuTri ADD tinhTheoDonVi bit NOT NULL
            CONSTRAINT DF_KH_TinhTheoDonVi DEFAULT(0);
    IF COL_LENGTH('dbo.DotDieuTri','choXacNhanPhatSinh') IS NULL
        ALTER TABLE dbo.DotDieuTri ADD
            choXacNhanPhatSinh bit NOT NULL CONSTRAINT DF_Dot_ChoXacNhanPhatSinh DEFAULT(0),
            maNVXacNhanBaoGia varchar(20) NULL CONSTRAINT FK_Dot_NVXacNhanBaoGia REFERENCES dbo.NhanVien(maNV),
            lucXacNhanBaoGia datetime2 NULL,
            ghiChuXacNhanBaoGia nvarchar(2000) NULL;
    IF COL_LENGTH('dbo.DotDieuTriDichVu','donGiaBaoGia') IS NULL
        ALTER TABLE dbo.DotDieuTriDichVu ADD
            tenBaoGia nvarchar(200) NULL,
            donViBaoGia nvarchar(30) NULL,
            donGiaBaoGia decimal(19,2) NULL CONSTRAINT CK_DTDV_DonGiaBaoGia CHECK(donGiaBaoGia>0 AND donGiaBaoGia=FLOOR(donGiaBaoGia)),
            soLuongBaoGia int NULL CONSTRAINT CK_DTDV_SoLuongBaoGia CHECK(soLuongBaoGia BETWEEN 1 AND 32),
            phamViBaoGia varchar(14) NULL CONSTRAINT CK_DTDV_PhamViBaoGia CHECK(phamViBaoGia IN ('RANG','HAM','HAM_TUY_CHON','KHONG')),
            rangBaoGia varchar(100) NULL,
            hamBaoGia nvarchar(20) NULL CONSTRAINT CK_DTDV_HamBaoGia CHECK(hamBaoGia IN (N'Hàm trên',N'Hàm dưới',N'Hai hàm'));
    IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.DotDieuTri') AND name='UX_Dot_PhatSinhCho')
        EXEC(N'CREATE UNIQUE INDEX UX_Dot_PhatSinhCho ON dbo.DotDieuTri(maKHDT) WHERE choXacNhanPhatSinh=1');
    IF NOT EXISTS(SELECT 1 FROM sys.check_constraints WHERE parent_object_id=OBJECT_ID('dbo.KeHoachDieuTri') AND name='CK_KH_BaoGiaTheoDonVi')
        EXEC(N'ALTER TABLE dbo.KeHoachDieuTri WITH CHECK ADD CONSTRAINT CK_KH_BaoGiaTheoDonVi CHECK(
            tinhTheoDonVi=0 OR (maGoiDieuTri IS NULL AND (trangThai NOT IN (''DANG_THUC_HIEN'',''TAM_DUNG'',''HOAN_THANH'')
                OR (benhNhanDongY IS NOT NULL AND benhNhanDongY=1 AND tongGiaTriThoaThuan IS NOT NULL
                    AND maNVChotGia IS NOT NULL AND lucChotGia IS NOT NULL))))');
    IF NOT EXISTS(SELECT 1 FROM sys.check_constraints WHERE parent_object_id=OBJECT_ID('dbo.DotDieuTri') AND name='CK_Dot_BaoGiaCho')
        EXEC(N'ALTER TABLE dbo.DotDieuTri WITH CHECK ADD CONSTRAINT CK_Dot_BaoGiaCho CHECK(
            choXacNhanPhatSinh=0 OR (trangThai=''CHUA_LEN_LICH'' AND maNVXacNhanBaoGia IS NULL AND lucXacNhanBaoGia IS NULL))');
    IF NOT EXISTS(SELECT 1 FROM sys.check_constraints WHERE parent_object_id=OBJECT_ID('dbo.DotDieuTriDichVu') AND name='CK_DTDV_BaoGiaDayDu')
        EXEC(N'ALTER TABLE dbo.DotDieuTriDichVu WITH CHECK ADD CONSTRAINT CK_DTDV_BaoGiaDayDu CHECK(
            (donGiaBaoGia IS NULL AND tenBaoGia IS NULL AND donViBaoGia IS NULL AND soLuongBaoGia IS NULL AND phamViBaoGia IS NULL
                AND rangBaoGia IS NULL AND hamBaoGia IS NULL)
            OR (donGiaBaoGia IS NOT NULL AND tenBaoGia IS NOT NULL AND donViBaoGia IS NOT NULL
                AND soLuongBaoGia IS NOT NULL AND phamViBaoGia IS NOT NULL))');
    COMMIT;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK;
    THROW;
END CATCH;
