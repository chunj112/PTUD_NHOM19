/* 03 | KHÁM BỆNH, PHÁC ĐỒ VÀ TÁI KHÁM
   Chạy sau file 02 trong thư mục tao_moi bằng SSMS.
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

IF DB_NAME() <> N'DENTAFLOW_SWING_DB' OR @@TRANCOUNT <> 0
    THROW 52030, N'Chọn đúng database tạo mới và kết thúc transaction đang mở.', 1;
IF OBJECT_ID(N'dbo.LichHenDichVu', N'U') IS NULL
   OR COL_LENGTH(N'dbo.LichHen', N'maBuoiDieuTri') IS NULL
    THROW 52031, N'Thiếu cấu trúc từ file 02. Chạy lần lượt theo số thứ tự.', 1;

BEGIN TRY
    BEGIN TRANSACTION;

    -- 03.1. Phiếu khám và ghi nhận sơ đồ răng
    CREATE TABLE dbo.PhieuKham (
        maPhieuKham VARCHAR(20) NOT NULL,
        maBN VARCHAR(20) NOT NULL,
        maLH VARCHAR(30) NULL, -- Tiếp nhận không hẹn không tạo lịch hẹn giả.
        maNhaSi VARCHAR(20) NOT NULL,
        maPhong VARCHAR(20) NOT NULL,
        maPC VARCHAR(40) NULL, -- Code mới bắt buộc truyền ca; NULL dành cho dữ liệu nâng cấp chưa xác minh.
        thoiDiemBatDau DATETIME2(0) NULL,
        thoiDiemHoanTat DATETIME2(0) NULL,
        thoiDiemTiepNhan DATETIME2(0) NOT NULL CONSTRAINT DF_PhieuKham_TiepNhan DEFAULT (DATEADD(HOUR,7,SYSUTCDATETIME())),
        tinhTrangLamSan NVARCHAR(2000) NULL,
        chanDoan NVARCHAR(2000) NULL,
        ngayKham DATE NOT NULL,
        lyDo NVARCHAR(1000) NOT NULL,
        ghiChu NVARCHAR(2000) NULL,
        trangThaiKham VARCHAR(20) NOT NULL CONSTRAINT DF_PhieuKham_TrangThai DEFAULT ('CHO_KHAM'),
        soThuTu INT NOT NULL,
        ngayCapSo DATE NOT NULL,
        chanDoanNhapTay NVARCHAR(2000) NULL,
        phienBanNhap INT NOT NULL CONSTRAINT DF_PK_PhienBanNhap DEFAULT (0),
        CONSTRAINT PK_PhieuKham PRIMARY KEY (maPhieuKham),
        CONSTRAINT FK_PhieuKham_HoSo FOREIGN KEY (maBN) REFERENCES dbo.HoSoBenhAn(maBN),
        CONSTRAINT FK_PhieuKham_LichHen FOREIGN KEY (maLH) REFERENCES dbo.LichHen(maLH),
        CONSTRAINT FK_PhieuKham_PhanCong FOREIGN KEY (maPC) REFERENCES dbo.PhanCong(maPC),
        CONSTRAINT CK_PhieuKham_MocKham CHECK (
            (thoiDiemBatDau IS NULL OR thoiDiemBatDau >= thoiDiemTiepNhan)
            AND (thoiDiemHoanTat IS NULL OR (thoiDiemHoanTat >= thoiDiemTiepNhan
                AND (thoiDiemBatDau IS NULL OR thoiDiemHoanTat >= thoiDiemBatDau)))),
        CONSTRAINT FK_PhieuKham_NhaSi FOREIGN KEY (maNhaSi) REFERENCES dbo.NhanVien(maNV),
        CONSTRAINT FK_PhieuKham_Phong FOREIGN KEY (maPhong) REFERENCES dbo.PhongKham(maPhong),
        CONSTRAINT CK_PhieuKham_PhongDieuTri CHECK (maPhong <> 'P001'),
        CONSTRAINT CK_PhieuKham_LyDo CHECK (LEN(LTRIM(RTRIM(lyDo))) > 0),
        CONSTRAINT CK_PhieuKham_TrangThai CHECK (trangThaiKham IN ('CHO_KHAM','DANG_KHAM','DA_KHAM')),
        CONSTRAINT CK_PhieuKham_STT CHECK (soThuTu > 0),
        CONSTRAINT CK_PhieuKham_Ngay CHECK (
            ngayCapSo = CONVERT(DATE,thoiDiemTiepNhan) AND ngayKham = ngayCapSo),
        CONSTRAINT UQ_PhieuKham_STT_Ngay UNIQUE (ngayCapSo,soThuTu),
        CONSTRAINT UQ_PhieuKham_Ma_BenhNhan UNIQUE (maPhieuKham,maBN)
    );
    CREATE UNIQUE INDEX UX_PhieuKham_LichHen ON dbo.PhieuKham(maLH) WHERE maLH IS NOT NULL;
    CREATE UNIQUE INDEX UX_PhieuKham_MotDangKham ON dbo.PhieuKham(maNhaSi) WHERE trangThaiKham = 'DANG_KHAM';
    CREATE INDEX IX_PhieuKham_NhaSi_Ngay ON dbo.PhieuKham(maNhaSi, ngayKham, trangThaiKham, soThuTu);
    CREATE INDEX IX_PhieuKham_Phong_Ngay ON dbo.PhieuKham(maPhong, ngayKham, trangThaiKham);
    CREATE INDEX IX_PhieuKham_BenhNhan ON dbo.PhieuKham(maBN, ngayKham);

    CREATE TABLE dbo.TinhTrangRang (
        maPhieuKham VARCHAR(20) NOT NULL REFERENCES dbo.PhieuKham(maPhieuKham),
        soRangFDI INT NOT NULL CHECK (soRangFDI / 10 BETWEEN 1 AND 4 AND soRangFDI % 10 BETWEEN 1 AND 8),
        matRang NVARCHAR(100) NULL,
        tinhTrang NVARCHAR(40) NOT NULL,
        giaiDoan NVARCHAR(30) NOT NULL CHECK (giaiDoan IN (N'Ghi nhận', N'Dự kiến điều trị', N'Đã điều trị')),
        ghiChu NVARCHAR(2000) NULL,
        thoiDiemGhiNhan DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        maNV VARCHAR(20) NOT NULL REFERENCES dbo.NhanVien(maNV),
        CONSTRAINT PK_TinhTrangRang PRIMARY KEY (maPhieuKham, soRangFDI),
        CONSTRAINT CK_TinhTrangRang_TrangThai CHECK (tinhTrang IN (
            N'Bình thường', N'Sâu răng', N'Đã trám', N'Mất răng', N'Cần điều trị tủy', N'Khác',
            N'Răng mẻ', N'Mòn răng', N'Viêm tủy', N'Lung lay'))
    );

    -- 03.2. Gói điều trị, phác đồ và thỏa thuận chi phí
    CREATE TABLE dbo.GoiDieuTri (
        maGoi VARCHAR(40) NOT NULL PRIMARY KEY,
        ten NVARCHAR(150) NOT NULL CHECK (LEN(LTRIM(RTRIM(ten))) > 0),
        gia DECIMAL(19,2) NULL CHECK (gia > 0 AND gia = FLOOR(gia)),
        ghiChu NVARCHAR(1000) NULL,
        dangApDung BIT NOT NULL,
        maNVCapNhat VARCHAR(20) NOT NULL REFERENCES dbo.NhanVien(maNV),
        capNhat DATETIME2(0) NOT NULL
    );

    CREATE TABLE dbo.GoiDieuTriDichVu (
        maGoi VARCHAR(40) NOT NULL REFERENCES dbo.GoiDieuTri(maGoi),
        maDV VARCHAR(20) NOT NULL REFERENCES dbo.DichVu(maDV),
        CONSTRAINT PK_GoiDieuTriDichVu PRIMARY KEY (maGoi, maDV)
    );

    CREATE TABLE dbo.KeHoachDieuTri (
        maKHDT VARCHAR(40) NOT NULL PRIMARY KEY,
        maBN VARCHAR(20) NOT NULL REFERENCES dbo.HoSoBenhAn(maBN),
        maNhaSiLap VARCHAR(20) NOT NULL REFERENCES dbo.NhanVien(maNV),
        maPhieuKhamKhoiTao VARCHAR(20) NULL,
        ten NVARCHAR(200) NOT NULL CHECK (LEN(LTRIM(RTRIM(ten))) > 0),
        mucTieu NVARCHAR(2000) NULL,
        ngayLap DATETIME2 NOT NULL,
        batDau DATE NOT NULL,
        ketThuc DATE NULL,
        chiPhiDuKien DECIMAL(19,2) NULL CHECK (chiPhiDuKien >= 0),
        trangThai VARCHAR(30) NOT NULL,
        ghiChu NVARCHAR(2000) NULL,
        capNhat DATETIME2 NOT NULL,
        tongGiaTriThoaThuan DECIMAL(19,2) NULL CONSTRAINT CK_KH_GiaThoaThuan CHECK (tongGiaTriThoaThuan > 0),
        maNVChotGia VARCHAR(20) NULL CONSTRAINT FK_KH_NVChotGia REFERENCES dbo.NhanVien(maNV),
        lucChotGia DATETIME2 NULL,
        maGoiDieuTri VARCHAR(40) NULL CONSTRAINT FK_KH_GoiDieuTri REFERENCES dbo.GoiDieuTri(maGoi),
        phamViDieuTri NVARCHAR(160) NULL,
        chanDoanLienQuan NVARCHAR(2000) NULL,
        benhNhanDongY BIT NULL,
        ghiChuThoaThuan NVARCHAR(2000) NULL,
        maNVTuvan VARCHAR(20) NULL CONSTRAINT FK_KH_NVTuvan REFERENCES dbo.NhanVien(maNV),
        lucTuVan DATETIME2(0) NULL,
        tinhTheoDonVi BIT NOT NULL CONSTRAINT DF_KH_TinhTheoDonVi DEFAULT (0),
        choDuyetNgoaiLe BIT NOT NULL CONSTRAINT DF_KH_DuyetNgoaiLe DEFAULT (0),
        maNVDuyetNgoaiLe VARCHAR(20) NULL REFERENCES dbo.NhanVien(maNV),
        lucDuyetNgoaiLe DATETIME2 NULL,
        CONSTRAINT UQ_KH_BenhNhan UNIQUE (maKHDT, maBN),
        CONSTRAINT FK_KH_Phieu_BN FOREIGN KEY (maPhieuKhamKhoiTao, maBN)
            REFERENCES dbo.PhieuKham(maPhieuKham, maBN),
        CONSTRAINT CK_KH_Ngay CHECK (ketThuc >= batDau),
        CONSTRAINT CK_KH_TrangThaiV4 CHECK (trangThai IN (
            'NHAP', 'CHO_XAC_NHAN_CHI_PHI', 'DANG_THUC_HIEN', 'TAM_DUNG', 'HOAN_THANH', 'DA_HUY')),
        CONSTRAINT CK_KH_ThoaThuanV4 CHECK (
            maGoiDieuTri IS NULL OR trangThai NOT IN ('DANG_THUC_HIEN', 'TAM_DUNG', 'HOAN_THANH')
            OR (benhNhanDongY IS NOT NULL AND benhNhanDongY = 1 AND tongGiaTriThoaThuan IS NOT NULL
                AND maNVChotGia IS NOT NULL AND lucChotGia IS NOT NULL)),
        CONSTRAINT CK_KH_BaoGiaTheoDonVi CHECK (
            tinhTheoDonVi = 0 OR (maGoiDieuTri IS NULL
                AND (trangThai NOT IN ('DANG_THUC_HIEN', 'TAM_DUNG', 'HOAN_THANH')
                    OR (benhNhanDongY IS NOT NULL AND benhNhanDongY = 1 AND tongGiaTriThoaThuan IS NOT NULL
                        AND maNVChotGia IS NOT NULL AND lucChotGia IS NOT NULL))))
    );
    CREATE INDEX IX_KH_BenhNhan ON dbo.KeHoachDieuTri(maBN, ngayLap);
    CREATE INDEX IX_KH_ChoTuVan ON dbo.KeHoachDieuTri(trangThai, ngayLap);

    CREATE TABLE dbo.KeHoachDichVuGoi (
        maKHDT VARCHAR(40) NOT NULL REFERENCES dbo.KeHoachDieuTri(maKHDT),
        maDV VARCHAR(20) NOT NULL REFERENCES dbo.DichVu(maDV),
        CONSTRAINT PK_KeHoachDichVuGoi PRIMARY KEY (maKHDT, maDV)
    );

    -- 03.3. Đợt, báo giá, các lượt khám và buổi điều trị
    CREATE TABLE dbo.DotDieuTri (
        maDot VARCHAR(40) NOT NULL PRIMARY KEY,
        maKHDT VARCHAR(40) NOT NULL REFERENCES dbo.KeHoachDieuTri(maKHDT),
        thuTu INT NOT NULL CHECK (thuTu > 0),
        ten NVARCHAR(200) NOT NULL CHECK (LEN(LTRIM(RTRIM(ten))) > 0),
        noiDung NVARCHAR(2000) NULL,
        maDV VARCHAR(20) NULL REFERENCES dbo.DichVu(maDV),
        thoiLuong INT NOT NULL CHECK (thoiLuong BETWEEN 1 AND 720),
        tuNgay DATE NULL,
        denNgay DATE NULL,
        trangThai VARCHAR(30) NOT NULL CHECK (trangThai IN (
            'CHUA_LEN_LICH', 'DA_LEN_LICH', 'DANG_THUC_HIEN', 'HOAN_THANH', 'BO_QUA')),
        maPhieuKhamThucHien VARCHAR(20) NULL REFERENCES dbo.PhieuKham(maPhieuKham),
        ghiChu NVARCHAR(2000) NULL,
        chiPhiDuKien DECIMAL(19,2) NULL CHECK (chiPhiDuKien >= 0),
        lucHoanThanh DATETIME2(0) NULL,
        maNVHoanThanh VARCHAR(20) NULL REFERENCES dbo.NhanVien(maNV),
        phamViDieuTri NVARCHAR(160) NULL,
        soBuoiDuKien SMALLINT NOT NULL CONSTRAINT DF_Dot_SoBuoiV4 DEFAULT (1)
            CONSTRAINT CK_Dot_SoBuoiV4 CHECK (soBuoiDuKien BETWEEN 1 AND 30),
        soTienDeXuat DECIMAL(19,2) NULL CONSTRAINT CK_Dot_TienDeXuatV4
            CHECK (soTienDeXuat > 0 AND soTienDeXuat = FLOOR(soTienDeXuat)),
        choXacNhanPhatSinh BIT NOT NULL CONSTRAINT DF_Dot_ChoXacNhanPhatSinh DEFAULT (0),
        maNVXacNhanBaoGia VARCHAR(20) NULL CONSTRAINT FK_Dot_NVXacNhanBaoGia REFERENCES dbo.NhanVien(maNV),
        lucXacNhanBaoGia DATETIME2 NULL,
        ghiChuXacNhanBaoGia NVARCHAR(2000) NULL,
        CONSTRAINT UQ_Dot_ThuTu UNIQUE (maKHDT, thuTu),
        CONSTRAINT CK_Dot_Ngay CHECK (denNgay >= tuNgay),
        CONSTRAINT CK_Dot_Phieu CHECK (
            (trangThai IN ('DANG_THUC_HIEN', 'HOAN_THANH') AND maPhieuKhamThucHien IS NOT NULL)
            OR (trangThai NOT IN ('DANG_THUC_HIEN', 'HOAN_THANH') AND maPhieuKhamThucHien IS NULL)),
        CONSTRAINT CK_Dot_BaoGiaCho CHECK (
            choXacNhanPhatSinh = 0 OR (trangThai = 'CHUA_LEN_LICH'
                AND maNVXacNhanBaoGia IS NULL AND lucXacNhanBaoGia IS NULL))
    );
    CREATE UNIQUE INDEX UX_Dot_Phieu ON dbo.DotDieuTri(maPhieuKhamThucHien) WHERE maPhieuKhamThucHien IS NOT NULL;
    CREATE UNIQUE INDEX UX_Dot_PhatSinhCho ON dbo.DotDieuTri(maKHDT) WHERE choXacNhanPhatSinh = 1;

    CREATE TABLE dbo.DotDieuTriPhieuKham (
        maDot VARCHAR(40) NOT NULL REFERENCES dbo.DotDieuTri(maDot),
        maPhieuKham VARCHAR(20) NOT NULL REFERENCES dbo.PhieuKham(maPhieuKham),
        CONSTRAINT PK_DotDieuTriPhieuKham PRIMARY KEY (maDot, maPhieuKham),
        CONSTRAINT UQ_DotDieuTriPhieuKham_Phieu UNIQUE (maPhieuKham)
    );

    CREATE TABLE dbo.DotDieuTriDichVu (
        maDot VARCHAR(40) NOT NULL REFERENCES dbo.DotDieuTri(maDot),
        maDV VARCHAR(20) NOT NULL REFERENCES dbo.DichVu(maDV),
        thuTu INT NOT NULL CHECK (thuTu > 0),
        tenBaoGia NVARCHAR(200) NULL,
        donViBaoGia NVARCHAR(30) NULL,
        donGiaBaoGia DECIMAL(19,2) NULL CONSTRAINT CK_DTDV_DonGiaBaoGia
            CHECK (donGiaBaoGia > 0 AND donGiaBaoGia = FLOOR(donGiaBaoGia)),
        soLuongBaoGia INT NULL CONSTRAINT CK_DTDV_SoLuongBaoGia CHECK (soLuongBaoGia BETWEEN 1 AND 32),
        phamViBaoGia VARCHAR(14) NULL CONSTRAINT CK_DTDV_PhamViBaoGia
            CHECK (phamViBaoGia IN ('RANG', 'HAM', 'HAM_TUY_CHON', 'KHONG')),
        rangBaoGia VARCHAR(100) NULL,
        hamBaoGia NVARCHAR(20) NULL CONSTRAINT CK_DTDV_HamBaoGia CHECK (hamBaoGia IN (N'Hàm trên', N'Hàm dưới', N'Hai hàm')),
        lyDoNgoaiLe NVARCHAR(1000) NULL,
        CONSTRAINT PK_DotDieuTriDichVu PRIMARY KEY (maDot, maDV),
        CONSTRAINT UQ_DotDieuTriDichVu_ThuTu UNIQUE (maDot, thuTu),
        -- Bản nháp có thể ghi phạm vi và số lượng khi chưa đủ giá.
        CONSTRAINT CK_DTDV_BaoGiaHoacNhap CHECK (
            (donGiaBaoGia IS NULL AND tenBaoGia IS NULL AND donViBaoGia IS NULL AND soLuongBaoGia IS NULL
                AND phamViBaoGia IS NULL AND rangBaoGia IS NULL AND hamBaoGia IS NULL)
            OR (tenBaoGia IS NOT NULL AND donViBaoGia IS NOT NULL AND soLuongBaoGia IS NOT NULL
                AND phamViBaoGia IS NOT NULL))
    );

    CREATE TABLE dbo.DotBaoGiaRang (
        maDot VARCHAR(40) NOT NULL,
        maDV VARCHAR(20) NOT NULL,
        rang SMALLINT NOT NULL CHECK (rang / 10 BETWEEN 1 AND 4 AND rang % 10 BETWEEN 1 AND 8),
        donGia DECIMAL(19,2) NOT NULL CHECK (donGia > 0 AND donGia = FLOOR(donGia)),
        CONSTRAINT PK_DotBaoGiaRang PRIMARY KEY (maDot, maDV, rang),
        CONSTRAINT FK_DotBaoGiaRang_Dong FOREIGN KEY (maDot, maDV) REFERENCES dbo.DotDieuTriDichVu(maDot, maDV)
    );

    CREATE TABLE dbo.BuoiDieuTri (
        maBuoi VARCHAR(40) NOT NULL PRIMARY KEY,
        maDot VARCHAR(40) NOT NULL REFERENCES dbo.DotDieuTri(maDot),
        thuTu INT NOT NULL CHECK (thuTu > 0),
        ten NVARCHAR(150) NOT NULL CHECK (LEN(LTRIM(RTRIM(ten))) > 0),
        noiDung NVARCHAR(1000) NULL,
        thoiLuong INT NOT NULL CHECK (thoiLuong BETWEEN 1 AND 720),
        tuNgay DATE NULL,
        denNgay DATE NULL,
        ghiChu NVARCHAR(1000) NULL,
        ganPhieuKhoiTao BIT NOT NULL,
        maPhieuKham VARCHAR(20) NULL REFERENCES dbo.PhieuKham(maPhieuKham),
        CONSTRAINT CK_Buoi_Ngay CHECK (denNgay IS NULL OR tuNgay IS NOT NULL AND denNgay >= tuNgay),
        CONSTRAINT UQ_Buoi_Dot_ThuTu UNIQUE (maDot, thuTu)
    );
    CREATE UNIQUE INDEX UX_Buoi_Phieu ON dbo.BuoiDieuTri(maPhieuKham) WHERE maPhieuKham IS NOT NULL;

    CREATE TABLE dbo.BuoiDieuTriDichVu (
        maBuoi VARCHAR(40) NOT NULL REFERENCES dbo.BuoiDieuTri(maBuoi),
        maDV VARCHAR(20) NOT NULL REFERENCES dbo.DichVu(maDV),
        CONSTRAINT PK_BuoiDieuTriDichVu PRIMARY KEY (maBuoi, maDV)
    );

    -- 03.4. Dịch vụ đã thực hiện và vị trí răng trên phiếu
    CREATE TABLE dbo.ChiTietPhieuKham (
        maCTPK VARCHAR(20) NOT NULL,
        maPhieuKham VARCHAR(20) NOT NULL,
        maDV VARCHAR(20) NOT NULL,
        soLuong INT NOT NULL CONSTRAINT DF_CTPK_SoLuong DEFAULT (1),
        donGiaApDung DECIMAL(19,2) NOT NULL,
        tenDichVuKhiKham NVARCHAR(150) NULL,
        donViKhiKham NVARCHAR(30) NULL,
        ghiChu NVARCHAR(2000) NULL,
        daThucHien BIT NOT NULL CONSTRAINT DF_CTPK_ThucHien DEFAULT (1),
        maKHDTBaoGom VARCHAR(40) NULL,
        maDotBaoGom VARCHAR(40) NULL,
        phamViHam NVARCHAR(20) NULL,
        nhomRangApDung VARCHAR(15) NULL,
        CONSTRAINT PK_ChiTietPhieuKham PRIMARY KEY (maCTPK),
        CONSTRAINT FK_CTPK_PhieuKham FOREIGN KEY (maPhieuKham) REFERENCES dbo.PhieuKham(maPhieuKham),
        CONSTRAINT FK_CTPK_DichVu FOREIGN KEY (maDV) REFERENCES dbo.DichVu(maDV),
        CONSTRAINT FK_CTPK_Goi FOREIGN KEY (maKHDTBaoGom) REFERENCES dbo.KeHoachDieuTri(maKHDT),
        CONSTRAINT FK_CTPK_LuotTrongDot FOREIGN KEY (maDotBaoGom, maPhieuKham)
            REFERENCES dbo.DotDieuTriPhieuKham(maDot, maPhieuKham),
        CONSTRAINT CK_CTPK_SoLuong CHECK (soLuong > 0),
        CONSTRAINT CK_CTPK_Gia CHECK (donGiaApDung >= 0),
        CONSTRAINT CK_CTPK_PhamViHam CHECK (phamViHam IN (N'Hàm trên', N'Hàm dưới', N'Hai hàm')),
        CONSTRAINT CK_CTPK_NhomRang CHECK (nhomRangApDung IN ('CUA', 'NANH', 'TIEN_HAM', 'HAM_LON'))
    );
    CREATE UNIQUE INDEX UX_CTPK_Phieu_DV_Nhom ON dbo.ChiTietPhieuKham(maPhieuKham, maDV, nhomRangApDung);

    CREATE TABLE dbo.ChiTietPhieuKhamRang (
        maCTPK VARCHAR(20) NOT NULL REFERENCES dbo.ChiTietPhieuKham(maCTPK) ON DELETE CASCADE,
        soRangFDI INT NOT NULL CHECK (soRangFDI / 10 BETWEEN 1 AND 4 AND soRangFDI % 10 BETWEEN 1 AND 8),
        CONSTRAINT PK_CTPKRang PRIMARY KEY (maCTPK, soRangFDI)
    );

    -- 03.5. Đề xuất tái khám và liên kết ngược về lịch hẹn
    CREATE TABLE dbo.DeXuatTaiKham (
        maDX VARCHAR(40) NOT NULL PRIMARY KEY,
        maBN VARCHAR(20) NOT NULL REFERENCES dbo.BenhNhan(maBN),
        maPhieuKhamNguon VARCHAR(20) NOT NULL,
        maNhaSi VARCHAR(20) NOT NULL REFERENCES dbo.NhanVien(maNV),
        maDotDieuTri VARCHAR(40) NULL REFERENCES dbo.DotDieuTri(maDot),
        tuNgay DATE NOT NULL,
        denNgay DATE NULL,
        thoiLuongDuKien INT NOT NULL CHECK (thoiLuongDuKien BETWEEN 1 AND 720),
        lyDo NVARCHAR(1000) NOT NULL CHECK (LEN(LTRIM(RTRIM(lyDo))) > 0),
        ghiChu NVARCHAR(2000) NULL,
        trangThai VARCHAR(20) NOT NULL CHECK (trangThai IN ('CHO_DAT_LICH', 'DA_DAT_LICH', 'DA_HUY')),
        thoiDiemTao DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        maBuoi VARCHAR(40) NULL REFERENCES dbo.BuoiDieuTri(maBuoi),
        ngayTaoDeXuat DATETIME2 NULL,
        CONSTRAINT CK_DX_Ngay CHECK (denNgay >= tuNgay),
        CONSTRAINT FK_DX_PhieuBN FOREIGN KEY (maPhieuKhamNguon, maBN) REFERENCES dbo.PhieuKham(maPhieuKham, maBN)
    );
    CREATE INDEX IX_DX_BN ON dbo.DeXuatTaiKham(maBN, trangThai, tuNgay);
    CREATE UNIQUE INDEX UX_DX_Dot_Cho ON dbo.DeXuatTaiKham(maDotDieuTri)
        WHERE maDotDieuTri IS NOT NULL AND maBuoi IS NULL AND trangThai = 'CHO_DAT_LICH';
    CREATE UNIQUE INDEX UX_DX_Buoi ON dbo.DeXuatTaiKham(maBuoi)
        WHERE maBuoi IS NOT NULL AND trangThai <> 'DA_HUY';

    CREATE TABLE dbo.DeXuatTaiKhamDichVu (
        maDX VARCHAR(40) NOT NULL REFERENCES dbo.DeXuatTaiKham(maDX),
        maDV VARCHAR(20) NOT NULL REFERENCES dbo.DichVu(maDV),
        tenDuKien NVARCHAR(150) NOT NULL,
        thoiLuongDuKien INT NOT NULL CHECK (thoiLuongDuKien > 0),
        thuTu INT NOT NULL CHECK (thuTu > 0),
        CONSTRAINT PK_DXDV PRIMARY KEY (maDX, maDV),
        CONSTRAINT UQ_DXDV_ThuTu UNIQUE (maDX, thuTu)
    );

    ALTER TABLE dbo.LichHen WITH CHECK ADD CONSTRAINT FK_LichHen_DeXuat
        FOREIGN KEY (maDX) REFERENCES dbo.DeXuatTaiKham(maDX);
    ALTER TABLE dbo.LichHen WITH CHECK ADD FOREIGN KEY (maBuoiDieuTri) REFERENCES dbo.BuoiDieuTri(maBuoi);

    -- Lịch hủy được giữ để tra cứu. Mỗi đề xuất hoặc buổi có tối đa một lịch còn hiệu lực.
    CREATE UNIQUE INDEX UX_LichHen_DeXuat_HieuLuc ON dbo.LichHen(maDX)
        WHERE maDX IS NOT NULL AND trangThai <> 'DA_HUY';
    CREATE UNIQUE INDEX UX_Lich_Buoi_HieuLuc ON dbo.LichHen(maBuoiDieuTri)
        WHERE maBuoiDieuTri IS NOT NULL AND trangThai <> 'DA_HUY';

    COMMIT TRANSACTION;
    PRINT N'Đã tạo phiếu khám, phác đồ và tái khám. Tiếp tục với file 04.';
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
