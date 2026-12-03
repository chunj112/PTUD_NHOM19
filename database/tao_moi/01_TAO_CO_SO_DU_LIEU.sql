/* 01 | TẠO CƠ SỞ DỮ LIỆU MỚI
   Chạy trước các file 02–06 trong thư mục tao_moi bằng SSMS.
   Bộ cài sử dụng tên DENTAFLOW_SWING_DB.
*/
USE [master];
GO
SET NOCOUNT ON;

IF @@TRANCOUNT <> 0
    THROW 52010, N'Kết thúc transaction đang mở trước khi tạo database.', 1;
IF DB_ID(N'DENTAFLOW_SWING_DB') IS NOT NULL
    THROW 52011, N'DENTAFLOW_SWING_DB đã tồn tại. Hãy chuẩn bị lại database trước khi chạy bộ tạo mới.', 1;

EXEC(N'CREATE DATABASE [DENTAFLOW_SWING_DB]');
PRINT N'Đã tạo DENTAFLOW_SWING_DB. Tiếp tục với file 02.';
