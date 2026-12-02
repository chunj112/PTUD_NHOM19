# Báo cáo hoàn thiện phân công và tiếp nhận

## Phân công lịch làm việc

- Quản lý chỉ phân công được Lễ tân, Nha sĩ và Y tá. Form lọc Quản lý khỏi bảng, tìm kiếm và ComboBox nhân viên. BUS đọc chức vụ từ SQL Server trước khi tạo hoặc cập nhật. Lễ tân vẫn được phân ca không cần phòng.
- Bảng tuần hiển thị một dòng cho mỗi ca, với mã nhân viên, họ tên, chức vụ, ngày, ca, khung giờ và phòng. Cột co giãn theo cửa sổ. Khi bộ lọc rỗng kết quả, bảng hiện trạng thái trống. Làm mới, Hủy phân công và Lưu phân công nằm chung một hàng.
- **Ca chiều trước và sau đều là 13:30–23:00.** Giới hạn nằm trong enum `CaLam`, ca sáng là 08:00–12:00. GUI đặt mặc định và BUS xác thực từ enum. Đặt lịch, khám bệnh và lịch cá nhân đọc giờ thực tế của từng bản ghi `PhanCong`. Giờ kết thúc 17:00 trong script demo cũ là giờ của các ca mẫu đó.
- Ca chưa bắt đầu có thể sửa nếu thời gian mới còn hiệu lực và không xung đột. Ca đang diễn ra phải giữ ngày, loại ca và giờ bắt đầu. Ghi chú và giờ kết thúc có thể sửa trong giới hạn. Đổi người hoặc phòng cần ca chưa phát sinh lịch hẹn hay phiếu khám và phải qua kiểm tra trùng giờ, sức chứa phòng.
- Khi có dữ liệu liên quan, BUS bảo vệ khóa tham chiếu và thông tin gốc của ca. Giờ kết thúc mới phải bao trọn lịch hẹn còn hiệu lực và giữ được các mốc khám. Có phiếu đang khám thì ca có thể gia hạn hợp lệ, còn rút ngắn ca sẽ bị chặn. Ca đã kết thúc bị khóa sửa. Chỉ ca chưa bắt đầu và chưa có lịch hẹn hay phiếu khám được hủy. GUI hỏi xác nhận khi thay đổi thời gian, nhân viên hoặc phòng.

Truy vấn chỉ đọc trên SQL Server local ghi nhận một phân công cũ của Quản lý. Bản ghi vẫn còn trong database.

| Mã phân công | Mã nhân viên | Ngày làm | Ca | Giờ | Phòng |
|---|---|---|---|---|---|
| `PC-CS-20261111-NV001` | `NV001` | 11/11/2026 | Sáng | 08:00–12:00 | `PK01` |

## Lịch hẹn và hồ sơ

- Form đặt lịch chọn dịch vụ dự kiến từ ComboBox của danh mục. Có thể thêm nhiều dịch vụ khác nhau, bỏ từng dòng và xem tổng thời lượng. Khi đổi dịch vụ, danh sách giờ trống được tính lại. Đổi ngày hoặc nha sĩ giữ các dịch vụ đã chọn.
- `CREATE` cho nhập lịch mới. `VIEW` trình bày dữ liệu đã lưu ở chế độ chỉ đọc, khóa Tra cứu SĐT và thao tác dịch vụ. `EDIT` mở thông tin lịch có thể sửa và khóa họ tên, SĐT. BUS kiểm tra lại trạng thái lịch, danh mục, ca và giờ trống khi ghi. Dịch vụ dự kiến vẫn lưu trong `LichHenDichVu` và được chuyển sang màn hình nha sĩ.
- Mở chi tiết lịch tự tra cứu hồ sơ theo mã bệnh nhân gắn với lịch. Lịch chưa có mã dùng SĐT chính xác. BUS xác định trạng thái từ bảng `HoSoBenhAn` và GUI bỏ qua kết quả trả về của lần tra cứu đã hết hiệu lực. Lỗi truy vấn hiển thị Chưa xác minh.
- Tiếp nhận không hẹn có nút Tra cứu SĐT và phím Enter. Khi nhiều kết quả cùng SĐT, Lễ tân phải chọn đúng người. Đổi SĐT hủy kết quả tra cứu. Nút tạo phiếu bị khóa khi chưa xác minh hoặc truy vấn lỗi.
- Khi xác nhận tiếp nhận, BUS kiểm tra lại SĐT cùng mã đã chọn, dùng lại bệnh nhân và hồ sơ hiện có, tạo hồ sơ còn thiếu nếu cần. Với khách mới, BUS tạo bệnh nhân, hồ sơ và phiếu `CHO_KHAM` cùng STT trong một transaction. Lỗi ghi sẽ rollback và form giữ dữ liệu để thử lại.

## Tệp đã thay đổi

| Vị trí | Tệp |
|---|---|
| `src/iuh/se/nhom19/gui` | `PhanCongGUI.java`, `ManHinhGUI.java`, `TiepNhanLichHenGUI.java` |
| `src/iuh/se/nhom19/bus` | `PhanCongBUS.java`, `TiepNhanBUS.java`, `HoSoBenhNhanBUS.java` |
| `src/iuh/se/nhom19/dao` | `PhanCongDAO.java`, `LichHenDAO.java`, `BenhNhanDAO.java`, `HoSoBenhAnDAO.java` |
| `src/iuh/se/nhom19/entity` | `LichHen.java` |
| `tests` | `KiemThuGUIPrompt01.java`, `KiemThuRedesignLichHen.java`, `KiemThuSQLPrompt0206.java` |
| `docs` | `BAO_CAO_PHAN_CONG_TIEP_NHAN.md` |

## Kiểm thử và SQL Server

| Kiểm tra | Kết quả |
|---|---|
| Biên dịch 102 tệp Java của ứng dụng bằng JDK 21 | Thành công |
| `tests/ChayRedesignLichHen.ps1 -Native` | 71 kiểm tra đạt. Có Swing dialog thực, dữ liệu giả lập và bố cục phân công tại 1366×768, 1920×1080. |
| `tests/ChayPrompt0206.ps1 -SQL` | 44 kiểm tra hồi quy GUI và quy tắc nghiệp vụ đạt. 110 kiểm tra JDBC trên SQL Server đạt, gồm đối chiếu hash các bảng thật trước và sau khi chạy. |

Các lần chạy kiểm thử phát hiện hàng nút phân công bị cắt khi chiều cao hàng nhỏ hơn nút và nút Tra cứu lệch ô SĐT vài pixel. Bố cục đã được sửa theo kích thước ưu tiên của thành phần, rồi kiểm tra lại. Bộ kiểm thử SQL sử dụng mã bệnh nhân mẫu hợp lệ theo `CK_BenhNhan_Ma`.

Không có thay đổi schema hay migration mới cần chạy qua SSMS. Project chưa có nhật ký chỉnh sửa riêng cho `PhanCong`, nên phiên bản này sử dụng các cột và tham chiếu hiện có. `PENDING_DB_VALIDATION` gồm kiểm thử ghi với khóa ngoại thật và thao tác đồng thời từ nhiều kết nối. Bộ kiểm thử SQL tạo bảng cục bộ `#` để thực thi nghiệp vụ và rollback thật, trong khi SQL Server bỏ qua khóa ngoại trên các bảng `#`.
