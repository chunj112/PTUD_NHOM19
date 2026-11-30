# Mô hình bổ sung sau Prompt 02–06

Không tìm thấy file nguồn UML/ERD có thể chỉnh sửa trong working tree. Tài liệu này là phần đối chiếu để nhóm cập nhật sơ đồ và báo cáo; không khẳng định đã sửa các ảnh/sơ đồ nằm ngoài project.

## Class và bảng

| Thành phần | Vai trò / quan hệ |
|---|---|
| `ChiTietPhieuKham.daThucHien` | Phân biệt chưa xác nhận với dịch vụ thực hiện; dữ liệu cũ mặc định đã thực hiện |
| `TinhTrangRang` | Một phiếu có 0..32 ghi nhận răng vĩnh viễn, khóa `(maPhieuKham,soRangFDI)`; lưu mặt răng dạng mô tả tùy chọn |
| `ChiTietPhieuKhamRang` | Liên kết một dòng dịch vụ với nhiều răng; không nhân số lượng theo số răng được chọn |
| `KeHoachDieuTri` | Bệnh nhân 1–N kế hoạch; nha sĩ lập; phiếu khởi tạo tùy chọn và cùng bệnh nhân |
| `DotDieuTri` | Kế hoạch 1–N đợt; unique thứ tự trong kế hoạch; tối đa một phiếu thực hiện trên mỗi đợt và một đợt trên mỗi phiếu |
| `DeXuatTaiKham` | Thuộc bệnh nhân và phiếu nguồn, có thể thuộc đợt; đề xuất không giữ chỗ |
| `DeXuatTaiKhamDichVu` | Các dịch vụ/thời lượng dự kiến của đề xuất; không phải chi tiết thực hiện |
| `LichHen.maDX` | Lịch → đề xuất → đợt → kế hoạch. Không thêm liên kết ngược maLH vào đề xuất/đợt |
| `KhoanThuKeHoach` | Khoản phân bổ tài chính có ID ổn định, thuộc kế hoạch, có thể gắn đợt; không phải dịch vụ lâm sàng |
| `ChiTietHoaDonKeHoach` | Dòng snapshot khoản thu trong cùng hóa đơn, `maKhoanThu UNIQUE`; mỗi dòng SL=1 |
| `ChiTietPhieuKham.maKHDTBaoGom` | Dịch vụ đã nằm trong gói thỏa thuận; không thu giá danh mục lặp lại |
| `SoDuKeHoach` | Kết quả tính toán, không tạo bảng số dư có thể sửa tay |

Giữ nguyên `BenhNhan` 1–1 `HoSoBenhAn`, mỗi lần đến tạo phiếu mới; STT cấp khi tiếp nhận; `PhieuKham` tối đa một hóa đơn; mỗi hóa đơn thu đủ một lần. Không thêm kê đơn, không thêm chức năng gọi bệnh nhân cho y tá.

## Hai nguồn dòng hóa đơn

Chọn phương án được Prompt 06 cho phép: hai bảng chi tiết chuyên biệt cùng thuộc `HoaDon`.

- `ChiTietHoaDon`: nguồn duy nhất là `maCTPK NOT NULL UNIQUE`, giữ nguyên toàn bộ FK/unique cũ.
- `ChiTietHoaDonKeHoach`: nguồn duy nhất là `maKhoanThu NOT NULL UNIQUE`, không có maCTPK.
- `HoaDonDAO` đọc hợp nhất hai danh sách; `HoaDon.tinhTongTien()`, thu tiền, QR và PDF dùng tổng hợp nhất.
- GUI không nhập giá dòng hóa đơn; BUS đọc lại giá/số lượng dịch vụ và số tiền khoản thu trong transaction có khóa ứng dụng.
- Một khoản xuất hiện trên hóa đơn chưa trả sẽ bị giữ, không được tái dùng hoặc tính là đã thu.
- Không có dịch vụ giả; không nới nullable hoặc gỡ unique/FK của bảng cũ.

`đã thu` = tổng snapshot dòng **khoản thu phác đồ** mà hóa đơn và chứng từ đều đã thanh toán. Tiền dịch vụ ngoài gói không làm giảm số dư gói.

`còn lại` = `tongGiaTriThoaThuan - đã thu`. Chưa chốt giá hiển thị “Chưa chốt chi phí”. Tổng khoản phân bổ không vượt giá gói, kiểm tra trong BUS dưới khóa transaction. Không hỗ trợ sửa ghi đè giá đã chốt/đợt thu, điều chỉnh tài chính, trả góp trên cùng hóa đơn, hoàn tiền hoặc đặt cọc.

## Trạng thái và trách nhiệm

| Đối tượng | Chuyển trạng thái |
|---|---|
| Phiếu khám | CHO_KHAM → DANG_KHAM → DA_KHAM, chỉ nha sĩ phụ trách |
| Kế hoạch | NHAP → DANG_THUC_HIEN; đang thực hiện ↔ TAM_DUNG; đang thực hiện → HOAN_THANH hoặc DA_HUY; nháp/tạm dừng có thể hủy |
| Đợt | CHUA_LEN_LICH → DA_LEN_LICH khi đặt; hủy lịch quay lại CHUA_LEN_LICH; bắt đầu khám → DANG_THUC_HIEN; hoàn tất khám → HOAN_THANH; đợt chưa lên lịch có thể BO_QUA với lý do |
| Đề xuất | CHO_DAT_LICH → DA_DAT_LICH; hủy mềm lịch trả về CHO_DAT_LICH, giữ lịch cũ |
| Hóa đơn | CHUA_THANH_TOAN → DA_THANH_TOAN sau khi thu đủ, một lần |

Kế hoạch không tự hoàn tất khi đặt/check-in/hoàn tất một đợt. BUS chặn dừng kế hoạch khi còn đợt đang khám. Nội dung đợt đã lên lịch/thực hiện không sửa ngược. Thứ tự đợt mới có thể sắp xếp trước khi lưu; đợt đã lưu giữ thứ tự lịch sử.

## Use case cần bổ sung

| Role | Use case |
|---|---|
| Lễ tân | Tra đúng SĐT; đặt nhiều dịch vụ dự kiến; dùng đề xuất tái khám để chọn giờ; chốt giá gói một lần; phân bổ khoản thu; chọn khoản đến hạn vào hóa đơn; xác nhận thu đủ |
| Nha sĩ | Xem dịch vụ đăng ký; chủ động thêm dịch vụ vào phiếu; xác nhận thực hiện; lưu sơ đồ răng; liên kết dịch vụ–răng; lập/điều chỉnh kế hoạch; đề xuất tái khám; đánh dấu dịch vụ trong/ngoài gói; xem số dư chỉ đọc |
| Y tá | Giữ quyền xem phòng/ca và danh sách chờ; không ghi tình trạng răng, phác đồ hoặc tài chính |
| Quản lý | Giữ quản lý danh mục/nhân sự/phân công/báo cáo; không mở bệnh án hoặc thu tiền thay lễ tân |

GUI gọi BUS qua SwingWorker. BUS xác minh phiên, quyền hiện tại, bệnh nhân, trạng thái, ca và tính tiền; DAO chứa SQL/tham số. `LenhDAO` chỉ giảm lặp thao tác JDBC. Không thêm package GUI theo role, framework, Maven/Gradle hay chế độ dữ liệu giả production.
