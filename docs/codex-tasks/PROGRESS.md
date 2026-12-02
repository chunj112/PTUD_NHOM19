# Tiến độ DentaFlowSwing 02–06

Ngày bắt đầu: 25/11/2026, Asia/Saigon. Root D:/HK5/PTUD/Code/DentaFlowSwing.
Đã đọc toàn bộ orchestrator, README hướng dẫn và 5 prompt. Có .project/src/database; không có Git repository hay AGENTS.md. Không khôi phục ZIP, không chạy migration trên DB thật.

| Giai đoạn | Trạng thái | Build | SQL runtime |
|---|---|---|---|
|01|Hồi quy GUI + SQL tạm đạt|JDK21 PASS|Đã kiểm tra lại trong bộ 82; FK thật chưa chạy|
|02|IMPLEMENTED_PENDING_DB|PASS|PASS_SQL_TEMP bổ sung cuối lượt; PENDING_DB_VALIDATION|
|03|IMPLEMENTED_PENDING_DB|PASS|PASS_SQL_TEMP bổ sung cuối lượt; PENDING_DB_VALIDATION|
|04|IMPLEMENTED_PENDING_DB|PASS|PASS_SQL_TEMP bổ sung cuối lượt; PENDING_DB_VALIDATION|
|05|IMPLEMENTED_PENDING_DB|PASS|PASS_SQL_TEMP bổ sung cuối lượt; PENDING_DB_VALIDATION|
|06|IMPLEMENTED_PENDING_DB|PASS|PASS_SQL_TEMP; PENDING_DB_VALIDATION|

## 02 — Đặt lịch và dịch vụ đăng ký
- Giữ hủy mềm, tìm đúng SĐT, chống lưu hai lần, reset thành công/giữ input khi lỗi của Prompt01.
- Đặt lịch: tra cứu SĐT trên form, điền tên đã có; giá danh mục tham khảo, xác nhận tóm tắt trước khi lưu. Không tạo bệnh nhân khi mới đặt lịch.
- Nha sĩ: vùng đăng ký chỉ đọc; Thêm vào phiếu khám chỉ chọn dịch vụ, không ghi SQL. Lưu dịch vụ là xác nhận thực hiện; có thể đổi xác nhận trước khi hoàn tất. Hóa đơn chỉ lấy dịch vụ xác nhận. Chi tiết cũ giữ ngữ nghĩa đã thực hiện.
- File: TiepNhanLichHenGUI, KhamBenhGUI/BUS, ChiTietPhieuKham/DAO, ThuNganBUS; migration 07_DICH_VU_THUC_HIEN.sql.
- Đã chạy: compile toàn source PASS; 18 test Swing Prompt01 PASS; 7 test QuyTacDatLich (thời lượng/ranh giới/sửa chính mình/hủy mềm/giờ quá khứ) PASS.
- Lỗi test đã sửa: popup native cần test seam; override xác nhận trong test, production vẫn popup; reflection helper hỗ trợ superclass. Chạy lại đạt.
- PENDING_DB_VALIDATION: chưa áp dụng 07; thao tác xác nhận và tính phí cần SQL Server đã migrate riêng. Chưa kiểm tra popup native/laptop thực tế. Không đánh dấu VERIFIED.
- Chuyển 03: build đạt, chưa quan sát blocker dữ liệu.

## 03 — Sơ đồ răng
- Entity TinhTrangRang, SoDoRangDAO/BUS, SoDoRangPanel và TacVuGUI; tích hợp tab khám + xem sơ đồ lịch sử cùng bệnh nhân. 32 răng vĩnh viễn FDI, chọn nhiều/bỏ chọn, mặt răng, tình trạng, giai đoạn + nhãn/màu, ghi chú; giữ input khi chuyển tab/rời trang có cảnh báo chưa lưu.
- Ghi theo từng phiếu, kiểm tra chủ phiếu/ca/DANG_KHAM/hóa đơn trong transaction. Liên kết một chi tiết dịch vụ với nhiều răng, không đổi số lượng/giá; không parse ghi chú cũ.
- Migration 08_SO_DO_RANG.sql: PK theo phiếu+răng, FK và CHECK FDI/trạng thái; bảng liên kết chỉ cascade khi chi tiết được xóa hợp lệ.
- Build source/tests PASS; 18 regression GUI PASS; 3 nhóm kiểm thử FDI/GUI nhiều lựa chọn PASS. Parser T-SQL offline 07/08 PASS (không phải thực thi SQL).
- PENDING_DB_VALIDATION: FK, lưu/reload hai phiếu, rollback và khóa hóa đơn chưa chạy trên database thử nghiệm. Kiểm tra native GUI/laptop còn thủ công.
- Chuyển 04: build đạt; sửa độ dài FK mới khớp varchar(20) schema gốc trước khi bàn giao.

