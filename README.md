# DentaFlow Swing – Nhóm 19, IUH

Java 21 · Swing · JDBC · SQL Server. Project Eclipse Java thuần, không có Maven/JavaFX.

1. Import **Existing Projects into Workspace**, chọn thư mục `DentaFlowSwing` và JDK 21.
2. Tạo database bằng các file **01–07** trong `database/tao_moi` để có cả demo và danh mục nha khoa mở rộng. Nếu chỉ cần schema và danh mục nền, chạy **01–05**. [Hướng dẫn database](database/README.md)
3. Dùng `databaseName=DENTAFLOW_SWING_DB` trong `database.properties`. File cấu hình thật chứa thông tin đăng nhập và dùng cục bộ.
4. DB trống: chạy `iuh.se.nhom19.main.TaoTaiKhoanQuanLy` một lần. Các nhân viên tiếp theo tạo tại **Nhân sự & tài khoản**.
5. Chạy `iuh.se.nhom19.main.KhoiDong` bằng **Run As → Java Application**.

Bàn giao, phạm vi đã triển khai, cách test và giới hạn xác minh: [docs/BAN_GIAO_HOAN_THIEN.md](docs/BAN_GIAO_HOAN_THIEN.md).

Cấu trúc: `gui → bus → dao → connectDB → SQL`; `entity` và `utils` dùng chung. Các GUI Java nằm trực tiếp trong **một package `iuh.se.nhom19.gui`**. Không có package riêng theo Role; tài nguyên chia trong `resources`.

## Kiểm tra luồng trực tiếp trên ứng dụng

Bước 05 tạo các vị trí PK001–PK003 và bàn lễ tân P001. Bước 06 nạp demo tháng 12. Database đang dùng chuyển sang nghiệp vụ ba ca qua [migration 18](database/18_BA_CA_VA_DINH_MUC_PHAN_CONG.sql).

Không còn các main kiểm thử hoặc chế độ preview trong màn tiếp nhận. Hai main còn sử dụng:

- `iuh.se.nhom19.main.KhoiDong`: chạy ứng dụng.
- `iuh.se.nhom19.main.TaoTaiKhoanQuanLy`: chỉ dùng khi cài mới database còn trống, không cần chạy trên máy đã có NV001.

Các bước tự kiểm tra: [docs/HUONG_DAN_TEST_TREN_GIAO_DIEN.md](docs/HUONG_DAN_TEST_TREN_GIAO_DIEN.md).

Ứng dụng dùng giờ Việt Nam. Ba ca theo khung 08:00–12:00, 13:00–17:00 và 18:00–22:00, với một giờ nghỉ giữa hai ca liên tiếp. Mỗi ca cần một nha sĩ và một y tá cho từng phòng PK001–PK003 và một lễ tân cho bàn P001. Mỗi nhân viên làm tối đa hai ca mỗi ngày.

Trong **Quản lý → Phân công**, chọn ngày rồi bấm **Xếp ca tự động** để bổ sung các vị trí trống trong những ca chưa bắt đầu. Ứng dụng giữ các phân công đã có, cân đối số ca trong ngày và dùng lịch bảy ngày trước để luân phiên nhân viên. Bảng đầu lịch hiện số vị trí đã xếp của từng ca. Rê chuột trên ô còn thiếu để xem phòng và chức vụ cần bổ sung. Lễ tân chỉ thấy ca có đủ nha sĩ và y tá khi đặt lịch mới.

Nếu đang dùng database bản cũ, đóng ứng dụng và xem thứ tự nâng cấp 03/04/05 trong database/README.md. Không chạy lại file 01 trên database đã có. Quy tắc mã `BNyyMMxxxx` và cách chuyển mã cũ: [MA_BENH_NHAN_THEO_THANG.md](docs/MA_BENH_NHAN_THEO_THANG.md).

