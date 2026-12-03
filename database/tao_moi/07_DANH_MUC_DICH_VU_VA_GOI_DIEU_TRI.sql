/* 07 | DANH MỤC DỊCH VỤ VÀ GÓI ĐIỀU TRỊ NHA KHOA
   Chạy trong SSMS sau 01–05 và sau khi có nhân viên quản lý đang làm việc.
   Nếu dùng dữ liệu demo, chạy 06 trước 07. Có thể chạy lại file 07.
   Nếu đã nạp bản cũ, file đổi các mã dịch vụ mẫu DV07-xxx sang DVnnn
   và cập nhật cả các liên kết đến chúng trong cùng giao dịch.

   Giá tính bằng VND, được xây dựng làm dữ liệu mẫu cho DentaFlow.
   Thời lượng là số phút gợi ý đặt lịch cho một buổi, kể cả hạng mục nhiều lần hẹn.
   Gói có giá niêm yết mẫu riêng. Số lượng, giới hạn và lượt theo dõi được ghi
   trong ghi chú gói vì danh sách dịch vụ trong schema chỉ lưu một liên kết cho mỗi mã.

   Nguồn tham khảo về nhóm dịch vụ, phạm vi và mặt bằng giá tại Việt Nam
   - Bệnh viện Răng Hàm Mặt Trung ương TP.HCM, danh mục giá khám chữa bệnh.
     https://benhvienranghammat.vn/bang-gia-dich-vu-kham-benh-chua-benh/
   - Bệnh viện Răng Hàm Mặt Sài Gòn, giá nha khoa tổng quát và implant.
     https://benhvienranghammatsg.vn/bang-gia-nha-khoa-tong-quat
     https://benhvienranghammatsg.vn/bang-gia-cay-ghep-rang-implant-2023/
   - Nha khoa Đức Nhân, giá nha khoa tổng quát, trẻ em, chỉnh nha và phục hình.
     https://nhakhoaducnhan.vn/bang-gia
   - Nha khoa I-Dent, giá implant đơn lẻ, phục hình và toàn hàm.
     https://nhakhoaident.com/bang-gia/
   - Vinmec Đà Nẵng, danh mục răng hàm mặt, chẩn đoán hình ảnh và khí cụ.
     https://www.vinmec.com/static/uploads/bang_gia_dich_vu_benh_vien_da_khoa_vinmec_da_nang_vn_t1_2026_01fab73f31.pdf
*/
USE [DENTAFLOW_SWING_DB];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;

IF DB_NAME() <> N'DENTAFLOW_SWING_DB' OR @@TRANCOUNT <> 0
    THROW 52080, N'Chọn đúng database DentaFlow và kết thúc transaction đang mở.', 1;

IF OBJECT_ID(N'dbo.GoiDieuTriDichVu', N'U') IS NULL
   OR OBJECT_ID(N'dbo.GiaDichVuNhomRang', N'U') IS NULL
   OR COL_LENGTH(N'dbo.DichVu', N'giaTheoNhomRang') IS NULL
   OR COL_LENGTH(N'dbo.DichVu', N'phamViRang') IS NULL
    THROW 52081, N'Cần có schema dịch vụ, giá theo nhóm răng và gói điều trị trước khi nạp file 07.', 1;