## 04 — Phác đồ nhiều buổi
- KeHoachDieuTri/DotDieuTri (copy độc lập), 2 enum chuyển trạng thái, DAO/BUS và PhacDoPanel; tab mới giữ nguyên các tab cũ, danh sách kế hoạch theo bệnh nhân, bảng đợt, form nháp/bắt đầu/tạm dừng/hoàn tất, chi phí chỉ dự kiến.
- BUS đọc lại quyền, chủ phiếu/ca, chủ kế hoạch; chống ghi đè bằng capNhat + khóa transaction; đợt đã lên lịch/thực hiện không đổi nội dung, không đổi liên kết phiếu từ form; bỏ qua đợt chưa thực hiện thay xóa lịch sử. Không tự tạo lịch/phiếu/hóa đơn.
- Migration 09_PHAC_DO_DIEU_TRI.sql; FK phiếu khởi tạo+bệnh nhân, unique thứ tự/phiếu thực hiện, CHECK tiền/ngày/trạng thái. Một đợt tối đa một phiếu thực tế; vị trí răng dự kiến chỉ mô tả, không giả dữ liệu cấu trúc.
- Build Java PASS; 6 nhóm test validation/chuyển trạng thái/copy khi lưu lỗi PASS; 18 test GUI nền PASS; parser T-SQL 09 PASS.
- PENDING_DB_VALIDATION: chưa chạy 09; lưu/reload nhiều kế hoạch/đợt, kiểm tra FK, rollback, xung đột hai phiên chưa test SQL runtime. Liên kết tiến độ từ luồng tái khám sẽ thực hiện ở 05.
- Chuyển 05: build đạt, không có blocker quan sát được; migration chưa áp dụng DB thật.

## 05 — Đề xuất tái khám
- DeXuatTaiKham, DAO/BUS, DeXuatTaiKhamPanel; nha sĩ đề xuất trong/ngoài phác đồ, lễ tân tìm chính xác SĐT rồi điền lịch, chủ động chọn ca/giờ và xác nhận. Không chiếm giờ khi chỉ tạo đề xuất.
- Mô hình một hướng LichHen.maDX -> đề xuất -> đợt. Dịch vụ đề xuất chuẩn hóa riêng; LichHenDichVu vẫn là snapshot lịch thực tế. Thời lượng lấy max(tổng dịch vụ, đề xuất).
- Đặt lịch + trạng thái đề xuất/đợt cùng transaction khóa ứng dụng; unique lọc chống hai lịch hiệu lực từ một đề xuất. Hủy mềm trả đề xuất về chờ đặt lại; giữ lịch cũ. Bắt đầu/hoàn tất khám mới cập nhật đợt thực hiện/hoàn thành, không tự hoàn thành kế hoạch.
- Kiểm tra đúng bệnh nhân/nha sĩ/khoảng ngày/đợt có hiệu lực; không cho tự sửa liên kết đợt. Lịch thường không có đề xuất vẫn theo luồng cũ. Kiểm tra thêm hồ sơ tiếp nhận khớp maBN đã biết trên lịch.
- Migration 10_DE_XUAT_TAI_KHAM.sql; FK phiếu+bệnh nhân, đề xuất/đợt, dịch vụ, index hiệu lực. Không đụng hóa đơn.
- Build PASS; 5 test ngày/thời lượng/ngoài phác đồ/nhãn PASS; 18 test GUI nền PASS; parser 10 PASS. Lỗi compile do sửa gán trong vòng for đã sửa và chạy lại.
- PENDING_DB_VALIDATION: migration chưa chạy; đặt lại sau hủy, khóa đa phiên, check-in đúng đợt, rollback và FK cần test SQL Server riêng. Không gọi test validator là test tích hợp DB.
- Chuyển 06: build đạt, không có blocker dữ liệu quan sát được.

