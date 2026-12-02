# Đối chiếu source hiện tại và kế hoạch triển khai sau duyệt

## Phạm vi Giai đoạn 1

Sản phẩm của giai đoạn này là prototype HTML chạy offline và bộ kiểm thử với dữ liệu mẫu. Dữ liệu gồm ba bệnh nhân, các lượt đã khám và phác đồ chỉnh nha 24 triệu đã thu hai đợt. Giá, SĐT, số phiếu, cảnh báo bệnh án, mã lịch, bác sĩ và phương thức nhận tiền đều là dữ liệu minh họa. Chuyển vai trò chỉ phục vụ demo. Đăng nhập, giờ ca, tra cứu SQL, tiếp nhận thực, đặt lịch chính thức sau đề xuất, PDF và QR ngân hàng vẫn thuộc ứng dụng thật. Nút mô phỏng lần đến tiếp theo thuận tiện để chạy kịch bản nhiều phiếu trong cùng đợt, hoặc tiếp tục sang đợt kế tiếp.

Java Swing, Entity, BUS, DAO và SQL Server nằm ngoài phạm vi thay đổi ở giai đoạn này. Mọi tên bảng, cột và hàm bên dưới dùng để đối chiếu hoặc đề xuất sau khi duyệt.

## Hiện trạng đã đọc trong project

