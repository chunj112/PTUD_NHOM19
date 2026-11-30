# Bàn giao nghiệp vụ nền tảng DentaFlowSwing

Ngày đối chiếu và kiểm thử 25/11/2026. Source giữ kiến trúc Swing → BUS → DAO → JDBC/SQL Server, Java 21, package iuh.se.nhom19. Các thư viện và cấu hình Eclipse được sử dụng theo project hiện có.

## Kết quả triển khai

| Yêu cầu | Xử lý |
|---|---|
| Hủy lịch | Enum có DA_HUY. BUS kiểm tra quyền/trạng thái, DAO UPDATE thay cho xóa bản ghi. CHECK mới ở migration 06 và bộ cài 01 |
| Khóa lịch | Các câu UPDATE sửa/tiếp nhận/hủy chỉ nhận CHO_XAC_NHAN hoặc DA_XAC_NHAN. DAO đọc khóa bao gồm lịch hủy để BUS báo đúng nguyên nhân |
| Giải phóng giờ | trungGio, trungSDT, QuyTacDatLich.gioTrong và kiểm tra ca được sử dụng bỏ qua DA_HUY |
| Danh sách/thống kê | DAO mặc định đọc lịch còn hiệu lực, Dashboard dùng đường đọc này. GUI có bộ lọc Đã hủy và Tất cả trạng thái để tra lịch sử có chủ đích |
| Hủy trên GUI | Hộp xác nhận có mã/tên/ngày/giờ và nội dung chuyển Đã hủy. Nút Hủy được ẩn khi lịch không còn chờ tiếp nhận |
| Reset | Giữ hàm xoaFormLich đang dùng. Bổ sung khóa ô nhập lúc ghi, khôi phục trạng thái khi lỗi và hủy hiệu lực phản hồi tra hồ sơ cũ |
| Tra hồ sơ | Nhãn và tiêu chí chỉ theo SĐT đủ 10 số bắt đầu 0. Mở trang/rỗng trả bảng trống. Sửa ô tìm xóa kết quả cũ ngay. GUI/BUS cùng kiểm tra trước truy vấn chính xác |
| Xóa DV001 | Kiểm tra source cho thấy BUS/DAO đã cho xóa dòng DV001 và không tự thêm lại khi đọc phiếu. Đã giữ luồng này, thêm tooltip nêu điều kiện và chặn thao tác GUI khi đang xử lý |
| Hóa đơn | Các kiểm tra hiện có về phiếu đang khám/chưa có HĐ, một HĐ/phiếu và thu đủ một lần đã được kiểm thử lại |

Ba dữ liệu khác nhau vẫn được lưu riêng. LichHenDichVu chứa dự kiến, ChiTietPhieuKham chứa dịch vụ thực tế được Nha sĩ ghi nhận, ChiTietHoaDon chụp tên/số lượng/giá dùng tính tiền. Xóa dòng DV001 ở phiếu chỉ tác động chi tiết phiếu được chọn.

## Nguyên nhân và cách khắc phục

- DAO cũ dùng DELETE để hủy, CHECK/enum chỉ có ba trạng thái. Đã thêm trạng thái và cập nhật xuyên suốt truy vấn, BUS, GUI và migration.
- Các điều kiện cũ chỉ phân biệt DA_DEN với phần còn lại. Khi bổ sung DA_HUY, cách kiểm tra đó có thể cho sửa/tiếp nhận lịch hủy hoặc tô màu như lịch chờ. Enum có conChoTiepNhan để dùng thống nhất, SQL dùng danh sách trạng thái được phép.
- Tra hồ sơ cũ sử dụng LIKE theo mã/tên/SĐT. Luồng Lễ tân hiện gọi timTheoSDT bằng PreparedStatement sau kiểm tra định dạng. Phương thức tìm nhiều trường cũ được giữ để bảo toàn API, có chặn chuỗi rỗng.
- Kết quả tìm/tra hồ sơ chạy bất đồng bộ có thể về sau khi người dùng xóa ô tìm hoặc reset. GUI gắn số phiên truy vấn để bỏ phản hồi cũ. Dữ liệu nhập được khóa trong lúc ghi và khôi phục theo trạng thái trước thao tác khi lỗi.
- DV001 có xử lý riêng về số lượng 1 và ô sửa, nhưng nhánh xóa thực tế đã tồn tại. Đã kiểm thử từ BUS đến SQL, giữ kiểm tra khóa phiếu/hóa đơn hiện có.

## File Java đã chỉnh

Đường dẫn dưới src/iuh/se/nhom19.

| File | Thay đổi chính |
|---|---|
| entity/enums/TrangThaiLichHen.java | DA_HUY và conChoTiepNhan |
| dao/LichHenDAO.java | Đọc hoạt động/lịch sử, kiểm tra trùng, cập nhật/hủy/tiếp nhận có điều kiện |
| bus/TiepNhanBUS.java | Quyền, trạng thái và kiểm tra schema hủy mềm |
| dao/GiaoDichDAO.java | Thông báo cần chạy migration 06 nếu CHECK hiện tại chưa hỗ trợ |
| utils/QuyTacDatLich.java | Giờ trống bỏ lịch hủy |
| dao/PhanCongDAO.java | Lịch hủy giải phóng điều kiện đang dùng ca |
| gui/TiepNhanLichHenGUI.java | Màu/filter/trạng thái nút, thông báo xác nhận, khóa/reset form |
| bus/HoSoBenhNhanBUS.java | Tra chính xác SĐT, kiểm tra Role và định dạng |
| dao/BenhNhanDAO.java | Bảo vệ tham số tra SĐT và chuỗi tìm rỗng |
| gui/HoSoBenhNhanGUI.java | Chỉ tra SĐT, xóa kết quả ngay và bỏ phản hồi chậm |
| gui/KhamBenhGUI.java | Tooltip quyền xóa và chặn sự kiện xóa lúc đang xử lý |

