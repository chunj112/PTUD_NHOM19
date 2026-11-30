# Redesign Tiếp nhận & Lịch hẹn

Ngày thực hiện: 25/11/2026. Java Swing/JDK21, không thay đổi BUS, DAO, entity hoặc database.

## Giao diện đã triển khai

- Trang lịch chiếm toàn vùng nội dung, bỏ splitter/form dài cố định bên phải. Tiêu đề, nhóm hành động, chế độ ngày/tuần, bộ lọc, bảng và vùng chi tiết được tách rõ.
- Một bộ lọc dùng chung cho hai chế độ: SĐT, ngày, nha sĩ, trạng thái. Card trắng, viền xám `#E2E8F0`, padding 16, trường cao 40px, nhãn phía trên. Giữ cơ chế lọc SĐT bằng Enter; thêm tooltip và Xóa bộ lọc. Mặc định trạng thái vẫn Chờ tiếp nhận.
- Bảng nền trắng, header xám nhẹ, chỉ kẻ ngang mảnh, trạng thái tiếng Việt có màu; hover/selection nhẹ, tooltip để đọc nội dung dài. Bộ lọc trống vẫn xem lịch của ngày, không tự truy vấn toàn bộ hồ sơ bệnh nhân.
- Empty state có icon lịch, tiêu đề, mô tả, hướng dẫn và nút Đặt lịch mới. Tự đổi giữa bảng và empty state theo dữ liệu/bộ lọc, cả lịch ngày và tuần.
- Chọn lịch hiện thông tin tóm tắt và các nút Xem chi tiết/Sửa lịch/Hủy lịch/Tiếp nhận; khóa các thao tác không hợp lệ theo quyền/trạng thái đã có.
- Đặt/sửa lịch trong JDialog rộng hai cột: bên trái SĐT, bệnh nhân, tìm/chọn nhiều dịch vụ, danh sách đã chọn; bên phải ngày, ca/nha sĩ, giờ, phòng, lý do. Tổng thời lượng và nút thao tác nằm ở chân dialog cố định. Khi màn hình thấp chỉ cuộn nội dung form.
- Tiếp nhận có hẹn/không hẹn dùng dialog hai cột cùng phong cách, giữ trạng thái có/chưa có hồ sơ; không hẹn vẫn chọn ca/nha sĩ/phòng. Không tạo bệnh án ở bước chỉ đặt lịch.
- Đề xuất tái khám vẫn mở bằng nút trên đầu trang, dùng dữ liệu/luồng đã triển khai. Chọn đề xuất đóng cửa sổ đề xuất rồi mở form lịch đã điền, người dùng vẫn xác nhận giờ.
- Thành công đóng/reset form, giữ ngày/bộ lọc trang và refresh danh sách; lỗi giữ input, khôi phục thao tác; không lưu trùng khi bấm hai lần. Dialog đang ghi không được đóng.

## FlatLaf và trạng thái nút

Working tree trước redesign chưa có JAR FlatLaf và chưa khởi tạo FlatLaf; nút dùng BasicButtonUI, ComboBox mang màu mặc định. Đã bổ sung FlatLaf 3.7.2 và gọi `FlatLightLaf.setup()` trước khi tạo component qua `GiaoDienChung.caiDat()`.

Màu chính `#087E91`, hover `#066676`, pressed `#054F5B`, cả ba chữ trắng. Focus giữ chữ trắng. Disabled dùng nền xám `#E2E8F0`, chữ `#64748B`. Secondary trắng/chữ tối; destructive chữ/viền `#C43838`. Nút thêm/bỏ dịch vụ bị khóa khi chưa chọn dữ liệu.

Style được khai báo cho từng trạng thái FlatLaf và áp lại khi thay UI/enable, không chỉ gọi setForeground. Giữ FlatButtonBorder để các style arc/focus có hiệu lực; không thay bằng BasicButtonUI hoặc border không hỗ trợ. Đã kiểm tra màu UI thực và style sau updateComponentTreeUI.

