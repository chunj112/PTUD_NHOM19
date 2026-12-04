/* DentaFlow Swing - khởi tạo mới, gồm bảng + ràng buộc + chỉ mục.
   Chạy toàn bộ file bằng SSMS thông thường, KHÔNG cần SQLCMD Mode.
   Tạo mới độc lập DENTAFLOW_SWING_DB; không cần database/project cũ.
   SQL bảo vệ tính hợp lệ dữ liệu. Nghiệp vụ và quyền vẫn kiểm tra ở BUS.
*/
USE [master];
IF @@TRANCOUNT <> 0
    THROW 51000, N'Hãy kết thúc transaction hiện tại trước khi khởi tạo.', 1;
IF DB_ID(N'DENTAFLOW_SWING_DB') IS NULL
    EXEC(N'CREATE DATABASE [DENTAFLOW_SWING_DB]');
GO
USE [DENTAFLOW_SWING_DB];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
-- Các tùy chọn chuẩn để SQL Server tạo chỉ mục có điều kiện.
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
SET ANSI_PADDING ON;
SET ANSI_WARNINGS ON;
SET ARITHABORT ON;
SET CONCAT_NULL_YIELDS_NULL ON;
SET NUMERIC_ROUNDABORT OFF;

BEGIN TRY
    -- Kiểm tra lại context: nếu USE thất bại, tuyệt đối không tạo bảng ở master.
    IF DB_NAME() <> N'DENTAFLOW_SWING_DB'
        THROW 51001, N'Không đúng database DENTAFLOW_SWING_DB. Dừng khởi tạo.', 1;
    IF EXISTS (SELECT 1 FROM sys.tables WHERE is_ms_shipped = 0)
       OR EXISTS (SELECT 1 FROM sys.views WHERE is_ms_shipped = 0)
       OR EXISTS (SELECT 1 FROM sys.sequences)
        THROW 51002, N'DENTAFLOW_SWING_DB đã có cấu trúc. File 01 chỉ dùng khởi tạo một lần.', 1;

    BEGIN TRANSACTION;

    CREATE SEQUENCE dbo.SeqPhongKham AS INT START WITH 1 INCREMENT BY 1
        MINVALUE 1 MAXVALUE 999 NO CYCLE NO CACHE;

    -- 1. PHÒNG, NHÂN VIÊN VÀ TÀI KHOẢN
    CREATE TABLE dbo.PhongKham (
        maPhong VARCHAR(20) NOT NULL,
        tenPhong NVARCHAR(100) NOT NULL,
        trangThaiHoatDong BIT NOT NULL CONSTRAINT DF_PhongKham_HoatDong DEFAULT (1),
        CONSTRAINT PK_PhongKham PRIMARY KEY (maPhong),
        CONSTRAINT UQ_PhongKham_Ten UNIQUE (tenPhong),
        CONSTRAINT CK_PhongKham_Ma CHECK (
            (DATALENGTH(maPhong)=4 AND maPhong COLLATE Latin1_General_100_BIN2='P001')
            OR (DATALENGTH(maPhong)=5 AND maPhong COLLATE Latin1_General_100_BIN2 LIKE 'PK[0-9][0-9][0-9]'
                AND maPhong<>'PK000')),
        CONSTRAINT CK_PhongKham_Ten CHECK (LEN(LTRIM(RTRIM(tenPhong))) > 0)
    );

    CREATE TABLE dbo.NhanVien (
        maNV VARCHAR(20) NOT NULL,
        hoTen NVARCHAR(120) NOT NULL,
        gioiTinh NVARCHAR(10) NOT NULL,
        ngaySinh DATE NOT NULL,
        soDienThoai VARCHAR(10) NOT NULL,
        diaChi NVARCHAR(255) NULL,
        chucVu VARCHAR(25) NOT NULL,
        trangThaiLamViec BIT NOT NULL CONSTRAINT DF_NhanVien_LamViec DEFAULT (1),
        email VARCHAR(254) NULL,
        CONSTRAINT PK_NhanVien PRIMARY KEY (maNV),
        CONSTRAINT CK_NhanVien_Ma CHECK (
            LEN(maNV) >= 5 AND LEFT(maNV,2) = 'NV'
            AND SUBSTRING(maNV,3,18) NOT LIKE '%[^0-9]%'),
        CONSTRAINT CK_NhanVien_HoTen CHECK (LEN(LTRIM(RTRIM(hoTen))) > 0),
        CONSTRAINT CK_NhanVien_GioiTinh CHECK (gioiTinh IN (N'Nam',N'Nữ',N'Khác')),
        CONSTRAINT CK_NhanVien_ChucVu CHECK (chucVu IN ('NHAN_VIEN_QUAN_LY','LE_TAN','NHA_SI','Y_TA')),
        CONSTRAINT CK_NhanVien_SDT CHECK (
            LEN(soDienThoai) = 10 AND LEFT(soDienThoai,1) = '0'
            AND soDienThoai NOT LIKE '%[^0-9]%')
    );

    CREATE TABLE dbo.TaiKhoan (
        maTaiKhoan VARCHAR(20) NOT NULL,
        maNV VARCHAR(20) NOT NULL,
        tenDangNhap VARCHAR(20) NOT NULL,
        matKhau NVARCHAR(255) NOT NULL,
        trangThaiHoatDong BIT NOT NULL CONSTRAINT DF_TaiKhoan_HoatDong DEFAULT (1),
        CONSTRAINT PK_TaiKhoan PRIMARY KEY (maTaiKhoan),
        CONSTRAINT UQ_TaiKhoan_NhanVien UNIQUE (maNV),
        CONSTRAINT UQ_TaiKhoan_TenDangNhap UNIQUE (tenDangNhap),
        CONSTRAINT FK_TaiKhoan_NhanVien FOREIGN KEY (maNV) REFERENCES dbo.NhanVien(maNV),
        CONSTRAINT CK_TaiKhoan_TenDangNhap CHECK (tenDangNhap = maNV),
        -- Độ mạnh/định dạng mật khẩu kiểm tra tại BUS khi tạo hoặc đổi mật khẩu.
        -- SQL chỉ yêu cầu giá trị lưu không rỗng.
        CONSTRAINT CK_TaiKhoan_MatKhau CHECK (LEN(LTRIM(RTRIM(matKhau))) > 0)
    );

    CREATE TABLE dbo.PhanCong (
        maPC VARCHAR(40) NOT NULL,
        maNV VARCHAR(20) NOT NULL,
        maPhong VARCHAR(20) NULL, -- Giữ NULL cho ca cũ trước khi nâng cấp 18.
        ngayLam DATE NOT NULL,
        gioBatDau TIME(0) NOT NULL,
        gioKetThuc TIME(0) NOT NULL,
        caLam VARCHAR(10) NOT NULL,
        noiDungCongViec NVARCHAR(1000) NULL,
        CONSTRAINT PK_PhanCong PRIMARY KEY (maPC),
        CONSTRAINT FK_PhanCong_NhanVien FOREIGN KEY (maNV) REFERENCES dbo.NhanVien(maNV),
        CONSTRAINT FK_PhanCong_PhongKham FOREIGN KEY (maPhong) REFERENCES dbo.PhongKham(maPhong),
        CONSTRAINT CK_PhanCong_Ma CHECK (LEN(LTRIM(RTRIM(maPC))) > 0),
        CONSTRAINT CK_PhanCong_Ca CHECK (caLam IN ('SANG','CHIEU','TOI')),
        CONSTRAINT CK_PhanCong_Gio CHECK (gioBatDau < gioKetThuc),
        CONSTRAINT UQ_PhanCong_NhanVien_Ngay_Ca UNIQUE (maNV,ngayLam,caLam)
    );
    -- Không UNIQUE phòng/ngày/ca: một phòng có nhiều nhân viên.
    CREATE INDEX IX_PhanCong_Phong_Ngay ON dbo.PhanCong(maPhong,ngayLam,caLam);

    -- 2. BỆNH NHÂN VÀ HỒ SƠ LÂU DÀI
    CREATE TABLE dbo.BenhNhan (
        maBN VARCHAR(20) NOT NULL,
        hoTen NVARCHAR(120) NOT NULL,
        gioiTinh BIT NOT NULL, -- Theo class: 1 = Nam, 0 = Nữ.
        ngaySinh DATE NOT NULL,
        soDienThoai VARCHAR(10) NOT NULL,
        diaChi NVARCHAR(255) NULL,
        CONSTRAINT PK_BenhNhan PRIMARY KEY (maBN),
        CONSTRAINT UQ_BenhNhan_SDT UNIQUE (soDienThoai),
        CONSTRAINT CK_BenhNhan_Ma CHECK (
            LEN(maBN) BETWEEN 10 AND 20 AND LEFT(maBN,2) = 'BN'
            AND SUBSTRING(maBN,3,18) NOT LIKE '%[^0-9]%'
            AND SUBSTRING(maBN,5,2) BETWEEN '01' AND '12'
            AND TRY_CONVERT(BIGINT,SUBSTRING(maBN,7,14)) > 0),
        CONSTRAINT CK_BenhNhan_HoTen CHECK (LEN(LTRIM(RTRIM(hoTen))) > 0),
        CONSTRAINT CK_BenhNhan_SDT CHECK (
            LEN(soDienThoai) = 10 AND LEFT(soDienThoai,1) = '0'
            AND soDienThoai NOT LIKE '%[^0-9]%')
    );

    CREATE TABLE dbo.HoSoBenhAn (
        maHSBA VARCHAR(20) NOT NULL,
        maBN VARCHAR(20) NOT NULL,
        ngayTao DATETIME2(0) NOT NULL CONSTRAINT DF_HSBA_NgayTao DEFAULT (DATEADD(HOUR,7,SYSUTCDATETIME())),
        ngayCapNhatGanNhat DATETIME2(0) NOT NULL CONSTRAINT DF_HSBA_CapNhat DEFAULT (DATEADD(HOUR,7,SYSUTCDATETIME())),
        tienSuBenh NVARCHAR(2000) NULL,
        tienSuDiUng NVARCHAR(2000) NULL,
        ghiChuCanhBao NVARCHAR(1000) NULL,
        CONSTRAINT PK_HoSoBenhAn PRIMARY KEY (maHSBA),
        CONSTRAINT UQ_HSBA_BenhNhan UNIQUE (maBN),
        CONSTRAINT FK_HSBA_BenhNhan FOREIGN KEY (maBN) REFERENCES dbo.BenhNhan(maBN),
        CONSTRAINT CK_HSBA_CapNhat CHECK (ngayCapNhatGanNhat >= ngayTao)
    );

    -- 3. LỊCH HẸN: người mới chỉ lưu liên hệ, maBN được NULL.
    CREATE TABLE dbo.LichHen (
        maLH VARCHAR(30) NOT NULL,
        maBN VARCHAR(20) NULL,
        maNhaSi VARCHAR(20) NOT NULL,
        maPC VARCHAR(40) NULL, -- Ca gốc do Lễ tân chọn, không suy phòng bằng TOP(1).
        ngayHen DATE NOT NULL,
        gioBatDau TIME(0) NOT NULL,
        gioKetThuc TIME(0) NOT NULL,
        lyDoKham NVARCHAR(1000) NULL,
        ghiChu NVARCHAR(1000) NULL, -- Không hiển thị trên form hiện tại; để NULL.
        trangThai VARCHAR(20) NOT NULL CONSTRAINT DF_LichHen_TrangThai DEFAULT ('CHO_XAC_NHAN'),
        hoTen NVARCHAR(120) NOT NULL,
        soDienThoai VARCHAR(10) NOT NULL,
        CONSTRAINT PK_LichHen PRIMARY KEY (maLH),
        CONSTRAINT FK_LichHen_BenhNhan FOREIGN KEY (maBN) REFERENCES dbo.BenhNhan(maBN),
        CONSTRAINT FK_LichHen_PhanCong FOREIGN KEY (maPC) REFERENCES dbo.PhanCong(maPC),
        CONSTRAINT FK_LichHen_NhaSi FOREIGN KEY (maNhaSi) REFERENCES dbo.NhanVien(maNV),
        CONSTRAINT CK_LichHen_HoTen CHECK (LEN(LTRIM(RTRIM(hoTen))) > 0),
        CONSTRAINT CK_LichHen_SDT CHECK (
            LEN(soDienThoai) = 10 AND LEFT(soDienThoai,1) = '0'
            AND soDienThoai NOT LIKE '%[^0-9]%'),
        CONSTRAINT CK_LichHen_Gio CHECK (
            gioBatDau < gioKetThuc AND DATEDIFF(SECOND,gioBatDau,gioKetThuc) % 60 = 0),
        -- Giữ các giá trị enum đã chốt; GUI dùng CHO_XAC_NHAN = Chờ tiếp nhận,
        -- DA_DEN = Đã tiếp nhận. Không thêm bước xác nhận lịch riêng.
        CONSTRAINT CK_LichHen_TrangThai CHECK (trangThai IN ('CHO_XAC_NHAN','DA_XAC_NHAN','DA_DEN','DA_HUY')),
        CONSTRAINT CK_LichHen_DaDen CHECK (trangThai <> 'DA_DEN' OR maBN IS NOT NULL)
    );
    CREATE INDEX IX_LichHen_NhaSi_Ngay ON dbo.LichHen(maNhaSi,ngayHen,gioBatDau);
    CREATE INDEX IX_LichHen_SDT_Ngay ON dbo.LichHen(soDienThoai,ngayHen);

    -- 4. DANH MỤC DỊCH VỤ VÀ PHIẾU KHÁM MỖI LẦN ĐẾN
    CREATE TABLE dbo.DichVu (
        maDV VARCHAR(20) NOT NULL,
        tenDV NVARCHAR(150) NOT NULL,
        donViTinh NVARCHAR(30) NOT NULL,
        donGia DECIMAL(19,2) NOT NULL,
        thoiGianThucHien INT NOT NULL CONSTRAINT DF_DichVu_ThoiGian DEFAULT (45),
        moTa NVARCHAR(2000) NULL,
        dangApDung BIT NOT NULL CONSTRAINT DF_DichVu_ApDung DEFAULT (1),
        CONSTRAINT PK_DichVu PRIMARY KEY (maDV),
        CONSTRAINT CK_DichVu_Ten CHECK (LEN(LTRIM(RTRIM(tenDV))) > 0),
        CONSTRAINT CK_DichVu_DonVi CHECK (LEN(LTRIM(RTRIM(donViTinh))) > 0),
        CONSTRAINT CK_DichVu_Gia CHECK (donGia >= 0),
        CONSTRAINT CK_DichVu_ThoiGian CHECK (thoiGianThucHien > 0)
    );

    -- Chụp tên/thời lượng dự kiến; không sao chép sang dịch vụ thực tế/hóa đơn.
    CREATE TABLE dbo.LichHenDichVu (
        maLH VARCHAR(30) NOT NULL,
        maDV VARCHAR(20) NOT NULL,
        tenDuKien NVARCHAR(150) NOT NULL,
        thoiLuongDuKien INT NOT NULL,
        thuTu INT NOT NULL,
        CONSTRAINT PK_LichHenDichVu PRIMARY KEY (maLH,maDV),
        CONSTRAINT FK_LHDV_LichHen FOREIGN KEY (maLH) REFERENCES dbo.LichHen(maLH) ON DELETE CASCADE,
        CONSTRAINT FK_LHDV_DichVu FOREIGN KEY (maDV) REFERENCES dbo.DichVu(maDV),
        CONSTRAINT CK_LHDV_ThoiLuong CHECK (thoiLuongDuKien > 0),
        CONSTRAINT CK_LHDV_ThuTu CHECK (thuTu > 0)
    );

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
        CONSTRAINT PK_PhieuKham PRIMARY KEY (maPhieuKham),
        CONSTRAINT FK_PhieuKham_HoSo FOREIGN KEY (maBN) REFERENCES dbo.HoSoBenhAn(maBN),
        CONSTRAINT FK_PhieuKham_LichHen FOREIGN KEY (maLH) REFERENCES dbo.LichHen(maLH),
        CONSTRAINT FK_PhieuKham_PhanCong FOREIGN KEY (maPC) REFERENCES dbo.PhanCong(maPC),
        CONSTRAINT CK_PhieuKham_MocKham CHECK ((thoiDiemBatDau IS NULL OR thoiDiemBatDau >= thoiDiemTiepNhan) AND (thoiDiemHoanTat IS NULL OR (thoiDiemHoanTat >= thoiDiemTiepNhan AND (thoiDiemBatDau IS NULL OR thoiDiemHoanTat >= thoiDiemBatDau)))),
        CONSTRAINT FK_PhieuKham_NhaSi FOREIGN KEY (maNhaSi) REFERENCES dbo.NhanVien(maNV),
        CONSTRAINT FK_PhieuKham_Phong FOREIGN KEY (maPhong) REFERENCES dbo.PhongKham(maPhong),
        CONSTRAINT CK_PhieuKham_LyDo CHECK (LEN(LTRIM(RTRIM(lyDo))) > 0),
        CONSTRAINT CK_PhieuKham_TrangThai CHECK (trangThaiKham IN ('CHO_KHAM','DANG_KHAM','DA_KHAM')),
        CONSTRAINT CK_PhieuKham_STT CHECK (soThuTu > 0),
        CONSTRAINT CK_PhieuKham_Ngay CHECK (
            ngayCapSo = CONVERT(DATE,thoiDiemTiepNhan) AND ngayKham = ngayCapSo),
        CONSTRAINT UQ_PhieuKham_STT_Ngay UNIQUE (ngayCapSo,soThuTu),
        CONSTRAINT UQ_PhieuKham_Ma_BenhNhan UNIQUE (maPhieuKham,maBN)
    );
    -- Filtered UNIQUE cho phép nhiều phiếu không hẹn (maLH NULL),
    -- nhưng một lịch hẹn có tối đa một phiếu khám.
    CREATE UNIQUE INDEX UX_PhieuKham_LichHen ON dbo.PhieuKham(maLH) WHERE maLH IS NOT NULL;
    CREATE UNIQUE INDEX UX_PhieuKham_MotDangKham ON dbo.PhieuKham(maNhaSi) WHERE trangThaiKham='DANG_KHAM';
    CREATE INDEX IX_PhieuKham_NhaSi_Ngay ON dbo.PhieuKham(maNhaSi,ngayKham,trangThaiKham,soThuTu);
    CREATE INDEX IX_PhieuKham_Phong_Ngay ON dbo.PhieuKham(maPhong,ngayKham,trangThaiKham);
    CREATE INDEX IX_PhieuKham_BenhNhan ON dbo.PhieuKham(maBN,ngayKham);

    CREATE TABLE dbo.ChiTietPhieuKham (
        maCTPK VARCHAR(20) NOT NULL,
        maPhieuKham VARCHAR(20) NOT NULL,
        maDV VARCHAR(20) NOT NULL,
        soLuong INT NOT NULL CONSTRAINT DF_CTPK_SoLuong DEFAULT (1),
        donGiaApDung DECIMAL(19,2) NOT NULL,
        tenDichVuKhiKham NVARCHAR(150) NULL,
        donViKhiKham NVARCHAR(30) NULL,
        ghiChu NVARCHAR(2000) NULL, -- Vị trí răng nhập tay ở đây.
        CONSTRAINT PK_ChiTietPhieuKham PRIMARY KEY (maCTPK),
        CONSTRAINT FK_CTPK_PhieuKham FOREIGN KEY (maPhieuKham) REFERENCES dbo.PhieuKham(maPhieuKham),
        CONSTRAINT FK_CTPK_DichVu FOREIGN KEY (maDV) REFERENCES dbo.DichVu(maDV),
        CONSTRAINT CK_CTPK_SoLuong CHECK (soLuong > 0),
        CONSTRAINT CK_CTPK_Gia CHECK (donGiaApDung >= 0),
        CONSTRAINT UQ_CTPK_Phieu_DichVu UNIQUE (maPhieuKham,maDV)
    );

    -- 5. HÓA ĐƠN VÀ THANH TOÁN
    CREATE TABLE dbo.HoaDon (
        maHD VARCHAR(20) NOT NULL,
        maPhieuKham VARCHAR(20) NOT NULL,
        maBN VARCHAR(20) NOT NULL,
        maNVLap VARCHAR(20) NOT NULL,
        ngayLap DATETIME2(0) NOT NULL CONSTRAINT DF_HoaDon_NgayLap DEFAULT (DATEADD(HOUR,7,SYSUTCDATETIME())),
        ghiChu NVARCHAR(2000) NULL,
        trangThai VARCHAR(25) NOT NULL CONSTRAINT DF_HoaDon_TrangThai DEFAULT ('CHUA_THANH_TOAN'),
        CONSTRAINT PK_HoaDon PRIMARY KEY (maHD),
        CONSTRAINT UQ_HoaDon_PhieuKham UNIQUE (maPhieuKham),
        -- Hóa đơn phải đúng bệnh nhân của phiếu khám.
        CONSTRAINT FK_HoaDon_Phieu_BenhNhan FOREIGN KEY (maPhieuKham,maBN)
            REFERENCES dbo.PhieuKham(maPhieuKham,maBN),
        CONSTRAINT FK_HoaDon_NhanVien FOREIGN KEY (maNVLap) REFERENCES dbo.NhanVien(maNV),
        CONSTRAINT CK_HoaDon_TrangThai CHECK (trangThai IN ('CHUA_THANH_TOAN','DA_THANH_TOAN'))
    );
    CREATE INDEX IX_HoaDon_Ngay_TrangThai ON dbo.HoaDon(ngayLap,trangThai);

    CREATE TABLE dbo.ChiTietHoaDon (
        maCTHD VARCHAR(20) NOT NULL,
        maHD VARCHAR(20) NOT NULL,
        maCTPK VARCHAR(20) NOT NULL,
        tenDichVu NVARCHAR(150) NOT NULL, -- Chụp lại tên, số lượng, giá khi lập hóa đơn.
        soLuong INT NOT NULL,
        donGiaApDung DECIMAL(19,2) NOT NULL,
        thanhTien AS CONVERT(DECIMAL(19,2),soLuong * donGiaApDung) PERSISTED,
        CONSTRAINT PK_ChiTietHoaDon PRIMARY KEY (maCTHD),
        CONSTRAINT FK_CTHD_HoaDon FOREIGN KEY (maHD) REFERENCES dbo.HoaDon(maHD),
        CONSTRAINT FK_CTHD_ChiTietPhieu FOREIGN KEY (maCTPK) REFERENCES dbo.ChiTietPhieuKham(maCTPK),
        CONSTRAINT UQ_CTHD_ChiTietPhieu UNIQUE (maCTPK),
        CONSTRAINT CK_CTHD_Ten CHECK (LEN(LTRIM(RTRIM(tenDichVu))) > 0),
        CONSTRAINT CK_CTHD_SoLuong CHECK (soLuong > 0),
        CONSTRAINT CK_CTHD_Gia CHECK (donGiaApDung >= 0)
    );
    CREATE INDEX IX_CTHD_HoaDon ON dbo.ChiTietHoaDon(maHD);

    CREATE TABLE dbo.ThanhToan (
        maThanhToan VARCHAR(20) NOT NULL,
        maHD VARCHAR(20) NOT NULL,
        ngayThanhToan DATETIME2(0) NULL, -- Chưa nhận tiền thì chưa có ngày thanh toán.
        phuongThucThanhToan VARCHAR(20) NOT NULL,
        maGiaoDich VARCHAR(100) NULL, -- Form hiện tại không nhập trường này.
        trangThaiThanhToan VARCHAR(25) NOT NULL CONSTRAINT DF_ThanhToan_TrangThai DEFAULT ('CHO_THANH_TOAN'),
        soTien DECIMAL(19,2) NOT NULL,
        CONSTRAINT PK_ThanhToan PRIMARY KEY (maThanhToan),
        CONSTRAINT FK_ThanhToan_HoaDon FOREIGN KEY (maHD) REFERENCES dbo.HoaDon(maHD),
        CONSTRAINT CK_ThanhToan_PhuongThuc CHECK (phuongThucThanhToan IN ('TIEN_MAT','CHUYEN_KHOAN')),
        CONSTRAINT CK_ThanhToan_TrangThai CHECK (trangThaiThanhToan IN ('CHO_THANH_TOAN','DA_THANH_TOAN')),
        CONSTRAINT CK_ThanhToan_SoTien CHECK (soTien >= 0),
        CONSTRAINT CK_ThanhToan_Ngay CHECK (
            (trangThaiThanhToan = 'CHO_THANH_TOAN' AND ngayThanhToan IS NULL)
            OR (trangThaiThanhToan = 'DA_THANH_TOAN' AND ngayThanhToan IS NOT NULL))
    );
    -- Phạm vi hiện tại: trả đủ một lần, không thanh toán từng phần.
    CREATE UNIQUE INDEX UX_ThanhToan_HoaDon_DaTra ON dbo.ThanhToan(maHD)
        WHERE trangThaiThanhToan = 'DA_THANH_TOAN';

    -- 6. BỘ ĐẾM KỸ THUẬT, không phải bảng hàng chờ hoặc Entity nghiệp vụ.
    CREATE TABLE dbo.BoDemTheoNgay (
        loaiSo VARCHAR(20) NOT NULL,
        ngay DATE NOT NULL,
        soCuoi INT NOT NULL,
        CONSTRAINT PK_BoDemTheoNgay PRIMARY KEY (loaiSo,ngay),
        CONSTRAINT CK_BoDemTheoNgay_Loai CHECK (loaiSo IN ('LICH_HEN','STT_KHAM','BENH_NHAN_THANG')),
        CONSTRAINT CK_BoDemTheoNgay_So CHECK (soCuoi >= 0)
    );
    -- Nhân viên dùng sequence; bệnh nhân dùng bộ đếm tháng ở BoDemTheoNgay.
    -- Không dùng COUNT(*) + 1; không dùng lại mã của hồ sơ đã từng tồn tại.
    CREATE SEQUENCE dbo.SeqNhanVien AS BIGINT START WITH 1 INCREMENT BY 1 NO CYCLE;

    ALTER TABLE dbo.PhongKham ADD CONSTRAINT DF_PhongKham_Ma
        DEFAULT ('PK'+RIGHT('000'+CONVERT(VARCHAR(3),NEXT VALUE FOR dbo.SeqPhongKham),3)) FOR maPhong;

    -- Tổng hóa đơn được DAO đọc bằng SUM(thanhTien) trong ChiTietHoaDon.
    -- Không cần view, trigger hoặc stored procedure để tính tổng.
    COMMIT TRANSACTION;
    PRINT N'Đã tạo DENTAFLOW_SWING_DB với bảng nghiệp vụ, bộ đếm và sequence cho nhân viên, phòng khám.';
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
