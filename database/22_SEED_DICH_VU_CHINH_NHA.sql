/* Seed bổ sung sau 21, dùng cùng quy tắc lấy mã số lớn nhất + 1 của DichVuBUS. */
SET XACT_ABORT ON;
IF COL_LENGTH('dbo.DichVu','nhomDichVu') IS NULL THROW 52201,N'Chạy script 21 trước.',1;
IF @@TRANCOUNT<>0 THROW 52202,N'Kết thúc giao dịch đang mở trước.',1;

DECLARE @mau table(ten nvarchar(150),phamVi varchar(14),donVi nvarchar(30),gia decimal(19,2));
INSERT @mau VALUES (N'Niềng răng toàn hàm','TOAN_HAM',N'Gói',30000000),
                   (N'Niềng răng hàm trên','HAM_TREN',N'Gói',16000000),
                   (N'Niềng răng hàm dưới','HAM_DUOI',N'Gói',16000000),
                   (N'Chỉnh nha từng răng','RANG',N'Răng',1500000);
BEGIN TRY
    BEGIN TRANSACTION;
    DECLARE @so int;
    SELECT @so=ISNULL(MAX(TRY_CONVERT(int,SUBSTRING(maDV,3,20))),0)
    FROM dbo.DichVu WITH (TABLOCKX,HOLDLOCK);
    IF EXISTS(SELECT 1 FROM dbo.DichVu d JOIN @mau m ON LTRIM(RTRIM(d.tenDV))=m.ten
             WHERE d.nhomDichVu<>'CHINH_NHA' OR d.phamViRang<>m.phamVi OR d.donViTinh<>m.donVi)
        THROW 52203,N'Trùng tên với dịch vụ có phạm vi hoặc nhóm khác. Đối chiếu danh mục trước khi chạy seed.',1;
    ;WITH Moi AS (
        SELECT m.*,@so+ROW_NUMBER() OVER(ORDER BY m.ten) AS so
        FROM @mau m WHERE NOT EXISTS(SELECT 1 FROM dbo.DichVu d WHERE LTRIM(RTRIM(d.tenDV))=m.ten)
    )
    INSERT dbo.DichVu(maDV,tenDV,donViTinh,donGia,thoiGianThucHien,dangApDung,phamViRang,nhomDichVu)
    SELECT 'DV'+FORMAT(so,'000','en-US'),ten,donVi,gia,30,1,phamVi,'CHINH_NHA' FROM Moi;
    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
