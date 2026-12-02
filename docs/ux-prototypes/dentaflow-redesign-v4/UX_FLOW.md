# Luồng sử dụng và kiểm thử prototype DentaFlow V4

Mở [index.html](index.html) bằng Chrome hoặc Edge. Chọn **Nha sĩ**, **Lễ tân** hoặc **Thu ngân** ở thanh trên để mô phỏng bàn giao. Dữ liệu dùng chung giữa ba vai trò trong cùng phiên. **Đặt lại dữ liệu demo** ở thanh bên khôi phục ba bệnh nhân mẫu và phác đồ chỉnh nha đã thanh toán hai đợt. Ngày làm việc của demo là **01/12/2026**.

## Sơ đồ bàn giao

```mermaid
flowchart TD
  A["Nha sĩ mở phiếu và ghi khám"] --> B{"Cần phác đồ nhiều đợt?"}
  B -- "Khám lẻ" --> K["Chốt phiếu khám"]
  B -- "Có" --> C["Nhập thông tin và mọi đợt trong một form"]
  C -- "Lưu nháp" --> D["Chi tiết phác đồ ở trạng thái Bản nháp"]
  D -- "Mở bản nháp và chuyển tư vấn" --> E["Lễ tân nhận phác đồ chờ xác nhận chi phí"]
  C -- "Lưu và chuyển tư vấn" --> E
  E --> F{"Giá được duyệt, phân bổ khớp và bệnh nhân đồng ý?"}
  F -- "Còn thiếu" --> G["Lưu chưa xác nhận hoặc chờ Quản lý duyệt giá"]
  G --> E
  F -- "Đủ điều kiện" --> H["Xác nhận thỏa thuận và kích hoạt phác đồ"]
  H --> I["Nha sĩ chọn đợt cho phiếu và ghi dịch vụ"]
  I --> J{"Đợt hoàn thành?"}
  J -- "Chưa" --> R["Chốt lượt và đề xuất tái khám nếu cần"]
  R --> S["Lễ tân chọn giờ trống và tiếp nhận thành phiếu mới"]
  S --> I
  J -- "Đã đánh dấu" --> K
  K --> L{"Có khoản đến hạn hoặc dịch vụ tính riêng?"}
  R -- "Có dịch vụ tính riêng của lượt" --> L
  L -- "Có" --> M["Thu ngân lập hóa đơn theo phiếu"]
  M --> N["Xác nhận thu đủ tiền"]
  N --> O["Cập nhật chứng từ và số dư phác đồ"]
  L -- "Chưa có" --> P["Lưu tiến độ và hồ sơ khám"]
```

## Màn hình và nút

