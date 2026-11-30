# Báo cáo bàn giao Prompt 02–06

Ngày: 25/11/2026, múi giờ Việt Nam. Project: `D:/HK5/PTUD/Code/DentaFlowSwing`.

Đã triển khai tuần tự 02 → 03 → 04 → 05 → 06 trên working tree sau Prompt 01. Đã build và ghi checkpoint sau mỗi giai đoạn; sửa lỗi phát hiện trước khi chuyển tiếp. Không dùng agent/giai đoạn song song, không khôi phục ZIP, không thay Swing/JDK/JDBC hoặc thêm Maven/Gradle.

**Trạng thái bàn giao: IMPLEMENTED_PENDING_DB.** Code/schema đã chuẩn bị; các bài kiểm tra nêu dưới đây đã chạy. Chưa áp dụng migration lên bảng nghiệp vụ thật. Vẫn còn **PENDING_DB_VALIDATION** cho FK trên bảng thường, migration trên database thử nghiệm riêng, concurrency nhiều kết nối, native GUI và QR/PDF thực tế. Không tuyên bố hoàn thiện 100%.

## Kết quả theo giai đoạn

| Giai đoạn | Thay đổi chính | Bằng chứng |
|---|---|---|
|02|Tra cứu SĐT ngay form đặt; lọc tên dịch vụ, giá tham khảo, tổng thời lượng, tóm tắt xác nhận; vùng đăng ký riêng ở nha sĩ; trạng thái thực hiện; chỉ thu dịch vụ xác nhận|Build, 18 hồi quy GUI, 7 quy tắc thời lượng; SQL tạm xác minh đề xuất không tự tạo chi tiết và lưu xác nhận|
|03|Tab 32 răng FDI, mặt/tình trạng/giai đoạn/ghi chú, nhiều lựa chọn; liên kết nhiều răng với một chi tiết; xem sơ đồ lần cũ|3 nhóm test FDI/GUI; SQL tạm lưu/reload, quyền y tá, lịch sử hai lần, rollback dịch vụ–liên kết|
|04|Kế hoạch dài hạn và các đợt có thứ tự; nháp/bắt đầu/tạm dừng/hoàn tất; bỏ qua có lý do; giữ lịch sử/khóa đợt đã thực hiện|6 nhóm test validation/copy/trạng thái; SQL tạm nhiều đợt, reload, chống ghi đè snapshot|
|05|Đề xuất tái khám, dịch vụ chuẩn hóa; lễ tân tìm SĐT, prefill rồi tự chọn giờ; hủy mềm/đặt lại; tiến độ đợt theo lần khám|5 test độc lập; SQL tạm chưa giữ chỗ khi đề xuất, thời lượng, chống hai lịch hiệu lực, đặt lại, hoàn thành đúng đợt|
|06|Chốt giá gói một lần, khoản thu ổn định; phân biệt trong/ngoài gói; hóa đơn hai nguồn; thu đủ một lần; số dư từ chứng từ|5 nhóm test tiền; SQL tạm hóa đơn trộn, 24 triệu/thu 12 triệu/còn 12 triệu, snapshot, quyền, chống trùng, rollback|

Các sửa Prompt 01 vẫn được kiểm tra: hủy mềm DA_HUY, tra SĐT, reset thành công/giữ input lỗi, khóa lưu hai lần, xóa DV001 không tự thêm lại, tiếp nhận/STT, thu ngân thường, y tá chỉ đọc.

## Migration người quản trị cần chạy

Không có script nào dưới đây được chạy trên bảng thật trong lượt này. Đóng ứng dụng, sao lưu bằng công cụ quản trị của nhóm và kiểm tra trên môi trường thử nghiệm trước. File có `USE [DENTAFLOW_SWING_DB]`; khi dùng DB thử nghiệm có tên khác, người quản trị phải kiểm tra/đổi đúng ngữ cảnh và guard DB của script 06, không chạy nhầm vào DB thật.

| Thứ tự | Script | Tác dụng |
|---|---|---|
|1|`database/06_HUY_LICH_MEM.sql` nếu chưa áp dụng|Giữ bản Prompt 01; thêm DA_HUY vào CHECK lịch|
|2|`database/07_DICH_VU_THUC_HIEN.sql`|Thêm daThucHien, chi tiết cũ giữ mặc định đã thực hiện|
|3|`database/08_SO_DO_RANG.sql`|TinhTrangRang và ChiTietPhieuKhamRang; FDI, PK, FK|
|4|`database/09_PHAC_DO_DIEU_TRI.sql`|KeHoachDieuTri, DotDieuTri, FK/unique/CHECK|
|5|`database/10_DE_XUAT_TAI_KHAM.sql`|Đề xuất + dịch vụ đề xuất, LichHen.maDX và unique lịch hiệu lực|
|6|`database/11_THANH_TOAN_PHAC_DO.sql`|Giá thỏa thuận, khoản thu, chi tiết hóa đơn phác đồ, dấu dịch vụ trong gói|

