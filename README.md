# DentaFlow Swing – Nhóm 19, IUH

Java 21 · Swing · JDBC · SQL Server. Project Eclipse Java thuần, không có Maven/JavaFX.

1. Import **Existing Projects into Workspace**, chọn thư mục `DentaFlowSwing` và JDK 21.
2. Cài mới: đọc `database/README.md`, chạy 01 rồi 02. Máy đã có database bản trước: xem nâng cấp **03** (schema cũ), **04** (đặt lịch theo dịch vụ) và **05** (mã bệnh nhân theo tháng), không chạy lại 01.
3. Copy `database.properties.example` thành `database.properties`, điền SQL login local. Không đưa file cấu hình thật lên Git.
4. DB trống: chạy `iuh.se.nhom19.main.TaoTaiKhoanQuanLy` một lần. Các nhân viên tiếp theo tạo tại **Nhân sự & tài khoản**.
5. Chạy `iuh.se.nhom19.main.KhoiDong` bằng **Run As → Java Application**.

Bàn giao, phạm vi đã triển khai, cách test và giới hạn xác minh: [docs/BAN_GIAO_HOAN_THIEN.md](docs/BAN_GIAO_HOAN_THIEN.md).

Cấu trúc: `gui → bus → dao → connectDB → SQL`; `entity` và `utils` dùng chung. Các GUI Java nằm trực tiếp trong **một package `iuh.se.nhom19.gui`**. Không có package riêng theo Role; tài nguyên chia trong `resources`.

## Kiểm tra luồng trực tiếp trên ứng dụng

Bộ cài 01/02 không tạo lịch/phiếu/nhân viên mẫu. Giữ tài khoản và dữ liệu đang sử dụng; nhân viên, phân công, lịch và phiếu mới tạo qua giao diện. Hai phòng PK01/PK02 và năm dịch vụ nền có trong 02.

Không còn các main kiểm thử hoặc chế độ preview trong màn tiếp nhận. Hai main còn sử dụng:

- `iuh.se.nhom19.main.KhoiDong`: chạy ứng dụng.
- `iuh.se.nhom19.main.TaoTaiKhoanQuanLy`: chỉ dùng khi cài mới database còn trống, không cần chạy trên máy đã có NV001.

Các bước tự kiểm tra: [docs/HUONG_DAN_TEST_TREN_GIAO_DIEN.md](docs/HUONG_DAN_TEST_TREN_GIAO_DIEN.md).

Ứng dụng dùng giờ hệ thống theo múi giờ Việt Nam. Khung phân công là 08:00–12:00 cho ca sáng và 13:30–23:00 cho ca chiều. Khi tạo ca hôm nay, chọn giờ bắt đầu sau giờ hiện tại.

Nếu đang dùng database bản cũ, đóng ứng dụng và xem thứ tự nâng cấp 03/04/05 trong database/README.md. Không chạy lại file 01 trên database đã có. Quy tắc mã `BNyyMMxxxx` và cách chuyển mã cũ: [MA_BENH_NHAN_THEO_THANG.md](docs/MA_BENH_NHAN_THEO_THANG.md).

Hủy lịch hiện chuyển sang trạng thái Đã hủy và giữ lịch sử. Database đã cài cần chạy `database/06_HUY_LICH_MEM.sql` theo [hướng dẫn SSMS](database/README.md). Chi tiết các thay đổi nền tảng, phạm vi kiểm thử và bước bàn giao ở [BAO_CAO_PROMPT01.md](BAO_CAO_PROMPT01.md). Có thể xem lại lịch hủy bằng bộ lọc trạng thái trên Lịch ngày và Lịch tuần.

## Dữ liệu demo tùy chọn

Script minh họa cũ ở `database/demo`, không phải bước cài đặt và không tự chạy khi mở ứng dụng. Bộ demo đã được dọn theo yêu cầu; tài liệu demo cũ chỉ là kịch bản tham khảo, không bảo đảm các tài khoản/lịch còn tồn tại. Không nạp lại nếu muốn tự kiểm tra từ dữ liệu nhập qua giao diện.

## Khám bệnh, QR và hóa đơn PDF

Hướng dẫn chạy lại Eclipse, kiểm tra điều hướng Nha sĩ, tiền khách đưa, QR chuyển khoản và xuất PDF nằm trong [cập nhật khám bệnh và thu ngân](docs/CAP_NHAT_KHAM_BENH_THU_NGAN.md). Thư viện PDFBox và JSVG đã được thêm vào `lib` và `.classpath`.

## Đồng bộ UI và rà soát cấu trúc

Kích thước/màu nút, form đặt lịch gọn, mã dư đã dọn và lý do giữ BoDemDAO/các utils: [docs/RA_SOAT_UI_VA_CAU_TRUC.md](docs/RA_SOAT_UI_VA_CAU_TRUC.md). Hướng dẫn đặt lịch nhiều dịch vụ và script 04: [docs/DAT_LICH_THEO_DICH_VU.md](docs/DAT_LICH_THEO_DICH_VU.md).

## Demo đặt lịch → tiếp nhận → khám → thanh toán

Chuẩn bị một ca Nha sĩ và đặt lịch trong khoảng giờ của ca đó. Khi ca bắt đầu, Lễ tân tiếp nhận, Nha sĩ hoàn tất phiếu khám có dịch vụ đã lưu, rồi Lễ tân lập hóa đơn và thu tiền trong màn Thu ngân.


## Bàn giao Prompt 02–06 (25/11/2026)

Đã bổ sung dịch vụ đăng ký/thực hiện, sơ đồ răng, kế hoạch nhiều buổi, đề xuất tái khám và khoản thu phác đồ. Đọc [FINAL_REPORT](docs/codex-tasks/FINAL_REPORT.md), [PROGRESS](docs/codex-tasks/PROGRESS.md), [mô hình cần cập nhật trong báo cáo](docs/codex-tasks/MODEL_CHANGES.md) và [checklist kiểm thử thủ công](docs/codex-tasks/MANUAL_VALIDATION.md).

Build Java21 đạt; 44 kiểm tra GUI/quy tắc và 82 kiểm tra BUS/DAO trên SQL Server bảng # tạm đạt. Không áp migration vào bảng thật; FK/concurrency/native GUI còn PENDING_DB_VALIDATION. Máy đã có DB cần xem database/README và tự chạy 06 (nếu chưa có) rồi 07–11 trong SSMS sau khi kiểm tra; không chạy lại 01 trên DB có dữ liệu.

Kiểm thử độc lập: `.\tests\ChayPrompt0206.ps1`; thêm `-SQL` để chạy BUS/DAO trên bảng # tạm. Không thêm test main vào src hay dữ liệu giả vào GUI.


## Redesign Tiếp nhận & Lịch hẹn

Trang lịch toàn chiều rộng, bộ lọc trắng, empty state và dialog hai cột cho đặt/sửa/tiếp nhận đã được triển khai bằng Swing + FlatLaf 3.7.2. Không cần migration mới cho redesign. Eclipse: F5 → Project → Clean → mở lại KhoiDong để nhận JAR/layout mới.

[Báo cáo, ảnh native, file đổi và kiểm thử](docs/ui-redesign/BAO_CAO_UI_LICH_HEN.md). Test: `./tests/ChayRedesignLichHen.ps1`; thêm `-Native` để kiểm tra cửa sổ thật hoặc `-Preview` để xem bằng fixture riêng, không kết nối SQL.
