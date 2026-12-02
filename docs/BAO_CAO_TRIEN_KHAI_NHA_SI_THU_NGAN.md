# Triển khai luồng Nha sĩ và Thu ngân

## Luồng Nha sĩ

- Danh sách chờ cho phép bắt đầu, tiếp tục hoặc xem phiếu đã khám theo quyền. Màn Khám hiện tại giữ cảnh báo dị ứng và bệnh nền ở phần đầu. Hồ sơ bệnh án và lịch sử mở riêng, giữ nội dung đang nhập.
- Nha sĩ ghi nhận từng răng trên sơ đồ FDI. Danh mục dịch vụ quyết định khi nào cần chọn răng hoặc hàm. Dịch vụ tính theo răng lấy số lượng theo số răng được chọn. Mỗi mã dịch vụ dùng một dòng trong phiếu. Để điều trị thêm răng với cùng dịch vụ, sửa dòng đang có.
- Chẩn đoán tổng hợp giữ nội dung nhập tay và bổ sung các phát hiện đã ghi nhận ở lượt này. Lưu nháp kiểm tra phiên bản để tránh ghi đè từ cửa sổ khác. Bước rà soát có thể quay lại sửa trước khi chốt.
- Một phác đồ có nhiều đợt, một đợt có thể chứa nhiều lượt và mỗi lượt gắn tối đa một đợt. Chốt lượt xác nhận các dịch vụ đã ghi. Nếu Nha sĩ đánh dấu hoàn thành đợt, hệ thống đồng thời ghi lượt đó là lượt chốt đợt. Hoàn thành toàn phác đồ là thao tác riêng.
- Đề xuất tái khám lưu ngày hoặc khoảng ngày, dịch vụ dự kiến, đợt nếu có và ghi chú. Sau khi lượt nguồn hoàn tất, Lễ tân có thể tìm đề xuất theo SĐT và đặt lịch còn trống.

## Luồng Thu ngân

- Danh sách phân biệt khám lẻ, khoản theo phác đồ và lịch sử đã thanh toán. Chi tiết tách số tiền lượt này, tiền đã thu theo gói, số dư toàn gói và đợt chưa đến hạn.
- Chỉ phiếu chốt đợt phát sinh tiền của đợt. Một hóa đơn có thể chứa tiền đợt và phí ngoài gói cùng lượt. Ví dụ tiền đợt 6.000.000 đ và lấy cao răng 250.000 đ cho tổng 6.250.000 đ. Sau thanh toán, tiến độ gói chỉ tăng 6.000.000 đ.
- Khi lượt có khoản theo đợt mà giá gói hoặc phân bổ chưa đủ, hệ thống giữ cả khoản ngoài gói để lập đúng một hóa đơn sau khi chốt giá. Lượt không có khoản đến hạn sẽ không tạo hóa đơn 0 đ. Mỗi hóa đơn thanh toán đủ một lần.
- Hỗ trợ tiền mặt, QR chuyển khoản theo cấu hình, xác nhận chuyển khoản thủ công và xuất PDF. Đơn giá lấy từ danh mục lúc ghi dịch vụ. Giá trong prototype và ảnh minh họa là dữ liệu thử.

## Cách triển khai

1. Đóng ứng dụng và sao lưu DB bằng SSMS.
2. Áp dụng các nâng cấp 07–11 còn thiếu. Chạy `12_LUOT_KHAM_VA_THU_THEO_DOT.sql` sau cùng. DB mới chạy 01/02 trước 07–12.
3. Kiểm tra các dòng chẩn đoán ở cuối script 12. Nếu có đợt lịch sử thiếu khoản phân bổ hoặc cần đối chiếu hóa đơn cũ, kiểm tra trước khi lập hóa đơn mới cho phác đồ đó.
4. Biên dịch và mở lại ứng dụng. Kiểm tra một ca khám lẻ, một đợt nhiều lượt và một lượt có khoản ngoài gói. Xác nhận riêng cấu hình QR và mở PDF xuất từ hóa đơn mẫu.

Các điểm vào chính gồm `DanhSachChoKhamGUI`, `KhamBenhGUI`, `DichVuLanKhamPanel`, `PhacDoPanel`, `DeXuatTaiKhamPanel`, `TaiChinhKeHoachPanel` và `ThuNganGUI`. Giao dịch và quyền nằm trong `KhamBenhBUS`, `KeHoachDieuTriBUS`, `DeXuatTaiKhamBUS`, `TaiChinhKeHoachBUS` và `ThuNganBUS`. DAO lưu phiếu, vị trí răng, đợt, đề xuất, hóa đơn và thanh toán trên cùng kết nối của giao dịch tương ứng.

## Kiểm thử

- Java 21 biên dịch toàn bộ `src` và `tests`. Bộ hồi quy GUI và quy tắc của Prompt 01–06 có 44 kiểm tra đạt.
- Bộ lịch hẹn Swing native có 71 kiểm tra đạt. Bộ Swing Nha sĩ và Thu ngân có 16 kiểm tra đạt trên dữ liệu giả lập, gồm chọn hai răng, giá theo răng, giữ bản nhập khi quay lại, hiển thị riêng tiền lượt với số dư gói và bố cục nút chính tại 1366×768, 1600×900 và 1920×1080.
- Hồi quy SQL có 138 kiểm tra đạt. Migration 12 chạy hai lần trên bảng tạm. Bộ kiểm thử bao phủ luồng khám, tái khám, phân bổ giá, lập hóa đơn và thanh toán. Kiểm tra hash trước và sau cho thấy các bảng nghiệp vụ thật có cùng dữ liệu.
- **PENDING_DB_VALIDATION** cho áp dụng migration và kiểm tra đầy đủ khóa ngoại trên bảng thường, cạnh tranh giữa nhiều kết nối và đối chiếu dữ liệu lịch sử của DB đích. Cần chạy thử ứng dụng kết nối DB đích sau nâng cấp, kiểm tra QR bằng cấu hình của phòng khám và mở PDF xuất thực tế.

Chạy lại bộ hồi quy bằng `tests/ChayPrompt0206.ps1 -SQL` trên môi trường kiểm thử. Ảnh Swing dùng dữ liệu giả lập nằm trong `build-kiem-tra/redesign/12-kham-hien-tai.png` và `build-kiem-tra/redesign/12-thu-ngan.png`.