-- 07.1. Mã chuẩn theo thứ tự danh mục. maCu nhận diện các dòng đã nạp từ bản 07 cũ.
DECLARE @DichVuMau TABLE (
    maDV VARCHAR(20) PRIMARY KEY CHECK (
        DATALENGTH(maDV) = 5 AND maDV COLLATE Latin1_General_100_BIN2 LIKE 'DV[0-9][0-9][0-9]'),
    maCu VARCHAR(20) NOT NULL UNIQUE,
    tenDV NVARCHAR(150) NOT NULL UNIQUE,
    donViTinh NVARCHAR(30) NOT NULL,
    donGia DECIMAL(19,2) NOT NULL CHECK (donGia >= 0),
    thoiGianThucHien INT NOT NULL CHECK (thoiGianThucHien BETWEEN 1 AND 240),
    phamViRang VARCHAR(14) NOT NULL CHECK (phamViRang IN ('KHONG','RANG','HAM','HAM_TUY_CHON')),
    giaTheoNhomRang BIT NOT NULL,
    moTa NVARCHAR(2000) NOT NULL
);
INSERT @DichVuMau(maDV, maCu, tenDV, donViTinh, donGia, thoiGianThucHien, phamViRang, giaTheoNhomRang, moTa) VALUES
    -- Khám, hồ sơ và chẩn đoán hình ảnh
    ('DV006', 'DV07-101', N'Khám nha khoa trẻ em', N'Lần', 180000, 20, 'KHONG', 0, N'Kiểm tra răng sữa, răng đang mọc và ghi nhận nhu cầu dự phòng.'),
    ('DV007', 'DV07-102', N'Khám cấp cứu răng miệng', N'Lần', 300000, 25, 'KHONG', 0, N'Đánh giá tình trạng đau, sưng hoặc chấn thương. Thủ thuật và chụp phim tính riêng.'),
    ('DV008', 'DV07-103', N'Khám chuyên khoa nha chu', N'Lần', 300000, 30, 'KHONG', 0, N'Đánh giá nướu, độ lung lay và lập sơ đồ nha chu cơ bản.'),
    ('DV009', 'DV07-104', N'Khám và tư vấn chỉnh nha', N'Lần', 300000, 30, 'KHONG', 0, N'Đánh giá khớp cắn và thu thập thông tin ban đầu.'),
    ('DV010', 'DV07-105', N'Khám và tư vấn cấy ghép implant', N'Lần', 350000, 30, 'KHONG', 0, N'Đánh giá khoảng mất răng và lập kế hoạch thăm dò trước phục hình.'),
    ('DV011', 'DV07-106', N'Tái khám chuyên khoa răng hàm mặt', N'Lần', 150000, 15, 'KHONG', 0, N'Đánh giá diễn tiến sau điều trị. Các kỹ thuật tại buổi tái khám được ghi riêng.'),
    ('DV012', 'DV07-107', N'Chụp X-quang cận chóp kỹ thuật số', N'Phim', 120000, 10, 'KHONG', 0, N'Phim trong miệng ghi hình vùng quanh chóp một nhóm răng nhỏ.'),
    ('DV013', 'DV07-108', N'Chụp X-quang cánh cắn', N'Phim', 140000, 10, 'KHONG', 0, N'Một phim khảo sát mặt bên thân răng và mào xương vùng răng sau.'),
    ('DV014', 'DV07-109', N'Chụp X-quang mặt nhai', N'Phim', 160000, 15, 'KHONG', 0, N'Một phim trong miệng ghi hình vùng hàm được chỉ định.'),
    ('DV015', 'DV07-110', N'Chụp X-quang toàn cảnh Panorama', N'Phim', 280000, 15, 'KHONG', 0, N'Ghi hình toàn cảnh hai cung răng và vùng xương hàm.'),
    ('DV016', 'DV07-111', N'Chụp X-quang sọ nghiêng Cephalometric', N'Phim', 280000, 15, 'KHONG', 0, N'Phim sọ nghiêng dùng trong đánh giá chỉnh nha.'),
    ('DV017', 'DV07-112', N'Chụp CBCT vùng răng khu trú', N'Lần', 550000, 20, 'KHONG', 0, N'Chụp thể tích nhỏ theo chỉ định của nha sĩ.'),
    ('DV018', 'DV07-113', N'Chụp CBCT hai hàm', N'Lần', 1100000, 25, 'KHONG', 0, N'Khảo sát ba chiều vùng hàm trên và hàm dưới.'),
    ('DV019', 'DV07-114', N'Chụp bộ ảnh hồ sơ nha khoa', N'Bộ', 300000, 20, 'KHONG', 0, N'Ảnh ngoài mặt và trong miệng dùng để lưu hồ sơ.'),
    ('DV020', 'DV07-115', N'Quét kỹ thuật số trong miệng hai hàm', N'Bộ', 600000, 25, 'KHONG', 0, N'Lưu mẫu hàm và tương quan khớp cắn dạng số.'),
    ('DV021', 'DV07-116', N'Lấy dấu và đổ mẫu nghiên cứu hai hàm', N'Bộ', 400000, 30, 'KHONG', 0, N'Một bộ mẫu thạch cao hai cung răng.'),
    ('DV022', 'DV07-117', N'Đo túi nha chu và lập sơ đồ đầy đủ', N'Lần', 450000, 30, 'KHONG', 0, N'Ghi số đo, chảy máu và các vị trí cần theo dõi.'),

    -- Vệ sinh, dự phòng và giảm ê buốt
    ('DV023', 'DV07-121', N'Đánh bóng răng chuyên nghiệp', N'Lần', 180000, 20, 'HAM_TUY_CHON', 0, N'Đánh bóng bề mặt răng đã làm sạch.'),
    ('DV024', 'DV07-122', N'Làm sạch mảng bám bằng bột khí', N'Lần', 450000, 30, 'HAM_TUY_CHON', 0, N'Vệ sinh bề mặt và xử lý vết nhiễm màu ngoài men.'),
    ('DV025', 'DV07-123', N'Vệ sinh răng miệng chuyên sâu hai hàm', N'Lần', 700000, 50, 'KHONG', 0, N'Gồm lấy cao răng, làm sạch vết màu và đánh bóng hai hàm.'),
    ('DV026', 'DV07-124', N'Bôi vecni fluor dự phòng', N'Lần', 400000, 15, 'KHONG', 0, N'Ghi nhận một lượt bôi fluor theo chỉ định.'),
    ('DV027', 'DV07-125', N'Bôi gel fluor tại ghế', N'Lần', 300000, 20, 'KHONG', 0, N'Một lượt dự phòng bằng gel fluor tại phòng khám.'),
    ('DV028', 'DV07-126', N'Trám bít hố rãnh răng vĩnh viễn', N'Răng', 300000, 20, 'RANG', 0, N'Phủ vật liệu bảo vệ rãnh mặt nhai của một răng.'),
    ('DV029', 'DV07-127', N'Bôi thuốc giảm nhạy cảm ngà', N'Răng', 190000, 20, 'RANG', 0, N'Một lượt xử lý ê buốt tại bề mặt răng được chọn.'),
    ('DV030', 'DV07-128', N'Hướng dẫn vệ sinh và đánh giá mảng bám', N'Lần', 150000, 20, 'KHONG', 0, N'Nhuộm phát hiện mảng bám và hướng dẫn dụng cụ vệ sinh phù hợp.'),
    ('DV031', 'DV07-129', N'Vệ sinh quanh khí cụ chỉnh nha', N'Lần', 450000, 35, 'KHONG', 0, N'Làm sạch quanh mắc cài và khí cụ trong một buổi.'),
    ('DV032', 'DV07-130', N'Vệ sinh phục hình tháo lắp', N'Hàm', 250000, 25, 'HAM', 0, N'Làm sạch một hàm giả đang sử dụng tại phòng khám.'),
    ('DV033', 'DV07-131', N'Vệ sinh và kiểm tra implant định kỳ', N'Lần', 650000, 40, 'KHONG', 0, N'Đánh giá mô quanh implant và vệ sinh phục hình trong một lượt.'),
    ('DV034', 'DV07-132', N'Làm sạch vết nhiễm màu bề mặt răng', N'Lần', 350000, 25, 'HAM_TUY_CHON', 0, N'Xử lý vết màu ngoại sinh trong một lượt chăm sóc.'),

    -- Phục hồi trực tiếp và bảo tồn mô răng
    ('DV035', 'DV07-141', N'Trám composite một mặt', N'Răng', 450000, 30, 'RANG', 0, N'Phục hồi một mặt của răng bằng vật liệu màu răng.'),
    ('DV036', 'DV07-142', N'Trám composite hai mặt', N'Răng', 650000, 40, 'RANG', 0, N'Phục hồi hai mặt trên cùng một răng.'),
    ('DV037', 'DV07-143', N'Trám composite từ ba mặt', N'Răng', 900000, 50, 'RANG', 0, N'Phục hồi vùng mất mô rộng trên một răng.'),
    ('DV038', 'DV07-144', N'Trám GIC răng vĩnh viễn', N'Răng', 350000, 30, 'RANG', 0, N'Phục hồi một răng bằng xi măng glass ionomer.'),
    ('DV039', 'DV07-145', N'Trám cổ răng theo nhóm răng', N'Răng', 500000, 30, 'RANG', 1, N'Giá áp dụng theo nhóm răng đã chọn trong sơ đồ răng.'),
    ('DV040', 'DV07-146', N'Trám thẩm mỹ góc răng cửa', N'Răng', 1000000, 55, 'RANG', 0, N'Tái tạo góc răng trước bằng vật liệu màu răng.'),
    ('DV041', 'DV07-147', N'Đóng khe thưa bằng composite', N'Răng', 1200000, 60, 'RANG', 0, N'Đơn giá theo số răng được tạo hình.'),
    ('DV042', 'DV07-148', N'Đắp veneer composite trực tiếp', N'Răng', 1600000, 65, 'RANG', 0, N'Tạo hình bề mặt răng bằng composite tại ghế.'),
    ('DV043', 'DV07-149', N'Thay miếng trám cũ bằng composite', N'Răng', 750000, 45, 'RANG', 0, N'Thay miếng trám trên một răng, chưa gồm nội nha.'),
    ('DV044', 'DV07-150', N'Trám tạm bảo vệ răng', N'Răng', 200000, 20, 'RANG', 0, N'Phục hồi tạm thời, chưa gồm phục hồi sau cùng.'),
    ('DV045', 'DV07-151', N'Che tủy gián tiếp bằng vật liệu sinh học', N'Răng', 650000, 35, 'RANG', 0, N'Hạng mục bảo tồn tủy theo đánh giá chuyên môn.'),
    ('DV046', 'DV07-152', N'Che tủy trực tiếp bằng vật liệu sinh học', N'Răng', 1100000, 45, 'RANG', 0, N'Đơn giá cho một răng được chỉ định che tủy trực tiếp.'),
    ('DV047', 'DV07-153', N'Tái tạo cùi răng bằng composite', N'Răng', 950000, 40, 'RANG', 0, N'Tạo nền cho phục hình trên một răng, chưa gồm chốt và mão.'),
    ('DV048', 'DV07-154', N'Lắp chốt sợi thủy tinh', N'Răng', 1000000, 40, 'RANG', 0, N'Đơn giá lắp chốt cho một răng, chưa gồm mão.'),
    ('DV049', 'DV07-155', N'Sửa và đánh bóng miếng trám cũ', N'Răng', 280000, 25, 'RANG', 0, N'Chỉnh bờ và bề mặt miếng trám khi có thể bảo tồn.'),
    ('DV050', 'DV07-156', N'Phục hồi mòn cạnh cắn bằng composite', N'Răng', 850000, 45, 'RANG', 0, N'Tạo lại vùng mất mô cạnh cắn trên một răng.'),

    -- Nội nha và xử trí biến chứng nội nha
    ('DV051', 'DV07-161', N'Mở đường vào tủy xử trí cấp cứu', N'Răng', 550000, 45, 'RANG', 0, N'Phí buổi xử trí ban đầu. Điều trị nội nha hoàn chỉnh báo riêng.'),
    ('DV052', 'DV07-162', N'Nội nha răng một ống tủy', N'Răng', 1600000, 60, 'RANG', 0, N'Giá cho một răng theo số ống đã xác định, chưa gồm mão.'),
    ('DV053', 'DV07-163', N'Nội nha răng hai ống tủy', N'Răng', 2200000, 75, 'RANG', 0, N'Giá dịch vụ tính cho một răng, thời lượng dự kiến theo buổi.'),
    ('DV054', 'DV07-164', N'Nội nha răng từ ba ống tủy', N'Răng', 3200000, 90, 'RANG', 0, N'Giá cho một răng nhiều ống tủy, chưa gồm phục hình sau tủy.'),
    ('DV055', 'DV07-165', N'Điều trị lại nội nha một ống tủy', N'Răng', 2300000, 75, 'RANG', 0, N'Điều trị lại một răng, tháo chốt phức tạp tính riêng.'),
    ('DV056', 'DV07-166', N'Điều trị lại nội nha hai ống tủy', N'Răng', 3000000, 90, 'RANG', 0, N'Điều trị lại một răng có hai ống đã được xử lý.'),
    ('DV057', 'DV07-167', N'Điều trị lại nội nha từ ba ống tủy', N'Răng', 4200000, 110, 'RANG', 0, N'Điều trị lại răng nhiều ống tủy, chưa gồm phục hình.'),
    ('DV058', 'DV07-168', N'Tháo chốt trong nội nha', N'Răng', 900000, 45, 'RANG', 0, N'Chi phí tháo chốt trên một răng trước khi điều trị lại.'),
    ('DV059', 'DV07-169', N'Xử lý dụng cụ gãy trong ống tủy', N'Răng', 1500000, 60, 'RANG', 0, N'Hạng mục chuyên sâu khi có chỉ định và đủ trang thiết bị.'),
    ('DV060', 'DV07-170', N'Sửa lỗ thủng chân răng bằng vật liệu sinh học', N'Răng', 1700000, 60, 'RANG', 0, N'Sửa một vị trí trên răng, chưa gồm điều trị tủy toàn bộ.'),
    ('DV061', 'DV07-171', N'Điều trị tạo hàng rào chóp', N'Răng', 2400000, 70, 'RANG', 0, N'Hạng mục nội nha cho răng vĩnh viễn có chóp chưa đóng.'),
    ('DV062', 'DV07-172', N'Điều trị nội nha tái sinh', N'Răng', 3000000, 75, 'RANG', 0, N'Ghi nhận một hạng mục nội nha bảo tồn chuyên sâu theo chỉ định.'),
    ('DV063', 'DV07-173', N'Phẫu thuật cắt chóp và xử lý tổn thương quanh chóp', N'Răng', 3200000, 90, 'RANG', 0, N'Phí cho một răng, chụp phim và xét nghiệm mô tính riêng nếu phát sinh.'),
    ('DV064', 'DV07-174', N'Nội nha răng vĩnh viễn theo nhóm răng', N'Răng', 1850000, 80, 'RANG', 1, N'Dùng bảng giá nhóm răng. Ca phức tạp có thể dùng dòng giá theo số ống tủy.'),
    ('DV065', 'DV07-175', N'Đặt thuốc và đóng tạm giữa các buổi nội nha', N'Răng', 330000, 25, 'RANG', 0, N'Hạng mục giữa buổi nếu báo phí riêng trong dự toán.'),

    -- Nha khoa trẻ em
    ('DV066', 'DV07-181', N'Vệ sinh và đánh bóng răng sữa', N'Lần', 220000, 25, 'KHONG', 0, N'Làm sạch và đánh bóng trong một lượt chăm sóc cho trẻ.'),
    ('DV067', 'DV07-182', N'Trám GIC răng sữa', N'Răng', 220000, 25, 'RANG', 0, N'Một phục hồi GIC trên răng sữa được chọn.'),
    ('DV068', 'DV07-183', N'Trám composite răng sữa', N'Răng', 350000, 30, 'RANG', 0, N'Một phục hồi màu răng trên răng sữa.'),
    ('DV069', 'DV07-184', N'Trám bít hố rãnh răng mới mọc', N'Răng', 320000, 20, 'RANG', 0, N'Một vị trí rãnh răng, áp dụng theo chỉ định nha khoa trẻ em.'),
    ('DV070', 'DV07-185', N'Bôi SDF kiểm soát tổn thương sâu răng', N'Răng', 140000, 15, 'RANG', 0, N'Ghi nhận một lượt trên một răng, gồm tư vấn đặc tính đổi màu vùng tổn thương.'),
    ('DV071', 'DV07-186', N'Điều trị tủy buồng răng sữa', N'Răng', 600000, 40, 'RANG', 0, N'Điều trị phần tủy buồng một răng sữa, mão thép tính riêng.'),
    ('DV072', 'DV07-187', N'Điều trị nội nha răng sữa', N'Răng', 850000, 50, 'RANG', 0, N'Xử lý hệ thống ống tủy một răng sữa, chưa gồm phục hồi cuối.'),
    ('DV073', 'DV07-188', N'Phục hồi răng sữa bằng mão thép', N'Răng', 1150000, 45, 'RANG', 0, N'Một mão thép chế sẵn và công gắn cho một răng.'),
    ('DV074', 'DV07-189', N'Phục hồi răng sữa bằng mão zirconia', N'Răng', 2000000, 55, 'RANG', 0, N'Một mão thẩm mỹ chế sẵn dành cho răng sữa.'),
    ('DV075', 'DV07-190', N'Nhổ răng sữa lung lay', N'Răng', 100000, 15, 'RANG', 0, N'Nhổ một răng sữa đơn giản.'),
    ('DV076', 'DV07-191', N'Nhổ răng sữa cần gây tê tại chỗ', N'Răng', 220000, 25, 'RANG', 0, N'Áp dụng cho một răng theo đánh giá của nha sĩ.'),
    ('DV077', 'DV07-192', N'Khí cụ giữ khoảng cố định một vị trí', N'Vị trí', 1300000, 40, 'HAM_TUY_CHON', 0, N'Gồm khí cụ và lượt gắn cho một vị trí mất răng sữa.'),
    ('DV078', 'DV07-193', N'Khí cụ giữ khoảng tháo lắp', N'Hàm', 2400000, 45, 'HAM', 0, N'Làm và giao khí cụ cho một cung hàm.'),
    ('DV079', 'DV07-194', N'Kiểm tra khí cụ giữ khoảng', N'Lần', 200000, 20, 'HAM_TUY_CHON', 0, N'Kiểm tra độ lưu và tình trạng mọc răng ở một buổi.'),
    ('DV080', 'DV07-195', N'Khám theo dõi mọc răng ở trẻ', N'Lần', 180000, 20, 'KHONG', 0, N'Ghi nhận quá trình thay răng và cập nhật kế hoạch theo dõi.'),
    ('DV081', 'DV07-196', N'Dẫn lưu ổ viêm do răng sữa', N'Vị trí', 400000, 30, 'HAM_TUY_CHON', 0, N'Một hạng mục xử trí tổn thương khu trú theo đánh giá chuyên môn.'),

    -- Nha chu và điều trị mô mềm
    ('DV082', 'DV07-201', N'Xử lý mặt chân răng điều trị nha chu', N'Vùng', 750000, 45, 'HAM_TUY_CHON', 0, N'Một vùng nha chu được xác định trong hồ sơ, chưa gồm phẫu thuật.'),
    ('DV083', 'DV07-202', N'Chăm sóc nha chu duy trì', N'Lần', 530000, 40, 'KHONG', 0, N'Tái đo vị trí nguy cơ và vệ sinh duy trì sau điều trị.'),
    ('DV084', 'DV07-203', N'Điều trị viêm nướu hai hàm', N'Lần', 650000, 45, 'KHONG', 0, N'Một buổi vệ sinh và xử trí viêm nướu mức cơ bản.'),
    ('DV085', 'DV07-204', N'Xử trí ổ áp xe nha chu', N'Vị trí', 650000, 40, 'HAM_TUY_CHON', 0, N'Một vùng viêm khu trú, phí bổ sung tùy chỉ định.'),
    ('DV086', 'DV07-205', N'Phẫu thuật lật vạt nha chu', N'Vùng', 3400000, 90, 'HAM_TUY_CHON', 0, N'Đơn giá một vùng, chưa gồm vật liệu tái tạo.'),
    ('DV087', 'DV07-206', N'Tái tạo mô nha chu có hướng dẫn', N'Vị trí', 6500000, 100, 'HAM_TUY_CHON', 0, N'Mức minh họa cho một vị trí sử dụng vật liệu tái tạo tiêu chuẩn.'),
    ('DV088', 'DV07-207', N'Cắt nướu chỉnh đường viền theo răng', N'Răng', 1100000, 40, 'RANG', 0, N'Tạo hình viền nướu cho một răng, chưa gồm chỉnh xương.'),
    ('DV089', 'DV07-208', N'Làm dài thân răng lâm sàng', N'Răng', 1800000, 60, 'RANG', 0, N'Hạng mục quanh một răng, phục hình răng được báo riêng.'),
    ('DV090', 'DV07-209', N'Ghép nướu che phủ chân răng', N'Vùng', 5500000, 90, 'HAM_TUY_CHON', 0, N'Giá theo vùng ghép nhỏ đã ghi trong kế hoạch.'),
    ('DV091', 'DV07-210', N'Ghép nướu tự do tăng mô sừng hóa', N'Vùng', 4800000, 85, 'HAM_TUY_CHON', 0, N'Đơn giá theo vùng, chưa gồm các xử trí đi kèm.'),
    ('DV092', 'DV07-211', N'Nẹp ổn định nhóm răng lung lay', N'Vùng', 1600000, 55, 'HAM_TUY_CHON', 0, N'Nẹp bảo tồn một đoạn răng theo chỉ định.'),
    ('DV093', 'DV07-212', N'Tạo hình nướu thẩm mỹ vùng răng trước', N'Vùng', 4500000, 80, 'HAM_TUY_CHON', 0, N'Giá mẫu cho một đoạn răng trước, chưa gồm phục hình sứ.'),
    ('DV094', 'DV07-213', N'Tháo nẹp nha chu và hoàn thiện bề mặt', N'Vùng', 500000, 30, 'HAM_TUY_CHON', 0, N'Áp dụng cho một đoạn nẹp hiện có.'),
    ('DV095', 'DV07-214', N'Đánh giá lại đáp ứng điều trị nha chu', N'Lần', 300000, 25, 'KHONG', 0, N'Ghi nhận thay đổi lâm sàng và kế hoạch duy trì.'),
    ('DV096', 'DV07-215', N'Vệ sinh dưới nướu từng túi nha chu', N'Vị trí', 340000, 25, 'HAM_TUY_CHON', 0, N'Một vị trí được chỉ định điều trị cục bộ.'),
    ('DV097', 'DV07-216', N'Xử trí viêm mô mềm quanh implant', N'Vị trí', 850000, 45, 'HAM_TUY_CHON', 0, N'Điều trị bảo tồn một vùng quanh implant. Phẫu thuật tính riêng.'),

    -- Nhổ răng, tiểu phẫu và xử trí chấn thương
    ('DV098', 'DV07-221', N'Nhổ răng vĩnh viễn một chân đơn giản', N'Răng', 550000, 30, 'RANG', 0, N'Áp dụng cho một răng một chân theo đánh giá độ khó.'),
    ('DV099', 'DV07-222', N'Nhổ răng vĩnh viễn nhiều chân', N'Răng', 950000, 45, 'RANG', 0, N'Nhổ một răng nhiều chân, chưa gồm kỹ thuật bảo tồn ổ răng.'),
    ('DV100', 'DV07-223', N'Nhổ chân răng sót', N'Răng', 750000, 40, 'RANG', 0, N'Xử trí phần chân còn sót tại một vị trí răng.'),
    ('DV101', 'DV07-224', N'Nhổ răng khôn mọc thẳng', N'Răng', 1200000, 45, 'RANG', 0, N'Một răng khôn mọc thẳng, giá thay đổi theo vị trí và độ khó.'),
    ('DV102', 'DV07-225', N'Tiểu phẫu răng khôn hàm trên mọc lệch', N'Răng', 1850000, 60, 'RANG', 0, N'Mức mẫu cho một răng khôn hàm trên có chỉ định tiểu phẫu.'),
    ('DV103', 'DV07-226', N'Tiểu phẫu răng khôn hàm dưới mọc lệch', N'Răng', 2600000, 75, 'RANG', 0, N'Đơn giá cho một răng, phim CBCT được ghi riêng khi cần.'),
    ('DV104', 'DV07-227', N'Tiểu phẫu răng khôn ngầm độ khó cao', N'Răng', 3900000, 95, 'RANG', 0, N'Mức mẫu cho ca chuyên sâu tại cơ sở đủ điều kiện.'),
    ('DV105', 'DV07-228', N'Tiểu phẫu bộc lộ răng ngầm chỉnh nha', N'Răng', 3000000, 75, 'RANG', 0, N'Bộc lộ một răng ngầm phục vụ kéo chỉnh nha, khí cụ tính riêng.'),
    ('DV106', 'DV07-229', N'Tiểu phẫu lấy răng thừa', N'Răng', 2800000, 70, 'RANG', 0, N'Lấy một răng thừa theo chỉ định và điều kiện chuyên môn.'),
    ('DV107', 'DV07-230', N'Xử trí viêm quanh thân răng khôn', N'Vị trí', 450000, 30, 'HAM_TUY_CHON', 0, N'Một lượt xử trí viêm khu trú, nhổ răng được tính riêng.'),
    ('DV108', 'DV07-231', N'Xử trí viêm ổ răng sau nhổ', N'Vị trí', 480000, 25, 'HAM_TUY_CHON', 0, N'Một buổi điều trị biến chứng tại ổ răng đã nhổ.'),
    ('DV109', 'DV07-232', N'Dẫn lưu áp xe răng miệng khu trú', N'Vị trí', 650000, 40, 'HAM_TUY_CHON', 0, N'Một hạng mục xử trí tại chỗ, điều trị nguyên nhân ghi riêng.'),
    ('DV110', 'DV07-233', N'Cắt thắng môi hoặc lưỡi tại chỗ', N'Vị trí', 1500000, 45, 'KHONG', 0, N'Tiểu phẫu một vị trí mô mềm theo chỉ định.'),
    ('DV111', 'DV07-234', N'Chỉnh sửa mào xương ổ răng trước phục hình', N'Vùng', 2400000, 65, 'HAM_TUY_CHON', 0, N'Chỉnh một vùng xương ổ để chuẩn bị phục hình.'),
    ('DV112', 'DV07-235', N'Sinh thiết tổn thương niêm mạc miệng nhỏ', N'Mẫu', 1500000, 45, 'KHONG', 0, N'Phí lấy một mẫu khi có chỉ định, xét nghiệm giải phẫu bệnh tính riêng.'),
    ('DV113', 'DV07-236', N'Cố định tạm răng do chấn thương', N'Vùng', 1450000, 55, 'HAM_TUY_CHON', 0, N'Nẹp một vùng răng gặp chấn thương theo đánh giá tại chỗ.'),
    ('DV114', 'DV07-237', N'Cắt chỉ và kiểm tra vết thương', N'Lần', 180000, 15, 'KHONG', 0, N'Một lần kiểm tra sau tiểu phẫu và cắt chỉ nếu phù hợp.'),
    ('DV115', 'DV07-238', N'Nhổ răng vĩnh viễn theo nhóm răng', N'Răng', 650000, 45, 'RANG', 1, N'Dùng bảng giá nhóm răng cho ca thông thường, tiểu phẫu báo riêng.'),

    -- Phục hình cố định và tháo lắp
    ('DV116', 'DV07-241', N'Làm mão nhựa tạm', N'Răng', 350000, 35, 'RANG', 0, N'Một mão tạm trong thời gian chờ phục hình chính thức.'),
    ('DV117', 'DV07-242', N'Phục hình mão sứ kim loại', N'Răng', 1900000, 60, 'RANG', 0, N'Một mão sứ khung hợp kim cơ bản, nội nha và cùi tính riêng.'),
    ('DV118', 'DV07-243', N'Phục hình mão sứ titan', N'Răng', 2900000, 60, 'RANG', 0, N'Một mão sứ khung titan, tính theo đơn vị răng.'),
    ('DV119', 'DV07-244', N'Phục hình mão zirconia nguyên khối', N'Răng', 5100000, 65, 'RANG', 0, N'Một mão zirconia nguyên khối, chưa gồm điều trị trước phục hình.'),
    ('DV120', 'DV07-245', N'Phục hình mão zirconia nhiều lớp', N'Răng', 6800000, 65, 'RANG', 0, N'Một mão phục hình có lớp thẩm mỹ, tính theo răng.'),
    ('DV121', 'DV07-246', N'Phục hình mão lithium disilicate', N'Răng', 7200000, 65, 'RANG', 0, N'Một mão toàn sứ lithium disilicate.'),
    ('DV122', 'DV07-247', N'Inlay sứ bảo tồn mô răng', N'Răng', 4900000, 60, 'RANG', 0, N'Phục hình gián tiếp phần nằm trong thân răng.'),
    ('DV123', 'DV07-248', N'Onlay sứ bảo tồn mô răng', N'Răng', 5500000, 65, 'RANG', 0, N'Phục hình sứ bán phần che phủ một hoặc nhiều múi.'),
    ('DV124', 'DV07-249', N'Overlay sứ che phủ mặt nhai', N'Răng', 6000000, 70, 'RANG', 0, N'Phục hình gián tiếp mặt nhai trên một răng.'),
    ('DV125', 'DV07-250', N'Endocrown sứ', N'Răng', 6300000, 70, 'RANG', 0, N'Phục hình sứ bảo tồn cho một răng đã điều trị tủy phù hợp.'),
    ('DV126', 'DV07-251', N'Nhịp cầu sứ kim loại', N'Đơn vị', 2100000, 45, 'HAM_TUY_CHON', 0, N'Đơn giá một nhịp thay răng mất, các mão trụ tính riêng.'),
    ('DV127', 'DV07-252', N'Nhịp cầu zirconia', N'Đơn vị', 5200000, 45, 'HAM_TUY_CHON', 0, N'Đơn giá một nhịp zirconia, các mão trụ tính riêng.'),
    ('DV128', 'DV07-253', N'Cầu dán thay một răng', N'Bộ', 6200000, 75, 'HAM_TUY_CHON', 0, N'Một phục hình dán thay một răng, theo thiết kế được chỉ định.'),
    ('DV129', 'DV07-254', N'Tháo mão hoặc đơn vị cầu cũ', N'Đơn vị', 500000, 30, 'HAM_TUY_CHON', 0, N'Một đơn vị phục hình cần tháo. Điều trị răng bên dưới báo riêng.'),
    ('DV130', 'DV07-255', N'Gắn lại mão bong', N'Răng', 450000, 25, 'RANG', 0, N'Phục hình còn phù hợp để gắn lại, vật liệu làm mão mới tính riêng.'),
    ('DV131', 'DV07-256', N'Chỉnh khớp cắn sau gắn phục hình', N'Lần', 260000, 20, 'KHONG', 0, N'Một lượt chỉnh và kiểm tra điểm chạm trên phục hình.'),
    ('DV132', 'DV07-257', N'Hàm giả bán phần nền nhựa cứng', N'Hàm', 3600000, 55, 'HAM', 0, N'Một hàm bán phần nền nhựa với cấu hình mẫu tối đa ba răng giả.'),
    ('DV133', 'DV07-258', N'Hàm giả bán phần nền dẻo', N'Hàm', 4800000, 55, 'HAM', 0, N'Một hàm nền dẻo với cấu hình mẫu tối đa ba răng giả.'),
    ('DV134', 'DV07-259', N'Hàm giả bán phần khung kim loại', N'Hàm', 7800000, 65, 'HAM', 0, N'Một hàm khung kim loại theo thiết kế thông thường.'),
    ('DV135', 'DV07-260', N'Hàm giả toàn phần nền nhựa tiêu chuẩn', N'Hàm', 6000000, 70, 'HAM', 0, N'Một hàm toàn phần. Giá theo một cung hàm.'),
    ('DV136', 'DV07-261', N'Hàm giả toàn phần thiết kế kỹ thuật số', N'Hàm', 9500000, 75, 'HAM', 0, N'Một hàm toàn phần thiết kế số và lượt giao.'),
    ('DV137', 'DV07-262', N'Hàm giả tạm sau nhổ răng', N'Hàm', 3300000, 45, 'HAM', 0, N'Một hàm tạm dùng trong giai đoạn chuyển tiếp.'),
    ('DV138', 'DV07-263', N'Sửa gãy nền hàm giả', N'Hàm', 750000, 35, 'HAM', 0, N'Sửa một hàm hiện có, chưa gồm thay toàn bộ nền.'),
    ('DV139', 'DV07-264', N'Đệm chỉnh nền hàm giả', N'Hàm', 950000, 40, 'HAM', 0, N'Lót lại mặt tiếp xúc trên một hàm giả.'),
    ('DV140', 'DV07-265', N'Bổ sung răng vào hàm giả', N'Răng giả', 420000, 30, 'HAM_TUY_CHON', 0, N'Thêm một răng giả trên nền hàm hiện có.'),
    ('DV141', 'DV07-266', N'Chỉnh điểm đau do hàm giả', N'Lần', 200000, 20, 'HAM_TUY_CHON', 0, N'Một lượt kiểm tra và chỉnh vị trí cấn.'),
    ('DV142', 'DV07-267', N'Thay móc hàm giả bán phần', N'Móc', 420000, 35, 'HAM_TUY_CHON', 0, N'Đơn giá thay một móc của hàm đang sử dụng.'),
    ('DV143', 'DV07-268', N'Lấy dấu phục hình chức năng', N'Hàm', 420000, 35, 'HAM', 0, N'Một lượt lấy dấu cho một hàm, áp dụng khi tính riêng.'),
    ('DV144', 'DV07-269', N'Thử răng và ghi tương quan khớp cắn', N'Hàm', 500000, 45, 'HAM', 0, N'Một lượt thử phục hình tháo lắp, áp dụng khi tính riêng.'),

    -- Thẩm mỹ nha khoa
    ('DV145', 'DV07-271', N'Tẩy trắng răng tại phòng khám', N'Hai hàm', 3000000, 75, 'KHONG', 0, N'Một lượt cho hai hàm, gồm đánh giá màu trước và sau thực hiện.'),
    ('DV146', 'DV07-272', N'Tẩy trắng răng tại nhà có máng cá nhân', N'Hai hàm', 1800000, 35, 'KHONG', 0, N'Gồm cặp máng và bộ vật liệu mẫu, thời lượng ghi cho một lượt nhận và hướng dẫn.'),
    ('DV147', 'DV07-273', N'Tẩy trắng bên trong răng đã điều trị tủy', N'Răng', 1500000, 45, 'RANG', 0, N'Một răng được đánh giá phù hợp. Các lượt bổ sung theo dự toán.'),
    ('DV148', 'DV07-274', N'Dán veneer sứ lithium disilicate', N'Răng', 6900000, 65, 'RANG', 0, N'Một mặt dán sứ cho một răng, chưa gồm điều trị nền.'),
    ('DV149', 'DV07-275', N'Dán veneer sứ siêu mỏng', N'Răng', 8500000, 70, 'RANG', 0, N'Một mặt dán thẩm mỹ chế tác riêng.'),
    ('DV150', 'DV07-276', N'Thiết kế nụ cười kỹ thuật số', N'Bộ', 2000000, 50, 'KHONG', 0, N'Bộ mô phỏng dùng khi tư vấn phục hình thẩm mỹ.'),
    ('DV151', 'DV07-277', N'Mẫu thử nụ cười trực tiếp', N'Vùng', 1500000, 45, 'HAM_TUY_CHON', 0, N'Một vùng mẫu thử để thống nhất hình thể trước phục hình.'),
    ('DV152', 'DV07-278', N'Tạo hình nhẹ bờ men thẩm mỹ', N'Răng', 450000, 25, 'RANG', 0, N'Đơn giá cho một răng, áp dụng khi phù hợp với đánh giá của nha sĩ.'),
    ('DV153', 'DV07-279', N'Thay máng tẩy trắng cá nhân', N'Hàm', 420000, 25, 'HAM', 0, N'Cấp một máng thay thế cho một hàm, vật liệu tẩy trắng tính riêng.'),

    -- Chỉnh nha và khí cụ duy trì
    ('DV154', 'DV07-281', N'Phân tích hồ sơ và lập kế hoạch chỉnh nha', N'Bộ', 1000000, 40, 'KHONG', 0, N'Phân tích mẫu, ảnh và phim có sẵn, phí thu thập dữ liệu ghi riêng.'),
    ('DV155', 'DV07-282', N'Gắn mắc cài kim loại tiêu chuẩn', N'Hai hàm', 17000000, 110, 'KHONG', 0, N'Phí khí cụ và buổi gắn ban đầu, các lượt theo dõi tính trong gói hoặc ghi riêng.'),
    ('DV156', 'DV07-283', N'Gắn mắc cài kim loại tự buộc', N'Hai hàm', 23000000, 110, 'KHONG', 0, N'Phí khí cụ tự buộc và lượt gắn hai hàm ban đầu.'),
    ('DV157', 'DV07-284', N'Gắn mắc cài sứ', N'Hai hàm', 25000000, 120, 'KHONG', 0, N'Phí khí cụ sứ và buổi gắn ban đầu.'),
    ('DV158', 'DV07-285', N'Gắn mắc cài sứ tự buộc', N'Hai hàm', 31000000, 120, 'KHONG', 0, N'Phí khí cụ sứ tự buộc, chưa gồm chi phí theo dõi cả liệu trình.'),
    ('DV159', 'DV07-286', N'Gắn mắc cài mặt trong', N'Hai hàm', 48000000, 140, 'KHONG', 0, N'Phí khí cụ mặt trong và lượt gắn đầu tiên cho ca đủ điều kiện.'),
    ('DV160', 'DV07-287', N'Bộ khay trong suốt chỉnh nha giới hạn', N'Bộ', 24000000, 60, 'KHONG', 0, N'Tính cho bộ khay theo phạm vi đã duyệt, lịch đặt là buổi giao khay và kiểm tra.'),
    ('DV161', 'DV07-288', N'Bộ khay trong suốt chỉnh nha toàn diện', N'Bộ', 65000000, 60, 'KHONG', 0, N'Tính cho bộ khay theo hồ sơ đã duyệt, lượt giao và kiểm tra ban đầu.'),
    ('DV162', 'DV07-289', N'Bộ khay tinh chỉnh bổ sung', N'Bộ', 9500000, 45, 'KHONG', 0, N'Mức mẫu cho một đợt tinh chỉnh, theo số khay trong dự toán.'),
    ('DV163', 'DV07-290', N'Điều chỉnh khí cụ chỉnh nha định kỳ', N'Lần', 850000, 30, 'KHONG', 0, N'Một lượt kiểm tra và điều chỉnh khí cụ cố định.'),
    ('DV164', 'DV07-291', N'Theo dõi chỉnh nha bằng khay trong suốt', N'Lần', 550000, 25, 'KHONG', 0, N'Một buổi kiểm tra độ khít và tiến độ theo bộ khay.'),
    ('DV165', 'DV07-292', N'Gắn hoặc thay mắc cài rời', N'Đơn vị', 450000, 25, 'HAM_TUY_CHON', 0, N'Giá cho một mắc cài, vật liệu khác có thể có báo giá riêng.'),
    ('DV166', 'DV07-293', N'Xử trí dây chỉnh nha cấn hoặc bung', N'Lần', 300000, 20, 'KHONG', 0, N'Một lượt xử lý khí cụ gây khó chịu ngoài lịch kiểm tra.'),
    ('DV167', 'DV07-294', N'Đặt vít hỗ trợ chỉnh nha', N'Vít', 2500000, 35, 'HAM_TUY_CHON', 0, N'Tính theo một vít và công đặt.'),
    ('DV168', 'DV07-295', N'Tháo vít hỗ trợ chỉnh nha', N'Vít', 400000, 20, 'HAM_TUY_CHON', 0, N'Tính theo một vít được tháo theo chỉ định.'),
    ('DV169', 'DV07-296', N'Khí cụ nong rộng hàm thông thường', N'Hàm', 5500000, 55, 'HAM', 0, N'Giá khí cụ và lượt gắn cho một hàm.'),
    ('DV170', 'DV07-297', N'Khí cụ nong hàm hỗ trợ bằng vít', N'Hàm', 13000000, 75, 'HAM', 0, N'Giá khí cụ nong cho một hàm. Vít có thể tính thành hạng mục riêng.'),
    ('DV171', 'DV07-298', N'Khí cụ chức năng Twin Block', N'Bộ', 9500000, 60, 'KHONG', 0, N'Một bộ khí cụ hai hàm cho giai đoạn chỉnh nha tăng trưởng.'),
    ('DV172', 'DV07-299', N'Khí cụ kéo hàm ngoài mặt', N'Bộ', 7500000, 50, 'KHONG', 0, N'Một bộ khí cụ và lượt bàn giao, khí cụ nong đi kèm tính riêng.'),
    ('DV173', 'DV07-300', N'Khí cụ chặn thói quen răng miệng', N'Hàm', 3200000, 40, 'HAM', 0, N'Một khí cụ theo kế hoạch điều trị tại một hàm.'),
    ('DV174', 'DV07-301', N'Tháo mắc cài và làm sạch keo', N'Hai hàm', 2100000, 65, 'KHONG', 0, N'Một buổi tháo khí cụ cố định và hoàn thiện bề mặt hai hàm.'),
    ('DV175', 'DV07-302', N'Hàm duy trì trong suốt', N'Hàm', 1300000, 35, 'HAM', 0, N'Một hàm duy trì tháo lắp, gồm lượt giao.'),
    ('DV176', 'DV07-303', N'Hàm duy trì kiểu Hawley', N'Hàm', 1750000, 40, 'HAM', 0, N'Một hàm duy trì có dây kim loại và nền nhựa.'),
    ('DV177', 'DV07-304', N'Dây duy trì cố định mặt trong', N'Hàm', 2000000, 40, 'HAM', 0, N'Một dây duy trì cố định trên một cung hàm.'),
    ('DV178', 'DV07-305', N'Sửa dây duy trì cố định', N'Hàm', 420000, 25, 'HAM', 0, N'Sửa hoặc gắn lại một đoạn dây còn sử dụng được.'),
    ('DV179', 'DV07-306', N'Tái khám sau chỉnh nha', N'Lần', 280000, 20, 'KHONG', 0, N'Đánh giá sự ổn định và tình trạng hàm duy trì.'),
    ('DV180', 'DV07-307', N'Gắn nút composite cho khay chỉnh nha', N'Lần', 750000, 35, 'KHONG', 0, N'Một lượt gắn hoặc bổ sung điểm bám khi báo phí riêng.'),
    ('DV181', 'DV07-308', N'Đánh giá và điều chỉnh tiếp điểm chỉnh nha', N'Lần', 600000, 30, 'KHONG', 0, N'Một lượt xử lý tiếp điểm theo kế hoạch đã phê duyệt.'),
    ('DV182', 'DV07-309', N'Kiểm tra và chỉnh khí cụ tăng trưởng', N'Lần', 550000, 30, 'KHONG', 0, N'Theo dõi khí cụ chức năng tại từng buổi, chưa gồm chế tác lại.'),

    -- Implant, tái tạo xương và phục hình trên implant
    ('DV183', 'DV07-321', N'Lập kế hoạch và mô phỏng vị trí implant', N'Hồ sơ', 1400000, 45, 'KHONG', 0, N'Bản kế hoạch dựa trên dữ liệu có sẵn, chưa gồm chụp CBCT.'),
    ('DV184', 'DV07-322', N'Thiết kế và làm máng hướng dẫn implant', N'Máng', 2900000, 35, 'HAM_TUY_CHON', 0, N'Một máng phẫu thuật theo thiết kế của ca cụ thể.'),
    ('DV185', 'DV07-323', N'Đặt trụ implant tiêu chuẩn', N'Trụ', 11500000, 80, 'HAM_TUY_CHON', 0, N'Gồm trụ và công đặt, chưa gồm trụ nối, mão và ghép xương.'),
    ('DV186', 'DV07-324', N'Đặt trụ implant phân khúc trung cấp', N'Trụ', 17500000, 85, 'HAM_TUY_CHON', 0, N'Mức mẫu theo phân khúc trụ, chưa gồm phục hình.'),
    ('DV187', 'DV07-325', N'Đặt trụ implant phân khúc cao cấp', N'Trụ', 25000000, 90, 'HAM_TUY_CHON', 0, N'Mức mẫu cho trụ cao cấp và công đặt, chưa gồm trụ nối hoặc mão.'),
    ('DV188', 'DV07-326', N'Mở thì hai và lắp trụ lành thương', N'Trụ', 950000, 35, 'HAM_TUY_CHON', 0, N'Công tiếp cận trụ và lắp một trụ lành thương.'),
    ('DV189', 'DV07-327', N'Lắp abutment implant tiêu chuẩn', N'Trụ', 2500000, 40, 'HAM_TUY_CHON', 0, N'Một khớp nối và lượt lắp, chưa gồm mão.'),
    ('DV190', 'DV07-328', N'Lắp abutment cá nhân hóa CAD/CAM', N'Trụ', 4300000, 45, 'HAM_TUY_CHON', 0, N'Một khớp nối thiết kế riêng, chưa gồm mão.'),
    ('DV191', 'DV07-329', N'Phục hình mão sứ titan trên implant', N'Răng', 3400000, 55, 'RANG', 0, N'Một mão sứ titan trên implant, chưa gồm trụ và khớp nối.'),
    ('DV192', 'DV07-330', N'Phục hình mão zirconia trên implant', N'Răng', 5700000, 65, 'RANG', 0, N'Một mão zirconia trên implant, chưa gồm trụ và khớp nối.'),
    ('DV193', 'DV07-331', N'Phục hình tạm một răng trên implant', N'Răng', 2300000, 45, 'RANG', 0, N'Một răng tạm trên implant theo điều kiện phục hình.'),
    ('DV194', 'DV07-332', N'Ghép xương khu trú trước hoặc khi đặt implant', N'Vùng', 5200000, 70, 'HAM_TUY_CHON', 0, N'Mức mẫu cho một vùng nhỏ, vật liệu đặc biệt ghi riêng.'),
    ('DV195', 'DV07-333', N'Ghép xương tăng thể tích vùng implant', N'Vùng', 8500000, 100, 'HAM_TUY_CHON', 0, N'Mức mẫu cho vùng cần tăng thể tích xương, trụ implant tính riêng.'),
    ('DV196', 'DV07-334', N'Bảo tồn xương ổ răng sau nhổ', N'Vị trí', 3200000, 50, 'HAM_TUY_CHON', 0, N'Chi phí bảo tồn một ổ răng, nhổ răng tính riêng.'),
    ('DV197', 'DV07-335', N'Nâng xoang kín hỗ trợ implant', N'Vùng', 5900000, 75, 'HAM_TUY_CHON', 0, N'Giá cho một vùng nâng xoang, chưa gồm trụ implant.'),
    ('DV198', 'DV07-336', N'Nâng xoang hở hỗ trợ implant', N'Vùng', 11500000, 120, 'HAM_TUY_CHON', 0, N'Giá cho một bên, chưa gồm trụ implant.'),
    ('DV199', 'DV07-337', N'Phục hình tạm toàn hàm trên implant', N'Hàm', 18000000, 90, 'HAM', 0, N'Một hàm tạm theo kế hoạch phục hình toàn hàm.'),
    ('DV200', 'DV07-338', N'Phục hình toàn hàm bắt vít nền cường lực', N'Hàm', 45000000, 110, 'HAM', 0, N'Phục hình sau cùng cho một hàm, chưa gồm trụ.'),
    ('DV201', 'DV07-339', N'Phục hình toàn hàm bắt vít zirconia', N'Hàm', 85000000, 120, 'HAM', 0, N'Phục hình cố định sau cùng cho một hàm, trụ tính riêng.'),
    ('DV202', 'DV07-340', N'Hàm tháo lắp lưu giữ trên implant', N'Hàm', 24500000, 90, 'HAM', 0, N'Một hàm tháo lắp trên implant đã có trụ, khớp nối được xác định trong dự toán.'),
    ('DV203', 'DV07-341', N'Kiểm tra, siết vít phục hình implant', N'Đơn vị', 550000, 30, 'HAM_TUY_CHON', 0, N'Một đơn vị phục hình, linh kiện thay thế tính riêng.'),
    ('DV204', 'DV07-342', N'Thay vít phục hình implant', N'Vít', 950000, 40, 'HAM_TUY_CHON', 0, N'Một vít tương thích và công thay, chưa gồm sửa mão.'),
    ('DV205', 'DV07-343', N'Điều trị phẫu thuật vùng quanh implant', N'Vùng', 3900000, 85, 'HAM_TUY_CHON', 0, N'Một vùng điều trị chuyên sâu, vật liệu ghép ghi riêng nếu sử dụng.'),
    ('DV206', 'DV07-344', N'Tháo implant mất ổn định', N'Trụ', 2500000, 65, 'HAM_TUY_CHON', 0, N'Tháo một trụ theo chỉ định, tái tạo xương tính riêng.'),
    ('DV207', 'DV07-345', N'Lắp khớp nối đa đơn vị cho phục hình toàn hàm', N'Trụ', 3000000, 45, 'HAM_TUY_CHON', 0, N'Giá cho một vị trí lắp khớp nối đa đơn vị.'),
    ('DV208', 'DV07-346', N'Lắp bộ lưu giữ hàm tháo lắp trên implant', N'Đơn vị', 4300000, 45, 'HAM_TUY_CHON', 0, N'Một bộ khớp lưu giữ tương thích tại một vị trí implant.'),

    -- Khớp cắn, khớp thái dương hàm và hàm bảo vệ
    ('DV209', 'DV07-351', N'Khám khớp thái dương hàm và chức năng nhai', N'Lần', 420000, 40, 'KHONG', 0, N'Thăm khám khớp, cơ nhai và ghi nhận vận động hàm.'),
    ('DV210', 'DV07-352', N'Ghi dấu và phân tích tương quan khớp cắn', N'Bộ', 950000, 50, 'KHONG', 0, N'Bộ ghi nhận dữ liệu phân tích khớp cắn, không bao gồm khí cụ.'),
    ('DV211', 'DV07-353', N'Máng chống nghiến mềm cá nhân', N'Hàm', 1600000, 40, 'HAM', 0, N'Một máng mềm theo mẫu cá nhân.'),
    ('DV212', 'DV07-354', N'Máng ổn định khớp cắn bằng nhựa cứng', N'Hàm', 3900000, 60, 'HAM', 0, N'Một máng cứng, gồm lượt giao và kiểm tra ban đầu.'),
    ('DV213', 'DV07-355', N'Máng bảo vệ răng khi chơi thể thao', N'Hàm', 1300000, 40, 'HAM', 0, N'Một máng bảo vệ cá nhân cho một hàm.'),
    ('DV214', 'DV07-356', N'Chỉnh và theo dõi máng nhai', N'Lần', 360000, 30, 'HAM_TUY_CHON', 0, N'Một lượt kiểm tra điểm chạm, độ lưu và tình trạng máng.'),
    ('DV215', 'DV07-357', N'Điều chỉnh điểm chạm khớp cắn theo chỉ định', N'Lần', 630000, 35, 'KHONG', 0, N'Một buổi điều chỉnh điểm chạm trong phạm vi đã đánh giá.'),
    ('DV216', 'DV07-358', N'Hướng dẫn chăm sóc chức năng cơ nhai', N'Lần', 300000, 30, 'KHONG', 0, N'Buổi hướng dẫn và theo dõi chức năng tại phòng khám.'),
    ('DV217', 'DV07-359', N'Khám sang thương niêm mạc miệng', N'Lần', 350000, 30, 'KHONG', 0, N'Khám mô mềm và ghi nhận kế hoạch theo dõi hoặc chỉ định thăm dò.'),
    ('DV218', 'DV07-360', N'Tái khám rối loạn khớp thái dương hàm', N'Lần', 330000, 25, 'KHONG', 0, N'Đánh giá triệu chứng và chức năng hàm tại buổi tái khám.');