DB đang có dữ liệu: **không chạy lại 01/02 hoặc nạp demo**. DB rất cũ phải đối chiếu các nâng cấp 03/04/05 trước khi đi tiếp; code giữ thông báo thiếu schema. Với cài mới hoàn toàn, 01/02 là bước nền riêng, sau đó vẫn cần các migration 07–11 (06 chạy lại an toàn trên schema phù hợp).

Mỗi script mới dùng transaction/XACT_ABORT và từ chối transaction SSMS đang mở; lỗi rollback thay đổi của script. Các script không reset DB, không xóa bản ghi cũ, không đổi mã bệnh nhân. Chạy lại hai lần đã kiểm tra trên bảng tạm; điều đó chưa chứng minh FK của bảng thường. Nếu bảng hiện hữu khác chuẩn hoặc có dữ liệu tài chính bất nhất, dừng để đối soát, không bỏ constraint để chạy tiếp.

## Quyết định mô hình quan trọng

- Dịch vụ lịch hẹn/đề xuất là dự kiến, không tạo phí. Lưu dịch vụ trên phiếu là xác nhận thực hiện có chủ đích; có thể bỏ xác nhận trước khi khóa phiếu. Mở tab không INSERT.
- Răng ghi theo từng phiếu, không parse/sửa ghi chú lịch sử. Gắn răng không thay số lượng hoặc đơn giá. Lưu dịch vụ kèm răng có thể chạy một transaction qua overload BUS; lưu ghi nhận và gắn dịch vụ cũng cùng transaction.
- Kế hoạch ≠ phiếu khám. Một đợt tối đa một phiếu thực tế; thứ tự đợt mới được sắp xếp trước khi lưu. Vị trí răng dự kiến ở đợt hiện là mô tả, chưa phải bảng vị trí có cấu trúc.
- Chỉ có hướng `LichHen → DeXuatTaiKham → DotDieuTri`. Check-in vẫn tạo phiếu mới; bắt đầu/hoàn tất khám mới cập nhật tiến độ đợt. Đặt lịch không tự hoàn thành đợt.
- Chọn phương án hai bảng dòng hóa đơn: giữ nguyên ChiTietHoaDon cũ, thêm ChiTietHoaDonKeHoach. Không gỡ FK/unique cũ, không đổi maCTPK thành nullable, không tạo dịch vụ giả. DAO hợp nhất hai loại dòng vào cùng hóa đơn/tổng/QR/PDF.
- Lễ tân chốt giá gói và thêm khoản thu; nha sĩ chỉ đánh dấu dịch vụ trong/ngoài gói, xem số dư. Giá gói chốt một lần; khoản đã lưu không sửa ghi đè, chưa triển khai điều chỉnh/hoàn tiền/đặt cọc.
- Khoản đến hạn phải đúng bệnh nhân/lần khám thuộc kế hoạch, chưa gắn hóa đơn; lễ tân chủ động chọn. Một hóa đơn có thể chứa nhiều khoản được chọn nhưng vẫn thanh toán đủ một lần.
- Số dư chỉ trừ dòng khoản thu đã có hóa đơn + chứng từ thanh toán thành công. Phí ngoài gói không trừ vào giá gói. BigDecimal/DECIMAL(19,2), khoản thu và giá gói nhập VND nguyên, không âm thầm làm tròn lịch sử.

Xem chi tiết quan hệ, trạng thái, actor và hướng sửa báo cáo tại [MODEL_CHANGES.md](MODEL_CHANGES.md). Không có file nguồn sơ đồ UML/ERD trong working tree; không tự nhận đã sửa ảnh ngoài project.

## File source

23 file Java mới, tổng project hiện 101 file Java trong src:

- Entity: TinhTrangRang, KeHoachDieuTri, DotDieuTri, DeXuatTaiKham, KhoanThuKeHoach, SoDuKeHoach; enum TrangThaiKeHoach và TrangThaiDot.
- DAO: LenhDAO, SoDoRangDAO, KeHoachDieuTriDAO, DotDieuTriDAO, DeXuatTaiKhamDAO, TaiChinhKeHoachDAO.
- BUS: SoDoRangBUS, KeHoachDieuTriBUS, DeXuatTaiKhamBUS, TaiChinhKeHoachBUS.
- GUI trong một package gui: TacVuGUI, SoDoRangPanel, PhacDoPanel, DeXuatTaiKhamPanel, TaiChinhKeHoachPanel.

