# PROMPT 05 — Đề xuất tái khám và đặt lịch theo phác đồ

## Mục tiêu
Tiếp nối **source hiện tại sau Prompt 04**. Cho nha sĩ đề xuất tái khám trong hoặc ngoài phác đồ, lễ tân xác nhận ngày/giờ khả dụng; lịch thực tế phải liên kết được tới kế hoạch/đợt khi có. Không tự tạo lịch đã xác nhận khi nha sĩ vừa nhập lời đề xuất. Kiểm tra build, trạng thái migration và `PROGRESS.md` trước khi bắt đầu.

Các phần gốc liên quan: `TiepNhanLichHenGUI`, `TiepNhanBUS`, `LichHenDAO`, `QuyTacDatLich`, `KhamBenhGUI`, `PhieuKham`, `LichHenDichVu`, `PhanCong`. Tôn trọng các thay đổi Prompt 01–04, đặc biệt `DA_HUY` và dịch vụ dự kiến.

## A. Luồng nghiệp vụ
1. Nha sĩ đang khám hoặc hoàn tất phiếu khám có thể tạo **đề xuất tái khám**: bệnh nhân, nha sĩ đề xuất, phiếu khám nguồn, đợt kế tiếp của kế hoạch nếu có, lý do/nội dung, dịch vụ dự kiến, thời lượng, khoảng ngày mong muốn (ví dụ từ ngày A đến B) và ghi chú.
2. Đề xuất chỉ là yêu cầu nội bộ, chưa phải `LichHen`; không được giữ chỗ hay chặn khung giờ trong lịch.
3. Lễ tân tìm bệnh nhân **theo SĐT**, xem các đề xuất chưa đặt lịch, chọn một đề xuất → hệ thống điền sẵn nha sĩ, dịch vụ, thời lượng, ngày dự kiến; kiểm tra phân công và **hiển thị giờ trống đủ dài**.
4. Lễ tân trao đổi với bệnh nhân, lựa chọn ngày/giờ thực, xác nhận; hệ thống tạo `LichHen` và `LichHenDichVu` nếu tương ứng, gắn với đề xuất + đợt kế hoạch đúng bệnh nhân; cập nhật trạng thái đề xuất **trong một transaction**.
5. Nếu đã tạo lịch, không tạo lịch trùng khi người dùng nhấn lại/refresh; không hủy hoặc sửa một lịch không liên quan. Lịch đã hủy mềm (`DA_HUY`) không chiếm giờ; đề xuất liên quan có thể trở về trạng thái chờ đặt lại theo quy tắc được làm rõ.
6. Khi bệnh nhân đến, giữ nguyên luồng tiếp nhận → phiếu khám mới → danh sách chờ → nha sĩ khám. Liên kết `PhieuKham.maLH` đang có phải giúp truy ra đợt/phác đồ (nếu có). Không tự hoàn tất đợt chỉ do bệnh nhân check-in.
7. Hỗ trợ **tái khám không thuộc phác đồ** (ví dụ tái đánh giá sau điều trị một lần) mà không ép tạo kế hoạch dài hạn.
8. Nha sĩ có thể xem lịch hẹn của đợt trong giao diện kế hoạch; lễ tân thấy nguồn đề xuất, trạng thái hẹn. Quyền sửa lâm sàng vẫn thuộc nha sĩ, quyền xác nhận lịch thuộc lễ tân.

