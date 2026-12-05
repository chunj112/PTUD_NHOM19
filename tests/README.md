# Kiểm thử Prompt 01

Yêu cầu Java 21 và các JAR đang có trong lib. Chạy PowerShell ở gốc project.

```powershell
.\tests\ChayPrompt01.ps1
```

Thêm `-SQL` để chạy các BUS/DAO với SQL Server local theo database.properties.

```powershell
.\tests\ChayPrompt01.ps1 -SQL
```

Có thể chỉ định JDK khác bằng `-Jdk 'D:/Apps/JDK_21'`. Script biên dịch vào build-kiem-tra, thư mục đã được Git bỏ qua. Source ứng dụng vẫn ở src, các lớp kiểm thử nằm riêng trong tests.

- KiemThuGUIPrompt01 dùng BUS giả lập, kiểm tra SwingWorker và sự kiện nhập/chọn/Lưu. Có kiểm tra phản hồi chậm sau khi xóa tìm kiếm hoặc reset. Phần reset tiếp nhận kiểm tra trực tiếp hàm dùng chung, hộp xác nhận native cần kiểm tra tay trên ứng dụng.
- KiemThuSQLPrompt01 mở một kết nối SQL thật và tạo các bảng # cục bộ. Driver kiểm thử chuyển tên bảng trong SQL của BUS/DAO sang bảng #, metadata được đọc ở tempdb. Commit và rollback vẫn thực hiện thật. Các bảng # và dữ liệu thử tự hết khi kết nối đóng.
- Bài SQL dùng cấu trúc từ file 01 và chạy migration 06 hai lần trên bảng #. Trước/sau bài có đối chiếu hash dữ liệu ở các bảng nghiệp vụ thật. Script nâng cấp 06 dành cho database đang sử dụng vẫn do người quản trị chạy riêng trong SSMS.
- SQL Server bỏ qua FK ở bảng tạm. Kết quả bài SQL xác minh BUS, truy vấn, PK/UNIQUE/CHECK và tính toán trên dữ liệu thử. Cần kiểm tra bổ sung FK và thao tác qua GUI trên database đã nâng cấp theo hướng dẫn trong BAO_CAO_PROMPT01.md.

Kết quả ngày 25/11/2026 có 18 kiểm tra Swing và 45 kiểm tra SQL đạt. Các lỗi giữa chừng được kiểm tra bằng lỗi SQL chủ động trên bảng tạm và SQLException giả lập ở GUI. Chưa thử ngắt mạng giữa giao dịch trên database đang dùng.


## Prompt 02–06

Chạy `./tests/ChayPrompt0206.ps1` (44 assertion/nhóm GUI/validator). Thêm `-SQL` để chạy KiemThuSQLPrompt0206: 82 assertion trên bảng # cục bộ, sử dụng BUS/DAO thật; migration 07–11 được đổi đích sang bảng tạm và thử hai lần. Driver ánh xạ chỉ đăng ký trong process test, không nằm trong src.

SQL Server bỏ qua FK bảng tạm. Các test này không chứng minh FK bảng thường, hai kết nối đồng thời hay ngắt mạng thật. Bảng thật chỉ đọc hash trước/sau để xác nhận không đổi. Không chạy migration lên bảng thật. Log ở build-kiem-tra/prompt0206/*.log; dùng JDK21 và có thể đổi -Jdk.


## Redesign lịch hẹn

`./tests/ChayRedesignLichHen.ps1`: 27 assertion UI/FlatLaf/layout và luồng GUI qua BUS fixture. `-Native`: tổng 32 assertion, thêm mở/đóng dialog thật, bounds màn hình và footer; cần Windows desktop. `-Preview`: chỉ cửa sổ fixture để kiểm tra thủ công, không SQL.

Ảnh và log ở build-kiem-tra/redesign. Kiểm tra màu thực trong FlatButtonUI khi hover/pressed/focus/disabled và sau updateComponentTreeUI; không chỉ kiểm tra thuộc tính foreground. Các fixture nằm ngoài src, không thay dữ liệu SQL trong GUI production.


## Package bộ kiểm thử hiện hành

- Lịch hẹn, tiếp nhận và phân công dùng script `ChayRedesignLichHen.ps1`. Main là `iuh.se.nhom19.gui.letan.lichhen.KiemThuRedesignLichHen`.
- Khám, phác đồ và thu ngân dùng `iuh.se.nhom19.gui.nhasi.khambenh.KiemThuGiaoDienLamSang`.
- Đơn thuốc và X-quang dùng `iuh.se.nhom19.gui.nhasi.donthuoc.KiemThuDonThuocXQuang`.
- Điều hướng bốn vai trò, Help và About dùng `iuh.se.nhom19.gui.common.navigation.KiemThuSidebar`.
- Quy tắc tài chính dùng `iuh.se.nhom19.bus.thanhtoan.KiemThuThanhToanPhacDo`.

Biên dịch cả `src` và `tests` khi chạy các main kiểm thử trực tiếp. Classpath chạy gồm thư mục kết quả biên dịch, `lib/*` và `resources`. Các bộ Swing trên chấp nhận `--native` để mở cửa sổ thử. Bộ Prompt 01–06 tiếp tục sử dụng các script PowerShell hiện có.