## 06 — Thu theo đợt và kiểm thử tích hợp
- TaiChinhKeHoachBUS/DAO/Panel, KhoanThuKeHoach, SoDuKeHoach; lễ tân tìm SĐT, chốt giá một lần, phân bổ khoản thu. Giá dự kiến không phải giá thỏa thuận/doanh thu. Nha sĩ chỉ đọc số dư và đánh dấu dịch vụ trong/ngoài gói.
- Migration 11_THANH_TOAN_PHAC_DO.sql: giá gói + người/thời điểm chốt; KhoanThuKeHoach; ChiTietHoaDonKeHoach; maKHDTBaoGom trên chi tiết khám. Phương án hai bảng chi tiết cùng HoaDon giữ toàn bộ FK/unique cũ, không dịch vụ giả. Khoản thu unique trên hóa đơn, tổng hợp hai nguồn khi thu/QR/PDF.
- BUS đọc lại khoản đến hạn, đúng bệnh nhân/lần khám thuộc kế hoạch, chưa có hóa đơn; tạo hóa đơn+dòng trong transaction. Một phiếu một hóa đơn, một hóa đơn trả đủ một lần. Số dư lấy từ dòng khoản thu có chứng từ/hóa đơn đã thanh toán, không tính phí ngoài gói vào số dư.
- Rà soát: SQL mới đều trong DAO, GUI gọi BUS qua SwingWorker. Bổ sung lưu dịch vụ+răng cùng transaction, cảnh báo dị ứng cố định, đọc liên kết răng, lịch hẹn trong bảng đợt, khóa form kế hoạch đã hoàn tất/khác người lập và chặn rời trang khi đang ghi.
- Build toàn bộ 101 source và tests bằng Java21 PASS. 44 kiểm tra/nhóm GUI/validator PASS. Script kiểm thử tổng: tests/ChayPrompt0206.ps1, tùy chọn -SQL.
- Kiểm thử SQL Server thật nhưng CHỈ trên bảng #DF01... cục bộ trong tempdb (kết nối mở từ DENTAFLOW_SWING_DB): 82 assertion PASS. Bảng nghiệp vụ thật chỉ đọc hash, hash trước/sau khớp; không áp migration lên bảng thật.
- Các migration 07–11 được ánh xạ sang bảng # và chạy hai lần, đạt. Test BUS/DAO thật, commit/rollback thật. SQL Server bỏ qua FK của bảng # nên kết quả không xác nhận FK trên bảng thường.
- Đã test: dịch vụ chưa xác nhận; xem đề xuất không tạo chi tiết; răng hai lần khám độc lập; quyền y tá; nhiều đợt/reload/chặn snapshot cũ; đề xuất chưa giữ chỗ; đặt lại sau hủy; khám xong mới hoàn thành đợt; giá gói chốt một lần; phân bổ 24 triệu, thu 3 khoản = 12 triệu còn 12 triệu; hóa đơn trộn phí ngoài gói và khoản thu; giá danh mục không sửa snapshot; không thu/lập hóa đơn trùng; quyền tài chính.
- Test lỗi SQL cố ý: rollback dịch vụ nếu liên kết răng lỗi; rollback hóa đơn nếu chi tiết lỗi; rollback chứng từ nếu UPDATE trạng thái lỗi.
- Lỗi đã sửa và chạy lại: CHECK ngày tham chiếu nhiều cột đặt sai cấp trong 09/10 (parser không phát hiện, SQL runtime phát hiện); cleanup harness autocommit; fixture CHECK cố ý phải không vi phạm hàng có trước; lỗi compile khi tích hợp đã xử lý. Lượt cuối không còn failure.
- T-SQL parser 07/08/09/10/11 PASS. Kiểm tra tĩnh không có câu SELECT/INSERT/UPDATE/DELETE mới trong GUI/BUS; query nằm ở DAO.
- PENDING_DB_VALIDATION: migration trên DB riêng/bảng thường, FK thực, hai kết nối đồng thời và mất mạng thực. PENDING_MANUAL_GUI: laptop/DPI/modal/native, QR/PDF thực tế. Không đánh dấu VERIFIED toàn bộ và không tự nhận hoàn tất 100%.
- Bàn giao: FINAL_REPORT.md, MODEL_CHANGES.md, MANUAL_VALIDATION.md. Không chạy migration thật, không xóa dữ liệu thật, không commit/push, không chạm cấu hình bí mật/backup.

## Checkpoint tổng hợp cuối
25/11/2026 19:08:39 UTC+07

