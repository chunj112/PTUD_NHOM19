/* 18 | BA CA, BA PHÒNG KHÁM VÀ BÀN LỄ TÂN P001
   Nâng cấp database DentaFlow đang dùng sau khi đã chuẩn hóa mã phòng kiểu PKXXX.
   Chọn database cần nâng cấp trong SSMS rồi chạy toàn bộ file.
*/
SET NOCOUNT ON;
SET XACT_ABORT ON;
SET QUOTED_IDENTIFIER ON;

IF @@TRANCOUNT <> 0 OR OBJECT_ID(N'dbo.PhanCong', N'U') IS NULL
   OR OBJECT_ID(N'dbo.PhongKham', N'U') IS NULL OR OBJECT_ID(N'dbo.PhieuKham', N'U') IS NULL
    THROW 52180, N'Chọn đúng database DentaFlow và kết thúc transaction đang mở.', 1;
IF OBJECT_ID(N'dbo.SeqPhongKham', N'SO') IS NULL
    THROW 52181, N'Cần chạy migration 17 chuẩn hóa mã phòng trước.', 1;
IF COL_LENGTH(N'dbo.LichHen', N'maPC') IS NULL
    THROW 52183, N'Cần hoàn tất migration 03 để lịch hẹn liên kết với phân công.', 1;

BEGIN TRY
    BEGIN TRANSACTION;
    DECLARE @Khoa INT;
    EXEC @Khoa = sys.sp_getapplock @Resource = N'DentaFlow:GhiNghiepVu',
        @LockMode = 'Exclusive', @LockOwner = 'Transaction', @LockTimeout = 15000;
    IF @Khoa < 0 THROW 52182, N'Ứng dụng đang ghi dữ liệu. Chờ thao tác hiện tại hoàn tất rồi chạy lại.', 1;

    -- 18.1. Mở ba phòng điều trị và bàn tiếp nhận. Các mã cũ giữ liên kết lịch sử.
    ALTER TABLE dbo.PhongKham DROP CONSTRAINT CK_PhongKham_Ma;
    ALTER TABLE dbo.PhongKham WITH CHECK ADD CONSTRAINT CK_PhongKham_Ma CHECK (
        (DATALENGTH(maPhong) = 4 AND maPhong COLLATE Latin1_General_100_BIN2 = 'P001')
        OR (DATALENGTH(maPhong) = 5 AND maPhong COLLATE Latin1_General_100_BIN2 LIKE 'PK[0-9][0-9][0-9]'
            AND maPhong <> 'PK000'));
    INSERT dbo.PhongKham(maPhong, tenPhong, trangThaiHoatDong)
    SELECT m.maPhong, m.tenPhong, 1
    FROM (VALUES ('PK001',N'Phòng khám 01'), ('PK002',N'Phòng khám 02'),
                 ('PK003',N'Phòng khám 03'), ('P001',N'Bàn lễ tân')) m(maPhong, tenPhong)
    WHERE NOT EXISTS (SELECT 1 FROM dbo.PhongKham p WHERE p.maPhong = m.maPhong);

    UPDATE dbo.PhongKham SET trangThaiHoatDong =
        CASE WHEN maPhong IN ('PK001','PK002','PK003','P001') THEN 1 ELSE 0 END
    WHERE trangThaiHoatDong <> CASE WHEN maPhong IN ('PK001','PK002','PK003','P001') THEN 1 ELSE 0 END;

    IF OBJECT_ID(N'dbo.CK_PhongKham_ViTriHoatDong', N'C') IS NULL
        ALTER TABLE dbo.PhongKham WITH CHECK ADD CONSTRAINT CK_PhongKham_ViTriHoatDong
            CHECK (trangThaiHoatDong = 0 OR maPhong IN ('PK001','PK002','PK003','P001'));
    IF OBJECT_ID(N'dbo.CK_PhieuKham_PhongDieuTri', N'C') IS NULL
        ALTER TABLE dbo.PhieuKham WITH CHECK ADD CONSTRAINT CK_PhieuKham_PhongDieuTri CHECK (maPhong <> 'P001');

    DECLARE @CaoNhat INT = (SELECT MAX(TRY_CONVERT(INT, RIGHT(maPhong, 3))) FROM dbo.PhongKham WHERE maPhong LIKE 'PK%');
    IF EXISTS (SELECT 1 FROM sys.sequences WHERE object_id = OBJECT_ID(N'dbo.SeqPhongKham')
        AND is_exhausted = 0 AND CONVERT(INT, current_value) <= @CaoNhat)
    BEGIN
        DECLARE @Tiep INT = CASE WHEN @CaoNhat = 999 THEN 999 ELSE @CaoNhat + 1 END;
        DECLARE @Lenh NVARCHAR(120) = N'ALTER SEQUENCE dbo.SeqPhongKham RESTART WITH ' + CONVERT(NVARCHAR(3), @Tiep);
        EXEC sys.sp_executesql @Lenh;
        IF @CaoNhat = 999
            EXEC sys.sp_executesql N'DECLARE @So INT = NEXT VALUE FOR dbo.SeqPhongKham;';
    END;

    -- 18.2. Gắn bàn cho ca lễ tân cũ đang để trống phòng, giữ mã, ngày và giờ của ca.
    IF OBJECT_ID(N'dbo.TR_PhanCong_BaCa', N'TR') IS NULL
        UPDATE pc SET maPhong = 'P001'
        FROM dbo.PhanCong pc JOIN dbo.NhanVien n ON n.maNV = pc.maNV
        WHERE n.chucVu = 'LE_TAN' AND pc.maPhong IS NULL;

    ALTER TABLE dbo.PhanCong DROP CONSTRAINT CK_PhanCong_Ca;
    ALTER TABLE dbo.PhanCong WITH CHECK ADD CONSTRAINT CK_PhanCong_Ca CHECK (caLam IN ('SANG','CHIEU','TOI'));

    -- 18.3. Kiểm tra số ca, khung giờ và vị trí cho mọi phân công mới hoặc đổi lịch.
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

    SELECT maPhong, tenPhong FROM dbo.PhongKham WHERE trangThaiHoatDong = 1 ORDER BY maPhong;
    -- Liệt kê ca tương lai theo lịch cũ để quản lý đối chiếu trước khi xếp lại.
    SELECT pc.maPC, pc.maNV, pc.maPhong, pc.ngayLam, pc.caLam, pc.gioBatDau, pc.gioKetThuc
    FROM dbo.PhanCong pc LEFT JOIN dbo.PhongKham p ON p.maPhong = pc.maPhong
    LEFT JOIN dbo.V_KhungCaLam k ON k.caLam = pc.caLam AND k.gioBatDau = pc.gioBatDau
                                AND k.gioKetThuc = pc.gioKetThuc
    WHERE pc.ngayLam >= CONVERT(DATE, DATEADD(HOUR, 7, SYSUTCDATETIME()))
      AND (p.maPhong IS NULL OR p.trangThaiHoatDong = 0 OR k.caLam IS NULL)
    ORDER BY pc.ngayLam, pc.gioBatDau, pc.maPhong;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