| Phần | Tận dụng được | Thay đổi chính sau duyệt |
|---|---|---|
| `DanhSachChoKhamGUI`, `KhamBenhGUI` | Các thao tác bắt đầu, tiếp tục, xem phiếu. `KhamBenhGUI` có ba tab nền và thêm sơ đồ răng, phác đồ, đề xuất khi có dữ liệu. | Chuyển sang màn khám chính, panel tham khảo, dialog theo tác vụ và trang rà soát. Giữ hành vi chọn phiếu đúng nha sĩ và giới hạn một lượt đang khám của `KhamBenhBUS.batDauKham`. |
| `PhieuKham`, `KhamBenhBUS.hoanTatKham`, `PhieuKhamDAO` | Phiếu có lâm sàng, chẩn đoán, ghi chú, thời điểm bắt đầu và hoàn tất. Hàm hoàn tất hiện lưu các trường bằng một transaction. | Bổ sung lưu nháp có kiểm tra phiên bản cho phiếu đang khám. Dùng dữ liệu FDI của lượt để bổ sung phần chẩn đoán tự động và lưu bản kết quả khi chốt. |
| `HoSoBenhAnDAO` và lịch sử qua `KhamBenhBUS` | Bệnh án lâu dài tách khỏi phiếu. Nha sĩ hiện có luồng sửa tiền sử trong ca hợp lệ. | Đưa phần tham khảo vào drawer và giữ phiên nhập. Prototype mới minh họa chế độ xem. Cần chốt vị trí thao tác sửa tiền sử trong thiết kế Swing và giữ quyền theo ca. |
| `SoDoRangPanel`, `SoDoRangBUS`, `SoDoRangDAO`; SQL 08 | `TinhTrangRang` khóa theo `(maPhieuKham, soRangFDI)`. `ChiTietPhieuKhamRang` lưu liên kết răng với dòng dịch vụ. Đọc lượt khác đã kiểm tra cùng bệnh nhân. | Tái sử dụng bảng răng và liên kết. Thêm truy vấn ghi nhận gần nhất theo răng và tách nhận định hiện tại khỏi lịch sử. Kiểm tra phạm vi, đơn vị giá và răng bắt buộc trong BUS. |
| `ChiTietPhieuKham`, `ChiTietPhieuKhamDAO`; SQL 07 và 11 | Cột `daThucHien` và hàm `xacNhanDichVu` hỗ trợ xác nhận từng dòng. `maKHDTBaoGom` liên kết giá gói ở cấp phác đồ. | Gộp xác nhận dịch vụ vào transaction chốt phiếu. Giữ khả năng đọc hóa đơn và phiếu cũ. Bổ sung liên kết đúng đợt hoặc theo bản ghi kết nối lượt–đợt. |
| `KeHoachDieuTri`, `DotDieuTri`, `KeHoachDieuTriBUS/DAO`, `DotDieuTriDAO`; SQL 09 | Có phác đồ, nhiều đợt, trạng thái và `maPhieuKhamThucHien` đơn. SQL 09 ràng buộc trạng thái với một phiếu và có `UX_Dot_Phieu`. | Mô hình hiện tại không lưu lịch sử nhiều phiếu của cùng đợt. Cần liên kết lượt–đợt và thông tin riêng về phiếu chốt đợt, người xác nhận, thời điểm xác nhận. |
| `DeXuatTaiKham`, `DeXuatTaiKhamBUS/DAO`, `TiepNhanBUS`; SQL 10 | Có đề xuất theo khoảng ngày, dịch vụ, đợt và liên kết lịch hẹn. `DeXuatTaiKhamBUS.kham` hiện chuyển đợt sang `HOAN_THANH` khi hoàn tất phiếu đi từ đề xuất. | Giữ bàn giao đề xuất cho Lễ tân, tách hành vi chốt đợt khỏi hoàn tất phiếu. Rà soát chỉ mục `UX_DX_Dot` để cho phép nhiều đề xuất nối tiếp hợp lệ của cùng đợt. |
| `ThuNganGUI`, `ThuNganBUS`, `TaiChinhKeHoachBUS/DAO`; SQL 11 | Thu ngân đã chốt giá, nhập khoản phân bổ, tạo hóa đơn gộp. Hiện kiểm tra tổng phân bổ không vượt giá. `TaiChinhKeHoachDAO.denHan` lọc ngày dự kiến và phiếu liên kết, chưa yêu cầu trạng thái đợt hoàn thành trực tiếp. | Chốt đủ tổng phân bổ bằng giá trong một giao dịch. Đến hạn theo mốc hoàn thành đợt và phiếu chốt. Chặn lập hóa đơn nếu lượt đóng đợt còn chờ chốt giá. |
| `HoaDon`, `ChiTietHoaDon`, `ThanhToan`, `HoaDonDAO`, `ThanhToanDAO` | Ràng buộc một hóa đơn/phiếu, chi tiết dịch vụ và chi tiết khoản theo đợt thuộc cùng hóa đơn. `maKhoanThu` duy nhất ở `ChiTietHoaDonKeHoach`. Thanh toán đủ gồm tiền mặt và chuyển khoản xác nhận thủ công. | Giữ bất biến hiện có. Hiển thị tiền lần này, số dư gói và biên nhận bằng mô hình đọc mới. Tái sử dụng QR và PDF Swing sau khi duyệt. |

## Đề xuất mô hình dữ liệu