Đã triển khai tuần tự 02–06; các cổng build/test đã qua trong phạm vi ghi nhận. Trạng thái code/schema là IMPLEMENTED_PENDING_DB. Kết quả SQL bổ sung cuối lượt cập nhật bằng chứng cho 02–05, không thay đổi sự thật rằng lúc kết thúc từng giai đoạn trước đó migration chưa được chạy.

Log tái hiện tại build-kiem-tra/prompt0206/*.log; mã kiểm thử nằm ngoài src trong tests. Xem FINAL_REPORT để biết thứ tự script 06 (nếu còn thiếu) → 07 → 08 → 09 → 10 → 11. Không chạy lại script tạo DB trên DB đang có dữ liệu.


## Redesign UI Tiếp nhận & Lịch hẹn — 25/11/2026

Yêu cầu tiếp theo, độc lập với migration Prompt02–06. Đã đổi trang lịch thành toàn chiều rộng, bộ lọc trắng 40px, empty state, form đặt/sửa/tiếp nhận trong dialog hai cột và footer cố định. Bổ sung FlatLaf 3.7.2 (SHA256 đối chiếu Maven Central), token/nút dùng chung bảo đảm chữ trắng normal/hover/pressed/focus; disabled xám.

Chỉ sửa GUI/GiaoDienChung, thêm PhongCachLichHen, JAR/.classpath và test/tài liệu; không sửa BUS/DAO/entity/SQL. Giữ validation trùng giờ, hủy mềm, reset form, tiếp nhận và dịch vụ dự kiến.

Build toàn bộ 102 source PASS; test UI mới headless 27 PASS, bộ native gồm thêm 5 test = 32 PASS; hồi quy 44 GUI/quy tắc + 82 SQL tạm PASS, hash dữ liệu thật khớp. Đã quan sát cửa sổ Swing thật và dialog qua Computer Use; ảnh native và render 1366/1920 tại docs/ui-redesign/images. Không coi render 1920 là test trên màn hình vật lý 1920; DPI 150% và thao tác GUI với DB thật chưa thực hiện.

Lỗi đã sửa/test lại: hover style chưa khởi tạo, FlatButtonBorder, constructor shadow BUS, danh sách immutable, isDisplayable trước setVisible, vị trí dialog. Bàn giao chi tiết: docs/ui-redesign/BAO_CAO_UI_LICH_HEN.md. Không chạy migration thật, không xóa dữ liệu thật, commit/push; giữ nguyên cửa sổ DentaFlow thật đang mở.

## Phác đồ và tái khám V5 — 01/12/2026

- Giai đoạn 1, giá và dữ liệu. Bổ sung SQL 14 và nghiệp vụ báo giá theo đơn vị, lưu giá từng dịch vụ, thỏa thuận riêng cho phát sinh, thu theo đợt và kiểm tra phạm vi qua nhiều lượt. Java 21 và bộ hồi quy Java trước khi nối giao diện đã chạy thành công. SQL 14 trên database thật ở trạng thái PENDING_DB_VALIDATION.
- SQL Server bảng tạm đã xác minh 186 trường hợp gồm các kịch bản 3/5 răng, phát sinh chờ xác nhận, tái khám gắn đợt, hóa đơn 3.250.000 đ và đối chiếu dữ liệu thật trước/sau. Script 14 chạy hai lần trên bảng tạm.
- Giai đoạn 2, Swing. Thay form tạo phác đồ bằng form báo giá hai cột, sơ đồ FDI cập nhật giá và phạm vi, mặc định một đợt, không nhập khoảng ngày. Lễ tân xác nhận số đã báo trên màn Tư vấn điều trị. Giao diện lâm sàng biên dịch Java 21 và đạt 45 kiểm tra, gồm render form, nút gửi, màu răng và gợi ý phạm vi còn lại.
- Giai đoạn 3, tái khám và thu ngân. Rút form đề xuất còn một ngày gợi ý, lý do và đợt tùy chọn. Thêm nguồn lịch vào bảng ngày và form tiếp nhận, nhận diện tái khám ở lịch tuần, tra nhanh đề xuất theo hồ sơ khi tiếp nhận không hẹn. Chạy lại bộ giao diện lịch và phân công gồm 76 kiểm tra, có thao tác cửa sổ Swing native với dữ liệu giả lập.
- Mốc bàn giao V5. SQL 14 phải chạy sau SQL 13. Các bài SQL dùng bảng tạm và giữ dữ liệu thật khớp trước/sau. Xác minh migration và khóa ngoại trên database thật còn ở trạng thái PENDING_DB_VALIDATION. Hướng dẫn demo tại database/README.md.

## Giá theo nhóm răng, phác đồ nhiều buổi và tái khám — 02/12/2026

- Giá theo nhóm răng trong Quản lý dịch vụ. Sơ đồ FDI tính giá từng răng và lưu đơn giá vào báo giá hoặc phiếu khám. Giá ngoại lệ có lý do và qua Quản lý duyệt trước khi Lễ tân xác nhận. Dịch vụ chính hiển thị theo dòng dịch vụ đầu của đợt đầu tiên.
- Phác đồ lưu đợt và danh sách buổi trong cùng giao dịch. Có thể gắn phiếu đang khám vào buổi đầu khi xác nhận chi phí. Đợt theo dõi số buổi hoàn thành và các buổi đã liên kết phiếu giữ lịch sử. Chốt đợt khi đủ buổi và phạm vi chuyên môn.
- Lễ tân mở Đề xuất tái khám để xem hàng chờ, lọc theo SĐT, nha sĩ, ngày tạo và trạng thái. Lịch bị hủy giữ liên kết với buổi. Tiếp nhận lịch mới gắn phiếu vào đúng buổi.
- SQL Server trên bảng tạm đạt 207 kiểm tra gồm 21 kiểm tra cho migration 15 và một lần đối chiếu hash dữ liệu thật. Migration 15 chạy hai lần trên bảng tạm. Đã kiểm tra giá hỗn hợp 2,9 triệu, giữ đơn giá cũ sau khi đổi danh mục, phân quyền duyệt, rollback buổi ghi dở, đặt lại lịch, hai buổi thu đúng một khoản đợt và khóa thanh toán lặp.
- Biên dịch bằng Java 21. Bộ giao diện lâm sàng đạt 49 kiểm tra. Bộ lịch hẹn và phân công đạt 79 kiểm tra, gồm dialog Swing native với dữ liệu giả lập. Thao tác liên vai trò trên giao diện với DB nghiệp vụ cần kiểm tra sau khi chạy SQL 15.
- `PENDING_DB_VALIDATION` cho migration và khóa ngoại trên bảng nghiệp vụ. Không áp dụng migration hay cập nhật bảng giá thật. Xem database/README.md để chạy và demo.

## Form tạo phác đồ ba bước — 02/12/2026

- `BaoGiaPhacDoPanel` dùng CardLayout, header tiến trình và footer dự toán cố định. `SoanBuoiDieuTriPanel` hiển thị buổi dưới dịch vụ từng đợt, dùng menu để sắp xếp hoặc bỏ buổi chưa phát sinh nghiệp vụ. `KhamBenhGUI` và `PhacDoPanel` đưa dữ liệu phiếu hiện tại vào dialog và mở lại chi tiết sau khi lưu.
- Dữ liệu nhập sống trong form khi chuyển bước. BUS lưu nháp hoặc gửi trong một transaction. Bản nháp dùng đơn giá chưa xác định khi thiếu giá và đọc lại được phạm vi răng. Giá đầy đủ được tính theo từng răng của dịch vụ. Cùng dịch vụ và cùng răng thực hiện nhiều buổi thuộc một đợt. Giá ngoại lệ qua hàng chờ Quản lý trước tư vấn chi phí.
- Java 21 biên dịch thành công. SQL Server bảng tạm đạt 221 kiểm tra, gồm chạy lại SQL 16, lưu và mở lại bản nháp thiếu giá, chặn gửi hoặc gửi lặp, lựa chọn bắt đầu lần sau, giao dịch rollback và hồi quy tái khám, thu theo đợt. Hash bảng nghiệp vụ khớp trước/sau.
- Bộ Swing lâm sàng đạt 64 kiểm tra. Đã mở cửa sổ Swing với dữ liệu giả lập và kiểm tra bố cục ba bước theo kích thước 1366×768, 1600×900 và 1920×1080. Đã xem trực tiếp ảnh dựng cho 1366×768. Bộ lịch hẹn và phân công đạt 79 kiểm tra. Ảnh tại `build-kiem-tra/redesign/phac-do-*.png`.
- SQL 16 cần chạy sau SQL 15 để lưu nháp chưa đủ giá. Migration và kiểm tra trên bảng nghiệp vụ thật ở trạng thái `PENDING_DB_VALIDATION`.