-- 07.2. Giá theo vị trí răng cho các dịch vụ dùng báo giá FDI.
DECLARE @GiaNhom TABLE (
    maDV VARCHAR(20) NOT NULL, nhom VARCHAR(15) NOT NULL, donGia DECIMAL(19,2) NOT NULL,
    PRIMARY KEY(maDV, nhom)
);
INSERT @GiaNhom(maDV, nhom, donGia) VALUES
    ('DV039','CUA',500000), ('DV039','NANH',550000),
    ('DV039','TIEN_HAM',550000), ('DV039','HAM_LON',650000),
    ('DV064','CUA',1850000), ('DV064','NANH',2050000),
    ('DV064','TIEN_HAM',2350000), ('DV064','HAM_LON',3200000),
    ('DV115','CUA',650000), ('DV115','NANH',750000),
    ('DV115','TIEN_HAM',850000), ('DV115','HAM_LON',1050000);

-- 07.3. Gói điều trị mẫu và phạm vi chi phí.
DECLARE @GoiMau TABLE (
    maGoi VARCHAR(40) PRIMARY KEY,
    ten NVARCHAR(150) NOT NULL UNIQUE,
    gia DECIMAL(19,2) NOT NULL CHECK (gia > 0 AND gia = FLOOR(gia)),
    ghiChu NVARCHAR(1000) NOT NULL
);
INSERT @GoiMau(maGoi, ten, gia, ghiChu) VALUES
    -- Khám, dự phòng và nha khoa trẻ em
    ('GOI07-01', N'Kiểm tra và vệ sinh định kỳ', 480000, N'Một lượt khám cơ bản, lấy cao răng và đánh bóng. Chụp phim tính riêng theo nhu cầu.'),
    ('GOI07-02', N'Khảo sát sâu răng và vệ sinh tổng quát', 750000, N'Một lượt khám, một phim cánh cắn và vệ sinh chuyên sâu hai hàm.'),
    ('GOI07-03', N'Kiểm tra toàn cảnh và làm sạch hai hàm', 990000, N'Một lượt khám, một phim toàn cảnh và một buổi vệ sinh chuyên sâu.'),
    ('GOI07-04', N'Chăm sóc nha khoa dự phòng cho trẻ', 720000, N'Một lượt khám trẻ em, đánh bóng và bôi vecni fluor dự phòng.'),
    ('GOI07-05', N'Dự phòng sâu bốn răng vĩnh viễn cho trẻ', 1560000, N'Một lượt khám và bôi vecni, trám bít hố rãnh tối đa bốn răng mới mọc.'),
    ('GOI07-06', N'Kiểm soát sâu răng sữa giai đoạn đầu', 650000, N'Một lượt khám, một buổi hướng dẫn vệ sinh, SDF tối đa hai răng và một lần theo dõi.'),
    ('GOI07-07', N'Phục hồi hai răng sữa bằng GIC', 820000, N'Khám trẻ em, trám GIC tối đa hai răng sữa và tái kiểm tra một lần.'),
    ('GOI07-08', N'Điều trị tủy buồng và phục hồi răng sữa', 1850000, N'Giá mẫu cho một răng sữa điều trị tủy buồng và phục hồi bằng một mão thép.'),
    ('GOI07-09', N'Giữ khoảng cố định sau mất răng sữa', 1580000, N'Khám đánh giá mọc răng, một khí cụ giữ khoảng và một lượt kiểm tra sau gắn.'),
    ('GOI07-10', N'Chăm sóc răng nhạy cảm hai vị trí', 730000, N'Một lượt khám và đánh bóng, giảm nhạy cảm tối đa hai răng.'),
    -- Bảo tồn răng, nội nha và nha chu
    ('GOI07-11', N'Trám composite bảo tồn một răng', 690000, N'Một lượt khám, một phim cận chóp và một miếng trám composite một mặt.'),
    ('GOI07-12', N'Phục hồi composite hai răng sau', 1420000, N'Một lượt khám, một phim cánh cắn và tối đa hai răng trám composite hai mặt.'),
    ('GOI07-13', N'Phục hồi góc răng trước', 1240000, N'Một lượt khám, một phim cận chóp và phục hồi một góc răng trước.'),
    ('GOI07-14', N'Đóng khe thưa bằng composite hai răng trước', 2500000, N'Một lượt khám, bộ ảnh theo dõi và tạo hình tối đa hai răng.'),
    ('GOI07-15', N'Điều trị tủy một ống và trám sau tủy', 2800000, N'Một răng một ống tủy, tối đa hai phim cận chóp và phục hồi trực tiếp cùi sau nội nha.'),
    ('GOI07-16', N'Điều trị tủy hai ống và phục hồi trực tiếp', 3450000, N'Một răng hai ống tủy, tối đa hai phim cận chóp và phục hồi trực tiếp.'),
    ('GOI07-17', N'Điều trị tủy răng nhiều ống và mão zirconia', 9200000, N'Một răng từ ba ống tủy, tối đa hai phim, tái tạo cùi và một mão zirconia nguyên khối.'),
    ('GOI07-18', N'Điều trị lại tủy một ống và phục hồi', 3450000, N'Một răng điều trị lại, tối đa hai phim cận chóp, phục hồi trực tiếp. Tháo chốt tính riêng.'),
    ('GOI07-19', N'Điều trị lại tủy răng nhiều ống và mão', 10300000, N'Một răng nhiều ống tủy điều trị lại, tối đa hai phim và một mão zirconia.'),
    ('GOI07-20', N'Đánh giá và xử trí cấp cứu tủy một răng', 900000, N'Một lượt khám khẩn, một phim cận chóp và xử trí ban đầu. Điều trị hoàn chỉnh ghi trong dự toán tiếp theo.'),
    ('GOI07-21', N'Khảo sát nha chu và làm sạch ban đầu', 1300000, N'Khám nha chu, một sơ đồ nha chu đầy đủ và vệ sinh chuyên sâu hai hàm.'),
    ('GOI07-22', N'Điều trị nha chu không phẫu thuật hai vùng', 2450000, N'Khảo sát, xử lý mặt chân răng tối đa hai vùng và một lượt đánh giá lại.'),
    ('GOI07-23', N'Điều trị nha chu không phẫu thuật bốn vùng', 3950000, N'Khảo sát, xử lý tối đa bốn vùng theo lịch từng buổi và một lượt đánh giá lại.'),
    ('GOI07-24', N'Duy trì nha chu sau điều trị', 750000, N'Đo và ghi sơ đồ nha chu, vệ sinh duy trì trong một buổi.'),
    ('GOI07-25', N'Điều trị nha chu bằng lật vạt một vùng', 4100000, N'Khảo sát nha chu, phẫu thuật một vùng và một lần kiểm tra vết thương. Vật liệu tái tạo ghi riêng.'),
    ('GOI07-26', N'Tạo hình nướu vùng răng trước', 4850000, N'Một vùng răng trước, có ảnh trước điều trị và một lượt đánh giá lại.'),
    -- Nhổ răng, phục hình, tháo lắp và thẩm mỹ
    ('GOI07-27', N'Nhổ răng đơn giản và tái kiểm tra', 850000, N'Một lượt khám, một phim, nhổ một răng một chân và tái kiểm tra một lần.'),
    ('GOI07-28', N'Nhổ răng khôn lệch hàm trên', 2250000, N'Khám, một phim toàn cảnh, tiểu phẫu một răng và tái kiểm tra vết thương.'),
    ('GOI07-29', N'Nhổ răng khôn lệch hàm dưới có CBCT khu trú', 3500000, N'Khám, một lần chụp khu trú, tiểu phẫu một răng và kiểm tra sau thủ thuật.'),
    ('GOI07-30', N'Bảo tồn ổ răng một vị trí sau nhổ', 3950000, N'Khám, một phim, nhổ một răng nhiều chân và bảo tồn một ổ răng.'),
    ('GOI07-31', N'Bọc mão zirconia nguyên khối một răng', 5500000, N'Một răng, gồm phim cận chóp, mão tạm, mão zirconia và một lượt chỉnh sau gắn.'),
    ('GOI07-32', N'Phục hồi onlay sứ một răng', 6300000, N'Khám, một phim, quét mẫu số và phục hình onlay cho một răng.'),
    ('GOI07-33', N'Cầu zirconia ba đơn vị', 15400000, N'Hai mão trụ zirconia, một nhịp cầu, tối đa hai mão tạm, quét mẫu và kiểm tra sau gắn.'),
    ('GOI07-34', N'Phục hình tháo lắp bán phần một hàm', 4500000, N'Một hàm nền nhựa mẫu tối đa ba răng giả, dấu và thử hàm, một lượt chỉnh điểm đau.'),
    ('GOI07-35', N'Phục hình tháo lắp toàn phần một hàm', 6900000, N'Một hàm toàn phần nền nhựa, dấu chức năng, thử răng và tối đa hai lượt chỉnh.'),
    ('GOI07-36', N'Phục hình tháo lắp toàn phần hai hàm', 13100000, N'Hai hàm toàn phần nền nhựa, lấy dấu và thử cho từng hàm, tối đa hai lượt chỉnh.'),
    ('GOI07-37', N'Sửa và làm mới một hàm giả', 1590000, N'Vệ sinh, sửa nền, đệm chỉnh và kiểm tra một hàm giả.'),
    ('GOI07-38', N'Tẩy trắng răng hai hàm tại phòng khám', 3500000, N'Khám, lấy cao răng, đánh bóng và một lượt tẩy trắng hai hàm.'),
    ('GOI07-39', N'Tẩy trắng hai hàm tại nhà với máng cá nhân', 2100000, N'Khám, làm sạch, cấp cặp máng hai hàm và một lượt kiểm tra kết quả.'),
    ('GOI07-40', N'Dán veneer sứ thẩm mỹ hai răng', 15400000, N'Gồm ảnh hồ sơ, quét mẫu, một mẫu thử và hai veneer sứ lithium disilicate.'),
    ('GOI07-41', N'Dán veneer sứ thẩm mỹ bốn răng', 29000000, N'Gồm khảo sát, thiết kế, một mẫu thử và bốn veneer sứ lithium disilicate.'),
    -- Chỉnh nha và duy trì
    ('GOI07-42', N'Hồ sơ chỉnh nha kỹ thuật số', 2400000, N'Khám chỉnh nha, hai loại phim, bộ ảnh, quét mẫu và lập kế hoạch.'),
    ('GOI07-43', N'Chỉnh nha hai hàm bằng mắc cài kim loại', 33000000, N'Hồ sơ, khí cụ, tối đa 16 lần điều chỉnh, tháo mắc cài và hai hàm duy trì trong suốt. Mini vít và điều trị răng nền ghi riêng.'),
    ('GOI07-44', N'Chỉnh nha hai hàm bằng mắc cài kim loại tự buộc', 40000000, N'Khí cụ tự buộc, hồ sơ, tối đa 16 lần điều chỉnh, tháo mắc cài và hai hàm duy trì. Dịch vụ phát sinh báo riêng.'),
    ('GOI07-45', N'Chỉnh nha hai hàm bằng mắc cài sứ', 43000000, N'Hồ sơ, mắc cài sứ, tối đa 16 lần theo dõi, tháo mắc cài và hai hàm duy trì.'),
    ('GOI07-46', N'Chỉnh nha hai hàm bằng mắc cài sứ tự buộc', 51000000, N'Hồ sơ, mắc cài sứ tự buộc, tối đa 18 lần theo dõi, tháo khí cụ và hai hàm duy trì.'),
    ('GOI07-47', N'Chỉnh nha khay trong suốt phạm vi giới hạn', 31300000, N'Một bộ khay giới hạn đã duyệt, tối đa sáu lượt theo dõi và hai hàm duy trì.'),
    ('GOI07-48', N'Chỉnh nha khay trong suốt toàn diện', 79000000, N'Một bộ khay đầy đủ theo phạm vi duyệt, tối đa 18 lượt theo dõi và hai hàm duy trì. Khay tinh chỉnh báo riêng nếu cần.'),
    ('GOI07-49', N'Chỉnh nha tăng trưởng bằng khí cụ Twin Block', 14500000, N'Một bộ khí cụ hai hàm, hồ sơ và tối đa sáu lần chỉnh, chưa gồm mắc cài giai đoạn sau.'),
    ('GOI07-50', N'Duy trì chỉnh nha hai hàm trong suốt', 2780000, N'Hai hàm duy trì trong suốt và một lượt kiểm tra sau giao.'),
    -- Implant, khớp cắn và máng bảo vệ
    ('GOI07-51', N'Implant một răng và mão sứ titan', 18900000, N'Một trụ tiêu chuẩn, trụ nối chuẩn, một mão titan, chụp CBCT khu trú và hai lượt tái khám. Ghép xương báo riêng.'),
    ('GOI07-52', N'Implant một răng và mão zirconia', 28300000, N'Một trụ trung cấp, trụ nối chuẩn, một mão zirconia và hai lượt tái khám. Ca cần ghép xương lập dự toán riêng.'),
    ('GOI07-53', N'Implant một răng cao cấp với abutment cá nhân', 37000000, N'Một trụ cao cấp, một abutment cá nhân, một mão zirconia và hai lượt tái khám.'),
    ('GOI07-54', N'Implant một răng có ghép xương khu trú', 33500000, N'Một trụ trung cấp, ghép một vùng nhỏ, một trụ nối, một mão zirconia và hai lượt tái khám.'),
    ('GOI07-55', N'Phục hình toàn hàm bốn implant nền cường lực', 134000000, N'Bốn trụ tiêu chuẩn, bốn khớp đa đơn vị, hàm tạm và hàm cố định cường lực cho một hàm. Gồm ba lượt tái khám và một lượt vệ sinh.'),
    ('GOI07-56', N'Phục hình toàn hàm sáu implant zirconia', 250000000, N'Sáu trụ trung cấp, sáu khớp đa đơn vị, hàm tạm và hàm cố định zirconia cho một hàm. Ghép xương tính riêng.'),
    ('GOI07-57', N'Hàm tháo lắp lưu giữ trên hai implant', 63000000, N'Hai trụ tiêu chuẩn, hai bộ lưu giữ và một hàm tháo lắp cho một cung hàm, có tái kiểm tra và vệ sinh.'),
    ('GOI07-58', N'Bảo trì implant và phục hình định kỳ', 1170000, N'Một buổi đánh giá và vệ sinh, kiểm tra một đơn vị phục hình và một lượt tái khám. Linh kiện thay tính riêng.'),
    ('GOI07-59', N'Điều trị bảo tồn bằng máng ổn định khớp cắn', 5400000, N'Khám khớp, phân tích khớp cắn, một máng cứng và hai lượt chỉnh theo dõi.'),
    ('GOI07-60', N'Bảo vệ răng khi nghiến bằng máng mềm', 2300000, N'Khám chức năng, một máng mềm cho một hàm, một lượt chỉnh và một lượt tái khám.'),
    ('GOI07-61', N'Máng bảo vệ răng thể thao cá nhân', 1490000, N'Khám cơ bản, một máng thể thao cá nhân và một lần kiểm tra độ khít.');