Hủy lịch hiện chuyển sang trạng thái Đã hủy và giữ lịch sử. Database đã cài cần chạy `database/06_HUY_LICH_MEM.sql` theo [hướng dẫn SSMS](database/README.md). Chi tiết các thay đổi nền tảng, phạm vi kiểm thử và bước bàn giao ở [BAO_CAO_PROMPT01.md](BAO_CAO_PROMPT01.md). Có thể xem lại lịch hủy bằng bộ lọc trạng thái trên Lịch ngày và Lịch tuần.

## Dữ liệu demo tùy chọn

Demo tháng 12 nằm ở [file 06](database/tao_moi/06_DEMO_NGHIEP_VU_20261202_20261210.sql). File xếp luân phiên nha sĩ, y tá và lễ tân qua ba ca mỗi ngày.

## Khám bệnh, QR và hóa đơn PDF

Hướng dẫn chạy lại Eclipse, kiểm tra điều hướng Nha sĩ, tiền khách đưa, QR chuyển khoản và xuất PDF nằm trong [cập nhật khám bệnh và thu ngân](docs/CAP_NHAT_KHAM_BENH_THU_NGAN.md). Thư viện PDFBox và JSVG đã được thêm vào `lib` và `.classpath`.

## Đồng bộ UI và rà soát cấu trúc

Kích thước/màu nút, form đặt lịch gọn, mã dư đã dọn và lý do giữ BoDemDAO/các utils: [docs/RA_SOAT_UI_VA_CAU_TRUC.md](docs/RA_SOAT_UI_VA_CAU_TRUC.md). Hướng dẫn đặt lịch nhiều dịch vụ và script 04: [docs/DAT_LICH_THEO_DICH_VU.md](docs/DAT_LICH_THEO_DICH_VU.md).

## Demo đặt lịch → tiếp nhận → khám → thanh toán

Xếp một nha sĩ và một y tá cùng ca, cùng phòng rồi đặt lịch trong khoảng giờ của ca đó. Khi ca bắt đầu, Lễ tân tiếp nhận, Nha sĩ hoàn tất phiếu khám có dịch vụ đã lưu, rồi Lễ tân lập hóa đơn và thu tiền trong màn Thu ngân.


## Bàn giao Prompt 02–06 (25/11/2026)

Đã bổ sung dịch vụ đăng ký/thực hiện, sơ đồ răng, kế hoạch nhiều buổi, đề xuất tái khám và khoản thu phác đồ. Đọc [FINAL_REPORT](docs/codex-tasks/FINAL_REPORT.md), [PROGRESS](docs/codex-tasks/PROGRESS.md), [mô hình cần cập nhật trong báo cáo](docs/codex-tasks/MODEL_CHANGES.md) và [checklist kiểm thử thủ công](docs/codex-tasks/MANUAL_VALIDATION.md).

Build Java21 đạt; 44 kiểm tra GUI/quy tắc và 82 kiểm tra BUS/DAO trên SQL Server bảng # tạm đạt. Không áp migration vào bảng thật; FK/concurrency/native GUI còn PENDING_DB_VALIDATION. Máy đã có DB cần xem database/README và tự chạy 06 (nếu chưa có) rồi 07–11 trong SSMS sau khi kiểm tra; không chạy lại 01 trên DB có dữ liệu.

Kiểm thử độc lập: `.\tests\ChayPrompt0206.ps1`; thêm `-SQL` để chạy BUS/DAO trên bảng # tạm. Không thêm test main vào src hay dữ liệu giả vào GUI.


## Redesign Tiếp nhận & Lịch hẹn

Trang lịch toàn chiều rộng, bộ lọc trắng, empty state và dialog hai cột cho đặt/sửa/tiếp nhận đã được triển khai bằng Swing + FlatLaf 3.7.2. Không cần migration mới cho redesign. Eclipse: F5 → Project → Clean → mở lại KhoiDong để nhận JAR/layout mới.

[Báo cáo, ảnh native, file đổi và kiểm thử](docs/ui-redesign/BAO_CAO_UI_LICH_HEN.md). Test: `./tests/ChayRedesignLichHen.ps1`; thêm `-Native` để kiểm tra cửa sổ thật hoặc `-Preview` để xem bằng fixture riêng, không kết nối SQL.
