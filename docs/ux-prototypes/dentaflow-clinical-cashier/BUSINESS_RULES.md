# Quy tắc nghiệp vụ của prototype

## Khám, răng và dịch vụ

- Mỗi nha sĩ có tối đa một phiếu Đang khám. Phiếu phải thuộc quyền phụ trách. Phiếu đã hoàn tất chỉ xem. Thu ngân thao tác trên khoản thu và hóa đơn.
- Phiếu giữ nội dung nhập trong phiên. **Lưu nháp** đánh dấu lại bản đang làm và giữ phiếu ở Đang khám.
- Tình trạng răng của lượt hiện tại là dữ liệu riêng theo số FDI. Sơ đồ cho xem ghi nhận mới nhất từ các phiếu trước. Dữ liệu lịch sử được hiển thị riêng với nhận định của lần khám hiện tại.
- Chẩn đoán hiển thị phần nhập tay và phần tự bổ sung từ răng trong cùng khối. Mỗi răng có tối đa một dòng tự bổ sung. Nếu dòng thủ công đã trùng nguyên văn sau khi chuẩn hóa dấu cách và hoa thường, phần bổ sung bỏ qua dòng trùng. Sửa tình trạng chỉ cập nhật dòng tự sinh. Đóng dialog khi chưa lưu bỏ bản ghi đang sửa trong dialog.
- Danh sách dự kiến đến từ lịch hẹn và chỉ dùng tham khảo. Dịch vụ thêm vào lượt được xác nhận chung khi chốt phiếu. Giá mô phỏng chụp tại lúc thêm. Trám, nhổ và điều trị tủy yêu cầu răng, tự tính số lượng theo số răng với đơn vị mẫu `răng`. Lấy cao răng có phạm vi tùy chọn và đơn vị `lần`. Chỉnh nha yêu cầu phạm vi và đơn vị `lần`. Khám tổng quát có thể thêm không chọn răng. Tên dịch vụ không sinh tình trạng răng.
- Bỏ dòng dịch vụ cập nhật tạm tính và giữ phát hiện răng đã lưu. Khi một dịch vụ trong gói xuất hiện trong lượt, dữ liệu chuyên môn liên kết với đợt, đơn giá danh mục được loại khỏi khoản thu. Dịch vụ ngoài gói đi vào nhóm phí riêng.

## Ba mốc chuyên môn

| Mốc | Điều kiện và hệ quả |
|---|---|
| Hoàn tất lượt khám | Nha sĩ chốt phiếu sau khi rà soát. Một phiếu mới cho mỗi lần đến. Phiếu trở thành chỉ đọc. |
| Hoàn thành đợt | Nha sĩ đánh dấu riêng trên phác đồ. Prototype ghi nhận hoàn thành trong cùng lần chốt phiếu cuối đợt. Các lượt trước vẫn thuộc đợt và giữ lịch sử. |
| Hoàn thành phác đồ | Nha sĩ chọn thao tác riêng sau khi mọi đợt hoàn thành. Trạng thái thanh toán tiếp tục được theo dõi riêng. |

Mỗi lượt demo liên kết tối đa một đợt. Một đợt liên kết được nhiều lượt. Khi đã có dịch vụ thuộc đợt, cần đổi nguồn hoặc bỏ dòng trước khi đổi đợt. Đề xuất tái khám lưu khoảng ngày, dịch vụ, đợt tiếp theo tùy chọn và lưu ý. Trạng thái **Chờ đặt lịch** chờ bàn giao cho Lễ tân. Tác vụ đặt lịch chính thức nằm ngoài prototype.

## Giá, khoản thu và hóa đơn

- Thu ngân chốt giá gói theo thỏa thuận và nhập phân bổ cho từng đợt. Tổng phân bổ bằng giá đã chốt. Trước đó, giá và số dư toàn gói hiển thị **Chưa xác định**.
- Khoản theo đợt đến hạn khi đợt hoàn thành chuyên môn, phiếu cuối đợt đã hoàn tất và giá đã phân bổ. Prototype tính khoản thu từ một khóa duy nhất theo phác đồ và đợt. Các đợt chưa hoàn thành hiển thị **Chưa đến hạn**.
- **Chưa lập hóa đơn** là phiếu có khoản đủ điều kiện. **Chờ thanh toán** là hóa đơn đã lập. Khi Thu ngân xác nhận đủ tiền, hóa đơn chuyển **Đã thanh toán**. Trạng thái **Chờ chốt giá** được dùng cho đợt đóng chuyên môn khi giá còn thiếu.
- Một phiếu tối đa một hóa đơn. Hóa đơn gồm các dịch vụ tính riêng và toàn bộ khoản theo đợt đủ điều kiện của đúng lượt. Khoản theo đợt chỉ xuất hiện trên một hóa đơn. Phiếu không phát sinh phí được loại khỏi danh sách lập hóa đơn.
- Với ca chốt đợt trước khi có giá, prototype giữ cả hóa đơn của lượt, kể cả phí ngoài gói, đến khi Thu ngân hoàn thành chốt giá. Quyết định này giữ quy tắc một hóa đơn mỗi phiếu. Cần xác nhận cách thu ngoài gói nếu bệnh nhân muốn thanh toán phần đó ngay.
- Tiền mặt cho phép khách đưa dư và hiển thị tiền thừa. Chuyển khoản dùng mã và số tiền mô phỏng, chỉ được xác nhận khi Thu ngân đánh dấu đã đối chiếu số tiền. Trạng thái và số dư cập nhật sau xác nhận, mỗi hóa đơn thanh toán đủ một lần.

Ví dụ đợt 3 của gói 24 triệu và Lấy cao răng ngoài gói tạo hóa đơn **6.250.000 ₫**. Khoản đóng góp vào gói là **6.000.000 ₫**. Sau thu, số đã thu của gói tăng từ 12 lên 18 triệu. Số dư gói còn 6 triệu và thuộc đợt 4 chưa đến hạn.
