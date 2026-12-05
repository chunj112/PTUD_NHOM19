-- Chỉ đọc metadata. Mở trên database DentaFlow cần kiểm tra trong SSMS.
SELECT DB_NAME() AS [Cơ sở dữ liệu],
    COL_LENGTH(N'dbo.Thuoc', N'hoatDong') AS [Danh mục],
    COL_LENGTH(N'dbo.DonThuoc', N'duLieuPhatHanh') AS [Snapshot phát hành],
    COL_LENGTH(N'dbo.ChiTietDonThuoc', N'huongDan') AS [Dòng đơn],
    COL_LENGTH(N'dbo.AnhXQuang', N'duLieu') AS [Ảnh gốc],
    COL_LENGTH(N'dbo.AnhXQuang', N'anhNho') AS [Ảnh thu nhỏ],
    COL_LENGTH(N'dbo.AnhXQuang_Rang', N'soRang') AS [Răng FDI];

SELECT t.name AS bang, i.name AS chiMuc, i.is_unique, i.is_primary_key
FROM sys.tables t JOIN sys.indexes i ON i.object_id=t.object_id
WHERE t.schema_id=SCHEMA_ID('dbo')
  AND t.name IN ('Thuoc','DonThuoc','ChiTietDonThuoc','AnhXQuang','AnhXQuang_Rang')
  AND i.index_id>0
ORDER BY t.name,i.index_id;

SELECT OBJECT_NAME(f.parent_object_id) AS bang, f.name,
       OBJECT_NAME(f.referenced_object_id) AS bangThamChieu, f.is_disabled, f.is_not_trusted
FROM sys.foreign_keys f
WHERE OBJECT_NAME(f.parent_object_id) IN ('DonThuoc','ChiTietDonThuoc','AnhXQuang','AnhXQuang_Rang')
ORDER BY bang,f.name;
