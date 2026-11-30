# PROMPT 02 — Tối ưu UI/UX đặt lịch và đề xuất dịch vụ sang nha sĩ

## Bối cảnh và phạm vi
Bạn là Senior Java Swing / SQL Server Developer, đang thao tác **trực tiếp** trên working tree DentaFlowSwing hiện tại, **sau Prompt 01**. Source hiện tại là nguồn chuẩn; không được khôi phục các file từ bản ZIP cũ hoặc ghi đè kết quả Prompt 01. Project Java Swing không Maven/Gradle, kiến trúc `gui → bus → dao`, SQL Server/JDBC, giao diện tiếng Việt, màu nhận diện `#087E91`.

Bản ZIP làm mốc trước Prompt 01 có những đầu mối: `TiepNhanLichHenGUI`, `TiepNhanBUS`, `LichHenDAO`, `QuyTacDatLich`, `KhamBenhGUI`, `KhamBenhBUS`, `LichHenDichVu`, `DichVuLichHen`, `PhieuKham.maLH`, `ChiTietPhieuKham`. **Xác minh lại tên, chữ ký, và schema sau Prompt 01**, không mặc định chúng còn y nguyên.

### Cổng kiểm tra Prompt 01
- Đọc các thay đổi đang có và `docs/codex-tasks/PROGRESS.md` (nếu tồn tại). Xác minh build, soft-delete `DA_HUY`, tra cứu SĐT, reset form và thao tác DV001 không bị hồi quy.
- Nếu còn lỗi an toàn dữ liệu/biên dịch, xử lý trước hoặc ghi `BLOCKED` và dừng chuỗi; không tiếp tục khi code đang hỏng.
- Nếu SQL Server không truy cập được, vẫn có thể triển khai/biên dịch/test độc lập; ghi `PENDING_DB_VALIDATION`, tuyệt đối không ghi đã test DB thành công.

## A. Đặt lịch theo trình tự ít thao tác
1. Luồng người dùng: **Tra cứu SĐT → chọn/nhập bệnh nhân → chọn một/nhiều dịch vụ dự kiến → nha sĩ/ca/ngày → chọn giờ trống đủ dài → xem tóm tắt → xác nhận**. Không yêu cầu khai báo bệnh nền/dị ứng khi lễ tân đặt lịch.
2. Tra cứu chỉ bằng SĐT ở vai trò lễ tân. Có trạng thái trống, đang tìm, đã tìm thấy, không thấy. Không hiển thị danh sách toàn bộ bệnh nhân khi ô tra cứu rỗng. Nếu tạo bệnh nhân mới, bảo đảm không tạo bản ghi trùng khi nhấn hai lần.
3. Danh sách dịch vụ tìm theo tên, hỗ trợ nhiều dịch vụ, có thể bỏ lựa chọn; hiển thị tên, **giá danh mục tham khảo**, thời lượng phút, tổng thời lượng; không coi đây là dịch vụ đã thực hiện hoặc tiền phải thu.
4. Tính giờ kết thúc từ giờ bắt đầu + tổng thời lượng. Hiển thị rõ lịch ngày/tuần, ca làm, phòng/nha sĩ, lọc hợp lý và badge trạng thái bằng tiếng Việt. Không hiển thị enum thô.
5. Chỉ hiện giờ trống phù hợp: xét phân công, giờ vào/ra ca, thời lượng, lịch hẹn có hiệu lực, lịch đã hủy, trường hợp sửa lịch loại trừ chính bản ghi đang sửa, và các ràng buộc trùng giờ đã chốt. Đưa **validation cuối cùng vào BUS/DAO trong transaction**, không chỉ dựa vào danh sách giờ trống trên GUI.
6. Đặt thành công → thông báo, reset **trường nhập** hợp lý, refresh lịch; lỗi → giữ input. Không gây double-save. Giữ ngày/lọc đang xem khi phù hợp với trạng thái điều hướng.
7. Không mở quá nhiều modal; ưu tiên panel/dialog theo UI hiện có, keyboard focus rõ, nút không hợp lệ disabled và lỗi ngay tại trường. Đảm bảo Swing EDT không bị chặn bởi truy vấn DB (tận dụng `SwingWorker`).