Tài liệu kỹ thuật: [FlatLaf](https://www.formdev.com/flatlaf/), [Button states](https://www.formdev.com/flatlaf/components/button/), [ComboBox](https://www.formdev.com/flatlaf/components/combobox/).

JAR tải từ Maven Central, SHA256 đã đối chiếu với máy chủ:

`917AFF3963C88D797D0FD9B9CCBD70F7681C101DF9D11C59E2BC7A3A6C0FABF4`

Giấy phép Apache 2.0 giữ trong JAR. Không thêm Maven/Gradle hoặc trình cài đặt.

## File thay đổi

| File | Nội dung |
|---|---|
|src/iuh/se/nhom19/gui/TiepNhanLichHenGUI.java|Bố cục, shared filter, bảng/empty state, dialog đặt/sửa/tiếp nhận, footer, snapshot ca/giờ riêng của GUI|
|src/iuh/se/nhom19/gui/PhongCachLichHen.java (mới)|Card, ô nhập 40px, style ComboBox, header bảng, icon lịch, empty state dùng chung|
|src/iuh/se/nhom19/gui/GiaoDienChung.java|Khởi tạo FlatLaf, token màu, nút theo từng trạng thái và cập nhật L&F|
|.classpath|Thêm flatlaf-3.7.2.jar cho Eclipse|
|lib/flatlaf-3.7.2.jar và lib/README.md|Thư viện đã kiểm tra checksum và nguồn|
|tests/KiemThuRedesignLichHen.java|Fixture/test GUI nằm ngoài src; không kết nối SQL|
|tests/ChayRedesignLichHen.ps1|Build/test headless, native hoặc preview|
|README.md, tests/README.md, docs/codex-tasks/PROGRESS.md|Hướng dẫn chạy lại và bằng chứng kiểm thử|

Không sửa file SQL; không thêm migration. Giữ toàn bộ validation giờ, transaction, hủy mềm DA_HUY, chuyển dịch vụ dự kiến và luồng tiếp nhận tại BUS/DAO. Không xóa dữ liệu thật, commit hoặc push.

## Kiểm thử thực tế

| Kiểm tra | Kết quả |
|---|---|
|Build Java21/UTF-8 toàn bộ 102 source + tests|PASS|
|Test UI mới headless|27 PASS|
|Bộ UI mới chạy native, gồm 27 kiểm tra trên + 5 kiểm tra dialog thật|32 PASS, không cộng hai lượt thành 59|
|Hồi quy GUI/quy tắc Prompt01–06|44 PASS|
|Hồi quy BUS/DAO trên SQL Server với bảng # tạm|82 PASS; hash bảng thật trước/sau khớp|
|Bố cục lịch ngày/tuần/empty state tại vùng nội dung tương ứng 1366×768 và 1920×1080|Đã render và xem ảnh|
|Windows Swing desktop tại màn hình thực tế|Đã mở và quan sát trang lịch/dialog qua Computer Use; xác nhận footer hiện và cửa sổ không tràn màn hình|

Test UI dùng BUS fixture nằm trong `tests`, chỉ dữ liệu “Khách kiểm thử”, không ghi lịch/tiếp nhận thật. Test SQL vẫn là bảng # cục bộ, không áp migration lên bảng thật; SQL Server bỏ qua FK trên bảng tạm nên kết quả không xác minh FK thật.

Các lỗi phát hiện và đã sửa/chạy lại: constructor test seam bị shadow biến BUS; style nút chưa áp lúc khởi tạo; border cũ gây UnknownStyleException cho arc; danh sách fixture immutable cần GUI giữ bản sao; điều kiện isDisplayable trước setVisible khiến dialog không mở; căn giữa theo page có thể làm dialog tràn xuống dưới. Lượt cuối không còn lỗi build/test hoặc UnknownStyleException.

Giới hạn: chưa thực hiện thao tác đặt/tiếp nhận mới vào database thật; chưa kiểm thử trực tiếp trên màn hình vật lý 1920×1080 hoặc DPI 150%. Kích thước 1920 được kiểm chứng qua layout/render, cửa sổ native được kiểm tra ở màn hình hiện có. Tích hợp đề xuất tái khám giữ BUS/DAO cũ và kiểm thử SQL tạm; chưa demo việc đặt lại từ một đề xuất thật trên database của người dùng trong lượt redesign.

## Ảnh bàn giao

Ảnh native là cửa sổ Swing thật với dữ liệu fixture, không phải ảnh Figma/HTML và không chứa bệnh nhân thật. Sidebar trong harness chỉ dùng để mô phỏng chiều rộng shell, không thay navbar production.

- [Trang lịch native](images/lich-hen-native.png)
- [Dialog đặt lịch native](images/dat-lich-dialog-native.png)
- [Empty state – render 1366](images/lich-trong-1366.png)
- [Lịch tuần – render 1366](images/lich-tuan-1366.png)
- [Lịch ngày – render 1920](images/lich-ngay-1920.png)
- [Tiếp nhận đã có hồ sơ – render form](images/form-tiep-nhan-co-ho-so.png)
- [Tiếp nhận chưa có hồ sơ – render form](images/form-tiep-nhan-moi.png)

## Chạy lại

Eclipse: **F5 → Project → Clean → chạy KhoiDong**. Cửa sổ ứng dụng đang chạy từ bản cũ cần mở lại để nhận L&F/JAR/layout mới; tôi không đóng cửa sổ DentaFlow thật của người dùng.

```powershell
.\tests\ChayRedesignLichHen.ps1
.\tests\ChayRedesignLichHen.ps1 -Native
.\tests\ChayRedesignLichHen.ps1 -Preview
.\tests\ChayPrompt0206.ps1 -SQL
```

Native/Preview cần Windows desktop, không chạy bằng java.awt.headless=true. Log trong `build-kiem-tra/redesign`, ảnh render cũng ở đó. Không có fixture hoặc chế độ preview trong GUI production.

## Hoàn thiện sau khi nối lại tác vụ

Đã gọi `git status` và `git diff` tại workspace và root project. Cả hai đều thiếu metadata Git. Danh sách file của lượt trước được đối chiếu với báo cáo, các file hiện có và ZIP tham chiếu chỉ đọc. ZIP chứa các bản cũ của `TiepNhanLichHenGUI.java`, `GiaoDienChung.java` và `.classpath`, nhưng không đủ để xác minh con số tám file trên giao diện Codex.

| Lượt | File và vai trò |
|---|---|
| Trước | `TiepNhanLichHenGUI.java`, `PhongCachLichHen.java`, `GiaoDienChung.java`, `.classpath`, `lib/flatlaf-3.7.2.jar`, `KiemThuRedesignLichHen.java`, `ChayRedesignLichHen.ps1`, các README, báo cáo và ảnh. Hai script Python trong `build-kiem-tra` ghi thẳng vào source hoặc classpath. |
| Tiếp tục | `TiepNhanLichHenGUI.java`, `GiaoDienChung.java`, `BoChonNgay.java`, `KiemThuRedesignLichHen.java`, bản báo cáo này và ảnh kết xuất. |

- Gom các nút thao tác vào hàng Lịch ngày/Lịch tuần để tăng chiều cao bảng. Giữ nhóm lọc nền trắng, ô nhập 40 px và trạng thái trống.
- Giữ trạng thái của nút Lịch tuần/Lịch ngày sau cập nhật Look and Feel. Bỏ lựa chọn cũ và khóa thao tác chi tiết khi đổi trang hoặc lọc lại bảng. Hủy lịch chỉ xuất hiện khi có lịch hợp lệ được chọn.
- Làm mới khi sửa khôi phục đúng lịch gốc, giữ chế độ cập nhật và ưu tiên khung giờ gốc còn hợp lệ. Form giữ tên nhập tay, còn tên điền từ hồ sơ trước được xóa nếu đổi số điện thoại.
- Khóa nút xác nhận đặt lịch khi chưa có thông tin liên hệ, dịch vụ hoặc khung giờ hợp lệ. Sau lỗi tiếp nhận, phục hồi khả năng chọn ngày sinh cho khách mới.
- Ảnh native ban đầu cho thấy đáy nút bên phải bị cắt do chân form áp giới hạn chiều cao cũ. Chân form dùng kích thước theo nút 40 px, nút vẫn nằm ngoài vùng cuộn. Thêm bài test kiểm tra toàn bộ vùng nhìn thấy của nút.
- Test hủy lịch từng đọc bảng ở giữa lần cập nhật bất đồng bộ. Test giờ chờ Swing hoàn tất trên EDT và xác nhận dữ liệu đã tải lại trước khi kiểm tra.

| Lượt xác minh cuối | Kết quả |
|---|---|
| Java 21 và UTF-8, 102 file source | PASS |
| `ChayRedesignLichHen.ps1 -Native` | 44 PASS, gồm 37 kiểm tra kiểm thử giao diện với dữ liệu giả và 7 kiểm tra cửa sổ native |
| `ChayPrompt0206.ps1 -SQL` | 44 hồi quy GUI/quy tắc và 82 SQL bảng tạm PASS. Hash bảng thật trước/sau khớp. |
| Ảnh giao diện | Đã xem kết xuất từ cửa sổ Swing mở trên Windows ở bố cục 1366×768. Trang lịch còn được kết xuất ở 1920×1080. |

Chưa xác minh trực tiếp trên database đang sử dụng, màn hình vật lý 1920×1080, DPI 150% hoặc phân quyền thao tác trực tiếp từ tài khoản lễ tân thật. SQL trên bảng tạm vẫn có giới hạn về FK và chạy đồng thời. Luồng đề xuất tái khám được kiểm tra ở BUS trong bộ hồi quy SQL.

Ảnh cuối dùng dữ liệu kiểm thử của cửa sổ Swing. [Trang lịch](images/lich-hen-desktop.png) · [Dialog đặt lịch](images/dat-lich-dialog-desktop.png)

Có thể loại `build-kiem-tra/redesign-theme.py`, `build-kiem-tra/redesign-booking.py`, log, class và ảnh sinh lại trong `build-kiem-tra/`, cùng `bin/` khỏi nội dung commit. `.gitignore` đã bỏ qua hai thư mục này. Hai script Python chỉ dùng để tạo bản sửa ban đầu và không cần chạy lại. Giữ JAR FlatLaf, `.classpath`, source và bộ test có thể chạy lại. Các file hỗ trợ vẫn ở nguyên vị trí trong workspace.