SQL mới là `database/06_HUY_LICH_MEM.sql`. File 01 được đồng bộ cho cài mới. Script demo tùy chọn được điều chỉnh để các kiểm tra trùng giờ cũng bỏ qua lịch đã hủy. Đợt này giữ toàn bộ mã định danh và quan hệ trong database hiện tại.

## Kiểm thử đã chạy

- Biên dịch 78 file Java bằng JDK 21 thành công.
- Kiểm tra cú pháp T-SQL cho file 01, 06 và script demo thành công.
- 45 kiểm tra SQL đạt qua các hàm BUS/DAO thực tế và các bảng # cục bộ trên SQL Server. Bao gồm migration chạy lặp, tạo/sửa/hủy, chặn thao tác trên lịch hủy/đã tiếp nhận, đặt lại giờ, tra hồ sơ và quyền cập nhật hành chính, phiếu/STT, DV001/dịch vụ thường, tổng tiền, lập HĐ và thanh toán.
- Có kiểm tra lỗi SQL chủ động khi tạo phiếu, rollback bệnh nhân và STT. Nhánh nhận tiền thiếu và thanh toán hai lần bị chặn.
- 18 kiểm tra Swing đạt với BUS giả lập. Bao gồm tìm rỗng/sai/đúng SĐT, phản hồi chậm, reset form, nhấn Lưu hai lần, giữ dữ liệu khi SQLException, bộ lọc lịch ngày/tuần và ẩn Hủy trên lịch hủy.
- Đối chiếu hash từng dòng trong các bảng nghiệp vụ thật trước/sau bài SQL thành công. Các dữ liệu thử chỉ tồn tại trong bảng # của kết nối kiểm thử.

Source kiểm thử và cách chạy ở `tests/README.md`, kết quả chạy local ở `build-kiem-tra/prompt01/sql-test.log` và `gui-test.log`. Các lớp test ở thư mục tests, tách khỏi src của ứng dụng.

## Giới hạn xác minh và bước còn lại trên máy sử dụng

Migration 06 chưa được áp dụng lên bảng LichHen thật. CHECK đang dùng vẫn gồm ba trạng thái cũ. Trước khi thao tác Hủy lịch bằng ứng dụng, người quản trị chạy migration theo `database/README.md`. Nếu chưa nâng cấp, BUS trả thông báo đường dẫn script và form giữ dữ liệu.

SQL Server bỏ qua FK trên bảng tạm. Vì vậy 45 kiểm tra SQL xác minh luồng BUS/DAO, PK/UNIQUE/CHECK và tính toán trong môi trường dữ liệu tạm. Cần xác minh bổ sung trên database đã chạy migration, với tài khoản/ca phù hợp, trước khi tuyên bố đã kiểm thử đầy đủ dữ liệu vận hành.

Chưa thao tác trực tiếp hộp xác nhận native hoặc toàn bộ lượt tiếp nhận bằng chuột trên Swing trong đợt này. Reset tiếp nhận được kiểm tra qua hàm dùng chung và phản hồi hồ sơ về chậm. Chưa thử ngắt kết nối mạng thật giữa transaction hoặc kiểm thử tải đồng thời nhiều máy.

### Kiểm tra tay sau nâng cấp

1. Lễ tân đặt lịch mới, ghi lại mã, kiểm tra form sạch và giữ ngày đang xem.
2. Hủy lịch đó, chọn bộ lọc Đã hủy để xem lại. Thử cùng giờ/SĐT cho lịch mới, kiểm tra ca còn hợp lệ.
3. Tiếp nhận lịch mới một lần, kiểm tra mã phiếu/STT và form sạch. Lịch đã tiếp nhận chỉ xem.
4. Tìm SĐT ở Hồ sơ bệnh nhân, xóa ô tìm và kiểm tra bảng/form trống. Nhập tên hoặc mã để kiểm tra bị chặn.
5. Nha sĩ bắt đầu khám trong ca, thêm DV001 rồi xóa. Rời/mở lại phiếu để kiểm tra dòng đã xóa không xuất hiện lại. LichHenDichVu và danh mục DV001 còn nguyên.
6. Thêm dịch vụ thực tế, hoàn tất, Lễ tân lập HĐ và thanh toán. Xác minh tổng tiền và quyền sửa dịch vụ sau hoàn tất/lập HĐ.

Phạm vi kiểm tra hồi quy tập trung đặt lịch, tiếp nhận, khám và thu ngân. Luồng Y tá xem theo phòng/ca có kiểm tra quyền qua BUS/DAO. Các module báo cáo được rà nguồn truy vấn lịch và dùng bộ lọc hoạt động mặc định; các chức năng ngoài các tình huống trên chưa chạy lại toàn bộ qua GUI.