DECLARE @GoiDichVu TABLE (
    maGoi VARCHAR(40) NOT NULL, maDV VARCHAR(20) NOT NULL, PRIMARY KEY(maGoi, maDV)
);
INSERT @GoiDichVu(maGoi, maDV) VALUES
    ('GOI07-01', 'DV001'), ('GOI07-01', 'DV002'), ('GOI07-01', 'DV023'),
    ('GOI07-02', 'DV001'), ('GOI07-02', 'DV013'), ('GOI07-02', 'DV025'),
    ('GOI07-03', 'DV001'), ('GOI07-03', 'DV015'), ('GOI07-03', 'DV025'),
    ('GOI07-04', 'DV006'), ('GOI07-04', 'DV066'), ('GOI07-04', 'DV026'),
    ('GOI07-05', 'DV006'), ('GOI07-05', 'DV026'), ('GOI07-05', 'DV069'),
    ('GOI07-06', 'DV006'), ('GOI07-06', 'DV030'), ('GOI07-06', 'DV070'), ('GOI07-06', 'DV080'),
    ('GOI07-07', 'DV006'), ('GOI07-07', 'DV067'), ('GOI07-07', 'DV080'),
    ('GOI07-08', 'DV006'), ('GOI07-08', 'DV071'), ('GOI07-08', 'DV073'),
    ('GOI07-09', 'DV080'), ('GOI07-09', 'DV077'), ('GOI07-09', 'DV079'),
    ('GOI07-10', 'DV001'), ('GOI07-10', 'DV023'), ('GOI07-10', 'DV029'),
    ('GOI07-11', 'DV001'), ('GOI07-11', 'DV012'), ('GOI07-11', 'DV035'),
    ('GOI07-12', 'DV001'), ('GOI07-12', 'DV013'), ('GOI07-12', 'DV036'),
    ('GOI07-13', 'DV001'), ('GOI07-13', 'DV012'), ('GOI07-13', 'DV040'),
    ('GOI07-14', 'DV001'), ('GOI07-14', 'DV019'), ('GOI07-14', 'DV041'),
    ('GOI07-15', 'DV001'), ('GOI07-15', 'DV012'), ('GOI07-15', 'DV052'), ('GOI07-15', 'DV047'),
    ('GOI07-16', 'DV001'), ('GOI07-16', 'DV012'), ('GOI07-16', 'DV053'), ('GOI07-16', 'DV047'),
    ('GOI07-17', 'DV001'), ('GOI07-17', 'DV012'), ('GOI07-17', 'DV054'), ('GOI07-17', 'DV047'),
    ('GOI07-17', 'DV119'),
    ('GOI07-18', 'DV001'), ('GOI07-18', 'DV012'), ('GOI07-18', 'DV055'), ('GOI07-18', 'DV047'),
    ('GOI07-19', 'DV001'), ('GOI07-19', 'DV012'), ('GOI07-19', 'DV057'), ('GOI07-19', 'DV047'),
    ('GOI07-19', 'DV119'),
    ('GOI07-20', 'DV007'), ('GOI07-20', 'DV012'), ('GOI07-20', 'DV051'),
    ('GOI07-21', 'DV008'), ('GOI07-21', 'DV022'), ('GOI07-21', 'DV025'),
    ('GOI07-22', 'DV008'), ('GOI07-22', 'DV022'), ('GOI07-22', 'DV082'), ('GOI07-22', 'DV095'),
    ('GOI07-23', 'DV008'), ('GOI07-23', 'DV022'), ('GOI07-23', 'DV082'), ('GOI07-23', 'DV095'),
    ('GOI07-24', 'DV022'), ('GOI07-24', 'DV083'),
    ('GOI07-25', 'DV008'), ('GOI07-25', 'DV022'), ('GOI07-25', 'DV086'), ('GOI07-25', 'DV114'),
    ('GOI07-26', 'DV008'), ('GOI07-26', 'DV019'), ('GOI07-26', 'DV093'), ('GOI07-26', 'DV095'),
    ('GOI07-27', 'DV001'), ('GOI07-27', 'DV012'), ('GOI07-27', 'DV098'), ('GOI07-27', 'DV011'),
    ('GOI07-28', 'DV007'), ('GOI07-28', 'DV015'), ('GOI07-28', 'DV102'), ('GOI07-28', 'DV114'),
    ('GOI07-29', 'DV007'), ('GOI07-29', 'DV017'), ('GOI07-29', 'DV103'), ('GOI07-29', 'DV114'),
    ('GOI07-30', 'DV001'), ('GOI07-30', 'DV012'), ('GOI07-30', 'DV099'), ('GOI07-30', 'DV196'),
    ('GOI07-30', 'DV114'),
    ('GOI07-31', 'DV001'), ('GOI07-31', 'DV012'), ('GOI07-31', 'DV116'), ('GOI07-31', 'DV119'),
    ('GOI07-31', 'DV131'),
    ('GOI07-32', 'DV001'), ('GOI07-32', 'DV012'), ('GOI07-32', 'DV020'), ('GOI07-32', 'DV123'),
    ('GOI07-33', 'DV001'), ('GOI07-33', 'DV012'), ('GOI07-33', 'DV020'), ('GOI07-33', 'DV116'),
    ('GOI07-33', 'DV119'), ('GOI07-33', 'DV127'), ('GOI07-33', 'DV131'),
    ('GOI07-34', 'DV001'), ('GOI07-34', 'DV132'), ('GOI07-34', 'DV143'), ('GOI07-34', 'DV144'),
    ('GOI07-34', 'DV141'),
    ('GOI07-35', 'DV001'), ('GOI07-35', 'DV135'), ('GOI07-35', 'DV143'), ('GOI07-35', 'DV144'),
    ('GOI07-35', 'DV141'),
    ('GOI07-36', 'DV001'), ('GOI07-36', 'DV135'), ('GOI07-36', 'DV143'), ('GOI07-36', 'DV144'),
    ('GOI07-36', 'DV141'),
    ('GOI07-37', 'DV032'), ('GOI07-37', 'DV138'), ('GOI07-37', 'DV139'), ('GOI07-37', 'DV141'),
    ('GOI07-38', 'DV001'), ('GOI07-38', 'DV002'), ('GOI07-38', 'DV023'), ('GOI07-38', 'DV145'),
    ('GOI07-39', 'DV001'), ('GOI07-39', 'DV002'), ('GOI07-39', 'DV146'), ('GOI07-39', 'DV011'),
    ('GOI07-40', 'DV001'), ('GOI07-40', 'DV019'), ('GOI07-40', 'DV020'), ('GOI07-40', 'DV151'),
    ('GOI07-40', 'DV148'),
    ('GOI07-41', 'DV001'), ('GOI07-41', 'DV019'), ('GOI07-41', 'DV020'), ('GOI07-41', 'DV150'),
    ('GOI07-41', 'DV151'), ('GOI07-41', 'DV148'),
    ('GOI07-42', 'DV009'), ('GOI07-42', 'DV015'), ('GOI07-42', 'DV016'), ('GOI07-42', 'DV019'),
    ('GOI07-42', 'DV020'), ('GOI07-42', 'DV154'),
    ('GOI07-43', 'DV009'), ('GOI07-43', 'DV015'), ('GOI07-43', 'DV016'), ('GOI07-43', 'DV019'),
    ('GOI07-43', 'DV020'), ('GOI07-43', 'DV154'), ('GOI07-43', 'DV155'), ('GOI07-43', 'DV163'),
    ('GOI07-43', 'DV174'), ('GOI07-43', 'DV175'), ('GOI07-43', 'DV179'),
    ('GOI07-44', 'DV009'), ('GOI07-44', 'DV015'), ('GOI07-44', 'DV016'), ('GOI07-44', 'DV019'),
    ('GOI07-44', 'DV020'), ('GOI07-44', 'DV154'), ('GOI07-44', 'DV156'), ('GOI07-44', 'DV163'),
    ('GOI07-44', 'DV174'), ('GOI07-44', 'DV175'), ('GOI07-44', 'DV179'),
    ('GOI07-45', 'DV009'), ('GOI07-45', 'DV015'), ('GOI07-45', 'DV016'), ('GOI07-45', 'DV019'),
    ('GOI07-45', 'DV020'), ('GOI07-45', 'DV154'), ('GOI07-45', 'DV157'), ('GOI07-45', 'DV163'),
    ('GOI07-45', 'DV174'), ('GOI07-45', 'DV175'), ('GOI07-45', 'DV179'),
    ('GOI07-46', 'DV009'), ('GOI07-46', 'DV015'), ('GOI07-46', 'DV016'), ('GOI07-46', 'DV019'),
    ('GOI07-46', 'DV020'), ('GOI07-46', 'DV154'), ('GOI07-46', 'DV158'), ('GOI07-46', 'DV163'),
    ('GOI07-46', 'DV174'), ('GOI07-46', 'DV175'), ('GOI07-46', 'DV179'),
    ('GOI07-47', 'DV009'), ('GOI07-47', 'DV015'), ('GOI07-47', 'DV016'), ('GOI07-47', 'DV019'),
    ('GOI07-47', 'DV020'), ('GOI07-47', 'DV154'), ('GOI07-47', 'DV160'), ('GOI07-47', 'DV164'),
    ('GOI07-47', 'DV175'),
    ('GOI07-48', 'DV009'), ('GOI07-48', 'DV015'), ('GOI07-48', 'DV016'), ('GOI07-48', 'DV019'),
    ('GOI07-48', 'DV020'), ('GOI07-48', 'DV154'), ('GOI07-48', 'DV161'), ('GOI07-48', 'DV164'),
    ('GOI07-48', 'DV175'),
    ('GOI07-49', 'DV009'), ('GOI07-49', 'DV015'), ('GOI07-49', 'DV016'), ('GOI07-49', 'DV021'),
    ('GOI07-49', 'DV154'), ('GOI07-49', 'DV171'), ('GOI07-49', 'DV182'),
    ('GOI07-50', 'DV175'), ('GOI07-50', 'DV179'),
    ('GOI07-51', 'DV010'), ('GOI07-51', 'DV017'), ('GOI07-51', 'DV183'), ('GOI07-51', 'DV185'),
    ('GOI07-51', 'DV188'), ('GOI07-51', 'DV189'), ('GOI07-51', 'DV191'), ('GOI07-51', 'DV011'),
    ('GOI07-52', 'DV010'), ('GOI07-52', 'DV017'), ('GOI07-52', 'DV183'), ('GOI07-52', 'DV186'),
    ('GOI07-52', 'DV188'), ('GOI07-52', 'DV189'), ('GOI07-52', 'DV192'), ('GOI07-52', 'DV011'),
    ('GOI07-53', 'DV010'), ('GOI07-53', 'DV017'), ('GOI07-53', 'DV183'), ('GOI07-53', 'DV187'),
    ('GOI07-53', 'DV188'), ('GOI07-53', 'DV190'), ('GOI07-53', 'DV192'), ('GOI07-53', 'DV011'),
    ('GOI07-54', 'DV010'), ('GOI07-54', 'DV017'), ('GOI07-54', 'DV183'), ('GOI07-54', 'DV186'),
    ('GOI07-54', 'DV194'), ('GOI07-54', 'DV188'), ('GOI07-54', 'DV189'), ('GOI07-54', 'DV192'),
    ('GOI07-54', 'DV011'),
    ('GOI07-55', 'DV010'), ('GOI07-55', 'DV018'), ('GOI07-55', 'DV183'), ('GOI07-55', 'DV184'),
    ('GOI07-55', 'DV185'), ('GOI07-55', 'DV188'), ('GOI07-55', 'DV207'), ('GOI07-55', 'DV199'),
    ('GOI07-55', 'DV200'), ('GOI07-55', 'DV011'), ('GOI07-55', 'DV033'),
    ('GOI07-56', 'DV010'), ('GOI07-56', 'DV018'), ('GOI07-56', 'DV183'), ('GOI07-56', 'DV184'),
    ('GOI07-56', 'DV186'), ('GOI07-56', 'DV188'), ('GOI07-56', 'DV207'), ('GOI07-56', 'DV199'),
    ('GOI07-56', 'DV201'), ('GOI07-56', 'DV011'), ('GOI07-56', 'DV033'),
    ('GOI07-57', 'DV010'), ('GOI07-57', 'DV017'), ('GOI07-57', 'DV183'), ('GOI07-57', 'DV185'),
    ('GOI07-57', 'DV188'), ('GOI07-57', 'DV208'), ('GOI07-57', 'DV202'), ('GOI07-57', 'DV011'),
    ('GOI07-57', 'DV033'),
    ('GOI07-58', 'DV033'), ('GOI07-58', 'DV203'), ('GOI07-58', 'DV011'),
    ('GOI07-59', 'DV209'), ('GOI07-59', 'DV210'), ('GOI07-59', 'DV212'), ('GOI07-59', 'DV214'),
    ('GOI07-59', 'DV218'),
    ('GOI07-60', 'DV209'), ('GOI07-60', 'DV211'), ('GOI07-60', 'DV214'), ('GOI07-60', 'DV218'),
    ('GOI07-61', 'DV001'), ('GOI07-61', 'DV213'), ('GOI07-61', 'DV011');