| Màn hình | Thao tác và kết quả |
|---|---|
| Danh sách chờ khám | Lọc theo ngày/trạng thái. **Bắt đầu khám** mở phiếu chờ, **Tiếp tục khám** mở phiếu đang làm, **Xem phiếu** mở kết quả đã chốt. |
| Khám hiện tại | Dải thông tin bệnh nhân giữ cảnh báo quan trọng. **Hồ sơ bệnh án**, **Lịch sử khám** mở panel phụ. **Lưu nháp** ghi bản nhập và **Kiểm tra & hoàn tất** mở màn rà soát. |
| Thêm dịch vụ và ghi nhận răng | Chọn dịch vụ để hiện FDI khi cần. **Thêm vào lượt khám** ghi dòng. **Bỏ dịch vụ** cập nhật tiền và giữ ghi nhận lâm sàng trên răng. Có thể mở **Ghi nhận răng** trực tiếp từ phần chẩn đoán. |
| Tạo phác đồ | Form rộng với thông tin chung bên trái, tất cả các đợt bên phải. **Thêm đợt điều trị**, **Lên**, **Xuống**, **Xóa đợt** thao tác trên dữ liệu đang nhập. **Hủy** đóng form. **Lưu nháp** và **Lưu & chuyển tư vấn chi phí** lưu trọn form rồi mở chi tiết. |
| Chi tiết phác đồ và đợt | Chọn một dòng đợt để xem chi tiết. **Mở bản nháp**, **Bắt đầu đợt trong lượt này**, **Đánh dấu hoàn thành đợt**, **Hoàn thành phác đồ** chỉ hiện khi phù hợp. Menu ba chấm gom thao tác tạo thêm, tạm dừng, tiếp tục hoặc hủy bản chưa xác nhận. |
| Chờ xác nhận chi phí | **Tư vấn & xác nhận** mở phác đồ đã được Nha sĩ bàn giao. |
| Tư vấn, phân bổ và thỏa thuận | Lễ tân đọc nội dung chuyên môn và giá theo danh mục. **Chia đều** điền từng đợt. **Lưu chưa xác nhận** giữ ý kiến và nội dung tư vấn. **Xác nhận thỏa thuận** ghi ngày, người xác nhận và kích hoạt khi đủ điều kiện. |
| Kiểm tra & hoàn tất | **Quay lại chỉnh sửa** giữ bản nhập. **Tạo đề xuất** lưu ngày, dịch vụ, đợt liên quan và lưu ý. **Hoàn tất khám** xác nhận dịch vụ và đánh dấu hoàn thành đợt nếu đã chọn. |
| Tái khám của Lễ tân | **Chọn giờ trống** kiểm tra ngày và thời lượng. **Xác nhận đặt lịch** mới giữ giờ. **Tiếp nhận mô phỏng** tạo phiếu mới trên hồ sơ sẵn có. |
| Thu ngân | Lọc khám lẻ, theo phác đồ, trạng thái và SĐT. **Xem chi tiết** mở hóa đơn hoặc các dòng chuẩn bị lập. |
| Hóa đơn khám lẻ hoặc theo đợt | Hai cột gồm thông tin lượt khám và chi tiết hóa đơn. **Lập hóa đơn** ghi một hóa đơn cho phiếu. **Xác nhận thanh toán** kiểm tra nhận đủ tiền. Phác đồ hiển thị riêng khoản lần này và số dư cả gói. |

## Kịch bản A — Điều trị tủy hai đợt

1. Nha sĩ bắt đầu phiếu **PK-102 · Nguyễn Thảo Vy**. Mở **Ghi nhận răng**, chọn răng **16**, chọn một tình trạng mẫu và lưu. Kiểm tra dòng tương ứng trong chẩn đoán.
2. Bấm **Tạo phác đồ**. Điền tên, mục tiêu, phạm vi **Răng 16**, ngày bắt đầu và ngày kết thúc. Chọn gói **Điều trị tủy hai đợt** để thấy giá tham khảo **2.400.000 ₫**.
3. Điền tên và dịch vụ **Điều trị tủy** cho đợt đầu. **Thêm đợt điều trị** và điền đợt thứ hai. Có thể thêm một đợt nháp, đổi thứ tự rồi xóa để thử form. Bấm **Lưu & chuyển tư vấn chi phí**. Kiểm tra chi tiết chứa đủ đợt theo thứ tự vừa lưu.
4. Đổi sang **Lễ tân → Tư vấn & xác nhận → Chia đều**. Mỗi đợt là **1.200.000 ₫**. Chọn **Đồng ý với thỏa thuận** và xác nhận. Kiểm tra ngày và người xác nhận.
5. Đổi về Nha sĩ → **Khám hiện tại → Mở phác đồ**. Chọn đợt đầu → **Bắt đầu đợt trong lượt này**. Trong **Thêm dịch vụ** chọn **Điều trị tủy**, nguồn **Thuộc đợt** và răng **16**. Đánh dấu hoàn thành đợt ở chi tiết phác đồ rồi chốt phiếu.
6. **Thu ngân → Theo phác đồ → Xem chi tiết → Lập hóa đơn**. Hóa đơn có một dòng **1.200.000 ₫**. Chọn tiền mặt, nhập đủ và xác nhận.

## Kịch bản B — Phác đồ chỉnh nha 24 triệu

