/* Chạy trên database DentaFlow đã áp dụng 01–20. */
SET XACT_ABORT ON;
IF COL_LENGTH('dbo.HoSoBenhAn','tienSuNhaKhoa') IS NULL
   OR COL_LENGTH('dbo.KeHoachDieuTri','thuTheoDichVu') IS NULL
    THROW 52101,N'Chọn đúng database DentaFlow và chạy script 20 trước.',1;
IF @@TRANCOUNT<>0 THROW 52102,N'Kết thúc giao dịch đang mở trước khi chạy script 21.',1;

BEGIN TRY
    BEGIN TRANSACTION;

    IF COL_LENGTH('dbo.DichVu','nhomDichVu') IS NULL
    BEGIN
        ALTER TABLE dbo.DichVu DROP CONSTRAINT CK_DV_PhamViRang;
        ALTER TABLE dbo.DotDieuTriDichVu DROP CONSTRAINT CK_DTDV_PhamViBaoGia;
        ALTER TABLE dbo.DichVu ADD nhomDichVu varchar(20) NOT NULL CONSTRAINT DF_DV_Nhom DEFAULT('KHAC');
        ALTER TABLE dbo.DichVu ADD CONSTRAINT CK_DV_PhamViRang
            CHECK(phamViRang IN ('KHONG','RANG','HAM','HAM_TUY_CHON','HAM_TREN','HAM_DUOI','TOAN_HAM'));
        ALTER TABLE dbo.DotDieuTriDichVu ADD CONSTRAINT CK_DTDV_PhamViBaoGia
            CHECK(phamViBaoGia IN ('KHONG','RANG','HAM','HAM_TUY_CHON','HAM_TREN','HAM_DUOI','TOAN_HAM'));
        EXEC(N'ALTER TABLE dbo.DichVu ADD CONSTRAINT CK_DV_Nhom CHECK (
            nhomDichVu IN (''CHINH_NHA'',''KHAC'') AND
            (nhomDichVu=''KHAC'' AND phamViRang NOT IN (''HAM_TREN'',''HAM_DUOI'',''TOAN_HAM'')
            OR nhomDichVu=''CHINH_NHA'' AND donGia>0 AND giaTheoNhomRang=0 AND theoDoiTrongPhacDo=0 AND motLanCoDinh=0
                AND (phamViRang=''RANG'' AND donViTinh=N''Răng''
                  OR phamViRang IN (''HAM_TREN'',''HAM_DUOI'',''TOAN_HAM'') AND donViTinh=N''Gói'')))');
    END;

    IF COL_LENGTH('dbo.KeHoachDieuTri','thuTheoHoaDonTong') IS NULL
        ALTER TABLE dbo.KeHoachDieuTri ADD thuTheoHoaDonTong bit NOT NULL CONSTRAINT DF_KH_HoaDonTong DEFAULT(0);

    IF COL_LENGTH('dbo.HoaDon','loaiHoaDon') IS NULL
    BEGIN
        ALTER TABLE dbo.HoaDon DROP CONSTRAINT UQ_HoaDon_PhieuKham, CK_HoaDon_TrangThai, FK_HoaDon_Phieu_BenhNhan;
        ALTER TABLE dbo.HoaDon ALTER COLUMN maPhieuKham varchar(20) NULL;
        ALTER TABLE dbo.HoaDon ADD CONSTRAINT FK_HoaDon_Phieu_BenhNhan FOREIGN KEY(maPhieuKham,maBN)
            REFERENCES dbo.PhieuKham(maPhieuKham,maBN);
        ALTER TABLE dbo.HoaDon ADD maKHDT varchar(40) NULL,
            loaiHoaDon varchar(16) NOT NULL CONSTRAINT DF_HD_Loai DEFAULT('PHIEU_KHAM');
        EXEC(N'ALTER TABLE dbo.HoaDon ADD CONSTRAINT FK_HD_PhacDo_BenhNhan FOREIGN KEY(maKHDT,maBN)
                REFERENCES dbo.KeHoachDieuTri(maKHDT,maBN),
            CONSTRAINT UQ_HD_Ma_Loai UNIQUE(maHD,loaiHoaDon),
            CONSTRAINT CK_HD_Nguon CHECK (
                (loaiHoaDon=''PHIEU_KHAM'' AND maPhieuKham IS NOT NULL AND maKHDT IS NULL)
                OR (loaiHoaDon=''PHAC_DO'' AND maPhieuKham IS NULL AND maKHDT IS NOT NULL)),
            CONSTRAINT CK_HoaDon_TrangThai CHECK (trangThai IN (''CHUA_THANH_TOAN'',''DA_THANH_TOAN'')
                OR loaiHoaDon=''PHAC_DO'' AND trangThai=''THANH_TOAN_MOT_PHAN'')');
        EXEC(N'CREATE UNIQUE INDEX UX_HD_PhieuKham ON dbo.HoaDon(maPhieuKham) WHERE maPhieuKham IS NOT NULL;
               CREATE UNIQUE INDEX UX_HD_PhacDo ON dbo.HoaDon(maKHDT) WHERE maKHDT IS NOT NULL;');
    END;

    IF COL_LENGTH('dbo.ThanhToan','maYeuCau') IS NULL
    BEGIN
        ALTER TABLE dbo.ThanhToan ADD loaiHoaDon varchar(16) NOT NULL CONSTRAINT DF_TT_Loai DEFAULT('PHIEU_KHAM'),
            maYeuCau varchar(36) NULL, maNVXacNhan varchar(20) NULL REFERENCES dbo.NhanVien(maNV),
            ghiChu nvarchar(1000) NULL;
        EXEC(N'ALTER TABLE dbo.ThanhToan ADD CONSTRAINT FK_TT_LoaiHoaDon FOREIGN KEY(maHD,loaiHoaDon)
                REFERENCES dbo.HoaDon(maHD,loaiHoaDon),
            CONSTRAINT CK_TT_GiaoDichMoi CHECK (
                (maYeuCau IS NULL AND loaiHoaDon=''PHIEU_KHAM'')
                OR (maYeuCau IS NOT NULL AND soTien>0 AND maNVXacNhan IS NOT NULL AND trangThaiThanhToan=''DA_THANH_TOAN''))');
        DROP INDEX UX_ThanhToan_HoaDon_DaTra ON dbo.ThanhToan;
        EXEC(N'CREATE UNIQUE INDEX UX_ThanhToan_HoaDon_DaTra ON dbo.ThanhToan(maHD)
                WHERE trangThaiThanhToan=''DA_THANH_TOAN'' AND loaiHoaDon=''PHIEU_KHAM'';
               CREATE UNIQUE INDEX UX_TT_YeuCau ON dbo.ThanhToan(maYeuCau) WHERE maYeuCau IS NOT NULL;
               CREATE INDEX IX_TT_HoaDon ON dbo.ThanhToan(maHD,trangThaiThanhToan) INCLUDE(soTien);');
    END;

    IF OBJECT_ID('dbo.DieuChinhHoaDon','U') IS NULL
        CREATE TABLE dbo.DieuChinhHoaDon(
            maDieuChinh varchar(40) NOT NULL PRIMARY KEY,
            maHD varchar(20) NOT NULL REFERENCES dbo.HoaDon(maHD),
            giaTruoc decimal(19,2) NOT NULL CHECK(giaTruoc>0),
            giaSau decimal(19,2) NOT NULL CHECK(giaSau>0),
            lyDo nvarchar(1000) NOT NULL CHECK(LEN(LTRIM(RTRIM(lyDo)))>0),
            maNV varchar(20) NOT NULL REFERENCES dbo.NhanVien(maNV),
            luc datetime2 NOT NULL
        );

    IF COL_LENGTH('dbo.ChiTietHoaDon','maDonViNguon') IS NULL
    BEGIN
        ALTER TABLE dbo.ChiTietHoaDon DROP CONSTRAINT UQ_CTHD_ChiTietPhieu, FK_CTHD_ChiTietPhieu;
        ALTER TABLE dbo.ChiTietHoaDon ALTER COLUMN maCTPK varchar(20) NULL;
        ALTER TABLE dbo.ChiTietHoaDon ADD CONSTRAINT FK_CTHD_ChiTietPhieu FOREIGN KEY(maCTPK)
            REFERENCES dbo.ChiTietPhieuKham(maCTPK);
        ALTER TABLE dbo.ChiTietHoaDon ADD maDonViNguon varchar(40) NULL, phamVi nvarchar(150) NULL,
            loaiHoaDon varchar(16) NOT NULL CONSTRAINT DF_CTHD_Loai DEFAULT('PHIEU_KHAM'),
            maDieuChinhThem varchar(40) NULL REFERENCES dbo.DieuChinhHoaDon(maDieuChinh),
            maDieuChinhBo varchar(40) NULL REFERENCES dbo.DieuChinhHoaDon(maDieuChinh);
        /* Định danh nguồn vẫn còn trên chứng từ ngay cả khi dòng phác đồ chưa làm được gỡ bỏ hợp lệ. */
        EXEC(N'ALTER TABLE dbo.ChiTietHoaDon ADD CONSTRAINT FK_CTHD_LoaiHoaDon FOREIGN KEY(maHD,loaiHoaDon)
                REFERENCES dbo.HoaDon(maHD,loaiHoaDon),
            CONSTRAINT CK_CTHD_Nguon CHECK (
            (loaiHoaDon=''PHIEU_KHAM'' AND maCTPK IS NOT NULL AND maDonViNguon IS NULL
                AND maDieuChinhThem IS NULL AND maDieuChinhBo IS NULL)
            OR (loaiHoaDon=''PHAC_DO'' AND maCTPK IS NULL AND maDonViNguon IS NOT NULL AND donGiaApDung>0 AND soLuong=1));
            CREATE UNIQUE INDEX UX_CTHD_Phieu ON dbo.ChiTietHoaDon(maCTPK) WHERE maCTPK IS NOT NULL;
            CREATE UNIQUE INDEX UX_CTHD_DonVi ON dbo.ChiTietHoaDon(maDonViNguon)
                WHERE maDonViNguon IS NOT NULL AND maDieuChinhBo IS NULL;');
    END;

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
