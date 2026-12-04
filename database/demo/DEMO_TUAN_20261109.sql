/* DỮ LIỆU MINH HỌA TÙY CHỌN, KHÔNG PHẢI FILE KHỞI TẠO HAY MIGRATION.
   Tuần 09–15/11/2026; chuẩn bị demo ngày 11/11 lúc 09:35 theo giờ trình diễn.
   Chỉ INSERT dữ liệu mẫu còn thiếu; không xóa/ghi đè dữ liệu đang có.
   Cần schema 01 mới hoặc đã nâng cấp 03/04/05. Không cần SQLCMD Mode.
   Tài khoản mẫu mới có username = mã NV, mật khẩu minh họa DentaFlow2026!.
   Không đổi mật khẩu tài khoản đã có. Chạy một lần trước buổi demo, đóng app trước khi chạy.
*/
USE [DENTAFLOW_SWING_DB];
SET NOCOUNT ON;
SET XACT_ABORT ON;
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
SET ANSI_PADDING ON;
SET ANSI_WARNINGS ON;
SET ARITHABORT ON;
SET CONCAT_NULL_YIELDS_NULL ON;
SET NUMERIC_ROUNDABORT OFF;

IF DB_NAME() <> N'DENTAFLOW_SWING_DB'
    THROW 51500, N'Chỉ thêm mẫu vào DENTAFLOW_SWING_DB.', 1;
IF @@TRANCOUNT <> 0
    THROW 51501, N'Đóng transaction đang mở trước khi thêm dữ liệu mẫu.', 1;
IF COL_LENGTH('dbo.PhieuKham','maPC') IS NULL
   OR COL_LENGTH('dbo.PhieuKham','thoiDiemBatDau') IS NULL
   OR COL_LENGTH('dbo.LichHen','maPC') IS NULL
    THROW 51502, N'Cần tự chạy file 03 nâng cấp schema trước; script mẫu không tự nâng cấp.', 1;
IF NOT EXISTS(SELECT 1 FROM sys.check_constraints WHERE name='CK_BoDemTheoNgay_Loai'
    AND parent_object_id=OBJECT_ID('dbo.BoDemTheoNgay') AND is_disabled=0
    AND definition LIKE '%BENH_NHAN_THANG%')
    THROW 51523, N'Cần chạy file 05 đổi mã bệnh nhân theo tháng trước khi nạp mẫu.', 1;

DECLARE @dauTuan DATE = '20261109', @ngayDemo DATE = '20261111';
DECLARE @nhanVien TABLE (
    stt INT PRIMARY KEY, hoTen NVARCHAR(120), gioiTinh NVARCHAR(10), ngaySinh DATE,
    sdt VARCHAR(10), email VARCHAR(254), chucVu VARCHAR(25), phong VARCHAR(20), maNV VARCHAR(20)
);
INSERT @nhanVien(stt,hoTen,gioiTinh,ngaySinh,sdt,email,chucVu,phong) VALUES
(1,N'Nguyễn Thị Mai',N'Nữ','19950512','0906102001','mai.letan.demo20261109@dentaflow.local','LE_TAN','PK01'),
(2,N'Nguyễn Minh Khang',N'Nam','19870321','0906102002','khang.nhasi.demo20261109@dentaflow.local','NHA_SI','PK01'),
(3,N'Trần Thu Hương',N'Nữ','19900918','0906102003','huong.nhasi.demo20261109@dentaflow.local','NHA_SI','PK02'),
(4,N'Võ Ngọc Mai',N'Nữ','19980307','0906102004','mai.yta.demo20261109@dentaflow.local','Y_TA','PK01'),
(5,N'Đặng Thị Hương',N'Nữ','19961124','0906102005','huong.yta.demo20261109@dentaflow.local','Y_TA','PK02');

DECLARE @benhNhan TABLE (
    stt INT PRIMARY KEY, hoTen NVARCHAR(120), gioiTinh BIT, ngaySinh DATE,
    sdt VARCHAR(10), diaChi NVARCHAR(255), maBN VARCHAR(20)
);
INSERT @benhNhan(stt,hoTen,gioiTinh,ngaySinh,sdt,diaChi) VALUES
(1,N'Nguyễn Văn An',1,'19980214','0917102001',N'Gò Vấp, TP. Hồ Chí Minh'),
(2,N'Trần Thị Lan',0,'19950720','0917102002',N'Bình Thạnh, TP. Hồ Chí Minh'),
(3,N'Lê Minh Huy',1,'19980512','0917102003',N'Thủ Đức, TP. Hồ Chí Minh'),
(4,N'Phạm Ngọc Linh',0,'20000920','0917102004',N'Tân Bình, TP. Hồ Chí Minh'),
(5,N'Võ Hoàng Nam',1,'19881103','0917102005',N'Quận 12, TP. Hồ Chí Minh'),
(6,N'Nguyễn Thị Ngọc',0,'19930416','0917102006',N'Gò Vấp, TP. Hồ Chí Minh'),
(7,N'Đặng Quốc Huy',1,'19961209','0917102007',N'Bình Thạnh, TP. Hồ Chí Minh'),
(8,N'Bùi Thu Hà',0,'20010328','0917102008',N'Thủ Đức, TP. Hồ Chí Minh'),
(9,N'Lâm Gia Bảo',1,'19990906','0917102009',N'Tân Phú, TP. Hồ Chí Minh'),
(10,N'Trần Mai Anh',0,'19970211','0917102010',N'Phú Nhuận, TP. Hồ Chí Minh'),
(11,N'Nguyễn Đức Minh',1,'19910625','0917102011',N'Gò Vấp, TP. Hồ Chí Minh'),
(12,N'Phan Thảo Vy',0,'20020817','0917102012',N'Thủ Đức, TP. Hồ Chí Minh'),
(13,N'Đỗ Thành Đạt',1,'19941130','0917102013',N'Quận 12, TP. Hồ Chí Minh'),
(14,N'Lê Bảo Trâm',0,'19980822','0917102014',N'Tân Bình, TP. Hồ Chí Minh'),
(15,N'Hoàng Anh Tuấn',1,'19920519','0917102015',N'Bình Thạnh, TP. Hồ Chí Minh'),
(16,N'Mai Khánh Linh',0,'20000408','0917102016',N'Gò Vấp, TP. Hồ Chí Minh');

