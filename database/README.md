# Nâng cấp hủy lịch mềm

File `06_HUY_LICH_MEM.sql` bổ sung DA_HUY vào CHECK trạng thái của LichHen. Đặt/sửa/tiếp nhận giữ các liên kết hiện tại. Thao tác Hủy lịch mới đổi trạng thái và giữ các dòng dịch vụ dự kiến để tra cứu.

## Chạy bằng SSMS

1. Đóng các cửa sổ DentaFlow đang thao tác, sao lưu DENTAFLOW_SWING_DB bằng chức năng Back Up của SSMS.
2. Mở file `06_HUY_LICH_MEM.sql`, chọn đúng instance chứa DENTAFLOW_SWING_DB.
3. Execute toàn bộ file. Script tự chọn database, kiểm tra bảng/cột/trạng thái hiện có, rồi thay CHECK trong transaction.
4. Xem kết quả cuối. CK_LichHen_TrangThai phải chứa DA_HUY, is_disabled=0 và is_not_trusted=0. So sánh số lượng lịch theo trạng thái với trước nâng cấp.
5. Eclipse → F5 → Project → Clean, chạy lại KhoiDong.
6. Tạo một lịch thử qua giao diện, hủy lịch đó và xem lại bằng bộ lọc Đã hủy ở Lịch ngày/Lịch tuần. Thử đặt mới đúng khoảng giờ vừa được giải phóng.

Script hỗ trợ chạy lại trên schema phù hợp. Khi có trạng thái ngoài bốn giá trị hỗ trợ, script dừng để người quản trị xác minh. Câu kiểm tra ngày cấp số, mã bệnh nhân, khóa ngoại và dữ liệu khám tiếp tục dùng cấu trúc đang có.

## Cài mới

File 01 hiện đã bao gồm DA_HUY cho database mới. Máy đã có dữ liệu dùng nâng cấp 06. Các file 03/04/05 vẫn dành cho những database còn thiếu các nâng cấp tương ứng trước đó.

Kết quả ngày 25/11/2026 xác minh DB local đang có 3 lịch CHO_XAC_NHAN, 4 lịch DA_DEN và CHECK cũ chưa chứa DA_HUY. Lượt triển khai source đã kiểm tra migration trên bảng # tạm, giữ CHECK của bảng thật ở trạng thái trước nâng cấp. Người quản trị cần thực hiện các bước SSMS trên để bật chức năng hủy mềm trên DB đang sử dụng.


## Nâng cấp các luồng 02–06 (25/11/2026)

Sau schema nền 03/04/05 và hủy mềm 06, đọc và chạy lần lượt các file mới trong SSMS: **07_DICH_VU_THUC_HIEN → 08_SO_DO_RANG → 09_PHAC_DO_DIEU_TRI → 10_DE_XUAT_TAI_KHAM → 11_THANH_TOAN_PHAC_DO**. Đóng ứng dụng, sao lưu bằng công cụ của nhóm và kiểm tra trên database thử nghiệm được phép trước. Không chạy lại 01/02 trên database đang có dữ liệu.

Các file mới chỉ được kiểm thử runtime qua bản ánh xạ sang bảng # tạm; chưa áp dụng trên bảng nghiệp vụ thật. PENDING_DB_VALIDATION vẫn còn cho FK/bảng thường, concurrency và GUI native. Hướng dẫn đầy đủ, quyết định hai nguồn dòng hóa đơn và kết quả kiểm thử ở [FINAL_REPORT](../docs/codex-tasks/FINAL_REPORT.md); checklist thủ công ở [MANUAL_VALIDATION](../docs/codex-tasks/MANUAL_VALIDATION.md).

Cài mới: sau nền 01/02 vẫn cần 07–11. Script 06 đã nằm trong schema 01 nhưng có thể chạy lại phù hợp; DB rất cũ cần đối chiếu 03/04/05. Không nạp demo hoặc reset DB để nâng cấp.
