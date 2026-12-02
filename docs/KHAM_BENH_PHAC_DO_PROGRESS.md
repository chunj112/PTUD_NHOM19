# Sửa dịch vụ và chuyển sang phác đồ điều trị

## Mốc đối chiếu 02/12/2026

- Workspace khớp bản RAR ở `src` (117 file), `database` (18), `tests` (14), `lib` (5) và `docs` (60). Workspace thiếu metadata Git, nên bản RAR làm mốc so sánh file.
- Java 21 đã biên dịch 117 nguồn Java và 10 lớp kiểm thử từ bản khôi phục.
- Bản khôi phục có nút Sửa dịch vụ, khôi phục số lượng và ghi chú, cập nhật mã dòng hiện có. Quy tắc trước đây chỉ cho sửa răng trong cùng một nhóm giá.

## Đã triển khai

- **Thêm, Sửa, Bỏ dịch vụ.** Màn khám hiển thị các dòng giá nhóm của một dịch vụ cùng nguồn phí thành một dòng. Form Sửa nạp lại dịch vụ, răng, phạm vi hàm, số lượng, ghi chú và nguồn phí. BUS giữ đơn giá lịch sử cho nhóm cũ còn được chọn, dùng giá SQL Server cho nhóm mới và cập nhật các dòng giá cùng liên kết răng trong một giao dịch. Giá thiếu, giá vừa đổi hoặc dòng vừa bị sửa sẽ được báo trên form để nha sĩ xử lý. Bỏ dịch vụ giữ các ghi nhận trên sơ đồ răng.
- **Phương án điều trị.** Điều trị trong lượt hiện tại ghi dịch vụ thực tế. Điều trị theo phác đồ mở form ba bước hoặc cho chọn đợt/buổi đủ điều kiện của phác đồ đã được xác nhận. Nha sĩ có thể nạp trước dịch vụ dự kiến từ lịch hẹn.
- **Form phác đồ.** Dữ liệu chuyển có mã dịch vụ, phạm vi, đơn vị, số lượng, giá từng răng và ghi nhận lâm sàng. Bước 1 tự điền tên và chẩn đoán. Bước 2 có sẵn phạm vi trong đợt đầu để nha sĩ bố trí các buổi. Bước 3 hiển thị phạm vi, các buổi và dự toán. Khi giá còn thiếu, nha sĩ có thể lưu nháp. Giá ngoại lệ tiếp tục theo luồng duyệt của quản lý.
- **Chuyển dịch vụ đã thêm.** Nếu lưu thành công, cùng giao dịch sẽ giữ mã, đơn giá lịch sử và ghi nhận gốc, rồi đổi nguồn phí sang đúng phác đồ. Nếu đóng form hoặc giao dịch lỗi, dòng khám lẻ vẫn giữ nguyên. Bản nháp đã chuyển được kiểm tra lại khi gửi để bảo đảm báo giá vẫn bao phủ phạm vi gốc. Hủy phác đồ chưa xác nhận phục hồi nguồn khám lẻ cho lượt còn mở. Phiếu đã hoàn tất được giữ theo lịch sử.
- **Tiến độ và thu ngân.** Lưu báo giá tạo kế hoạch. Lượt hiện tại có thể gắn buổi đầu sau khi xác nhận nếu nha sĩ chọn bắt đầu ngay và phiếu còn mở. Lượt sau đọc phác đồ, buổi và phạm vi từ phiếu liên kết qua lịch hẹn. Dòng đã chuyển mà chưa gắn buổi giữ trạng thái chưa ghi thực hiện khi chốt lượt. Màn khám hiển thị tạm tính khám lẻ, giá trị phác đồ và khoản đợt dự kiến đến hạn. Phác đồ tính theo phạm vi báo giá của đợt. Thu ngân xác định phần đến hạn từ đợt đã hoàn thành và giá đã thỏa thuận.
- **Tái khám.** Form gợi ý đợt/buổi, dịch vụ, răng/phạm vi và thời lượng. Nha sĩ đặt ngày ưu tiên hoặc thêm ngày kết thúc. Lễ tân mở danh sách chờ trực tiếp và có thể lọc theo số điện thoại.

## File Java đã sửa

| Tầng | File |
| --- | --- |
| GUI | `KhamBenhGUI.java`, `DichVuLanKhamPanel.java`, `BaoGiaPhacDoPanel.java`, `PhacDoPanel.java`, `DeXuatTaiKhamPanel.java`, `TimSDTGUI.java` |
| BUS | `KhamBenhBUS.java`, `KeHoachDieuTriBUS.java`, `TaiChinhKeHoachBUS.java` |
| DAO và entity | `ChiTietPhieuKhamDAO.java`, `KeHoachDieuTriDAO.java`, `KeHoachDieuTri.java` |
| Kiểm thử | `KiemThuGiaoDienLamSang.java`, `KiemThuSQLPrompt0206.java` |

Schema đã có đủ trường nguồn phí, liên kết đợt/buổi và giá nhóm răng. Không có migration mới. Thứ tự áp dụng các migration nền nằm trong [hướng dẫn database](../database/README.md).

## Kết quả kiểm thử

| Hạng mục | Kết quả chạy trong lượt này |
| --- | --- |
| Java 21, toàn bộ nguồn và kiểm thử | 127 file biên dịch thành công |
| Hồi quy Swing và quy tắc Prompt 01–06 | 46 kiểm tra đạt |
| Lịch hẹn và phân công | 68 headless, 79 native |
| Khám, form phác đồ và thu ngân | 84 headless, 92 native với dữ liệu giả lập. Xác minh giá 1.800.000 đ → 2.900.000 đ khi đổi răng 12 sang 16, nguồn phí khi mở/hủy wizard, khôi phục bản nhập khi lỗi và bố cục tại 1366×768, 1600×900, 1920×1080 |
| Tích hợp SQL Server | 253 kiểm tra đạt trên bảng tạm bằng cấu hình thử xác thực Windows. Xác minh tải lại giá/răng, rollback, chuyển nguồn phí, gắn buổi tái khám, phân bổ 900.000 đ/đợt, thu đúng 1.800.000 đ sau hai buổi và chặn thu lần hai |

Bộ `KiemThuSQLPrompt0206` đối chiếu hash bảng nghiệp vụ thật trước và sau. Kết quả khớp. Kiểm thử vẫn cần được bổ sung trên schema đầy đủ có khóa ngoại, với hai kết nối đồng thời và với QR/PDF cấu hình của phòng khám. Cấu hình JDBC trong workspace dùng tài khoản SQL bị máy chủ từ chối trong lượt thử, nên bộ kiểm thử dùng cấu hình xác thực Windows trong thư mục tạm.

## Ảnh Swing từ dữ liệu giả lập

- [Form sửa răng từ 12 sang 16](images/kham-benh-phac-do/sua-dich-vu-doi-nhom-rang.png)
- [Bước rà soát phác đồ từ dịch vụ tại 1366×768](images/kham-benh-phac-do/phac-do-tu-dich-vu-1366.png)
- [Màn khám và phân tách khoản thu](images/kham-benh-phac-do/kham-hien-tai.png)