1. Bổ sung quan hệ `DotDieuTriPhieuKham` giữa đợt và phiếu. Khóa ghép đợt–phiếu chống liên kết lặp. Nếu duyệt quy tắc một lượt tối đa một đợt, thêm tính duy nhất của mã phiếu trong bảng nối. Kiểm tra cùng bệnh nhân cho phác đồ, đợt, phiếu và dòng dịch vụ.
2. Dùng thuộc tính riêng cho phiếu kết thúc đợt, người xác nhận và thời điểm xác nhận trong `DotDieuTri`. Bảo đảm phiếu kết thúc thuộc tập phiếu đã liên kết. Backfill `maPhieuKhamThucHien` hiện có thành một liên kết; chỉ xác định phiếu chốt cho đợt đã hoàn thành và được kiểm chứng.
3. Giữ dòng tình trạng răng theo lượt từ SQL 08. Cần biểu diễn riêng chẩn đoán thủ công và dữ liệu tự sinh để mở nháp và sửa mà không nhân đôi nội dung. Lưu snapshot chẩn đoán cuối khi đóng phiếu và truy xuất theo mẫu cũ với phiếu lịch sử.
4. Dùng khóa duy nhất cho khoản đủ điều kiện của mỗi đợt. Rà soát dữ liệu cũ có khoản không gắn đợt hoặc nhiều khoản cùng đợt trước khi bổ sung ràng buộc. Giữ `UNIQUE` một hóa đơn mỗi phiếu và một lần đưa khoản thu vào chi tiết hóa đơn. Dùng khóa giao dịch để chống nhấn lặp và thao tác đồng thời.
5. Thêm dữ liệu danh mục để biết dịch vụ yêu cầu răng, phạm vi hàm hay không bắt buộc. Giữ kiểu tiền nguyên VND trong prototype, dùng `BigDecimal` theo Java hiện tại. Ràng buộc hiện có `UQ_CTPK_Phieu_DichVu` chỉ cho một dòng mỗi dịch vụ trong phiếu. Prototype cho phép các phạm vi hoặc nhóm răng rời nhau. Trước khi thay đổi SQL cần chọn gộp cùng mã dịch vụ theo nghiệp vụ hoặc cho nhiều dòng có kiểm tra trùng phạm vi.

## Điểm cần xác nhận trước khi code

- **Thu ngoài gói khi gói chưa chốt giá.** Prototype giữ hóa đơn của phiếu chốt đợt đến khi hoàn tất phân bổ. Nếu cần thu ngoài gói ngay, nhóm cần duyệt cách ghi nhận thu mà vẫn bảo toàn một hóa đơn/phiếu và tránh bỏ sót khoản theo đợt.
- **Giá sau khi đã chốt.** Prototype khóa chốt lại và thêm đợt sau khi đã chốt. Cần thống nhất quy trình phụ lục hoặc tái phân bổ nếu phạm vi điều trị thay đổi giữa chừng. Hóa đơn lịch sử và khoản đã thanh toán phải giữ nguyên.
- **Hồ sơ và trạng thái.** Xác nhận vị trí sửa tiền sử trong drawer, điều kiện khóa sửa trong ca và cách hoàn thành cả phác đồ khi mọi đợt đã hoàn thành. Prototype cho phép thao tác chuyên môn riêng từ phác đồ kể cả khi đang xem phiếu đã khám.
- **Tái khám nhiều lượt.** Chốt cách nối đề xuất mới với cùng một đợt, cách hiển thị lịch hẹn đã thực hiện, cùng giới hạn một hay nhiều đợt cho một phiếu.
- **Giá danh mục và số lượng.** Xác nhận đơn vị thực tế của Trám, Nhổ, Điều trị tủy và phạm vi bắt buộc cho từng dịch vụ. Bảng giá prototype dùng để kiểm thử UI.
- **Dữ liệu trước khi chuyển đổi.** Kiểm chứng hóa đơn hỗn hợp, khoản thu cũ, đợt được đóng tự động và các liên kết lịch hẹn trên bản dữ liệu thử có khóa ngoại thật. Kiểm thử đồng thời khi lập hóa đơn, chốt đợt và thanh toán.

## Kiểm thử

**13 nhóm kiểm thử đạt** gồm 6 nhóm quy tắc và 7 nhóm thao tác trên Chrome. Chrome mở trực tiếp `file://`, dùng hồ sơ trình duyệt tạm. Bộ test kiểm tra bố cục tại 1366×768, 1600×900 và 1920×1080, khả năng nhìn thấy nút rà soát, các nhánh FDI, lưu nháp, báo lỗi, hai vai trò, hai phương thức thanh toán và nhiều lần đến trong cùng đợt. Có 7 ảnh chụp từ các màn hình của phiên chạy. Kiểm thử Giai đoạn 1 đánh giá prototype. Kiểm thử transaction Java/JDBC và migration thuộc giai đoạn triển khai.