## B. Dịch vụ dự kiến từ lịch sang nha sĩ
1. Xem lại cách lưu `LichHenDichVu` (bản gốc: `maLH`, `maDV`, `tenDuKien`, `thoiLuongDuKien`, `thuTu`), và `PhieuKham.maLH`. Tận dụng dữ liệu này; **không tạo bảng trùng chức năng**.
2. Trong `KhamBenhGUI`, khi có `maLH`, đọc dịch vụ dự kiến qua BUS/DAO và hiển thị ở vùng **“Dịch vụ bệnh nhân đăng ký”** (read-only, nguồn: lịch hẹn). Với tiếp nhận không hẹn (`maLH = NULL`), hiển thị trạng thái trống phù hợp, không lỗi.
3. Tách vùng **“Dịch vụ của lần khám”** (nguồn: `ChiTietPhieuKham`) để nha sĩ chủ động chỉ định, xác nhận thực hiện, sửa số lượng/ghi chú hoặc loại bỏ theo quyền/trạng thái hợp lệ.
4. Thao tác “Thêm vào phiếu khám” phải là hành động có chủ đích, không âm thầm INSERT khi mở trang. Không tự gắn nhãn “đã thực hiện” cho dịch vụ chỉ mới đăng ký; nếu schema hiện chưa lưu được trạng thái chỉ định/thực hiện, đề xuất migration nhỏ, an toàn và code nhất quán, không giả vờ đã phân biệt ở DB.
5. Nha sĩ được thêm dịch vụ khác ngoài đề xuất; dịch vụ đăng ký không bị sửa/xóa khi nha sĩ chỉ định lại. Tránh insert trùng; tuân thủ UNIQUE hiện có của chi tiết phiếu hoặc migration được duyệt.
6. Chỉ các dịch vụ đã được xác nhận **đủ điều kiện lập hóa đơn** mới vào hóa đơn; không thay đổi dữ liệu hóa đơn đã chốt. Đảm bảo không tạo phí chỉ từ dịch vụ dự kiến.
7. Giữ các tab Hồ sơ bệnh án / Lịch sử khám, hiển thị rõ cảnh báo dị ứng và bệnh nền. Không triển khai sơ đồ răng, kế hoạch điều trị và thu tiền theo đợt trong bước này.

## C. Nghiệp vụ và kỹ thuật
- Xem lại `DV001` (khám răng cơ bản): phân biệt tự động gợi ý / bắt buộc thực hiện / chi tiết đã thu tiền. Không vô tình tự thêm lại một dịch vụ đã bị loại bỏ hợp lệ.
- Không bỏ check giờ, không đổi system clock, không hardcode data demo. Không xóa vật lý lịch hẹn.
- Không tự ý ghi thêm thông tin bệnh án khi tiếp nhận. Không phá `PhieuKham` hoặc `HoaDon` hiện hữu.
- Mọi schema mới (nếu thật sự cần) phải có script migration phiên bản **kế tiếp số script hiện tại**, chạy được trên dữ liệu cũ, có kiểm tra trước/sau, không reset DB. Không chạy trực tiếp vào DB thật.
- Ưu tiên tái sử dụng class, constructor, enum và component của source hiện tại. Không import framework mới nếu không cần.

## D. Test chấp nhận
- Đặt lịch 1 dịch vụ và nhiều dịch vụ; tính giờ kết thúc đúng; chỉ hiện khung trống đủ dài.
- Trùng lịch còn hiệu lực bị chặn; hủy mềm xong có thể dùng lại giờ; sửa lịch không tự xung đột với chính nó.
- Lễ tân tra cứu SĐT; form reset sau thành công, lỗi vẫn giữ dữ liệu; nhiều lần click không tạo trùng.
- Tiếp nhận có lịch → nha sĩ thấy đúng đề xuất; tiếp nhận không lịch → không crash.
- Nha sĩ xem đề xuất nhưng không phát sinh chi tiết phiếu/hóa đơn; xác nhận đúng dịch vụ, không trùng khi mở lại.
- Không xóa lịch gốc khi sửa dịch vụ; lịch sử khám, DV001, y tá và luồng thu ngân cũ vẫn chạy.
- Biên dịch Java bằng cấu hình hiện có. Test SQL nếu môi trường thực sự sẵn sàng; không giả lập PASS.

## E. Bàn giao và điều kiện chuyển giai đoạn
- Liệt kê file thay đổi, trước/sau luồng người dùng, DAO/BUS/GUI và script SQL nếu có.
- Ghi bằng chứng build/test và những điểm `PENDING_DB_VALIDATION` vào `PROGRESS.md`, ghi rõ scope Prompt 02.
- **Chuyển Prompt 03** khi build pass và không còn blocker về tính toàn vẹn; nếu chưa thể test DB, ghi rõ giới hạn và tiếp tục phần có thể kiểm chứng. Nếu lỗi nghiêm trọng, ghi `BLOCKED` và dừng.
- Không commit/push, không tự động chạy migration trên DB thật.
