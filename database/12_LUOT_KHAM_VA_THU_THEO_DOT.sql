/* Thực hiện thủ công sau 07–11 trên bản sao thử nghiệm. Không xóa dữ liệu nghiệp vụ. */
USE [DENTAFLOW_SWING_DB];
GO
SET XACT_ABORT ON;
IF @@TRANCOUNT <> 0 THROW 51820,N'Kết thúc transaction đang mở trước khi chạy 12.',1;
BEGIN TRY
    BEGIN TRAN;
    IF OBJECT_ID('dbo.DeXuatTaiKham','U') IS NULL OR OBJECT_ID('dbo.KhoanThuKeHoach','U') IS NULL
       OR OBJECT_ID('dbo.TinhTrangRang','U') IS NULL OR COL_LENGTH('dbo.ChiTietPhieuKham','daThucHien') IS NULL
        THROW 51821,N'Chạy đầy đủ script 07–11 trước.',1;

    IF COL_LENGTH('dbo.PhieuKham','chanDoanNhapTay') IS NULL
        ALTER TABLE dbo.PhieuKham ADD chanDoanNhapTay nvarchar(2000) NULL,
            phienBanNhap int NOT NULL CONSTRAINT DF_PK_PhienBanNhap DEFAULT (0);
    IF COL_LENGTH('dbo.DotDieuTri','lucHoanThanh') IS NULL
        ALTER TABLE dbo.DotDieuTri ADD lucHoanThanh datetime2(0) NULL,
            maNVHoanThanh varchar(20) NULL REFERENCES dbo.NhanVien(maNV);
    IF OBJECT_ID('dbo.DotDieuTriPhieuKham','U') IS NULL
    BEGIN
        CREATE TABLE dbo.DotDieuTriPhieuKham(
            maDot varchar(40) NOT NULL REFERENCES dbo.DotDieuTri(maDot),
            maPhieuKham varchar(20) NOT NULL REFERENCES dbo.PhieuKham(maPhieuKham),
            CONSTRAINT PK_DotDieuTriPhieuKham PRIMARY KEY(maDot,maPhieuKham),
            CONSTRAINT UQ_DotDieuTriPhieuKham_Phieu UNIQUE(maPhieuKham)
        );
        IF EXISTS(SELECT 1 FROM dbo.DotDieuTri d JOIN dbo.KeHoachDieuTri k ON k.maKHDT=d.maKHDT
                  JOIN dbo.PhieuKham p ON p.maPhieuKham=d.maPhieuKhamThucHien WHERE p.maBN<>k.maBN)
            THROW 51822,N'Có đợt liên kết phiếu của bệnh nhân khác. Cần kiểm tra dữ liệu trước.',1;
        INSERT dbo.DotDieuTriPhieuKham(maDot,maPhieuKham)
        SELECT maDot,maPhieuKhamThucHien FROM dbo.DotDieuTri WHERE maPhieuKhamThucHien IS NOT NULL;
    END;
    IF OBJECT_ID('dbo.DotDieuTriDichVu','U') IS NULL
    BEGIN
        CREATE TABLE dbo.DotDieuTriDichVu(
            maDot varchar(40) NOT NULL REFERENCES dbo.DotDieuTri(maDot),
            maDV varchar(20) NOT NULL REFERENCES dbo.DichVu(maDV),
            thuTu int NOT NULL CHECK(thuTu>0),
            CONSTRAINT PK_DotDieuTriDichVu PRIMARY KEY(maDot,maDV),
            CONSTRAINT UQ_DotDieuTriDichVu_ThuTu UNIQUE(maDot,thuTu)
        );
        INSERT dbo.DotDieuTriDichVu(maDot,maDV,thuTu)
        SELECT maDot,maDV,1 FROM dbo.DotDieuTri WHERE maDV IS NOT NULL;
    END;
    IF COL_LENGTH('dbo.ChiTietPhieuKham','maDotBaoGom') IS NULL
    BEGIN
        ALTER TABLE dbo.ChiTietPhieuKham ADD maDotBaoGom varchar(40) NULL;
        EXEC(N'ALTER TABLE dbo.ChiTietPhieuKham ADD CONSTRAINT FK_CTPK_LuotTrongDot
            FOREIGN KEY(maDotBaoGom,maPhieuKham) REFERENCES dbo.DotDieuTriPhieuKham(maDot,maPhieuKham)');
        EXEC(N'UPDATE ct SET maDotBaoGom=d.maDot FROM dbo.ChiTietPhieuKham ct
              JOIN dbo.DotDieuTriPhieuKham x ON x.maPhieuKham=ct.maPhieuKham
              JOIN dbo.DotDieuTri d ON d.maDot=x.maDot AND d.maKHDT=ct.maKHDTBaoGom');
    END;
    IF COL_LENGTH('dbo.DichVu','phamViRang') IS NULL
    BEGIN
        ALTER TABLE dbo.DichVu ADD phamViRang varchar(14) NOT NULL
            CONSTRAINT DF_DV_PhamViRang DEFAULT ('KHONG')
            CONSTRAINT CK_DV_PhamViRang CHECK(phamViRang IN ('KHONG','RANG','HAM','HAM_TUY_CHON'));
        EXEC(N'UPDATE dbo.DichVu SET phamViRang=CASE
          WHEN tenDV COLLATE Vietnamese_100_CI_AI LIKE N''%trám răng%''
            OR tenDV COLLATE Vietnamese_100_CI_AI LIKE N''%nhổ răng%''
            OR tenDV COLLATE Vietnamese_100_CI_AI LIKE N''%điều trị tủy%'' THEN ''RANG''
          WHEN tenDV COLLATE Vietnamese_100_CI_AI LIKE N''%chỉnh nha%''
            OR tenDV COLLATE Vietnamese_100_CI_AI LIKE N''%niềng răng%'' THEN ''HAM''
          WHEN tenDV COLLATE Vietnamese_100_CI_AI LIKE N''%lấy cao răng%'' THEN ''HAM_TUY_CHON''
          ELSE ''KHONG'' END');
    END;
    IF COL_LENGTH('dbo.ChiTietPhieuKham','phamViHam') IS NULL
        ALTER TABLE dbo.ChiTietPhieuKham ADD phamViHam nvarchar(20) NULL
            CONSTRAINT CK_CTPK_PhamViHam CHECK(phamViHam IN (N'Hàm trên',N'Hàm dưới',N'Hai hàm'));
    IF NOT EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.DeXuatTaiKham') AND name='UX_DX_Dot_Cho')
    BEGIN
        IF EXISTS(SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID('dbo.DeXuatTaiKham') AND name='UX_DX_Dot')
            DROP INDEX UX_DX_Dot ON dbo.DeXuatTaiKham;
        CREATE UNIQUE INDEX UX_DX_Dot_Cho ON dbo.DeXuatTaiKham(maDotDieuTri)
            WHERE maDotDieuTri IS NOT NULL AND trangThai='CHO_DAT_LICH';
    END;
    -- Bảo toàn các ghi nhận cũ khi mở rộng danh mục tình trạng của sơ đồ.
    DECLARE @ck sysname;
    SELECT @ck=ck.name FROM sys.check_constraints ck
    JOIN sys.columns col ON col.object_id=ck.parent_object_id AND col.column_id=ck.parent_column_id
    WHERE ck.parent_object_id=OBJECT_ID('dbo.TinhTrangRang') AND col.name='tinhTrang'
        AND ck.name<>'CK_TinhTrangRang_TrangThai';
    IF @ck IS NOT NULL
    BEGIN
        DECLARE @lenh nvarchar(4000)=N'ALTER TABLE dbo.TinhTrangRang DROP CONSTRAINT '+QUOTENAME(@ck);
        EXEC sys.sp_executesql @lenh;
    END;
    IF NOT EXISTS(SELECT 1 FROM sys.check_constraints WHERE parent_object_id=OBJECT_ID('dbo.TinhTrangRang') AND name='CK_TinhTrangRang_TrangThai')
        ALTER TABLE dbo.TinhTrangRang WITH CHECK ADD CONSTRAINT CK_TinhTrangRang_TrangThai CHECK(tinhTrang IN
            (N'Bình thường',N'Sâu răng',N'Đã trám',N'Mất răng',N'Cần điều trị tủy',N'Khác',
             N'Răng mẻ',N'Mòn răng',N'Viêm tủy',N'Lung lay'));
    COMMIT;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK;
    THROW;
END CATCH;
GO
-- Rà soát dữ liệu cũ để đối chiếu trước khi thu. Kết quả chỉ đọc.
SELECT k.maKHDT,k.tongGiaTriThoaThuan,COALESCE(SUM(q.soTien),0) AS daPhanBo
FROM dbo.KeHoachDieuTri k LEFT JOIN dbo.KhoanThuKeHoach q ON q.maKHDT=k.maKHDT
WHERE k.tongGiaTriThoaThuan IS NOT NULL GROUP BY k.maKHDT,k.tongGiaTriThoaThuan
HAVING SUM(CASE WHEN q.maDotDieuTri IS NULL THEN 1 ELSE 0 END)>0
    OR COUNT(q.maDotDieuTri)<>COUNT(DISTINCT q.maDotDieuTri)
    OR COALESCE(SUM(q.soTien),0)<>k.tongGiaTriThoaThuan
    OR COUNT(DISTINCT q.maDotDieuTri)<>(SELECT COUNT(*) FROM dbo.DotDieuTri d
        WHERE d.maKHDT=k.maKHDT AND d.trangThai<>'BO_QUA');