-- 07.4. Nạp dịch vụ, bảng giá nhóm và thành phần các gói mới trong cùng giao dịch.
BEGIN TRY
    BEGIN TRANSACTION;

    DECLARE @Khoa INT;
    EXEC @Khoa = sys.sp_getapplock @Resource = N'DentaFlow:GhiNghiepVu',
        @LockMode = 'Exclusive', @LockOwner = 'Transaction', @LockTimeout = 15000;
    IF @Khoa < 0
        THROW 52082, N'Ứng dụng đang ghi dữ liệu. Hãy chạy lại sau.', 1;

    IF EXISTS (SELECT 1 FROM (VALUES ('DV001'),('DV002'),('DV003'),('DV004'),('DV005')) x(maDV)
               WHERE NOT EXISTS (SELECT 1 FROM dbo.DichVu dv WHERE dv.maDV = x.maDV))
        THROW 52083, N'Cần chạy file 05 để có đủ năm dịch vụ nền.', 1;

    DECLARE @GoiCanThem TABLE (maGoi VARCHAR(40) PRIMARY KEY);
    INSERT @GoiCanThem(maGoi)
    SELECT m.maGoi
    FROM @GoiMau m
    WHERE NOT EXISTS (
        SELECT 1 FROM dbo.GoiDieuTri g
        WHERE g.maGoi = m.maGoi OR TRIM(g.ten) COLLATE Latin1_General_100_CI_AS = m.ten
    );

    DECLARE @MaQuanLy VARCHAR(20);
    SELECT TOP (1) @MaQuanLy = n.maNV
    FROM dbo.NhanVien n
    WHERE n.chucVu = 'NHAN_VIEN_QUAN_LY' AND n.trangThaiLamViec = 1
    ORDER BY n.maNV;

    IF @MaQuanLy IS NULL AND EXISTS (SELECT 1 FROM @GoiCanThem)
        THROW 52084, N'Cần nhân viên quản lý đang hoạt động để ghi nguồn cập nhật gói. Chạy demo 06 hoặc tạo quản lý đầu tiên từ ứng dụng.', 1;

    -- Ưu tiên chuyển dòng seed cũ. Giữ các dịch vụ số đã có và cấp mã khác khi mã dự kiến bị chiếm.
    DECLARE @MaDichVu TABLE (maMau VARCHAR(20) PRIMARY KEY, maThuc VARCHAR(20), maDangCo VARCHAR(20));
    INSERT @MaDichVu(maMau, maThuc, maDangCo)
    SELECT m.maDV,
           CASE WHEN coCu.maDV IS NULL AND coTen.maDV IS NOT NULL THEN coTen.maDV
                WHEN coMa.maDV IS NULL THEN m.maDV END,
           COALESCE(coCu.maDV, coTen.maDV)
    FROM @DichVuMau m
    LEFT JOIN dbo.DichVu coMa ON coMa.maDV = m.maDV
    LEFT JOIN dbo.DichVu coCu ON coCu.maDV = m.maCu
    OUTER APPLY (
        SELECT TOP (1) dv.maDV
        FROM dbo.DichVu dv
        WHERE dv.maDV COLLATE Latin1_General_100_BIN2 LIKE 'DV[0-9][0-9][0-9]%'
          AND SUBSTRING(dv.maDV, 3, 20) COLLATE Latin1_General_100_BIN2 NOT LIKE '%[^0-9]%'
          AND DATALENGTH(dv.maDV) = LEN(dv.maDV)
          AND (TRIM(dv.tenDV) COLLATE Latin1_General_100_CI_AS = m.tenDV
               OR (dv.moTa = m.moTa AND dv.donViTinh = m.donViTinh))
        ORDER BY CASE WHEN dv.maDV = m.maDV THEN 0
                      WHEN TRIM(dv.tenDV) COLLATE Latin1_General_100_CI_AS = m.tenDV THEN 1
                      ELSE 2 END, dv.dangApDung DESC, dv.maDV
    ) coTen;

    IF EXISTS (SELECT 1 FROM @MaDichVu WHERE maThuc IS NULL)
    BEGIN
        DECLARE @SoCu BIGINT = (
            SELECT MAX(TRY_CONVERT(INT, SUBSTRING(maDV, 3, 20)))
            FROM dbo.DichVu
            WHERE maDV COLLATE Latin1_General_100_BIN2 LIKE 'DV[0-9]%'
              AND SUBSTRING(maDV, 3, 20) COLLATE Latin1_General_100_BIN2 NOT LIKE '%[^0-9]%'
        );
        DECLARE @Moc BIGINT = (SELECT MAX(TRY_CONVERT(INT, SUBSTRING(maDV, 3, 20))) FROM @DichVuMau);
        IF @SoCu > @Moc SET @Moc = @SoCu;

        IF @Moc + (SELECT COUNT(*) FROM @MaDichVu WHERE maThuc IS NULL) > 2147483647
            THROW 52086, N'Mã dịch vụ vượt giới hạn cấp mã của ứng dụng.', 1;
        ;WITH SoMoi AS (
            SELECT maMau, @Moc + ROW_NUMBER() OVER (ORDER BY maMau) AS so
            FROM @MaDichVu WHERE maThuc IS NULL
        )
        UPDATE m SET maThuc = 'DV' + FORMAT(s.so, '000', 'en-US')
        FROM @MaDichVu m JOIN SoMoi s ON s.maMau = m.maMau;
    END;

    INSERT @MaDichVu(maMau, maThuc) VALUES
        ('DV001','DV001'), ('DV002','DV002'), ('DV003','DV003'), ('DV004','DV004'), ('DV005','DV005');

    IF EXISTS (
        SELECT 1 FROM @GoiDichVu gd
        LEFT JOIN @MaDichVu m ON m.maMau = gd.maDV
        LEFT JOIN @GoiMau g ON g.maGoi = gd.maGoi
        WHERE m.maMau IS NULL OR g.maGoi IS NULL
    ) OR EXISTS (
        SELECT 1 FROM @GoiMau g
        WHERE NOT EXISTS (SELECT 1 FROM @GoiDichVu gd WHERE gd.maGoi = g.maGoi)
    )
        THROW 52085, N'Danh mục gói mẫu có liên kết dịch vụ thiếu hoặc sai mã.', 1;

    -- Đổi mã cả ở các cột con trực tiếp và gián tiếp, ví dụ giá theo từng răng trong phác đồ.
    IF EXISTS (SELECT 1 FROM @MaDichVu WHERE maDangCo LIKE 'DV07-%')
    BEGIN
        CREATE TABLE #DoiMaDichVu07 (
            maCu VARCHAR(20) COLLATE DATABASE_DEFAULT PRIMARY KEY,
            maMoi VARCHAR(20) COLLATE DATABASE_DEFAULT NOT NULL UNIQUE
        );
        INSERT #DoiMaDichVu07(maCu, maMoi)
        SELECT maDangCo, maThuc FROM @MaDichVu WHERE maDangCo LIKE 'DV07-%';

        DECLARE @Cot TABLE (maBang INT, maCot INT, PRIMARY KEY (maBang, maCot));
        DECLARE @BangDichVu INT = OBJECT_ID(N'dbo.DichVu');
        INSERT @Cot VALUES (@BangDichVu, COLUMNPROPERTY(@BangDichVu, N'maDV', 'ColumnId'));
        WHILE 1 = 1
        BEGIN
            INSERT @Cot(maBang, maCot)
            SELECT DISTINCT f.parent_object_id, f.parent_column_id
            FROM sys.foreign_key_columns f
            JOIN @Cot r ON r.maBang = f.referenced_object_id AND r.maCot = f.referenced_column_id
            WHERE NOT EXISTS (SELECT 1 FROM @Cot c
                              WHERE c.maBang = f.parent_object_id AND c.maCot = f.parent_column_id);
            IF @@ROWCOUNT = 0 BREAK;
        END;

        DECLARE @TatKhoa NVARCHAR(MAX), @BatKhoa NVARCHAR(MAX), @DoiMa NVARCHAR(MAX);
        SELECT @TatKhoa = STRING_AGG(CONVERT(NVARCHAR(MAX), N'ALTER TABLE ' + tbl.ten + N' NOCHECK CONSTRAINT '
                                     + QUOTENAME(k.name) + N';'), NCHAR(10)),
               @BatKhoa = STRING_AGG(CONVERT(NVARCHAR(MAX), N'ALTER TABLE ' + tbl.ten
                                     + CASE WHEN k.is_not_trusted = 0 THEN N' WITH CHECK' ELSE N' WITH NOCHECK' END
                                     + N' CHECK CONSTRAINT ' + QUOTENAME(k.name) + N';'), NCHAR(10))
        FROM sys.foreign_keys k
        CROSS APPLY (VALUES (QUOTENAME(OBJECT_SCHEMA_NAME(k.parent_object_id))
                    + N'.' + QUOTENAME(OBJECT_NAME(k.parent_object_id)))) tbl(ten)
        WHERE k.is_disabled = 0 AND EXISTS (
            SELECT 1 FROM sys.foreign_key_columns f
            JOIN @Cot r ON r.maBang = f.referenced_object_id AND r.maCot = f.referenced_column_id
            WHERE f.constraint_object_id = k.object_id
        );

        SELECT @DoiMa = STRING_AGG(CONVERT(NVARCHAR(MAX), N'UPDATE t SET ' + QUOTENAME(c.name) + N' = m.maMoi FROM '
                                    + QUOTENAME(OBJECT_SCHEMA_NAME(x.maBang)) + N'.' + QUOTENAME(OBJECT_NAME(x.maBang))
                                    + N' t JOIN #DoiMaDichVu07 m ON m.maCu = t.' + QUOTENAME(c.name) + N';'), NCHAR(10))
        FROM @Cot x JOIN sys.columns c ON c.object_id = x.maBang AND c.column_id = x.maCot;

        IF @TatKhoa IS NOT NULL EXEC sys.sp_executesql @TatKhoa;
        EXEC sys.sp_executesql @DoiMa;
        IF @BatKhoa IS NOT NULL EXEC sys.sp_executesql @BatKhoa;
        DROP TABLE #DoiMaDichVu07;
    END;

    DECLARE @Luc DATETIME2(0) = DATEADD(HOUR, 7, SYSUTCDATETIME());
    DECLARE @DichVuMoi TABLE (maDV VARCHAR(20) PRIMARY KEY);

    INSERT dbo.DichVu(maDV, tenDV, donViTinh, donGia, thoiGianThucHien, moTa, dangApDung, phamViRang, giaTheoNhomRang)
    OUTPUT inserted.maDV INTO @DichVuMoi
    SELECT a.maThuc, m.tenDV, m.donViTinh, m.donGia, m.thoiGianThucHien, m.moTa, 1, m.phamViRang, m.giaTheoNhomRang
    FROM @DichVuMau m
    JOIN @MaDichVu a ON a.maMau = m.maDV
    WHERE a.maDangCo IS NULL;

    INSERT dbo.GiaDichVuNhomRang(maDV, nhom, donGia, dangApDung, capNhatLuc)
    SELECT m.maThuc, g.nhom, g.donGia, 1, @Luc
    FROM @GiaNhom g
    JOIN @MaDichVu m ON m.maMau = g.maDV
    JOIN @DichVuMoi d ON d.maDV = m.maThuc;
    DECLARE @SoGiaNhom INT = @@ROWCOUNT;

    -- Gói có dịch vụ ngừng áp dụng được nạp ở trạng thái dừng để quản lý rà lại.
    INSERT dbo.GoiDieuTri(maGoi, ten, gia, ghiChu, dangApDung, maNVCapNhat, capNhat)
    SELECT g.maGoi, g.ten, g.gia, g.ghiChu,
           CASE WHEN EXISTS (
               SELECT 1 FROM @GoiDichVu gd
               JOIN @MaDichVu m ON m.maMau = gd.maDV
               JOIN dbo.DichVu dv ON dv.maDV = m.maThuc
               WHERE gd.maGoi = g.maGoi AND dv.dangApDung = 0
           ) THEN 0 ELSE 1 END,
           @MaQuanLy, @Luc
    FROM @GoiMau g
    JOIN @GoiCanThem t ON t.maGoi = g.maGoi;

    INSERT dbo.GoiDieuTriDichVu(maGoi, maDV)
    SELECT DISTINCT gd.maGoi, m.maThuc
    FROM @GoiDichVu gd
    JOIN @GoiCanThem t ON t.maGoi = gd.maGoi
    JOIN @MaDichVu m ON m.maMau = gd.maDV;
    DECLARE @SoLienKet INT = @@ROWCOUNT;

    COMMIT TRANSACTION;

    SELECT (SELECT COUNT(*) FROM @DichVuMau) AS DichVuTrongDanhMucMau,
           (SELECT COUNT(*) FROM @GoiMau) AS GoiTrongDanhMucMau,
           (SELECT COUNT(*) FROM @DichVuMoi) AS DichVuThem,
           (SELECT COUNT(*) FROM @MaDichVu WHERE maDangCo LIKE 'DV07-%') AS DichVuDoiMa,
           @SoGiaNhom AS GiaTheoNhomRangThem,
           (SELECT COUNT(*) FROM @GoiCanThem) AS GoiThem,
           @SoLienKet AS LienKetThem,
           (SELECT COUNT(*) FROM @GoiCanThem t JOIN dbo.GoiDieuTri g ON g.maGoi = t.maGoi
            WHERE g.dangApDung = 0) AS GoiThemDangTamDung;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