-- ngayLech tính từ thứ Hai; nhaSi là stt 2/3 trong bảng nhân viên ở trên.
-- buoc: 0=chưa tiếp nhận; 1=chờ khám; 2=đã khám.
DECLARE @lich TABLE (
    stt INT PRIMARY KEY, ngayLech INT, nhaSi INT, gio TIME(0), benhNhan INT NULL,
    hoTen NVARCHAR(120) NULL, sdt VARCHAR(10) NULL, lyDo NVARCHAR(1000),
    buoc INT, lapHD BIT, daThu BIT, phuongThuc VARCHAR(20),
    maLH VARCHAR(30), maPhieu VARCHAR(20), maHD VARCHAR(20)
);
INSERT @lich(stt,ngayLech,nhaSi,gio,benhNhan,lyDo,buoc,lapHD,daThu,phuongThuc) VALUES
(1,0,2,'08:00',1,N'Khám định kỳ và lấy cao răng',2,1,1,'TIEN_MAT'),
(2,0,3,'08:00',2,N'Răng ê buốt khi ăn lạnh',2,1,1,'CHUYEN_KHOAN'),
(3,0,2,'08:45',3,N'Sâu hai răng hàm',2,1,1,'TIEN_MAT'),
(4,0,3,'08:45',4,N'Đau răng, cần kiểm tra',2,1,1,'CHUYEN_KHOAN'),
(5,1,2,'08:00',5,N'Lấy cao răng định kỳ',2,1,1,'TIEN_MAT'),
(6,1,3,'08:00',6,N'Đau tủy răng hàm',2,1,1,'CHUYEN_KHOAN'),
(7,1,2,'08:45',7,N'Trám hai răng bị sâu',2,1,1,'TIEN_MAT'),
(8,1,3,'08:45',8,N'Kiểm tra răng đau kéo dài',2,1,0,'TIEN_MAT'),
(9,2,2,'08:00',9,N'Khám định kỳ và vệ sinh răng',2,1,1,'TIEN_MAT'),
(10,2,3,'08:00',10,N'Khám răng và trám răng sâu',2,0,0,'TIEN_MAT'),
(11,2,2,'08:45',11,N'Trám hai răng hàm',2,1,0,'TIEN_MAT'),
(12,2,3,'08:45',12,N'Kiểm tra răng cần nhổ',2,1,1,'CHUYEN_KHOAN'),
(13,2,2,'09:30',13,N'Ê buốt răng khi uống lạnh',1,0,0,'TIEN_MAT'),
(14,2,3,'09:30',14,N'Khám tổng quát và tư vấn',1,0,0,'TIEN_MAT'),
(15,2,2,'10:15',15,N'Khám lại theo lịch hẹn',0,0,0,'TIEN_MAT'),
(16,2,3,'10:15',NULL,N'Khám răng lần đầu',0,0,0,'TIEN_MAT'),
(17,2,2,'13:30',16,N'Kiểm tra răng ê buốt',0,0,0,'TIEN_MAT'),
(18,2,3,'13:30',NULL,N'Tư vấn vệ sinh răng miệng',0,0,0,'TIEN_MAT'),
(19,2,2,'14:15',NULL,N'Đau răng hàm',0,0,0,'TIEN_MAT'),
(20,3,2,'09:00',1,N'Khám lại định kỳ',0,0,0,'TIEN_MAT'),
(21,3,3,'10:00',NULL,N'Khám răng lần đầu',0,0,0,'TIEN_MAT'),
(22,3,2,'14:15',2,N'Kiểm tra răng đã trám',0,0,0,'TIEN_MAT'),
(23,4,2,'09:00',3,N'Khám định kỳ',0,0,0,'TIEN_MAT'),
(24,4,3,'10:00',NULL,N'Tư vấn tình trạng răng',0,0,0,'TIEN_MAT'),
(25,4,2,'14:15',4,N'Kiểm tra răng hàm',0,0,0,'TIEN_MAT'),
(26,5,2,'09:00',5,N'Khám định kỳ',0,0,0,'TIEN_MAT'),
(27,5,3,'10:00',NULL,N'Khám răng lần đầu',0,0,0,'TIEN_MAT'),
(28,5,2,'14:15',6,N'Kiểm tra sau điều trị',0,0,0,'TIEN_MAT'),
(29,6,2,'09:00',7,N'Khám lại răng hàm',0,0,0,'TIEN_MAT'),
(30,6,3,'10:00',NULL,N'Khám tổng quát',0,0,0,'TIEN_MAT');
UPDATE @lich SET hoTen=N'Nguyễn Minh Anh',sdt='0927102101' WHERE stt=16;
UPDATE @lich SET hoTen=N'Lê Hoàng Phúc',sdt='0927102102' WHERE stt=18;
UPDATE @lich SET hoTen=N'Trần Ngọc Ánh',sdt='0927102103' WHERE stt=19;
UPDATE @lich SET hoTen=N'Vũ Thanh Tùng',sdt='0927102104' WHERE stt=21;
UPDATE @lich SET hoTen=N'Nguyễn Thanh Hằng',sdt='0927102105' WHERE stt=24;
UPDATE @lich SET hoTen=N'Phạm Minh Quân',sdt='0927102106' WHERE stt=27;
UPDATE @lich SET hoTen=N'Đặng Ngọc Hân',sdt='0927102107' WHERE stt=30;