- Để thử tạo mới, dùng một bệnh nhân chưa có phác đồ, chọn gói **Chỉnh nha hai hàm**, nhập bốn đợt ngay trong form và chuyển Lễ tân. **Chia đều** cho bốn dòng **6.000.000 ₫**. Xác nhận khi bệnh nhân đồng ý.
- Để thử phần thanh toán với hai đợt trước đã thu, đặt lại dữ liệu và bắt đầu **PK-103 · Lê Hoàng Nam**. Gói mẫu đã được xác nhận, **đã thu 12.000.000 ₫**. Đợt 3 đã liên kết với lượt này. Thêm **Chỉnh nha** nguồn **Thuộc đợt**, chọn **Hai hàm**, đánh dấu hoàn thành đợt và chốt phiếu.
- Thu ngân thu **6.000.000 ₫**. Kết quả là đã thu **18.000.000 ₫**, số dư **6.000.000 ₫**, đợt 4 **Chưa đến hạn**.

## Kịch bản C — Một đợt kéo dài hai lượt

1. Dùng **PK-103**, thêm dịch vụ thuộc gói. Giữ đợt 3 ở trạng thái đang điều trị.
2. Trên màn kiểm tra, **Tạo đề xuất** cho **chính đợt 3**, chọn ngày và dịch vụ dự kiến, rồi hoàn tất lượt. Thu ngân chưa có khoản theo đợt từ phiếu này.
3. **Lễ tân → Tái khám** chọn đề xuất và một giờ trống. **Tiếp nhận mô phỏng** tạo phiếu mới. Khi trở về Nha sĩ, chọn phiếu vừa tạo. Bộ lọc chuyển tới ngày có phiếu tái khám chờ. Có thể bấm **Xem mọi ngày** để tìm lại.
4. Kiểm tra phiếu mới vẫn thuộc đợt 3. Đánh dấu hoàn thành đợt và chốt lượt. Khoản **6.000.000 ₫** xuất hiện trên phiếu thứ hai.

## Kịch bản D — Phí ngoài gói

Lặp kịch bản B hoặc C, thêm **Lấy cao răng** với nguồn **Dịch vụ phát sinh ngoài gói** ngay trong lượt chốt đợt 3. Hóa đơn gồm **6.000.000 + 250.000 = 6.250.000 ₫**. Sau thanh toán, tiến độ gói chỉ tăng **6.000.000 ₫**.

Để thử chuyển khoản, chọn phương thức **Chuyển khoản**. Kiểm tra mã và số tiền mô phỏng. Thử bấm xác nhận trước khi đánh dấu đối chiếu và kiểm tra thông báo. Đánh dấu rồi xác nhận để chuyển hóa đơn sang lịch sử.

## Kịch bản E — Chặn thao tác sai

- Trên tư vấn, thử ghi đồng ý và phân bổ sai tổng. Sau đó thử chia đủ nhưng chọn **Chưa đồng ý**. Cả hai trường hợp đều chưa kích hoạt.
- Chọn **Liệu trình cần duyệt giá** khi tạo phác đồ. Lễ tân thấy **Chờ Quản lý duyệt** và chỉ có thể lưu kết quả tư vấn.
- Trong một lượt có phác đồ đang điều trị, thử thêm dịch vụ khi chưa chọn nguồn. Chọn Lấy cao răng vào gói chỉnh nha sẽ được báo dịch vụ ngoài phạm vi.
- Sau khi hoàn tất lượt, mở phiếu đã khám để kiểm tra chỉ đọc. Hóa đơn đã thu có biên nhận và nằm trong lịch sử. Các thao tác hoàn thành đợt lần hai, sửa lịch sử giá và thanh toán trùng bị chặn ở mô hình.
- Với lượt khám trước khi có thỏa thuận, ghi rõ dịch vụ đã thực hiện là khám lẻ rồi chốt. Hóa đơn khám lẻ độc lập với khoản sẽ phát sinh sau khi phác đồ được xác nhận.
