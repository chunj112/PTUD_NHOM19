/* Trong SSMS, chọn đúng DB của ứng dụng trước khi Execute. Chạy sau script 17. */
SET XACT_ABORT ON;
IF COL_LENGTH('dbo.DichVu','theoDoiTrongPhacDo') IS NULL
BEGIN
    DECLARE @loi nvarchar(2048) = N'Database hiện tại [' + DB_NAME()
        + N'] thiếu dbo.DichVu.theoDoiTrongPhacDo. Chọn đúng database của DentaFlow hoặc chạy 17_DICH_VU_THEO_DOI_TRONG_PHAC_DO.sql trước.';
    THROW 51018,@loi,1;
END;
BEGIN TRY
    BEGIN TRANSACTION;
    IF COL_LENGTH('dbo.KeHoachDieuTri','thuTheoDichVu') IS NULL
        ALTER TABLE dbo.KeHoachDieuTri ADD thuTheoDichVu bit NOT NULL
            CONSTRAINT DF_KeHoach_ThuTheoDichVu DEFAULT(0);
    IF COL_LENGTH('dbo.DichVu','motLanCoDinh') IS NULL
    BEGIN
        ALTER TABLE dbo.DichVu ADD motLanCoDinh bit NOT NULL CONSTRAINT DF_DichVu_MotLan DEFAULT(0);
        EXEC(N'UPDATE dbo.DichVu SET motLanCoDinh=1,donViTinh=N''Lần'',phamViRang=''KHONG'',giaTheoNhomRang=0 WHERE maDV=''DV002''');
        EXEC(N'ALTER TABLE dbo.DichVu ADD CONSTRAINT CK_DichVu_MotLan
               CHECK(motLanCoDinh=0 OR (donViTinh=N''Lần'' AND phamViRang=''KHONG'' AND giaTheoNhomRang=0))');
    END;

    IF OBJECT_ID('dbo.DonViDieuTri','U') IS NULL
    BEGIN
        CREATE TABLE dbo.DonViDieuTri(
            maDonVi varchar(40) NOT NULL PRIMARY KEY,
            maDot varchar(40) NOT NULL,
            maDV varchar(20) NOT NULL,
            rang int NOT NULL,
            ten nvarchar(150) NOT NULL,
            phamVi nvarchar(150) NULL,
            soTien decimal(19,2) NOT NULL CHECK(soTien>=0),
            maBuoiDuKien varchar(40) NULL REFERENCES dbo.BuoiDieuTri(maBuoi),
            maPhieuHoanThanh varchar(20) NULL REFERENCES dbo.PhieuKham(maPhieuKham),
            CONSTRAINT FK_DonVi_DongBaoGia FOREIGN KEY(maDot,maDV) REFERENCES dbo.DotDieuTriDichVu(maDot,maDV),
            CONSTRAINT UQ_DonVi_Dot_DV_Rang UNIQUE(maDot,maDV,rang),
            CONSTRAINT CK_DonVi_Rang CHECK(rang=0 OR (rang/10 BETWEEN 1 AND 4 AND rang%10 BETWEEN 1 AND 8))
        );
        CREATE INDEX IX_DonVi_Phieu ON dbo.DonViDieuTri(maPhieuHoanThanh);

        CREATE TABLE dbo.BuoiDieuTriDonVi(
            maBuoi varchar(40) NOT NULL REFERENCES dbo.BuoiDieuTri(maBuoi),
            maDonVi varchar(40) NOT NULL REFERENCES dbo.DonViDieuTri(maDonVi),
            PRIMARY KEY(maBuoi,maDonVi)
        );

        CREATE TABLE dbo.BuoiDieuTriPhamVi(
            maBuoi varchar(40) NOT NULL,
            maDV varchar(20) NOT NULL,
            rang int NOT NULL,
            duKienHoanThanh bit NOT NULL,
            CONSTRAINT FK_BuoiPhamVi_DichVu FOREIGN KEY(maBuoi,maDV) REFERENCES dbo.BuoiDieuTriDichVu(maBuoi,maDV) ON DELETE CASCADE,
            PRIMARY KEY(maBuoi,maDV,rang),
            CONSTRAINT CK_BuoiPhamVi_Rang CHECK(rang=0 OR (rang/10 BETWEEN 1 AND 4 AND rang%10 BETWEEN 1 AND 8))
        );

        CREATE TABLE dbo.KetQuaDonViDieuTri(
            maDonVi varchar(40) NOT NULL REFERENCES dbo.DonViDieuTri(maDonVi),
            maPhieuKham varchar(20) NOT NULL REFERENCES dbo.PhieuKham(maPhieuKham),
            ketQua varchar(20) NOT NULL CHECK(ketQua IN ('CHUA_LAM','DANG_LAM','HOAN_THANH','THEO_DOI')),
            PRIMARY KEY(maDonVi,maPhieuKham)
        );

        CREATE TABLE dbo.DieuChinhPhacDo(
            maDieuChinh varchar(40) NOT NULL PRIMARY KEY,
            maKHDT varchar(40) NOT NULL REFERENCES dbo.KeHoachDieuTri(maKHDT),
            maNhaSi varchar(20) NOT NULL REFERENCES dbo.NhanVien(maNV),
            luc datetime2 NOT NULL,
            giaTruoc decimal(19,2) NOT NULL,
            giaSau decimal(19,2) NOT NULL,
            noiDung nvarchar(500) NOT NULL
        );
    END;
    IF COL_LENGTH('dbo.KhoanThuKeHoach','maDonVi') IS NULL
    BEGIN
        ALTER TABLE dbo.KhoanThuKeHoach ADD maDonVi varchar(40) NULL REFERENCES dbo.DonViDieuTri(maDonVi);
        EXEC(N'CREATE UNIQUE INDEX UX_KhoanThu_DonVi ON dbo.KhoanThuKeHoach(maDonVi) WHERE maDonVi IS NOT NULL');
    END;
    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF @@TRANCOUNT>0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