BEGIN TRY
    BEGIN TRANSACTION;
    DECLARE @khoa INT;
    EXEC @khoa=sys.sp_getapplock @Resource=N'DentaFlow:GhiNghiepVu',
        @LockMode='Exclusive',@LockOwner='Transaction',@LockTimeout=10000;
    IF @khoa < 0 THROW 51503, N'Ứng dụng đang ghi dữ liệu. Đóng app rồi chạy lại.', 1;

    IF (SELECT COUNT(*) FROM dbo.PhongKham WHERE maPhong IN ('PK01','PK02') AND trangThaiHoatDong=1) <> 2
        THROW 51504, N'Cần PK01 và PK02 đang hoạt động. Không tự đổi danh mục hiện có.', 1;
    IF (SELECT COUNT(*) FROM dbo.DichVu WHERE maDV IN ('DV001','DV002','DV003','DV004','DV005') AND dangApDung=1) <> 5
        THROW 51505, N'Cần DV001–DV005 đang áp dụng; giá lấy từ danh mục thật.', 1;

    DECLARE @i INT=1,@so BIGINT,@maNV VARCHAR(20),@maBN VARCHAR(20),@maPC VARCHAR(40),
        @ngay DATE,@ca VARCHAR(10),@batDau TIME(0),@ketThuc TIME(0),@email VARCHAR(254),
        @nhanVienMoi INT=0,@benhNhanMoi INT=0,@phanCongMoi INT=0,@lichMoi INT=0,@phieuMoi INT=0,@hoaDonMoi INT=0;

    -- Nhân viên và tài khoản tạo cùng transaction; không reset tài khoản cũ khi chạy lại.
    WHILE @i<=5
    BEGIN
        SELECT @email=email FROM @nhanVien WHERE stt=@i;
        IF (SELECT COUNT(*) FROM dbo.NhanVien WHERE email=@email)>1
            THROW 51506, N'Có nhiều nhân viên trùng email nhận diện mẫu. Cần kiểm tra tay.', 1;
        SET @maNV=NULL;
        SELECT @maNV=maNV FROM dbo.NhanVien WHERE email=@email;
        IF @maNV IS NULL
        BEGIN
            SET @so=NEXT VALUE FOR dbo.SeqNhanVien;
            SET @maNV='NV'+CASE WHEN @so<1000 THEN RIGHT('000'+CAST(@so AS VARCHAR(18)),3) ELSE CAST(@so AS VARCHAR(18)) END;
            IF EXISTS(SELECT 1 FROM dbo.NhanVien WHERE maNV=@maNV)
                THROW 51507, N'Sequence nhân viên bị lệch; không ghi đè mã đã có.', 1;
            INSERT dbo.NhanVien(maNV,hoTen,gioiTinh,ngaySinh,soDienThoai,diaChi,chucVu,trangThaiLamViec,email)
                SELECT @maNV,hoTen,gioiTinh,ngaySinh,sdt,N'TP. Hồ Chí Minh',chucVu,1,email FROM @nhanVien WHERE stt=@i;
            INSERT dbo.TaiKhoan(maTaiKhoan,maNV,tenDangNhap,matKhau,trangThaiHoatDong)
                VALUES('TK'+SUBSTRING(@maNV,3,18),@maNV,@maNV,N'DentaFlow2026!',1);
            SET @nhanVienMoi+=1;
        END;
        IF NOT EXISTS(SELECT 1 FROM dbo.NhanVien n JOIN dbo.TaiKhoan t ON t.maNV=n.maNV
            JOIN @nhanVien m ON m.stt=@i AND n.chucVu=m.chucVu
            WHERE n.maNV=@maNV AND n.trangThaiLamViec=1 AND t.trangThaiHoatDong=1)
            THROW 51508, N'Nhân viên mẫu đã đổi chức vụ/ngừng hoạt động hoặc thiếu tài khoản; không tự kích hoạt lại.', 1;
        UPDATE @nhanVien SET maNV=@maNV WHERE stt=@i;
        SET @i+=1;
    END;

    -- Thứ Hai–thứ Bảy hai ca; Chủ nhật chỉ buổi sáng. Không thay giờ ca đã có.
    DECLARE @le INT=0,@buoi INT;
    WHILE @le<7
    BEGIN
        SET @ngay=DATEADD(DAY,@le,@dauTuan);SET @buoi=0;
        WHILE @buoi<CASE WHEN @le=6 THEN 1 ELSE 2 END
        BEGIN
            SELECT @ca=CASE WHEN @buoi=0 THEN 'SANG' ELSE 'CHIEU' END,
                @batDau=CASE WHEN @buoi=0 THEN '08:00' ELSE '13:30' END,
                @ketThuc=CASE WHEN @buoi=0 THEN '12:00' ELSE '17:00' END;
            SET @i=1;
            WHILE @i<=5
            BEGIN
                SELECT @maNV=maNV FROM @nhanVien WHERE stt=@i;
                SET @maPC='PC-'+CASE WHEN @buoi=0 THEN 'CS-' ELSE 'CC-' END+CONVERT(CHAR(8),@ngay,112)+'-'+@maNV;
                IF NOT EXISTS(SELECT 1 FROM dbo.PhanCong WHERE maNV=@maNV AND ngayLam=@ngay AND caLam=@ca)
                BEGIN
                    INSERT dbo.PhanCong(maPC,maNV,maPhong,ngayLam,gioBatDau,gioKetThuc,caLam,noiDungCongViec)
                        SELECT @maPC,@maNV,phong,@ngay,@batDau,@ketThuc,@ca,
                            CASE chucVu WHEN 'NHA_SI' THEN N'Khám và điều trị nha khoa'
                            WHEN 'Y_TA' THEN N'Hỗ trợ nha sĩ, chuẩn bị dụng cụ' ELSE N'Tiếp nhận và thu ngân' END
                        FROM @nhanVien WHERE stt=@i;
                    SET @phanCongMoi+=1;
                END;
                IF NOT EXISTS(SELECT 1 FROM dbo.PhanCong p JOIN @nhanVien n ON n.stt=@i
                    WHERE p.maPC=@maPC AND p.maNV=@maNV AND p.ngayLam=@ngay AND p.caLam=@ca
                        AND p.maPhong=n.phong AND p.gioBatDau=@batDau AND p.gioKetThuc=@ketThuc)
                    THROW 51509, N'Ca mẫu đã thay đổi. Giữ nguyên dữ liệu, không tự ghi đè.', 1;
                SET @i+=1;
            END;
            SET @buoi+=1;
        END;
        SET @le+=1;
    END;

    -- Kiểm tra người trùng giờ và sức chứa phòng sau khi ghép với dữ liệu đang có.
    IF EXISTS(SELECT 1 FROM dbo.PhanCong a JOIN dbo.PhanCong b ON a.maNV=b.maNV AND a.ngayLam=b.ngayLam
        AND a.maPC<b.maPC AND a.gioBatDau<b.gioKetThuc AND a.gioKetThuc>b.gioBatDau
        WHERE a.maNV IN(SELECT maNV FROM @nhanVien) AND a.ngayLam BETWEEN @dauTuan AND DATEADD(DAY,6,@dauTuan))
        THROW 51510, N'Phân công mẫu gây chồng giờ nhân viên.', 1;
    IF EXISTS(SELECT 1 FROM dbo.PhanCong a JOIN dbo.NhanVien n ON n.maNV=a.maNV
        WHERE a.ngayLam BETWEEN @dauTuan AND DATEADD(DAY,6,@dauTuan) AND n.chucVu IN('NHA_SI','Y_TA')
        AND (SELECT COUNT(*) FROM dbo.PhanCong b JOIN dbo.NhanVien m ON m.maNV=b.maNV
            WHERE b.ngayLam=a.ngayLam AND b.maPhong=a.maPhong AND m.chucVu=n.chucVu
                AND b.gioBatDau<=a.gioBatDau AND b.gioKetThuc>a.gioBatDau)>CASE WHEN n.chucVu='NHA_SI' THEN 1 ELSE 2 END)
        THROW 51511, N'Phòng vượt quá 1 nha sĩ hoặc 2 y tá cùng thời điểm. Toàn bộ đợt mẫu được rollback.', 1;

    SET @i=1;
    WHILE @i<=16
    BEGIN
        SET @maBN=NULL;
        SELECT @maBN=b.maBN FROM dbo.BenhNhan b JOIN @benhNhan m ON m.stt=@i AND m.sdt=b.soDienThoai;
        IF @maBN IS NOT NULL AND NOT EXISTS(SELECT 1 FROM dbo.BenhNhan b JOIN @benhNhan m
            ON m.stt=@i AND m.hoTen=b.hoTen AND m.ngaySinh=b.ngaySinh WHERE b.maBN=@maBN)
            THROW 51512, N'SĐT mẫu thuộc bệnh nhân khác; không tự sửa hồ sơ của họ.', 1;
        IF @maBN IS NULL
        BEGIN
            -- Hồ sơ mẫu phía dưới được tạo tháng 10/2026; mã cũng dùng đúng tháng đó.
            SET @so=0;
            SELECT @so=soCuoi FROM dbo.BoDemTheoNgay WITH(UPDLOCK,HOLDLOCK)
                WHERE loaiSo='BENH_NHAN_THANG' AND ngay='20261001';
            SET @so+=1;
            IF EXISTS(SELECT 1 FROM dbo.BoDemTheoNgay WHERE loaiSo='BENH_NHAN_THANG' AND ngay='20261001')
                UPDATE dbo.BoDemTheoNgay SET soCuoi=@so WHERE loaiSo='BENH_NHAN_THANG' AND ngay='20261001';
            ELSE INSERT dbo.BoDemTheoNgay(loaiSo,ngay,soCuoi) VALUES('BENH_NHAN_THANG','20261001',@so);
            SET @maBN='BN2610'+CASE WHEN @so<10000 THEN RIGHT('0000'+CAST(@so AS VARCHAR(18)),4) ELSE CAST(@so AS VARCHAR(18)) END;
            IF EXISTS(SELECT 1 FROM dbo.BenhNhan WHERE maBN=@maBN)
                THROW 51513, N'Bộ đếm bệnh nhân bị lệch; không ghi đè mã đã có.', 1;
            INSERT dbo.BenhNhan(maBN,hoTen,gioiTinh,ngaySinh,soDienThoai,diaChi)
                SELECT @maBN,hoTen,gioiTinh,ngaySinh,sdt,diaChi FROM @benhNhan WHERE stt=@i;
            SET @benhNhanMoi+=1;
        END;
        IF NOT EXISTS(SELECT 1 FROM dbo.HoSoBenhAn WHERE maBN=@maBN)
            INSERT dbo.HoSoBenhAn(maHSBA,maBN,ngayTao,ngayCapNhatGanNhat,tienSuBenh,tienSuDiUng,ghiChuCanhBao)
                VALUES('HS'+SUBSTRING(@maBN,3,18),@maBN,'2026-10-01T08:00:00','2026-10-01T08:00:00',
                    CASE WHEN @i=6 THEN N'Tiền sử viêm dạ dày, theo lời người bệnh.' ELSE N'Chưa ghi nhận bệnh toàn thân.' END,
                    N'Chưa ghi nhận dị ứng.',NULL);
        UPDATE @benhNhan SET maBN=@maBN WHERE stt=@i;
        SET @i+=1;
    END;

    DECLARE @maLH VARCHAR(30),@maPhieu VARCHAR(20),@maHD VARCHAR(20),@tag NVARCHAR(1000),@soNgay INT,
        @maNhaSi VARCHAR(20),@maPhong VARCHAR(20),@ten NVARCHAR(120),@sdt VARCHAR(10),
        @tiepNhan DATETIME2(0),@batDauKham DATETIME2(0),@hoanTat DATETIME2(0),@maLeTan VARCHAR(20),
        @buoc INT,@themPhieu BIT,@maDV VARCHAR(20),@maCT VARCHAR(20),@sl INT,@tong DECIMAL(19,2),
        @maxSo INT,@tienTo VARCHAR(12);
    SELECT @maLeTan=maNV FROM @nhanVien WHERE stt=1;
    SET @i=1;
    WHILE @i<=30
    BEGIN
        SELECT @ngay=DATEADD(DAY,l.ngayLech,@dauTuan),@maNhaSi=n.maNV,@maPhong=n.phong,
            @batDau=l.gio,@buoc=l.buoc,@ten=COALESCE(b.hoTen,l.hoTen),@sdt=COALESCE(b.sdt,l.sdt),@maBN=b.maBN
        FROM @lich l JOIN @nhanVien n ON n.stt=l.nhaSi LEFT JOIN @benhNhan b ON b.stt=l.benhNhan WHERE l.stt=@i;
        SET @ketThuc=DATEADD(MINUTE,45,@batDau);
        SET @maPC='PC-'+CASE WHEN @batDau<'12:00' THEN 'CS-' ELSE 'CC-' END+CONVERT(CHAR(8),@ngay,112)+'-'+@maNhaSi;
        SET @tag=N'DEMO_TUAN_20261109:L'+CAST(@i AS NVARCHAR(10));
        SET @maLH=NULL;
        IF (SELECT COUNT(*) FROM dbo.LichHen WHERE ghiChu=@tag)>1
            THROW 51514, N'Lịch mẫu bị trùng nhãn nhận diện. Cần rà soát trước khi thêm.', 1;
        SELECT @maLH=maLH FROM dbo.LichHen WHERE ghiChu=@tag;
        IF @maLH IS NULL
        BEGIN
            IF EXISTS(SELECT 1 FROM dbo.LichHen WHERE ngayHen=@ngay AND trangThai<>'DA_HUY' AND gioBatDau<@ketThuc AND gioKetThuc>@batDau
                AND (maNhaSi=@maNhaSi OR soDienThoai=@sdt))
                THROW 51515, N'Lịch mẫu trùng lịch đang có. Không sửa hoặc xóa lịch cũ.', 1;
            SET @tienTo='LH-'+CONVERT(CHAR(8),@ngay,112)+'-';
            SELECT @maxSo=ISNULL(MAX(TRY_CONVERT(INT,SUBSTRING(maLH,13,18))),0) FROM dbo.LichHen WHERE maLH LIKE @tienTo+'%';
            SELECT @soNgay=ISNULL(MAX(soCuoi),0) FROM dbo.BoDemTheoNgay WHERE loaiSo='LICH_HEN' AND ngay=@ngay;
            SET @soNgay=CASE WHEN @soNgay>@maxSo THEN @soNgay ELSE @maxSo END+1;
            IF EXISTS(SELECT 1 FROM dbo.BoDemTheoNgay WHERE loaiSo='LICH_HEN' AND ngay=@ngay)
                UPDATE dbo.BoDemTheoNgay SET soCuoi=@soNgay WHERE loaiSo='LICH_HEN' AND ngay=@ngay;
            ELSE INSERT dbo.BoDemTheoNgay(loaiSo,ngay,soCuoi) VALUES('LICH_HEN',@ngay,@soNgay);
            SET @maLH=@tienTo+CASE WHEN @soNgay<1000 THEN RIGHT('000'+CAST(@soNgay AS VARCHAR(12)),3) ELSE CAST(@soNgay AS VARCHAR(12)) END;
            INSERT dbo.LichHen(maLH,maBN,maNhaSi,maPC,ngayHen,gioBatDau,gioKetThuc,lyDoKham,ghiChu,trangThai,hoTen,soDienThoai)
                SELECT @maLH,@maBN,@maNhaSi,@maPC,@ngay,@batDau,@ketThuc,lyDo,@tag,
                    CASE WHEN @buoc=0 THEN 'CHO_XAC_NHAN' ELSE 'DA_DEN' END,@ten,@sdt FROM @lich WHERE stt=@i;
            SET @lichMoi+=1;
        END;
        UPDATE @lich SET maLH=@maLH WHERE stt=@i;

        -- Chưa đến: chỉ có LichHen. Khách mới không có BenhNhan/HoSoBenhAn/PhieuKham.
        SET @maPhieu=NULL;SET @themPhieu=0;
        IF @buoc>0
        BEGIN
            SELECT @maPhieu=maPhieuKham FROM dbo.PhieuKham WHERE maLH=@maLH;
            IF @maPhieu IS NULL
            BEGIN
                IF NOT EXISTS(SELECT 1 FROM dbo.LichHen WHERE maLH=@maLH AND trangThai='DA_DEN' AND maBN=@maBN)
                    THROW 51516, N'Lịch mẫu đã bị thay đổi. Không tự tiếp nhận lại.', 1;
                SELECT @maxSo=ISNULL(MAX(soThuTu),0) FROM dbo.PhieuKham WHERE ngayCapSo=@ngay;
                SELECT @soNgay=ISNULL(MAX(soCuoi),0) FROM dbo.BoDemTheoNgay WHERE loaiSo='STT_KHAM' AND ngay=@ngay;
                SET @soNgay=CASE WHEN @soNgay>@maxSo THEN @soNgay ELSE @maxSo END+1;
                IF @soNgay>999999 THROW 51517, N'STT vượt phạm vi mã phiếu mẫu.', 1;
                IF EXISTS(SELECT 1 FROM dbo.BoDemTheoNgay WHERE loaiSo='STT_KHAM' AND ngay=@ngay)
                    UPDATE dbo.BoDemTheoNgay SET soCuoi=@soNgay WHERE loaiSo='STT_KHAM' AND ngay=@ngay;
                ELSE INSERT dbo.BoDemTheoNgay(loaiSo,ngay,soCuoi) VALUES('STT_KHAM',@ngay,@soNgay);
                SET @maPhieu='PK'+CONVERT(CHAR(8),@ngay,112)+RIGHT('000000'+CAST(@soNgay AS VARCHAR(12)),6);
                SET @batDauKham=DATEADD(SECOND,DATEDIFF(SECOND,CAST('00:00' AS TIME),@batDau),CAST(@ngay AS DATETIME2(0)));
                SET @tiepNhan=DATEADD(MINUTE,-10,@batDauKham);
                SET @hoanTat=DATEADD(MINUTE,35,@batDauKham);
                INSERT dbo.PhieuKham(maPhieuKham,maBN,maLH,maNhaSi,maPhong,maPC,thoiDiemTiepNhan,
                    thoiDiemBatDau,thoiDiemHoanTat,ngayKham,lyDo,trangThaiKham,soThuTu,ngayCapSo,tinhTrangLamSan,chanDoan)
                    SELECT @maPhieu,@maBN,@maLH,@maNhaSi,@maPhong,@maPC,@tiepNhan,
                        CASE WHEN @buoc=2 THEN @batDauKham END,CASE WHEN @buoc=2 THEN @hoanTat END,
                        @ngay,lyDo,CASE WHEN @buoc=1 THEN 'CHO_KHAM' ELSE 'DA_KHAM' END,@soNgay,@ngay,
                        CASE WHEN @buoc=2 THEN N'Đã khám răng miệng, ghi nhận tình trạng răng theo lý do đến khám.' END,
                        CASE WHEN @buoc=2 THEN N'Đã khám, tư vấn và thực hiện dịch vụ ghi trong phiếu.' END
                    FROM @lich WHERE stt=@i;
                SET @themPhieu=1;SET @phieuMoi+=1;
            END;
            UPDATE @lich SET maPhieu=@maPhieu WHERE stt=@i;
        END;

        IF @themPhieu=1 AND @buoc=2
        BEGIN
            INSERT dbo.ChiTietPhieuKham(maCTPK,maPhieuKham,maDV,soLuong,donGiaApDung,ghiChu)
                SELECT 'CP'+SUBSTRING(@maPhieu,3,18)+'01',@maPhieu,'DV001',1,donGia,N'Khám răng cơ bản.'
                FROM dbo.DichVu WHERE maDV='DV001';
            SELECT @maDV=CASE WHEN @i=6 THEN 'DV005' WHEN @i%4=1 THEN 'DV002'
                WHEN @i%4 IN(2,3) THEN 'DV003' ELSE 'DV004' END,
                @sl=CASE WHEN @i%4=3 THEN 2 ELSE 1 END;
            INSERT dbo.ChiTietPhieuKham(maCTPK,maPhieuKham,maDV,soLuong,donGiaApDung,ghiChu)
                SELECT 'CP'+SUBSTRING(@maPhieu,3,18)+'02',@maPhieu,@maDV,@sl,donGia,
                    CASE WHEN @maDV='DV003' THEN N'Răng 36; nếu số lượng 2 thì thêm răng 46. Đã hướng dẫn chăm sóc.'
                    WHEN @maDV='DV005' THEN N'Điều trị tủy răng 36.' ELSE N'Đã thực hiện, hướng dẫn chăm sóc sau điều trị.' END
                FROM dbo.DichVu WHERE maDV=@maDV;
        END;

        SET @maHD=NULL;
        IF EXISTS(SELECT 1 FROM @lich WHERE stt=@i AND lapHD=1)
        BEGIN
            SELECT @maHD=maHD FROM dbo.HoaDon WHERE maPhieuKham=@maPhieu;
            IF @maHD IS NULL
            BEGIN
                IF NOT EXISTS(SELECT 1 FROM dbo.PhieuKham WHERE maPhieuKham=@maPhieu AND trangThaiKham='DA_KHAM')
                    THROW 51518, N'Chỉ tạo hóa đơn mẫu từ phiếu đã khám.', 1;
                SET @maHD='HD'+SUBSTRING(@maPhieu,3,18);
                SELECT @hoanTat=thoiDiemHoanTat FROM dbo.PhieuKham WHERE maPhieuKham=@maPhieu;
                INSERT dbo.HoaDon(maHD,maPhieuKham,maBN,maNVLap,ngayLap,trangThai)
                    SELECT @maHD,@maPhieu,@maBN,@maLeTan,DATEADD(MINUTE,2,@hoanTat),
                        CASE WHEN daThu=1 THEN 'DA_THANH_TOAN' ELSE 'CHUA_THANH_TOAN' END FROM @lich WHERE stt=@i;
                INSERT dbo.ChiTietHoaDon(maCTHD,maHD,maCTPK,tenDichVu,soLuong,donGiaApDung)
                    SELECT 'DH'+SUBSTRING(c.maCTPK,3,18),@maHD,c.maCTPK,d.tenDV,c.soLuong,c.donGiaApDung
                    FROM dbo.ChiTietPhieuKham c JOIN dbo.DichVu d ON d.maDV=c.maDV WHERE c.maPhieuKham=@maPhieu;
                -- CHUA_THANH_TOAN chỉ có hóa đơn; chưa tạo giao dịch nhận tiền.
                IF EXISTS(SELECT 1 FROM @lich WHERE stt=@i AND daThu=1)
                BEGIN
                    SELECT @tong=SUM(thanhTien) FROM dbo.ChiTietHoaDon WHERE maHD=@maHD;
                    INSERT dbo.ThanhToan(maThanhToan,maHD,ngayThanhToan,phuongThucThanhToan,maGiaoDich,trangThaiThanhToan,soTien)
                        SELECT 'TT'+SUBSTRING(@maHD,3,18),@maHD,DATEADD(MINUTE,4,@hoanTat),phuongThuc,NULL,'DA_THANH_TOAN',@tong
                        FROM @lich WHERE stt=@i;
                END;
                SET @hoaDonMoi+=1;
            END;
            UPDATE @lich SET maHD=@maHD WHERE stt=@i;
        END;
        SET @i+=1;
    END;

    -- Kiểm tra các liên kết và tổng tiền trước khi commit, không chỉ dựa vào FK.
    IF EXISTS(SELECT 1 FROM dbo.LichHen h JOIN @lich m ON m.maLH=h.maLH JOIN dbo.PhanCong p ON p.maPC=h.maPC
        WHERE h.maNhaSi<>p.maNV OR h.ngayHen<>p.ngayLam OR h.gioBatDau<p.gioBatDau OR h.gioKetThuc>p.gioKetThuc)
        THROW 51519, N'Lịch mẫu không nằm đúng ca đã phân công.', 1;
    IF EXISTS(SELECT 1 FROM dbo.LichHen a JOIN @lich m ON m.maLH=a.maLH JOIN dbo.LichHen b
        ON a.maLH<>b.maLH AND a.ngayHen=b.ngayHen AND a.gioBatDau<b.gioKetThuc AND a.gioKetThuc>b.gioBatDau
        WHERE a.trangThai<>'DA_HUY' AND b.trangThai<>'DA_HUY'
            AND (a.maNhaSi=b.maNhaSi OR a.soDienThoai=b.soDienThoai))
        THROW 51520, N'Có lịch bị trùng nha sĩ/SĐT.', 1;
    IF EXISTS(SELECT 1 FROM dbo.PhieuKham p JOIN @lich m ON m.maPhieu=p.maPhieuKham JOIN dbo.PhanCong c ON c.maPC=p.maPC
        WHERE p.maNhaSi<>c.maNV OR p.maPhong<>c.maPhong OR p.ngayKham<>c.ngayLam
            OR (p.thoiDiemBatDau IS NOT NULL AND (CAST(p.thoiDiemBatDau AS TIME)<c.gioBatDau OR CAST(p.thoiDiemBatDau AS TIME)>=c.gioKetThuc)))
        THROW 51521, N'Phiếu mẫu không khớp ca khám.', 1;
    IF EXISTS(SELECT 1 FROM dbo.HoaDon h JOIN @lich m ON m.maHD=h.maHD
        WHERE NOT EXISTS(SELECT 1 FROM dbo.ChiTietHoaDon d WHERE d.maHD=h.maHD)
            OR EXISTS(SELECT 1 FROM dbo.ChiTietHoaDon d JOIN dbo.ChiTietPhieuKham p ON p.maCTPK=d.maCTPK
                WHERE d.maHD=h.maHD AND (p.maPhieuKham<>h.maPhieuKham OR p.soLuong<>d.soLuong OR p.donGiaApDung<>d.donGiaApDung)))
        THROW 51522, N'Chi tiết hóa đơn mẫu không khớp phiếu.', 1;
    IF EXISTS(SELECT 1 FROM dbo.HoaDon h JOIN @lich m ON m.maHD=h.maHD
        OUTER APPLY(SELECT SUM(thanhTien) tong FROM dbo.ChiTietHoaDon WHERE maHD=h.maHD) d
        OUTER APPLY(SELECT COUNT(*) so,SUM(soTien) tong FROM dbo.ThanhToan WHERE maHD=h.maHD AND trangThaiThanhToan='DA_THANH_TOAN') t
        WHERE (h.trangThai='DA_THANH_TOAN' AND (t.so<>1 OR t.tong<>d.tong))
            OR (h.trangThai='CHUA_THANH_TOAN' AND t.so>0))
        THROW 51523, N'Trạng thái hoặc số tiền thanh toán mẫu không khớp.', 1;

    COMMIT TRANSACTION;

    SELECT @nhanVienMoi AS nhanVienMoi,@phanCongMoi AS phanCongMoi,@benhNhanMoi AS benhNhanMoi,
        @lichMoi AS lichHenMoi,@phieuMoi AS phieuKhamMoi,@hoaDonMoi AS hoaDonMoi;
    SELECT maNV AS tenDangNhap,hoTen,chucVu,phong FROM @nhanVien ORDER BY stt;
    SELECT m.stt,h.maLH,h.ngayHen,h.gioBatDau,h.gioKetThuc,h.hoTen,h.soDienThoai,n.hoTen AS nhaSi,
        c.maPhong,h.trangThai,p.soThuTu,p.trangThaiKham,hd.maHD,hd.trangThai AS trangThaiHoaDon,
        (SELECT SUM(thanhTien) FROM dbo.ChiTietHoaDon WHERE maHD=hd.maHD) AS tongTien
    FROM @lich m JOIN dbo.LichHen h ON h.maLH=m.maLH JOIN dbo.NhanVien n ON n.maNV=h.maNhaSi
        LEFT JOIN dbo.PhanCong c ON c.maPC=h.maPC LEFT JOIN dbo.PhieuKham p ON p.maLH=h.maLH
        LEFT JOIN dbo.HoaDon hd ON hd.maPhieuKham=p.maPhieuKham ORDER BY m.stt;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