## B. Database và tính nhất quán
1. Đề xuất dữ liệu chuẩn hóa, ví dụ `DeXuatTaiKham` có `maDX`, `maBN`, `maPhieuKhamNguon`, `maNhaSi`, `maDotDieuTri` nullable, `tuNgay`, `denNgay` nullable, `thoiLuongDuKien`, ghi chú, trạng thái `CHO_DAT_LICH` / `DA_DAT_LICH` / `DA_HUY`, thời gian tạo. Dùng đúng tên và kiểu cột của project; không tạo bảng nếu có cấu trúc tương đương đã được implement.
2. `LichHen` nên liên kết tới đề xuất (`maDX` nullable) và đợt kế hoạch (`maDotDieuTri` nullable hoặc truy xuất qua đề xuất). **Chỉ chọn một hướng liên kết chuẩn**, không duy trì ba FK hai chiều không đồng bộ. Với lịch do lễ tân tạo thông thường, các liên kết này NULL.
3. Đảm bảo một đề xuất không có **hai lịch hiệu lực** cùng lúc. Có thể dùng filtered unique index hoặc transaction/check locking tương ứng; cho phép lịch `DA_HUY` cũ còn lưu nhưng tạo lịch mới từ cùng đề xuất.
4. Khi tạo lịch từ đề xuất, xác thực `maBN` trùng với bệnh nhân trên kế hoạch và phiếu khám, nha sĩ có ca hợp lệ, tổng thời lượng đủ và không trùng lịch. Không lưu toàn bộ danh sách dịch vụ trong một cột text; dùng `LichHenDichVu` đã có.
5. Không biến trạng thái đề xuất thành thông tin thanh toán, không đụng `HoaDon`/`ThanhToan` ở Prompt 05.
6. Với thay đổi schema, tạo migration mới kế tiếp các migration đang có, chỉ ALTER/CREATE cần thiết. Tránh DROP bảng/DELETE cũ; không tự chạy trên production.

## C. UI/UX
- Nha sĩ: tại `KhamBenhGUI` / tab Phác đồ, có CTA “Đề xuất tái khám”, hiển thị đợt kế tiếp, ngày dự kiến, thời lượng, lý do. Có xác nhận và trạng thái rõ ràng.
- Lễ tân: tại `TiepNhanLichHenGUI`, thêm vùng/list “Đề xuất tái khám” có thể lọc, ưu tiên các đề xuất theo bệnh nhân SĐT, không tự show mọi hồ sơ bệnh án. Khi chọn đề xuất, form đặt lịch được prefill nhưng **người dùng vẫn chủ động xác nhận giờ**.
- Nhãn trạng thái hiển thị tiếng Việt; dễ phân biệt “Đề xuất tái khám” vs “Lịch hẹn đã đặt” vs “Đã tiếp nhận”. Giữ các chức năng lịch ngày/tuần đã có.
- Cảnh báo rõ nếu thời gian đề xuất nằm ngoài phân công hoặc đã hết chỗ. Lễ tân có thể chọn ngày khác trong khoảng cho phép hoặc quay lại trao đổi với nha sĩ theo quy tắc.

## D. Kịch bản kiểm thử
- Nha sĩ tạo đề xuất cho đợt tiếp theo, chưa thấy slot bị chiếm.
- Lễ tân tìm SĐT, mở đề xuất, chọn giờ hợp lệ, xác nhận; lịch tạo 1 lần và hiển thị đúng dịch vụ dự kiến.
- Nhấn hai lần/xử lý đồng thời hai máy → không tạo 2 lịch hiệu lực từ cùng đề xuất.
- Hủy mềm lịch rồi đặt lại → không mất đề xuất/phác đồ, lịch cũ còn audit, khung giờ cũ được giải phóng.
- Nha sĩ/lễ tân kiểm tra phân quyền; không xem nhầm thông tin bệnh nhân khác.
- Check-in từ lịch tái khám → đúng phiếu khám mới, đúng đợt, không tự hoàn tất plan.
- Không có phác đồ vẫn đề xuất và đặt tái khám được.
- Trùng giờ, hết ca, quá hạn, mất kết nối DB phải có lỗi rõ và rollback.

## E. Bàn giao
Ghi rõ mô hình FK, xử lý hủy/đặt lại, tình trạng GUI/BUS/DAO, SQL migration và test vào `PROGRESS.md`. Chuyển Prompt 06 nếu không còn blocker và build pass, không tự coi SQL chưa test là PASS. Không commit/push, không tự chạy migration trên DB thật.
