# Quy tắc nghiệp vụ của thiết kế V4

## Trách nhiệm

| Vai trò | Trách nhiệm |
|---|---|
| Nha sĩ | Ghi nhận chuyên môn, chỉ định dịch vụ, lập phác đồ và tất cả đợt, liên kết lượt khám, đánh dấu hoàn thành đợt, đề xuất tái khám. Xem giá tham khảo từ danh mục. |
| Quản lý | Cung cấp danh mục, giá liệu trình, phạm vi dịch vụ trong gói và chính sách phân bổ. Prototype dùng chính sách mẫu và hiển thị trạng thái chờ duyệt khi chưa có giá áp dụng. |
| Lễ tân | Xem nội dung chuyên môn ở chế độ chỉ đọc, tư vấn giá, đề xuất phân bổ, ghi nhận sự đồng ý, xác nhận thỏa thuận, đặt lịch và tiếp nhận tái khám. |
| Thu ngân | Lập hóa đơn của phiếu đã khám và xác nhận thu đủ. Có thể là cùng tài khoản Lễ tân trong bản Swing. Prototype tách hai màn hình để theo dõi bàn giao. |

## Trạng thái

| Đối tượng | Trạng thái | Điều kiện hoặc ý nghĩa |
|---|---|---|
| Phiếu khám | Chờ khám → Đang khám → Đã khám | Mỗi nha sĩ một phiếu đang khám. Phiếu đã khám là chỉ đọc. |
| Phác đồ | Bản nháp → Chờ xác nhận chi phí → Đang điều trị → Hoàn thành | Lưu đầy đủ các đợt trong cùng một lần. Bản nháp do nha sĩ sửa. Phác đồ bắt đầu điều trị sau thỏa thuận hợp lệ. Hoàn thành toàn phác đồ là thao tác riêng sau khi hoàn thành mọi đợt. |
| Phác đồ và giá | Chờ Quản lý duyệt | Trạng thái hiển thị trong hàng chờ tư vấn khi giá còn chưa xác định. Vẫn lưu được thông tin tư vấn. |
| Phác đồ ngoại lệ | Tạm dừng, Đã hủy | Tạm dừng khi chưa có lượt đang khám gắn phác đồ và có thể tiếp tục theo thỏa thuận hiện có. Hủy chỉ áp dụng trước khi xác nhận, giữ lịch sử. |
| Đợt · Chuyên môn | Chưa thực hiện → Đang điều trị → Hoàn thành chuyên môn | Một đợt có thể gồm nhiều phiếu. Đánh dấu ở màn phác đồ, chốt thực tế cùng phiếu. |
| Đợt · Lịch hẹn | Chưa có lịch, Chờ đặt lịch, Đã đặt lịch, Đã tiếp nhận | Đề xuất chỉ được Lễ tân dùng sau khi phiếu nguồn chốt. Giờ được giữ sau xác nhận đặt. |
| Đợt · Tài chính | Chưa chốt giá, Chưa đến hạn, Chờ thanh toán, Đã thanh toán | Chỉ đợt đã chốt chuyên môn và có thỏa thuận phát sinh tiền. Thanh toán khi hóa đơn được xác nhận đủ. |
| Thu ngân | Chưa lập hóa đơn, Chờ thanh toán, Đã thanh toán | Lập hóa đơn và xác nhận nhận tiền là hai thao tác. |

## Quy tắc nghiệp vụ

1. **Khám và sơ đồ răng.** Danh sách lịch hẹn cung cấp dịch vụ dự kiến. Danh sách dịch vụ của lượt ghi những gì Nha sĩ thực hiện, được chốt cùng phiếu. FDI hiện theo loại dịch vụ hoặc khi mở Ghi nhận răng. Đơn vị răng dùng số răng đã chọn. Đơn vị lần, hàm và liệu trình giữ số lượng độc lập. Lấy cao răng có thể ghi theo hàm nếu cần. Chẩn đoán tổng hợp ghép ghi nhận với phần nhập tay, bỏ các dòng trùng sau chuẩn hóa. Bỏ dịch vụ giữ ghi nhận lâm sàng.
2. **Lưu phác đồ.** Prototype kiểm tra thông tin chung và toàn bộ các đợt trước khi thay đổi dữ liệu. Thứ tự trên form là thứ tự dự kiến. Thời lượng tổng dự kiến bằng tổng thời lượng một buổi nhân số buổi của từng đợt. Chi phí tham khảo lấy từ gói do Quản lý cấu hình. Giá hoặc số dư chưa biết hiển thị **Chưa xác định**.
3. **Tư vấn và kích hoạt.** Lễ tân ghi số tiền từng đợt, đồng ý/chưa đồng ý và ghi chú. Có thể lưu tư vấn dang dở. Xác nhận yêu cầu giá áp dụng hợp lệ, từng đợt có phân bổ dương, tổng phân bổ bằng giá và bệnh nhân đồng ý. Chia đều tính theo VND nguyên, phần dư cộng vào đợt cuối. Xác nhận ghi người, ngày, giá và phân bổ. Nội dung và giá đã xác nhận khóa sửa trực tiếp.
4. **Dịch vụ thuộc gói.** Khi có phác đồ đang điều trị, Nha sĩ chọn nguồn tính phí rõ ràng. Nguồn thuộc gói yêu cầu có đợt đã liên kết và dịch vụ nằm trong phạm vi gói lẫn đợt. Dịch vụ thực hiện trước khi thỏa thuận được xác nhận có thể ghi dưới dạng khám lẻ và thu trên phiếu tương ứng. Prototype giữ nguyên khoản thu khám lẻ khi kích hoạt gói sau đó.
5. **Tiến độ và tái khám.** Phiếu gắn tối đa một đợt. Kết thúc một lượt có thể giữ nguyên đợt đang điều trị. Khi đánh dấu hoàn thành đợt, khoản tiền chỉ xuất hiện sau khi chốt phiếu. Đề xuất tái khám có thể gắn cùng đợt đang mở hoặc đợt kế tiếp. Lễ tân đặt trong khoảng ngày, theo giờ trống đủ thời lượng và tạo một phiếu khi tiếp nhận.
6. **Hóa đơn và thu tiền.** Mỗi phiếu tối đa một hóa đơn. Phí dịch vụ tính riêng của từng lượt được xử lý độc lập. Phiếu chốt đợt chứa khoản đã phân bổ của đợt đó và phí ngoài gói của chính lượt này. Chỉ thu đủ một lần qua tiền mặt hoặc chuyển khoản đã đối chiếu. Tiến độ của cả gói chỉ tăng theo dòng thanh toán của đợt. Hoàn thành chuyên môn và thanh toán có trạng thái riêng.