File hiện hữu đã tích hợp:

- Entity: LichHen, ChiTietPhieuKham, ChiTietHoaDon.
- DAO: LichHenDAO, ChiTietPhieuKhamDAO, PhieuKhamDAO, HoaDonDAO.
- BUS: TiepNhanBUS, KhamBenhBUS, ThuNganBUS.
- GUI: TiepNhanLichHenGUI, KhamBenhGUI, ThuNganGUI.
- Xuất hóa đơn: XuatHoaDonPDF (thêm nhãn nguồn dòng).

SQL nghiệp vụ mới nằm trong DAO; GUI không chứa SQL. BUS giữ quyền/validation/transaction. Không sửa code đăng nhập, cấu hình thật, đồng hồ production, scripts nền 01–06 hoặc dữ liệu thật. Không commit/push; project hiện không có Git repository để xuất git diff.

## Kiểm thử đã thực hiện

Lệnh tái hiện:

```powershell
.\tests\ChayPrompt0206.ps1
.\tests\ChayPrompt0206.ps1 -SQL
```

Script dùng JDK `D:/Apps/JDK_21` hoặc tham số `-Jdk`, không Maven. Biên dịch source/test vào `build-kiem-tra/prompt0206/classes`; không đưa main test vào src.

| Kiểm tra | Kết quả thực tế |
|---|---|
|Java 21 / UTF-8 toàn bộ 101 source + tests|PASS|
|Swing/validator: Prompt01=18, 02=7, 03=3 nhóm, 04=6 nhóm, 05=5 nhóm, 06=5 nhóm|44 kiểm tra/nhóm PASS|
|BUS/DAO + SQL Server bảng #, gồm hồi quy và tích hợp 02–06|82 kiểm tra PASS|
|Migration 07–11 chạy hai lần trên bảng #|PASS trong phạm vi bảng tạm|
|Lỗi SQL cố ý giữa dịch vụ–răng, hóa đơn–chi tiết, INSERT chứng từ–UPDATE trạng thái|Rollback đạt, có assertion dữ liệu sau lỗi|
|Hash các hàng bảng nghiệp vụ thật trước/sau|Khớp; không ghi dữ liệu nghiệp vụ thật|
|T-SQL parser offline|07–11 PASS; parser không chứng minh runtime/FK|

Log: `build-kiem-tra/prompt0206/*.log`. Bộ SQL là `tests/KiemThuSQLPrompt0206.java`: ánh xạ tên bảng sang `#DF01...` chỉ trong process test, chạy BUS/DAO thật với commit/rollback thật; không đưa driver giả lập này vào ứng dụng. Bảng tạm tự hết khi đóng kết nối. Có đọc hash bảng thật để đối chiếu, không in thông tin bệnh nhân/mật khẩu.

SQL Server bỏ qua FK trên bảng tạm: **82 PASS không phải xác minh FK thật**. Chưa chạy hai client cùng lúc hoặc ngắt mạng thực; test trùng thao tác là tuần tự và test rollback dùng lỗi CHECK chủ đích. Không gọi đây là load/concurrency test.

Lỗi đã sửa trong quá trình kiểm thử: popup native cần test seam; reflection superclass trong bài GUI; compile lỗi phạm vi biến khi tích hợp; CHECK tham chiếu nhiều cột phải đặt cấp bảng trong 09/10; cleanup test phải kiểm tra autocommit; constraint gây lỗi test phải không vi phạm dữ liệu có sẵn. Đã chạy lại sau các sửa, lượt cuối đạt.

## Việc còn phải xác minh

Danh sách cụ thể và kịch bản demo ở [MANUAL_VALIDATION.md](MANUAL_VALIDATION.md). Cần ưu tiên:

1. Chạy migration trên database thử nghiệm riêng được phép và xác minh tất cả FK/index/constraint, dữ liệu cũ.
2. Test hai kết nối đồng thời cho lịch/đề xuất/phiếu đang khám/hóa đơn/khoản thu.
3. Test thao tác native trên laptop, DPI, focus, thông báo, đóng/chuyển tab khi đang ghi.
4. Test QR cấu hình local và PDF hai nguồn dòng/nhiều trang; chưa thực hiện giao dịch ngân hàng hoặc xuất PDF từ dữ liệu bệnh nhân thật trong lượt này.
5. Kiểm tra mất kết nối thực và đối soát doanh thu/số dư.

Không có thao tác cần khôi phục DB từ lượt này vì chưa thay đổi bảng/dữ liệu thật. Không có commit hoặc push.
