/* 06 | DEMO NGHIỆP VỤ 02–10/12/2026
   Chạy sau file 05. Lịch demo luân phiên giữa ba phòng khám và bàn lễ tân.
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
    THROW 52070, N'Chọn đúng database tạo mới và kết thúc transaction đang mở.', 1;

IF OBJECT_ID(N'dbo.SeqPhongKham', N'SO') IS NULL
   OR OBJECT_ID(N'dbo.ThanhToan', N'U') IS NULL
   OR COL_LENGTH(N'dbo.LichHen', N'maBuoiDieuTri') IS NULL
   OR OBJECT_ID(N'dbo.TR_PhanCong_BaCa', N'TR') IS NULL
   OR OBJECT_ID(N'dbo.V_CaKhamDuNhanSu', N'V') IS NULL
    THROW 52071, N'Cần tạo schema và nạp danh mục nền bằng các file 01–05 trước.', 1;

-- 06.1. Ngày demo, phòng thực hành và nhân sự
DECLARE @Dau DATE = '20261202', @Cuoi DATE = '20261210';
DECLARE @KhungCa TABLE (ca VARCHAR(10) PRIMARY KEY, thuTu INT, dau TIME(0), cuoi TIME(0));
INSERT @KhungCa(ca, thuTu, dau, cuoi)
SELECT caLam, ROW_NUMBER() OVER (ORDER BY gioBatDau) - 1, gioBatDau, gioKetThuc
FROM dbo.V_KhungCaLam;

DECLARE @NhanVien TABLE (
    stt INT PRIMARY KEY, hoTen NVARCHAR(120), gioiTinh NVARCHAR(10), ngaySinh DATE, chucVu VARCHAR(25),
    email VARCHAR(254), sdt VARCHAR(10), maNV VARCHAR(20)
);
INSERT @NhanVien(stt,hoTen,gioiTinh,ngaySinh,chucVu) VALUES
    (1,N'Nguyễn Thành Trung',N'Nam','19840316','NHAN_VIEN_QUAN_LY'),
    (2,N'Trần Thị Ngọc Mai',N'Nữ','19971102','LE_TAN'),
    (3,N'Lê Thị Phương Thảo',N'Nữ','19990621','LE_TAN'),
    (4,N'Phạm Minh Đức',N'Nam','19870618','NHA_SI'),
    (5,N'Huỳnh Thị Bảo Ngọc',N'Nữ','19901125','NHA_SI'),
    (6,N'Võ Hoàng Nam',N'Nam','19890811','NHA_SI'),
    (7,N'Đặng Thu Hương',N'Nữ','19910409','NHA_SI'),
    (8,N'Bùi Quốc Huy',N'Nam','19881028','NHA_SI'),
    (9,N'Đỗ Thị Thanh Hà',N'Nữ','19980824','Y_TA'),
    (10,N'Phan Ngọc Linh',N'Nữ','19991207','Y_TA'),
    (11,N'Vũ Anh Tuấn',N'Nam','19960613','Y_TA'),
    (12,N'Hồ Thị Khánh Vân',N'Nữ','20000310','Y_TA'),
    (13,N'Trương Thị Mỹ Duyên',N'Nữ','19951016','Y_TA');
UPDATE @NhanVien SET email=CONCAT('d261202.nv',stt,'@example.invalid'),
    sdt=CONCAT('09026129',RIGHT(CONCAT('0',stt),2));

-- 06.2. Danh sách bệnh nhân và khách chưa có hồ sơ
DECLARE @BenhNhan TABLE (
    stt INT PRIMARY KEY, hoTen NVARCHAR(120), nu BIT, ngaySinh DATE, sdt VARCHAR(10), maBN VARCHAR(20)
);
INSERT @BenhNhan(stt,hoTen,nu,ngaySinh) VALUES
    (1,N'Nguyễn Văn Bình',0,'19880915'), (2,N'Trần Minh Anh',1,'20010521'), (3,N'Lê Gia Bảo',0,'19980922'),
    (4,N'Phạm Thu Hà',1,'19931206'), (5,N'Hoàng Đức Huy',0,'19870407'), (6,N'Huỳnh Ngọc Lan',1,'19950612'),
    (7,N'Võ Thành Đạt',0,'19931124'), (8,N'Đặng Bích Ngọc',1,'19920718'), (9,N'Bùi Nhật Minh',0,'19981028'),
    (10,N'Đỗ Quỳnh Anh',1,'20000821'), (11,N'Phan Hoàng Phúc',0,'19980710'), (12,N'Vũ Diệu Linh',1,'19970412'),
    (13,N'Hồ Minh Triết',0,'19921030'), (14,N'Ngô Thùy Dương',1,'20021108'), (15,N'Lý Mạnh Cường',0,'19850513'),
    (16,N'Mai Thanh Vân',1,'19941219'), (17,N'Trương Hải Đăng',0,'20000519'), (18,N'Cao Hồng Nhung',1,'19910304'),
    (19,N'Nguyễn Anh Dũng',0,'19880909'), (20,N'Trần Bảo Trâm',1,'19960923'), (21,N'Lê Quang Huy',0,'19930929'),
    (22,N'Phạm Yến Nhi',1,'20010830'), (23,N'Hoàng Quốc Bảo',0,'19970721'), (24,N'Huỳnh Mai Phương',1,'19950608'),
    (25,N'Võ Tuấn Kiệt',0,'19950911'), (26,N'Đặng Kim Ngân',1,'19990817'), (27,N'Bùi Minh Quân',0,'19920215'),
    (28,N'Đỗ Khánh Chi',1,'20000213'), (29,N'Phan Đức Anh',0,'20011010'), (30,N'Vũ Thu Trang',1,'19900109'),
    (31,N'Hồ Thành Công',0,'19870712'), (32,N'Ngô Hoài An',1,'19980516'), (33,N'Lý Thanh Tùng',0,'19920309');
UPDATE @BenhNhan SET sdt=CONCAT('09126129',RIGHT(CONCAT('0',stt),2));

-- 06.3. Lịch hẹn theo ngày và mốc nghiệp vụ
-- Mốc 0: có hồ sơ, 1: khách mới, 2: hủy, 3: chờ khám, 4: đang khám,
-- 5: chờ lập hóa đơn, 6: chờ thanh toán, 7: đã thu tiền mặt, 8: đã thu chuyển khoản.
DECLARE @Lich TABLE (
    stt INT PRIMARY KEY, sttBN INT, ngay DATE, sttNS INT, gio TIME(0), maDV VARCHAR(20), moc INT,
    maLH VARCHAR(30), maPC VARCHAR(40), gioHet TIME(0)
);
INSERT @Lich(stt,sttBN,ngay,sttNS,gio,maDV,moc) VALUES
    (1,1,'20261202',7,'18:30','DV001',0), (2,2,'20261202',8,'20:45','DV001',1),
    (3,3,'20261202',6,'15:30','DV002',2), (4,4,'20261202',4,'14:15','DV001',3),
    (5,5,'20261202',5,'14:30','DV001',4), (6,6,'20261202',6,'08:30','DV001',5),
    (7,7,'20261202',7,'09:00','DV002',6), (8,8,'20261202',8,'09:30','DV002',7),
    (9,9,'20261202',4,'18:15','DV002',8),
    (10,10,'20261203',5,'09:00','DV001',0), (11,11,'20261203',6,'10:15','DV002',0), (12,12,'20261203',7,'15:00','DV003',0),
    (13,13,'20261204',6,'09:00','DV002',0), (14,14,'20261204',7,'10:15','DV001',0), (15,15,'20261204',8,'15:00','DV004',0),
    (16,16,'20261205',7,'09:00','DV003',0), (17,17,'20261205',8,'10:15','DV002',0), (18,18,'20261205',4,'15:00','DV001',0),
    (19,19,'20261206',8,'09:00','DV001',0), (20,20,'20261206',4,'10:15','DV002',0), (21,21,'20261206',5,'15:00','DV005',0),
    (22,22,'20261207',4,'09:00','DV002',0), (23,23,'20261207',5,'10:15','DV001',0), (24,24,'20261207',6,'15:00','DV003',0),
    (25,25,'20261208',5,'09:00','DV001',0), (26,26,'20261208',6,'10:15','DV002',0), (27,27,'20261208',7,'15:00','DV004',0),
    (28,28,'20261209',6,'09:00','DV002',0), (29,29,'20261209',7,'10:15','DV001',0), (30,30,'20261209',8,'15:00','DV003',0),
    (31,31,'20261210',7,'09:00','DV001',0), (32,32,'20261210',8,'10:15','DV002',0), (33,33,'20261210',4,'15:00','DV005',0),
    (34,8,'20261208',8,'16:30','DV002',0);

BEGIN TRY
    BEGIN TRANSACTION;
    DECLARE @khoa INT;
    EXEC @khoa=sys.sp_getapplock @Resource=N'DentaFlow:GhiNghiepVu', @LockMode='Exclusive',
        @LockOwner='Transaction', @LockTimeout=10000;
    IF @khoa < 0 THROW 51903, N'Ứng dụng đang ghi dữ liệu. Hãy chạy lại sau.', 1;

    IF EXISTS (
        SELECT 1 FROM @Lich l LEFT JOIN dbo.DichVu d ON d.maDV=l.maDV AND d.dangApDung=1
        WHERE d.maDV IS NULL OR NOT EXISTS (
            SELECT 1 FROM @KhungCa k
            WHERE l.gio >= k.dau AND DATEDIFF(MINUTE, l.gio, k.cuoi) >= d.thoiGianThucHien
        )
    )
        THROW 51904, N'Cần DV001–DV005 đang áp dụng và thời lượng vừa các ca mẫu.', 1;
    IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE maDV='DV002' AND donGia>0 AND donGia=FLOOR(donGia)
                   AND phamViRang IN ('KHONG','HAM_TUY_CHON'))
        THROW 51905, N'DV002 cần mức giá nguyên dương và phạm vi phù hợp với phác đồ mẫu.', 1;

    -- 06.4. Xác minh ba phòng và bàn lễ tân, sau đó cấp tài khoản demo
    IF EXISTS (
        SELECT 1 FROM (VALUES ('PK001'),('PK002'),('PK003'),('P001')) x(maPhong)
        LEFT JOIN dbo.PhongKham p ON p.maPhong=x.maPhong AND p.trangThaiHoatDong=1
        WHERE p.maPhong IS NULL
    )
        THROW 51906, N'Cần đủ PK001, PK002, PK003 và P001 đang hoạt động trước khi nạp demo.', 1;
    DECLARE @i INT = 1;
    DECLARE @nv VARCHAR(20),@so BIGINT,@email VARCHAR(254);
    SET @i=1;
    WHILE @i<=13
    BEGIN
        SELECT @email=email FROM @NhanVien WHERE stt=@i;
        IF (SELECT COUNT(*) FROM dbo.NhanVien WHERE email=@email)>1
            THROW 51907, N'Email nhận diện nhân viên demo bị trùng.', 1;
        SET @nv=(SELECT maNV FROM dbo.NhanVien WHERE email=@email);
        IF @nv IS NULL
        BEGIN
            SET @so=NEXT VALUE FOR dbo.SeqNhanVien;
            SET @nv=CONCAT('NV',FORMAT(@so,'000','en-US'));
            IF EXISTS (SELECT 1 FROM dbo.NhanVien WHERE maNV=@nv)
                THROW 51908, N'Sequence nhân viên trùng với mã đã có.', 1;
            INSERT dbo.NhanVien(maNV,hoTen,gioiTinh,ngaySinh,soDienThoai,chucVu,email)
            SELECT @nv,hoTen,gioiTinh,ngaySinh,sdt,chucVu,email FROM @NhanVien WHERE stt=@i;
            INSERT dbo.TaiKhoan(maTaiKhoan,maNV,tenDangNhap,matKhau)
            VALUES (CONCAT('TK',SUBSTRING(@nv,3,18)),@nv,@nv,N'DentaFlowDemo2026!');
        END;
        IF NOT EXISTS (SELECT 1 FROM dbo.NhanVien n JOIN dbo.TaiKhoan t ON t.maNV=n.maNV
                      JOIN @NhanVien m ON m.stt=@i AND m.chucVu=n.chucVu
                      WHERE n.maNV=@nv AND n.trangThaiLamViec=1 AND t.trangThaiHoatDong=1)
            THROW 51909, N'Nhân viên demo đã đổi chức vụ, thiếu tài khoản hoặc ngừng hoạt động.', 1;
        UPDATE @NhanVien SET maNV=@nv WHERE stt=@i;
        SET @i+=1;
    END;

    -- 06.5. Lịch nha sĩ theo ngày, ca và thứ tự phòng PK001 đến PK003
    DECLARE @Truc TABLE (
        ngay DATE, ca VARCHAR(10), nhaSiPhong1 INT, nhaSiPhong2 INT, nhaSiPhong3 INT,
        PRIMARY KEY (ngay, ca)
    );
    INSERT @Truc VALUES
        ('20261202','SANG',6,7,8), ('20261202','CHIEU',4,5,6), ('20261202','TOI',4,7,8),
        ('20261203','SANG',5,6,4), ('20261203','CHIEU',8,4,7), ('20261203','TOI',6,7,8),
        ('20261204','SANG',6,7,4), ('20261204','CHIEU',4,5,8), ('20261204','TOI',7,8,5),
        ('20261205','SANG',7,8,4), ('20261205','CHIEU',5,6,4), ('20261205','TOI',8,5,6),
        ('20261206','SANG',8,4,5), ('20261206','CHIEU',6,7,5), ('20261206','TOI',4,6,7),
        ('20261207','SANG',4,5,6), ('20261207','CHIEU',7,8,6), ('20261207','TOI',5,7,8),
        ('20261208','SANG',5,6,4), ('20261208','CHIEU',8,4,7), ('20261208','TOI',6,7,8),
        ('20261209','SANG',6,7,4), ('20261209','CHIEU',4,5,8), ('20261209','TOI',7,8,5),
        ('20261210','SANG',7,8,4), ('20261210','CHIEU',5,6,4), ('20261210','TOI',8,5,6);

    -- Mỗi phòng có một nha sĩ và một y tá. Hai lễ tân luân phiên tại P001.
    DECLARE @Ca TABLE (maPC VARCHAR(40) PRIMARY KEY, maNV VARCHAR(20), maPhong VARCHAR(20),
        ngay DATE, ca VARCHAR(10), dau TIME(0), cuoi TIME(0));
    INSERT @Ca(maPC, maNV, maPhong, ngay, ca, dau, cuoi)
    SELECT CONCAT('PC-', t.ca, '-', CONVERT(CHAR(8), t.ngay, 112), '-', n.maNV),
           n.maNV, p.maPhong, t.ngay, t.ca, k.dau, k.cuoi
    FROM @Truc t JOIN @KhungCa k ON k.ca = t.ca
    CROSS APPLY (VALUES ('PK001',0,t.nhaSiPhong1), ('PK002',1,t.nhaSiPhong2),
                        ('PK003',2,t.nhaSiPhong3)) p(maPhong, thuTu, sttNhaSi)
    CROSS APPLY (VALUES (p.sttNhaSi), (9 + (DATEDIFF(DAY, @Dau, t.ngay) + k.thuTu*3 + p.thuTu) % 5)) m(stt)
    JOIN @NhanVien n ON n.stt = m.stt
    UNION ALL
    SELECT CONCAT('PC-', t.ca, '-', CONVERT(CHAR(8), t.ngay, 112), '-', n.maNV),
           n.maNV, 'P001', t.ngay, t.ca, k.dau, k.cuoi
    FROM @Truc t JOIN @KhungCa k ON k.ca = t.ca
    JOIN @NhanVien n ON n.stt = 2 + (DATEDIFF(DAY, @Dau, t.ngay) + k.thuTu) % 2;

    IF EXISTS (
        SELECT 1 FROM @Ca m JOIN dbo.PhanCong p ON p.maPC = m.maPC
        WHERE p.maNV <> m.maNV OR ISNULL(p.maPhong, '') <> m.maPhong OR p.ngayLam <> m.ngay
           OR p.caLam <> m.ca OR p.gioBatDau <> m.dau OR p.gioKetThuc <> m.cuoi
    )
        THROW 51910, N'Ca demo đã lưu theo lịch khác. Nạp bộ ba ca trên database mới để giữ lịch đã ghi nhận.', 1;

    INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam,noiDungCongViec)
    SELECT c.maPC,c.maNV,c.maPhong,c.ngay,c.dau,c.cuoi,c.ca,
           CASE n.chucVu WHEN 'NHA_SI' THEN N'Khám và điều trị nha khoa'
                WHEN 'Y_TA' THEN N'Hỗ trợ khám và chuẩn bị dụng cụ' ELSE N'Tiếp nhận và thu ngân' END
    FROM @Ca c JOIN @NhanVien n ON n.maNV=c.maNV
    WHERE NOT EXISTS (SELECT 1 FROM dbo.PhanCong p WHERE p.maPC=c.maPC);

    IF EXISTS (
        SELECT 1 FROM @Ca c JOIN @NhanVien n ON n.maNV = c.maNV AND n.chucVu = 'NHA_SI'
        WHERE NOT EXISTS (SELECT 1 FROM dbo.V_CaKhamDuNhanSu v WHERE v.maPC = c.maPC)
    )
        THROW 51930, N'Mỗi phòng khám của ca demo cần đủ một nha sĩ và một y tá.', 1;

    -- 06.6. Nạp bệnh nhân và hồ sơ bệnh án
    -- Khách chưa có hồ sơ giữ maBN rỗng để thực hành tiếp nhận khách mới.
    SET @i=1;
    WHILE @i<=33
    BEGIN
        IF @i<>2 OR EXISTS (SELECT 1 FROM dbo.LichHen WHERE maLH='LH-D2612-002' AND maBN IS NOT NULL)
        BEGIN
            DECLARE @bn VARCHAR(20);
            SET @bn=(SELECT b.maBN FROM dbo.BenhNhan b JOIN @BenhNhan m ON m.stt=@i AND m.sdt=b.soDienThoai);
            IF @bn IS NULL
            BEGIN
                SELECT @so=ISNULL(MAX(soCuoi),0) FROM dbo.BoDemTheoNgay
                WHERE loaiSo='BENH_NHAN_THANG' AND ngay='20261201';
                SELECT @so=CASE WHEN MAX(TRY_CONVERT(BIGINT,SUBSTRING(maBN,7,14)))>@so
                    THEN MAX(TRY_CONVERT(BIGINT,SUBSTRING(maBN,7,14))) ELSE @so END
                FROM dbo.BenhNhan WHERE maBN LIKE 'BN2612%';
                SET @so+=1;
                IF @so>2147483647 THROW 51911, N'Bộ đếm bệnh nhân vượt giới hạn.', 1;
                UPDATE dbo.BoDemTheoNgay SET soCuoi=@so WHERE loaiSo='BENH_NHAN_THANG' AND ngay='20261201';
                IF @@ROWCOUNT=0 INSERT dbo.BoDemTheoNgay VALUES ('BENH_NHAN_THANG','20261201',@so);
                SET @bn=CONCAT('BN2612',FORMAT(@so,'0000','en-US'));
                INSERT dbo.BenhNhan(maBN,hoTen,gioiTinh,ngaySinh,soDienThoai,diaChi)
                SELECT @bn,hoTen,1-nu,ngaySinh,sdt,N'TP. Hồ Chí Minh' FROM @BenhNhan WHERE stt=@i;
                INSERT dbo.HoSoBenhAn(maHSBA,maBN,ngayTao,ngayCapNhatGanNhat)
                VALUES (CONCAT('HS',SUBSTRING(@bn,3,18)),@bn,@Dau,@Dau);
            END
            ELSE IF @i<>2 AND NOT EXISTS (SELECT 1 FROM dbo.BenhNhan b JOIN @BenhNhan m ON m.stt=@i
                    WHERE b.maBN=@bn AND b.hoTen=m.hoTen AND b.ngaySinh=m.ngaySinh)
                THROW 51912, N'SĐT mẫu đang thuộc hồ sơ khác.', 1;
            UPDATE @BenhNhan SET maBN=@bn WHERE stt=@i;
        END
        ELSE IF EXISTS (SELECT 1 FROM dbo.BenhNhan b JOIN @BenhNhan m ON m.stt=@i AND m.sdt=b.soDienThoai)
            THROW 51912, N'SĐT của khách mới mẫu đang thuộc hồ sơ khác.', 1;
        SET @i+=1;
    END;

    UPDATE l SET maLH=CONCAT('LH-D2612-',FORMAT(l.stt,'000','en-US')),maPC=c.maPC,
                 gioHet=DATEADD(MINUTE,d.thoiGianThucHien,l.gio)
    FROM @Lich l JOIN @NhanVien n ON n.stt=l.sttNS JOIN dbo.DichVu d ON d.maDV=l.maDV
    JOIN @Ca c ON c.maNV=n.maNV AND c.ngay=l.ngay AND l.gio>=c.dau
        AND DATEDIFF(MINUTE,l.gio,c.cuoi)>=d.thoiGianThucHien;
    IF EXISTS (SELECT 1 FROM @Lich WHERE maPC IS NULL)
        THROW 51913, N'Lịch mẫu không thuộc ca đã phân công.', 1;

    -- 06.7. Lịch hẹn và dịch vụ dự kiến
    DECLARE @LichMoi TABLE (maLH VARCHAR(30) PRIMARY KEY);
    IF EXISTS (SELECT 1 FROM @Lich l JOIN @BenhNhan b ON b.stt=l.sttBN JOIN dbo.LichHen h ON h.maLH=l.maLH
               WHERE h.soDienThoai<>b.sdt)
        THROW 51914, N'Mã lịch demo đang thuộc khách khác.', 1;
    IF EXISTS (SELECT 1 FROM @Lich l JOIN @NhanVien n ON n.stt=l.sttNS JOIN @BenhNhan b ON b.stt=l.sttBN
               JOIN @Ca duKien ON duKien.maPC=l.maPC
               JOIN dbo.PhanCong c ON c.maPC=l.maPC
               WHERE NOT EXISTS (SELECT 1 FROM dbo.LichHen h WHERE h.maLH=l.maLH)
                 AND (c.maNV<>n.maNV OR c.maPhong IS NULL OR c.maPhong<>duKien.maPhong OR c.ngayLam<>l.ngay
                   OR c.gioBatDau>l.gio OR c.gioKetThuc<l.gioHet OR (l.moc<>2 AND EXISTS (
                       SELECT 1 FROM dbo.LichHen h WHERE h.ngayHen=l.ngay AND h.trangThai<>'DA_HUY'
                       AND (h.maNhaSi=n.maNV OR h.soDienThoai=b.sdt) AND h.gioBatDau<l.gioHet AND h.gioKetThuc>l.gio))))
        THROW 51915, N'Lịch demo trùng giờ nha sĩ/SĐT hoặc ca đã đổi.', 1;

    INSERT dbo.LichHen(maLH,maBN,maNhaSi,maPC,ngayHen,gioBatDau,gioKetThuc,lyDoKham,ghiChu,trangThai,hoTen,soDienThoai)
    OUTPUT inserted.maLH INTO @LichMoi
    SELECT l.maLH,b.maBN,n.maNV,l.maPC,l.ngay,l.gio,l.gioHet,d.tenDV,N'DEMO_NGHIEP_VU_20261202',
           CASE WHEN l.moc>=3 THEN 'DA_DEN' WHEN l.moc=2 THEN 'DA_HUY' ELSE 'CHO_XAC_NHAN' END,b.hoTen,b.sdt
    FROM @Lich l JOIN @BenhNhan b ON b.stt=l.sttBN JOIN @NhanVien n ON n.stt=l.sttNS JOIN dbo.DichVu d ON d.maDV=l.maDV
    WHERE NOT EXISTS (SELECT 1 FROM dbo.LichHen h WHERE h.maLH=l.maLH);
    INSERT dbo.LichHenDichVu(maLH,maDV,tenDuKien,thoiLuongDuKien,thuTu)
    SELECT l.maLH,l.maDV,d.tenDV,d.thoiGianThucHien,1
    FROM @Lich l JOIN @LichMoi m ON m.maLH=l.maLH JOIN dbo.DichVu d ON d.maDV=l.maDV;

    -- 06.8. Phiếu khám, dịch vụ thực hiện và tình trạng răng
    DECLARE @Phieu TABLE (stt INT PRIMARY KEY, maPhieu VARCHAR(20), maBN VARCHAR(20), nhaSi VARCHAR(20),
        maPhong VARCHAR(20), sttKham INT, lucHen DATETIME2(0), lucXong DATETIME2(0));
    SELECT @so=ISNULL(MAX(soCuoi),0) FROM dbo.BoDemTheoNgay WHERE loaiSo='STT_KHAM' AND ngay=@Dau;
    SELECT @so=CASE WHEN MAX(soThuTu)>@so THEN MAX(soThuTu) ELSE @so END FROM dbo.PhieuKham WHERE ngayCapSo=@Dau;
    IF @so+6>2147483647 THROW 51916, N'Số thứ tự khám vượt giới hạn.', 1;
    INSERT @Phieu
    SELECT l.stt,CONCAT('PKD2612',FORMAT(l.stt,'000','en-US')),b.maBN,n.maNV,c.maPhong,
           @so+ROW_NUMBER() OVER(ORDER BY l.gio,l.stt),t.lucHen,DATEADD(MINUTE,DATEDIFF(MINUTE,l.gio,l.gioHet),t.lucHen)
    FROM @Lich l JOIN @LichMoi m ON m.maLH=l.maLH JOIN @BenhNhan b ON b.stt=l.sttBN JOIN @NhanVien n ON n.stt=l.sttNS
    JOIN @Ca c ON c.maPC=l.maPC
    CROSS APPLY (VALUES (DATEADD(MINUTE,DATEDIFF(MINUTE,CONVERT(TIME,'00:00'),l.gio),CONVERT(DATETIME2(0),l.ngay)))) t(lucHen)
    WHERE l.moc>=3;
    IF EXISTS (SELECT 1 FROM @Phieu)
    BEGIN
        SET @so=(SELECT MAX(sttKham) FROM @Phieu);
        UPDATE dbo.BoDemTheoNgay SET soCuoi=@so WHERE loaiSo='STT_KHAM' AND ngay=@Dau;
        IF @@ROWCOUNT=0 INSERT dbo.BoDemTheoNgay VALUES ('STT_KHAM',@Dau,@so);
    END;

    INSERT dbo.PhieuKham(maPhieuKham,maBN,maLH,maNhaSi,maPhong,maPC,thoiDiemTiepNhan,
        thoiDiemBatDau,thoiDiemHoanTat,ngayKham,lyDo,trangThaiKham,soThuTu,ngayCapSo,tinhTrangLamSan,chanDoanNhapTay,chanDoan)
    SELECT p.maPhieu,p.maBN,l.maLH,p.nhaSi,p.maPhong,l.maPC,DATEADD(MINUTE,-10,p.lucHen),
           CASE WHEN l.moc>=4 THEN p.lucHen END,CASE WHEN l.moc>=5 THEN p.lucXong END,
           l.ngay,d.tenDV,CASE l.moc WHEN 3 THEN 'CHO_KHAM' WHEN 4 THEN 'DANG_KHAM' ELSE 'DA_KHAM' END,
           p.sttKham,l.ngay,
           CASE WHEN l.moc>=4 THEN N'Kiểm tra tình trạng răng miệng.' END,
           CASE WHEN l.moc>=5 THEN N'Cần theo dõi vệ sinh răng miệng định kỳ.' END,
           CASE WHEN l.moc>=5 THEN N'Cần theo dõi vệ sinh răng miệng định kỳ.' END
    FROM @Phieu p JOIN @Lich l ON l.stt=p.stt JOIN dbo.DichVu d ON d.maDV=l.maDV;
    INSERT dbo.ChiTietPhieuKham(maCTPK,maPhieuKham,maDV,soLuong,donGiaApDung,ghiChu,daThucHien,
        tenDichVuKhiKham,donViKhiKham)
    SELECT CONCAT('CP',p.maPhieu),p.maPhieu,d.maDV,1,d.donGia,N'Đã thực hiện trong lượt khám.',1,d.tenDV,d.donViTinh
    FROM @Phieu p JOIN @Lich l ON l.stt=p.stt JOIN dbo.DichVu d ON d.maDV=CASE WHEN p.stt=8 THEN 'DV001' ELSE l.maDV END
    WHERE l.moc>=5;
    INSERT dbo.TinhTrangRang(maPhieuKham,soRangFDI,tinhTrang,giaiDoan,ghiChu,thoiDiemGhiNhan,maNV)
    SELECT p.maPhieu,16,N'Khác',N'Ghi nhận',N'Cao răng quanh cổ răng; cần hướng dẫn vệ sinh.',p.lucHen,p.nhaSi
    FROM @Phieu p WHERE p.stt IN (5,6,8);

    -- 06.9. Hóa đơn và thanh toán
    DECLARE @HoaDon TABLE (maHD VARCHAR(20) PRIMARY KEY, maPhieu VARCHAR(20), moc INT, lucLap DATETIME2(0));
    INSERT dbo.HoaDon(maHD,maPhieuKham,maBN,maNVLap,ngayLap,trangThai)
    SELECT CONCAT('HD',p.maPhieu),p.maPhieu,p.maBN,n.maNV,DATEADD(MINUTE,2,p.lucXong),
           CASE WHEN l.moc>=7 THEN 'DA_THANH_TOAN' ELSE 'CHUA_THANH_TOAN' END
    FROM @Phieu p JOIN @Lich l ON l.stt=p.stt JOIN @NhanVien n ON n.stt=2 WHERE l.moc>=6;
    INSERT @HoaDon
    SELECT h.maHD,h.maPhieuKham,l.moc,h.ngayLap FROM @Phieu p JOIN @Lich l ON l.stt=p.stt
    JOIN dbo.HoaDon h ON h.maPhieuKham=p.maPhieu;
    INSERT dbo.ChiTietHoaDon(maCTHD,maHD,maCTPK,tenDichVu,soLuong,donGiaApDung)
    SELECT CONCAT('DH',h.maPhieu),h.maHD,c.maCTPK,d.tenDV,c.soLuong,c.donGiaApDung
    FROM @HoaDon h JOIN dbo.ChiTietPhieuKham c ON c.maPhieuKham=h.maPhieu JOIN dbo.DichVu d ON d.maDV=c.maDV;
    INSERT dbo.ThanhToan(maThanhToan,maHD,ngayThanhToan,phuongThucThanhToan,trangThaiThanhToan,soTien)
    SELECT CONCAT('TT',h.maPhieu),h.maHD,DATEADD(MINUTE,2,h.lucLap),
           CASE h.moc WHEN 7 THEN 'TIEN_MAT' ELSE 'CHUYEN_KHOAN' END,'DA_THANH_TOAN',c.thanhTien
    FROM @HoaDon h JOIN dbo.ChiTietHoaDon c ON c.maHD=h.maHD WHERE h.moc>=7;

    -- 06.10. Phác đồ, đợt, buổi và khoản thu
    -- Hồ sơ 6 chờ tư vấn. Hồ sơ 8 đã chốt giá, xong buổi 1, có lịch buổi 2.
    DECLARE @KeHoach TABLE (stt INT PRIMARY KEY, maKH VARCHAR(40), maDot VARCHAR(40), ten NVARCHAR(200), batDau DATE);
    INSERT @KeHoach VALUES (6,'KH-D2612-006','DT-D2612-006',N'Chăm sóc nha chu định kỳ','20261204'),
                            (8,'KH-D2612-008','DT-D2612-008',N'Vệ sinh răng miệng theo hai buổi','20261202');
    INSERT dbo.KeHoachDieuTri(maKHDT,maBN,maNhaSiLap,maPhieuKhamKhoiTao,ten,ngayLap,batDau,ketThuc,chiPhiDuKien,
        trangThai,capNhat,tinhTheoDonVi,chanDoanLienQuan,benhNhanDongY,tongGiaTriThoaThuan,maNVChotGia,lucChotGia,maNVTuvan,lucTuVan)
    SELECT k.maKH,p.maBN,p.nhaSi,p.maPhieu,k.ten,p.lucHen,k.batDau,@Cuoi,v.donGia,
           CASE WHEN k.stt=6 THEN 'CHO_XAC_NHAN_CHI_PHI' ELSE 'DANG_THUC_HIEN' END,p.lucXong,1,
           N'Có cao răng, cần chăm sóc vệ sinh răng miệng.',
           CASE WHEN k.stt=8 THEN 1 END,CASE WHEN k.stt=8 THEN v.donGia END,
           CASE WHEN k.stt=8 THEN n.maNV END,CASE WHEN k.stt=8 THEN p.lucHen END,
           CASE WHEN k.stt=8 THEN n.maNV END,CASE WHEN k.stt=8 THEN p.lucHen END
    FROM @KeHoach k JOIN @Phieu p ON p.stt=k.stt JOIN dbo.DichVu v ON v.maDV='DV002' JOIN @NhanVien n ON n.stt=2;
    INSERT dbo.DotDieuTri(maDot,maKHDT,thuTu,ten,maDV,thoiLuong,tuNgay,denNgay,trangThai,
        maPhieuKhamThucHien,chiPhiDuKien,soBuoiDuKien,soTienDeXuat)
    SELECT k.maDot,k.maKH,1,k.ten,v.maDV,v.thoiGianThucHien,k.batDau,@Cuoi,
           CASE WHEN k.stt=6 THEN 'CHUA_LEN_LICH' ELSE 'DANG_THUC_HIEN' END,
           CASE WHEN k.stt=8 THEN p.maPhieu END,v.donGia,CASE WHEN k.stt=8 THEN 2 ELSE 1 END,
           CASE WHEN k.stt=8 THEN v.donGia END
    FROM @KeHoach k JOIN @Phieu p ON p.stt=k.stt JOIN dbo.DichVu v ON v.maDV='DV002';
    INSERT dbo.DotDieuTriDichVu(maDot,maDV,thuTu,tenBaoGia,donViBaoGia,donGiaBaoGia,soLuongBaoGia,phamViBaoGia)
    SELECT k.maDot,v.maDV,1,v.tenDV,v.donViTinh,v.donGia,1,v.phamViRang
    FROM @KeHoach k JOIN @Phieu p ON p.stt=k.stt JOIN dbo.DichVu v ON v.maDV='DV002';
    INSERT dbo.DotDieuTriPhieuKham(maDot,maPhieuKham)
    SELECT k.maDot,p.maPhieu FROM @KeHoach k JOIN @Phieu p ON p.stt=k.stt WHERE k.stt=8;
    INSERT dbo.BuoiDieuTri(maBuoi,maDot,thuTu,ten,thoiLuong,tuNgay,ganPhieuKhoiTao,maPhieuKham)
    SELECT CONCAT('BU-D2612-',k.stt,'-',x.thuTu),k.maDot,x.thuTu,
           CASE x.thuTu WHEN 1 THEN N'Vệ sinh và hướng dẫn chăm sóc' ELSE N'Kiểm tra và hoàn tất vệ sinh' END,
           v.thoiGianThucHien,CASE WHEN x.thuTu=2 THEN CONVERT(DATE,'20261208') ELSE k.batDau END,
           CASE WHEN k.stt=8 AND x.thuTu=1 THEN 1 ELSE 0 END,
           CASE WHEN k.stt=8 AND x.thuTu=1 THEN p.maPhieu END
    FROM @KeHoach k JOIN @Phieu p ON p.stt=k.stt JOIN dbo.DichVu v ON v.maDV='DV002'
    CROSS JOIN (VALUES (1),(2)) x(thuTu) WHERE k.stt=8 OR x.thuTu=1;
    INSERT dbo.BuoiDieuTriDichVu(maBuoi,maDV)
    SELECT b.maBuoi,'DV002' FROM dbo.BuoiDieuTri b
    JOIN @KeHoach k ON k.maDot=b.maDot JOIN @Phieu p ON p.stt=k.stt;
    INSERT dbo.KhoanThuKeHoach(maKhoanThu,maKHDT,maDotDieuTri,thuTu,ten,soTien,ngayDuKien)
    SELECT 'KT-D2612-008',k.maKH,k.maDot,1,N'Vệ sinh răng miệng theo đợt',v.donGia,'20261208'
    FROM @KeHoach k JOIN @Phieu p ON p.stt=k.stt JOIN dbo.DichVu v ON v.maDV='DV002' WHERE k.stt=8;
    INSERT dbo.ChiTietPhieuKham(maCTPK,maPhieuKham,maDV,soLuong,donGiaApDung,ghiChu,daThucHien,maKHDTBaoGom,maDotBaoGom,
        tenDichVuKhiKham,donViKhiKham)
    SELECT CONCAT('CG',p.maPhieu),p.maPhieu,v.maDV,1,v.donGia,N'Buổi đầu trong phạm vi phác đồ đã chốt.',1,k.maKH,k.maDot,
           v.tenDV,v.donViTinh
    FROM @KeHoach k JOIN @Phieu p ON p.stt=k.stt JOIN dbo.DichVu v ON v.maDV='DV002' WHERE k.stt=8;

    -- 06.11. Đề xuất tái khám và liên kết lịch hẹn
    -- Hồ sơ 9 có đề xuất độc lập đang chờ lễ tân. Hồ sơ 8 có đề xuất đã đặt lịch.
    INSERT dbo.DeXuatTaiKham(maDX,maBN,maPhieuKhamNguon,maNhaSi,maDotDieuTri,tuNgay,denNgay,thoiLuongDuKien,
        lyDo,trangThai,thoiDiemTao,maBuoi,ngayTaoDeXuat)
    SELECT CONCAT('DX-D2612-',p.stt),p.maBN,p.maPhieu,p.nhaSi,k.maDot,
           CASE WHEN p.stt=8 THEN CONVERT(DATE,'20261208') ELSE CONVERT(DATE,'20261209') END,
           CASE WHEN p.stt=8 THEN CONVERT(DATE,'20261208') ELSE @Cuoi END,v.thoiGianThucHien,
           CASE WHEN p.stt=8 THEN N'Hoàn tất vệ sinh răng miệng theo phác đồ' ELSE N'Kiểm tra sau khi lấy cao răng' END,
           CASE WHEN p.stt=8 THEN 'DA_DAT_LICH' ELSE 'CHO_DAT_LICH' END,p.lucXong,
           CASE WHEN p.stt=8 THEN 'BU-D2612-8-2' END,p.lucXong
    FROM @Phieu p LEFT JOIN @KeHoach k ON k.stt=p.stt JOIN dbo.DichVu v ON v.maDV='DV002' WHERE p.stt IN (8,9);
    INSERT dbo.DeXuatTaiKhamDichVu(maDX,maDV,tenDuKien,thoiLuongDuKien,thuTu)
    SELECT CONCAT('DX-D2612-',p.stt),v.maDV,v.tenDV,v.thoiGianThucHien,1
    FROM @Phieu p JOIN dbo.DichVu v ON v.maDV='DV002' WHERE p.stt IN (8,9);
    UPDATE dbo.LichHen SET maDX='DX-D2612-8',maBuoiDieuTri='BU-D2612-8-2'
    WHERE maLH='LH-D2612-034' AND EXISTS (SELECT 1 FROM @LichMoi WHERE maLH='LH-D2612-034');

    COMMIT;

    SELECT t.tenDangNhap,n.hoTen,n.chucVu,CASE WHEN n.chucVu='LE_TAN' THEN 'P001' END AS banLeTan
    FROM @NhanVien n JOIN dbo.TaiKhoan t ON t.maNV=n.maNV ORDER BY n.stt;
    SELECT h.ngayHen,h.gioBatDau,h.maLH,h.hoTen AS benhNhan,n.hoTen AS nhaSi,h.trangThai AS trangThaiLich,
           p.trangThaiKham,hd.trangThai AS trangThaiHoaDon,t.phuongThucThanhToan
    FROM @Lich l JOIN dbo.LichHen h ON h.maLH=l.maLH JOIN dbo.NhanVien n ON n.maNV=h.maNhaSi
    LEFT JOIN dbo.PhieuKham p ON p.maLH=h.maLH LEFT JOIN dbo.HoaDon hd ON hd.maPhieuKham=p.maPhieuKham
    LEFT JOIN dbo.ThanhToan t ON t.maHD=hd.maHD AND t.trangThaiThanhToan='DA_THANH_TOAN'
    ORDER BY h.ngayHen,h.gioBatDau,l.stt;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK;
    THROW;
END CATCH;
