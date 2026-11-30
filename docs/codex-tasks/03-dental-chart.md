# PROMPT 03 — Sơ đồ răng 2D và liên kết dịch vụ theo vị trí răng

## Bối cảnh
Tiếp tục **working tree hiện tại sau Prompt 02**. Không lấy lại code từ ZIP mốc cũ, không xóa/sửa ngược các kết quả trước. Java Swing thuần, SQL Server, 3 tầng GUI → BUS → DAO, không Maven. Đọc `PROGRESS.md` và kiểm tra build trước khi bắt đầu; dừng nếu phát hiện lỗi dữ liệu nghiêm trọng.

Các đầu mối từ bản gốc: `KhamBenhGUI`, `KhamBenhBUS`, `ChiTietPhieuKham`, `ChiTietPhieuKhamDAO`, `PhieuKham`, `HoSoBenhAn`; `ChiTietPhieuKham.ghiChu` từng dùng để ghi vị trí răng; ràng buộc `UQ_CTPK_Phieu_DichVu UNIQUE(maPhieuKham,maDV)` từng tồn tại. **Xác minh chính xác trạng thái schema sau các bước trước**.

## A. Giao diện sơ đồ răng (odontogram)
1. Thêm tab **“Sơ đồ răng”** trong màn hình khám; giữ các tab khác và các thao tác khám hiện hành. Tạo `SoDoRangPanel` tái sử dụng được, không để toàn bộ code vẽ răng chui vào `KhamBenhGUI`.
2. Phiên bản đầu hỗ trợ **32 răng vĩnh viễn theo FDI**: hàm trên 18–11, 21–28; hàm dưới 48–41, 31–38. Bố trí theo hướng nhìn nha khoa nhất quán, có ghi số răng, phân biệt hàm trên/dưới và trái/phải theo người bệnh. Có chú thích “Sơ đồ răng vĩnh viễn”; không tự áp cho bệnh nhi/răng sữa.
3. Chọn một răng hoặc nhiều răng; keyboard focus và tooltip có số FDI; click lại để bỏ chọn; hiển thị danh sách răng đang chọn. Không phụ thuộc màn hình 4K; không cắt xén trên laptop.
4. Có các tình trạng **ví dụ cho đồ án**: bình thường/không phát hiện bất thường, sâu răng, đã trám, mất răng, cần điều trị tủy, khác (ghi chú). Cho phép chỉ định bề mặt răng ở mức đơn giản (O/M/D/B/L hoặc mô tả), nhưng không bắt người dùng chọn mặt răng nếu không cần.
5. Phân biệt rõ bằng nhãn + màu: **tình trạng ghi nhận**, **dự kiến điều trị**, **đã điều trị**. Không dùng màu sắc là tín hiệu duy nhất, có legend dễ đọc; giao diện tiếng Việt, phù hợp theme hiện tại (#087E91).
6. Sơ đồ chỉ cho sửa khi phiếu khám thuộc ca được phép và nha sĩ có quyền; ở lịch sử khám chỉ được đọc. Khi lưu thành công, reload từ DB để xác nhận đúng.

## B. Mô hình dữ liệu
1. Đề xuất và triển khai migration không phá dữ liệu để lưu **tình trạng răng theo từng phiếu khám** (ví dụ bảng `TinhTrangRang`: id, `maPhieuKham`, `soRangFDI`, `matRang` nullable, `tinhTrang`, `ghiChu`, `thoiDiemGhiNhan`, nhân viên ghi nhận nếu cần). FK tới `PhieuKham`, CHECK số răng FDI cho người lớn; có index cho truy vấn theo bệnh nhân/ngày khám.
2. Bảo toàn lịch sử: dữ liệu của phiếu khám cũ không tự bị ghi đè bởi lần khám mới. Khi mở “tình trạng hiện tại” của răng, có thể tổng hợp ghi nhận mới nhất từ các phiếu khám; khi xem lịch sử phải đọc bản ghi của đúng phiếu cũ.
3. Để gắn **dịch vụ với răng**, ưu tiên bảng liên kết `ChiTietPhieuKhamRang(maCTPK, soRangFDI [, matRang])` hoặc mô hình tương đương. **Không** chèn thêm cùng `maDV` chỉ để tách nhiều răng vì unique `(maPhieuKham,maDV)` hiện tại; đừng tự xóa unique nếu chưa thiết kế cách tính phí, số lượng và tác động lên hóa đơn.
4. Chọn một dịch vụ cho nhiều răng → có thể có một dòng `ChiTietPhieuKham` kèm nhiều răng liên kết. `soLuong` theo đơn vị tính thực của dịch vụ, **không tự ép soLuong = số răng** cho tất cả dịch vụ. Giá hóa đơn xuất phát từ quy tắc dịch vụ được BUS xác nhận, không từ tổng số nút răng người dùng click.
5. Nếu dữ liệu cũ ghi số răng trong `ghiChu`, giữ lại nguyên văn; không tự suy diễn/di chuyển dữ liệu lịch sử vào bảng mới. Có thể hiển thị ghi chú cũ là “ghi chú trước khi có sơ đồ răng”.
6. Ràng buộc FK, validate số răng và chống ghi trùng phải nằm trong DB + BUS, không chỉ GUI. Transaction khi lưu dịch vụ và liên kết răng cùng lúc. Không xóa chi tiết đã tham chiếu `ChiTietHoaDon`.

## C. Luồng UX tích hợp với khám
- Trong `KhamBenhGUI`, nha sĩ mở đúng phiếu khám → chọn răng → ghi tình trạng → (nếu có) chọn dịch vụ liên quan → lưu.
- Chuyển tab không mất thay đổi chưa lưu; báo trước nếu người dùng rời tab có chỉnh sửa. Tải dữ liệu theo phiếu khám, không dùng shared global selection xuyên bệnh nhân.
- Tab **Lịch sử khám** có thể bấm “Xem sơ đồ lần khám” (read-only), hoặc hiển thị dấu răng đã xử lý; không sửa các phiếu đã hoàn tất.
- Tab **Hồ sơ bệnh án** vẫn quản lý bệnh nền/tiền sử/dị ứng, không chuyển sang lưu vào sơ đồ răng.
- Dịch vụ dự kiến từ lịch hẹn (Prompt 02) vẫn là đề xuất; sơ đồ răng không mặc định ghi nhận là đã thực hiện.

## D. Test bắt buộc
- Hiển thị đủ 32 mã răng, đúng bốn nhóm FDI; chọn một/nhiều răng; click bỏ chọn.
- Lưu tình trạng ở PK-A; mở PK-B cùng bệnh nhân, giữ được lịch sử PK-A và ghi nhận mới PK-B độc lập.
- Một dịch vụ trám áp dụng cho 2 răng: không vi phạm unique `ChiTietPhieuKham`, không tự nhân tiền sai.
- Xóa liên kết răng/dịch vụ khi phiếu còn được sửa; không xóa được chi tiết đã khóa/hóa đơn đã chốt.
- Nha sĩ có quyền, lễ tân/y tá không được thay đổi tình trạng răng chuyên môn.
- Refresh/reopen không mất dữ liệu; không crash khi bệnh nhân chưa có ghi nhận sơ đồ răng.
- Kiểm tra build và SQL migration nếu có môi trường; không khẳng định PASS khi chưa chạy.

## E. Bàn giao
- Migration riêng, đánh số tiếp nối các script hiện có; **không chạy trên DB thật**, không reset DB.
- Liệt kê file Entity/DAO/BUS/GUI, mô hình bảng mới, lý do chọn quan hệ dịch vụ–răng, ảnh/sơ đồ giao diện nếu có cách xuất sẵn.
- Ghi tình trạng vào `PROGRESS.md`. Chỉ chuyển Prompt 04 khi build pass và không có blocker về khóa ngoại, hóa đơn, dữ liệu lịch sử; DB không test được thì gắn `PENDING_DB_VALIDATION`.
- Không commit/push.
