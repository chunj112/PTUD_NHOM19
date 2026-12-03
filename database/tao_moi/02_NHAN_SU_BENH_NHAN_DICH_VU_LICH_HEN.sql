/* 02 | NHÂN SỰ, BỆNH NHÂN, DỊCH VỤ VÀ LỊCH HẸN
   Chạy sau file 01 trong thư mục tao_moi bằng SSMS.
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
    THROW 52020, N'Chọn đúng database tạo mới và kết thúc transaction đang mở.', 1;
IF EXISTS (SELECT 1 FROM sys.tables WHERE is_ms_shipped = 0)
   OR EXISTS (SELECT 1 FROM sys.sequences)
    THROW 52021, N'File 02 chỉ chạy trên database mới được tạo ở file 01.', 1;

BEGIN TRY
    BEGIN TRANSACTION;

    -- 02.1. Cấp mã phòng, nhân viên, bệnh nhân, lịch hẹn và số thứ tự khám
    CREATE SEQUENCE dbo.SeqPhongKham AS INT START WITH 1 INCREMENT BY 1
        MINVALUE 1 MAXVALUE 999 NO CYCLE NO CACHE;
    CREATE SEQUENCE dbo.SeqNhanVien AS BIGINT START WITH 1 INCREMENT BY 1 NO CYCLE;

    CREATE TABLE dbo.BoDemTheoNgay (
        loaiSo VARCHAR(20) NOT NULL,
        ngay DATE NOT NULL,
        soCuoi INT NOT NULL,
        CONSTRAINT PK_BoDemTheoNgay PRIMARY KEY (loaiSo,ngay),
        CONSTRAINT CK_BoDemTheoNgay_Loai CHECK (loaiSo IN ('LICH_HEN','STT_KHAM','BENH_NHAN_THANG')),
        CONSTRAINT CK_BoDemTheoNgay_So CHECK (soCuoi >= 0)
    );

    -- 02.2. Phòng, nhân sự, tài khoản và ca làm
    CREATE TABLE dbo.PhongKham (
        maPhong VARCHAR(20) NOT NULL CONSTRAINT DF_PhongKham_Ma
            DEFAULT ('PK' + RIGHT('000' + CONVERT(VARCHAR(3), NEXT VALUE FOR dbo.SeqPhongKham), 3)),
        tenPhong NVARCHAR(100) NOT NULL,
        trangThaiHoatDong BIT NOT NULL CONSTRAINT DF_PhongKham_HoatDong DEFAULT (1),
        CONSTRAINT PK_PhongKham PRIMARY KEY (maPhong),
        CONSTRAINT UQ_PhongKham_Ten UNIQUE (tenPhong),
        CONSTRAINT CK_PhongKham_Ma CHECK (
            (DATALENGTH(maPhong)=4 AND maPhong COLLATE Latin1_General_100_BIN2='P001')
            OR (DATALENGTH(maPhong)=5 AND maPhong COLLATE Latin1_General_100_BIN2 LIKE 'PK[0-9][0-9][0-9]'
                AND maPhong<>'PK000')),
        CONSTRAINT CK_PhongKham_ViTriHoatDong
            CHECK (trangThaiHoatDong = 0 OR maPhong IN ('PK001','PK002','PK003','P001')),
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
        maPhong VARCHAR(20) NOT NULL,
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
    CREATE INDEX IX_PhanCong_Phong_Ngay ON dbo.PhanCong(maPhong, ngayLam, caLam);

    -- 02.3. Bệnh nhân và hồ sơ bệnh án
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

    -- 02.4. Danh mục dịch vụ và giá theo nhóm răng
    CREATE TABLE dbo.DichVu (
        maDV VARCHAR(20) NOT NULL,
        tenDV NVARCHAR(150) NOT NULL,
        donViTinh NVARCHAR(30) NOT NULL,
        donGia DECIMAL(19,2) NOT NULL,
        thoiGianThucHien INT NOT NULL CONSTRAINT DF_DichVu_ThoiGian DEFAULT (45),
        moTa NVARCHAR(2000) NULL,
        dangApDung BIT NOT NULL CONSTRAINT DF_DichVu_ApDung DEFAULT (1),
        phamViRang VARCHAR(14) NOT NULL CONSTRAINT DF_DV_PhamViRang DEFAULT ('KHONG'),
        giaTheoNhomRang BIT NOT NULL CONSTRAINT DF_DV_GiaNhomRang DEFAULT (0),
        CONSTRAINT PK_DichVu PRIMARY KEY (maDV),
        CONSTRAINT CK_DichVu_Ten CHECK (LEN(LTRIM(RTRIM(tenDV))) > 0),
        CONSTRAINT CK_DichVu_DonVi CHECK (LEN(LTRIM(RTRIM(donViTinh))) > 0),
        CONSTRAINT CK_DichVu_Gia CHECK (donGia >= 0),
        CONSTRAINT CK_DichVu_ThoiGian CHECK (thoiGianThucHien > 0),
        CONSTRAINT CK_DV_PhamViRang CHECK (phamViRang IN ('KHONG', 'RANG', 'HAM', 'HAM_TUY_CHON'))
    );

    CREATE TABLE dbo.GiaDichVuNhomRang (
        maDV VARCHAR(20) NOT NULL REFERENCES dbo.DichVu(maDV),
        nhom VARCHAR(15) NOT NULL CHECK(nhom IN ('CUA','NANH','TIEN_HAM','HAM_LON')),
        donGia DECIMAL(19,2) NOT NULL CHECK(donGia>0 AND donGia=FLOOR(donGia)),
        dangApDung BIT NOT NULL,
        capNhatLuc DATETIME2 NOT NULL,
        CONSTRAINT PK_GiaDichVuNhomRang PRIMARY KEY(maDV,nhom)
    );

    -- 02.5. Lịch hẹn và dịch vụ dự kiến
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
        maDX VARCHAR(40) NULL, -- Khóa ngoại bổ sung sau khi tạo bảng đề xuất ở file 03.
        maBuoiDieuTri VARCHAR(40) NULL, -- Khóa ngoại bổ sung sau khi tạo bảng buổi ở file 03.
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
    CREATE INDEX IX_LichHen_NhaSi_Ngay ON dbo.LichHen(maNhaSi, ngayHen, gioBatDau);
    CREATE INDEX IX_LichHen_SDT_Ngay ON dbo.LichHen(soDienThoai, ngayHen);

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

    -- 02.6. Kiểm tra khung giờ, vai trò tại vị trí và tối đa hai ca mỗi ngày
    EXEC sys.sp_executesql N'CREATE OR ALTER VIEW dbo.V_KhungCaLam
AS
    SELECT caLam, CONVERT(TIME(0), dau) AS gioBatDau, CONVERT(TIME(0), cuoi) AS gioKetThuc
    FROM (VALUES (''SANG'', ''08:00'', ''12:00''), (''CHIEU'', ''13:00'', ''17:00''),
                 (''TOI'', ''18:00'', ''22:00'')) k(caLam, dau, cuoi);';

    EXEC sys.sp_executesql N'CREATE OR ALTER VIEW dbo.V_CaKhamDuNhanSu
AS
    SELECT MIN(CASE WHEN n.chucVu = ''NHA_SI'' THEN pc.maPC END) AS maPC,
           MIN(CASE WHEN n.chucVu = ''NHA_SI'' THEN n.maNV END) AS maNhaSi,
           pc.maPhong, pc.ngayLam, pc.caLam, k.gioBatDau, k.gioKetThuc
    FROM dbo.PhanCong pc
    JOIN dbo.NhanVien n ON n.maNV = pc.maNV AND n.trangThaiLamViec = 1 AND n.chucVu IN (''NHA_SI'', ''Y_TA'')
    JOIN dbo.PhongKham p ON p.maPhong = pc.maPhong AND p.trangThaiHoatDong = 1
    JOIN dbo.V_KhungCaLam k ON k.caLam = pc.caLam AND k.gioBatDau = pc.gioBatDau AND k.gioKetThuc = pc.gioKetThuc
    WHERE pc.maPhong IN (''PK001'', ''PK002'', ''PK003'')
    GROUP BY pc.maPhong, pc.ngayLam, pc.caLam, k.gioBatDau, k.gioKetThuc
    HAVING COUNT_BIG(*) = 2 AND COUNT_BIG(CASE WHEN n.chucVu = ''NHA_SI'' THEN 1 END) = 1;';

    EXEC sys.sp_executesql N'CREATE OR ALTER TRIGGER dbo.TR_PhanCong_BaCa
ON dbo.PhanCong
AFTER INSERT, UPDATE, DELETE
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @Doi TABLE (
        maPC VARCHAR(40) PRIMARY KEY,
        maNV VARCHAR(20),
        maPhong VARCHAR(20),
        ngayLam DATE,
        caLam VARCHAR(10),
        gioBatDau TIME(0),
        gioKetThuc TIME(0)
    );
    INSERT @Doi(maPC, maNV, maPhong, ngayLam, caLam, gioBatDau, gioKetThuc)
    SELECT i.maPC, i.maNV, i.maPhong, i.ngayLam, i.caLam, i.gioBatDau, i.gioKetThuc
    FROM inserted i LEFT JOIN deleted d ON d.maPC = i.maPC
    WHERE d.maPC IS NULL OR EXISTS (
        SELECT i.maNV, i.maPhong, i.ngayLam, i.caLam, i.gioBatDau, i.gioKetThuc
        EXCEPT
        SELECT d.maNV, d.maPhong, d.ngayLam, d.caLam, d.gioBatDau, d.gioKetThuc
    );

    IF EXISTS (
        SELECT 1 FROM deleted cu
        JOIN dbo.NhanVien yt ON yt.maNV = cu.maNV AND yt.chucVu = ''Y_TA''
        JOIN dbo.V_KhungCaLam k ON k.caLam = cu.caLam AND k.gioBatDau = cu.gioBatDau
                              AND k.gioKetThuc = cu.gioKetThuc
        JOIN dbo.PhanCong ns WITH (HOLDLOCK) ON ns.maPhong = cu.maPhong AND ns.ngayLam = cu.ngayLam
                            AND ns.caLam = cu.caLam AND ns.gioBatDau = cu.gioBatDau AND ns.gioKetThuc = cu.gioKetThuc
        JOIN dbo.LichHen lh WITH (HOLDLOCK) ON lh.maPC = ns.maPC AND lh.trangThai IN (''CHO_XAC_NHAN'', ''DA_XAC_NHAN'')
        WHERE NOT EXISTS (SELECT 1 FROM inserted i WHERE i.maPC = cu.maPC AND i.maNV = cu.maNV
                          AND i.maPhong = cu.maPhong AND i.ngayLam = cu.ngayLam AND i.caLam = cu.caLam
                          AND i.gioBatDau = cu.gioBatDau AND i.gioKetThuc = cu.gioKetThuc)
          AND NOT EXISTS (SELECT 1 FROM dbo.V_CaKhamDuNhanSu ca WITH (HOLDLOCK) WHERE ca.maPC = ns.maPC)
    )
        THROW 52107, N''Ca này còn lịch chờ tiếp nhận. Chuyển lịch hẹn hoặc xếp người thay trước khi bỏ y tá.'', 1;

    IF NOT EXISTS (SELECT 1 FROM @Doi) RETURN;
    IF EXISTS (SELECT 1 FROM @Doi d WHERE NOT EXISTS (
        SELECT 1 FROM dbo.V_KhungCaLam k WHERE k.caLam = d.caLam
        AND k.gioBatDau = d.gioBatDau AND k.gioKetThuc = d.gioKetThuc
    ))
        THROW 52101, N''Phân công phải theo đúng khung giờ cố định của ca sáng, chiều hoặc tối.'', 1;

    IF EXISTS (
        SELECT 1 FROM @Doi d JOIN dbo.NhanVien n WITH (UPDLOCK, HOLDLOCK) ON n.maNV = d.maNV
        LEFT JOIN dbo.PhongKham p WITH (UPDLOCK, HOLDLOCK) ON p.maPhong = d.maPhong
        WHERE n.trangThaiLamViec <> 1 OR p.maPhong IS NULL OR p.trangThaiHoatDong <> 1
           OR NOT ((n.chucVu = ''LE_TAN'' AND d.maPhong = ''P001'')
               OR (n.chucVu IN (''NHA_SI'',''Y_TA'') AND d.maPhong IN (''PK001'',''PK002'',''PK003'')))
    )
        THROW 52102, N''Phân công nhân viên đang làm việc theo đúng vị trí P001 hoặc PK001–PK003.'', 1;

    IF EXISTS (
        SELECT 1 FROM dbo.PhanCong pc WITH (UPDLOCK, HOLDLOCK)
        JOIN (SELECT DISTINCT maNV, ngayLam FROM @Doi) d ON d.maNV = pc.maNV AND d.ngayLam = pc.ngayLam
        GROUP BY pc.maNV, pc.ngayLam HAVING COUNT_BIG(*) > 2
    )
        THROW 52103, N''Mỗi nhân viên được làm tối đa 2 ca mỗi ngày.'', 1;

    IF EXISTS (
        SELECT 1 FROM @Doi d JOIN dbo.PhanCong pc WITH (UPDLOCK, HOLDLOCK)
          ON pc.maNV = d.maNV AND pc.ngayLam = d.ngayLam AND pc.maPC <> d.maPC
        WHERE pc.gioBatDau < d.gioKetThuc AND pc.gioKetThuc > d.gioBatDau
    )
        THROW 52104, N''Nhân viên đã có phân công trùng giờ.'', 1;

    IF EXISTS (
        SELECT 1 FROM @Doi d JOIN dbo.PhanCong pc WITH (UPDLOCK, HOLDLOCK)
          ON pc.maPhong = d.maPhong AND pc.ngayLam = d.ngayLam AND pc.maPC <> d.maPC
        JOIN dbo.NhanVien n ON n.maNV = d.maNV
        JOIN dbo.NhanVien cu ON cu.maNV = pc.maNV AND cu.chucVu = n.chucVu
        WHERE pc.caLam = d.caLam OR (pc.gioBatDau < d.gioKetThuc AND pc.gioKetThuc > d.gioBatDau)
    )
        THROW 52105, N''Mỗi vị trí chỉ có một nhân viên cùng chức vụ trong một ca.'', 1;
END;';

    EXEC sys.sp_executesql N'CREATE OR ALTER TRIGGER dbo.TR_LichHen_CaDuNhanSu
ON dbo.LichHen
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    IF EXISTS (
        SELECT 1 FROM inserted i LEFT JOIN deleted d ON d.maLH = i.maLH
        WHERE i.trangThai IN (''CHO_XAC_NHAN'', ''DA_XAC_NHAN'')
          AND (d.maLH IS NULL OR d.trangThai = ''DA_HUY'' OR EXISTS (
              SELECT i.maPC, i.maNhaSi, i.ngayHen, i.gioBatDau, i.gioKetThuc
              EXCEPT
              SELECT d.maPC, d.maNhaSi, d.ngayHen, d.gioBatDau, d.gioKetThuc
          ))
          AND NOT EXISTS (
              SELECT 1 FROM dbo.V_CaKhamDuNhanSu ca WITH (HOLDLOCK)
              WHERE ca.maPC = i.maPC AND ca.maNhaSi = i.maNhaSi AND ca.ngayLam = i.ngayHen
                AND i.gioBatDau >= ca.gioBatDau AND i.gioKetThuc <= ca.gioKetThuc
          )
    )
        THROW 52108, N''Lịch hẹn phải nằm trong ca có đủ nha sĩ và y tá.'', 1;
END;';

    EXEC sys.sp_executesql N'CREATE OR ALTER TRIGGER dbo.TR_NhanVien_BaoVePhanCong
ON dbo.NhanVien
AFTER UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    IF NOT (UPDATE(chucVu) OR UPDATE(trangThaiLamViec)) RETURN;
    DECLARE @Luc DATETIME2(0) = DATEADD(HOUR, 7, SYSUTCDATETIME());
    IF EXISTS (
        SELECT 1 FROM inserted i JOIN deleted d ON d.maNV = i.maNV
        JOIN dbo.PhanCong pc WITH (UPDLOCK, HOLDLOCK) ON pc.maNV = i.maNV
        WHERE (i.chucVu <> d.chucVu OR (d.trangThaiLamViec = 1 AND i.trangThaiLamViec = 0))
          AND (pc.ngayLam > CONVERT(DATE, @Luc)
            OR (pc.ngayLam = CONVERT(DATE, @Luc) AND pc.gioKetThuc > CONVERT(TIME(0), @Luc)))
    )
        THROW 52106, N''Xử lý các ca chưa kết thúc trước khi đổi chức vụ hoặc ngừng nhân viên.'', 1;
END;';

    COMMIT TRANSACTION;
    PRINT N'Đã tạo danh mục, nhân sự, bệnh nhân và lịch hẹn. Tiếp tục với file 03.';
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
