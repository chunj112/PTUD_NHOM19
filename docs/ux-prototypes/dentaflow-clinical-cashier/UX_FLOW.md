# Luồng xem và kiểm thử prototype

Mở `index.html` bằng Chrome hoặc Edge. Prototype chạy trực tiếp từ file, với dữ liệu demo ngày **30/11/2026**. Dùng nút chuyển vai trò ở góc phải để mô phỏng bàn giao. **Đặt lại dữ liệu demo** khôi phục mẫu ban đầu. Nếu trình duyệt cho phép lưu dữ liệu cục bộ, tải lại trang vẫn giữ phiên đang làm.

## Sơ đồ luồng

```text
Danh sách chờ khám
  → Bắt đầu hoặc tiếp tục khám
  → Ghi lâm sàng, ghi tình trạng răng, thêm dịch vụ thực hiện
      ├─ Drawer Hồ sơ bệnh án / Lịch sử khám
      └─ Drawer Phác đồ → Chọn đợt → Đánh dấu hoàn thành đợt nếu đủ điều kiện
  → Kiểm tra & hoàn tất → Lưu đề xuất tái khám nếu cần
  → Hoàn tất khám → Phiếu đã khám, khóa chỉnh sửa
      ├─ Có khoản đến hạn → Thu ngân → Lập hóa đơn → Xác nhận tiền → Lịch sử
      ├─ Đợt đã hoàn thành, chưa chốt giá → Chốt giá & phân bổ → Lập hóa đơn
      ├─ Đợt còn điều trị, không có phí riêng → Giữ tiến độ, chưa phát sinh hóa đơn
      └─ Đề xuất tái khám → Chờ Lễ tân kiểm tra giờ trống để tạo lịch chính thức
```

## Các màn hình và thao tác

| Màn hình | Thao tác chính |
|---|---|
| Danh sách chờ khám | Lọc ngày và trạng thái. Bắt đầu khám, tiếp tục lượt đang khám hoặc xem phiếu đã khám. |
| Khám hiện tại | Ghi lâm sàng, chẩn đoán nhập tay và ghi chú. Dải thông tin giữ tên, mã bệnh nhân, mã phiếu, STT, trạng thái và cảnh báo quan trọng. |
| Drawer Hồ sơ bệnh án và Lịch sử khám | Xem tiền sử và các lượt khám đã hoàn tất. Đóng drawer để tiếp tục phần đang nhập. |
| Dialog Ghi nhận răng / Dịch vụ | Sơ đồ 32 răng FDI hiện khi cần. Chọn răng, xem dữ liệu đã có và ghi tình trạng từng răng. Dịch vụ tính theo lần giữ số lượng độc lập. |
| Phác đồ điều trị | Chọn phác đồ, xem đợt, lượt khám, dịch vụ dự kiến, lịch hẹn mẫu và các khoản thanh toán. Tạo phác đồ, thêm đợt, bắt đầu điều trị hoặc đánh dấu hoàn thành đợt theo trạng thái. |
| Kiểm tra & hoàn tất | Xem chẩn đoán kết hợp, phát hiện trên răng, dịch vụ thực hiện, dự kiến thu, liên kết đợt và đề xuất tái khám. Có thể quay lại chỉnh sửa. |
| Phiếu đã khám | Xem kết quả ở chế độ chỉ đọc. Nút Mô phỏng lần đến tiếp theo tạo một phiếu chờ cho đợt đang mở hoặc đợt kế tiếp chưa thực hiện. |
| Thu ngân | Tất cả chờ thu, Khám lẻ, Theo phác đồ, Đã thanh toán. Lọc theo ngày khám, trạng thái, loại và SĐT chính xác. |
| Chi tiết khoản thu | Xem phí của lần khám và công nợ toàn phác đồ. Lập hóa đơn, xác nhận tiền mặt hoặc chuyển khoản, xem biên nhận sau thu. |
| Giá & phân bổ phác đồ | Tra phác đồ theo SĐT và chốt giá cùng mức phân bổ từng đợt. |

Sơ đồ răng và đề xuất tái khám nằm trong nhiệm vụ đang thao tác. Panel hồ sơ, lịch sử và phác đồ mở bên phải. Các biểu mẫu răng, dịch vụ và tái khám dùng dialog rộng, chân nút tách khỏi phần nội dung có thể cuộn. Các hộp xác nhận dành cho thao tác chốt hoặc đặt lại dữ liệu.

## Sáu kịch bản

Trước mỗi kịch bản, bấm **Đặt lại dữ liệu demo** và xác nhận để dùng cùng trạng thái ban đầu.

1. **Khám lẻ lấy cao răng.** Mở `PK-101` Trần Minh An. Nhập tình trạng và chẩn đoán, mở thử hai panel tham khảo rồi **Lưu nháp**. Thêm **Lấy cao răng** với số lượng 1, để trống phạm vi. **Kiểm tra & hoàn tất → Hoàn tất khám**. Chuyển Thu ngân, mở chi tiết `PK-101`, lập hóa đơn **250.000 ₫**. Chọn Tiền mặt và nhập `300.000`. Tiền thừa là **50.000 ₫**. Sau xác nhận, hóa đơn xuất hiện trong Lịch sử thanh toán.
2. **Trám hai răng.** Mở `PK-102` Nguyễn Thảo Vy. Thêm **Trám răng**, chọn **16** và **26**. Chọn Sâu răng cho 16 và Răng mẻ cho 26, sau đó thêm vào lượt khám. Số lượng là **2**, tạm tính **700.000 ₫** và ô chẩn đoán bổ sung hai dòng. Hoàn tất khám, chuyển Thu ngân để xem khoản **700.000 ₫**.
3. **Phác đồ 24 triệu, hoàn thành đợt 3.** Mở `PK-103` Lê Hoàng Nam. Trong dịch vụ, chọn **Chỉnh nha**, phạm vi Hai hàm và nguồn **Thuộc đợt Tinh chỉnh khớp cắn**. Mở phác đồ, kiểm tra hai đợt đã thu 12 triệu, rồi **Đánh dấu hoàn thành đợt 3**. Tại Kiểm tra & hoàn tất, có thể tạo đề xuất 10/12–15/12/2026 cho đợt 4 và dịch vụ Chỉnh nha. Hoàn tất phiếu, Thu ngân nhận **6.000.000 ₫**. Lập hóa đơn, chọn Chuyển khoản, đánh dấu đã đối chiếu rồi xác nhận. Hai vai trò đều hiển thị đã thu **18.000.000 ₫** và số dư **6.000.000 ₫**. Đợt 4 vẫn Chưa đến hạn.
4. **Một đợt qua hai lần đến.** Mở `PK-103`, thêm Chỉnh nha trong gói như trên. Hoàn tất phiếu mà chưa đánh dấu hoàn thành đợt 3. Thu ngân chưa có khoản mới. Quay về Nha sĩ, xem phiếu `PK-103`, chọn **Mô phỏng lần đến tiếp theo**. Bắt đầu phiếu mới và xem đợt 3 tiếp tục điều trị. Đánh dấu hoàn thành đợt và hoàn tất phiếu mới. Phác đồ có hai phiếu thuộc cùng đợt. Khoản **6.000.000 ₫** gắn với phiếu cuối.
5. **Hóa đơn có dịch vụ ngoài gói.** Với `PK-103`, thêm Chỉnh nha trong gói rồi thêm Lấy cao răng **ngoài gói**. Hoàn thành đợt 3 và hoàn tất khám. Trong Thu ngân, chọn **Theo phác đồ** hoặc tìm theo SĐT **0900000023**. Hóa đơn gồm **6.000.000 ₫** theo đợt và **250.000 ₫** ngoài gói, tổng **6.250.000 ₫**. Sau thu, đã thu trong phác đồ là **18.000.000 ₫**, số dư **6.000.000 ₫**.
6. **Chống lỗi nghiệp vụ.** Với Trám răng, kiểm tra nút thêm bị khóa trước khi chọn răng. Thêm dịch vụ rồi bỏ, số tiền giảm và chẩn đoán từ tình trạng răng còn giữ. Sửa tình trạng trong dialog rồi đóng mà chưa lưu, chẩn đoán trở lại dữ liệu đã lưu. Gõ một dòng giống dòng tự sinh, phần bổ sung không lặp dòng. Trong đợt 3, thử bỏ đánh dấu hoàn thành trước khi chốt. Sau khi chốt, phiếu chỉ đọc. Hóa đơn đã lập chỉ cho xác nhận thanh toán một lần. Nha sĩ và Thu ngân có hành động riêng theo vai trò.

### Thử thêm phác đồ chưa có giá

Từ `PK-101`, chọn **Tạo phác đồ**, lưu nháp, thêm ít nhất hai đợt rồi **Bắt đầu điều trị**. Chọn đợt thứ nhất cho lượt này, thêm dịch vụ trong gói, đánh dấu hoàn thành đợt và hoàn tất phiếu. Thu ngân hiển thị **Chờ chốt giá**. Chọn **Chốt giá & phân bổ**, nhập tổng và giá từng đợt. Tổng phân bổ phải khớp hoàn toàn thì mới lập được hóa đơn. Khả năng chốt giá sau khi đã hoàn thành chuyên môn là một quyết định mô phỏng cần duyệt.

## Tệp và ảnh xem nhanh

- `index.html`, `styles.css`, `app.js` và `model.js` chạy prototype.
- `kiem-thu.cjs` kiểm thử quy tắc và thao tác qua Chrome/Edge đã cài, dùng Node.js 24. Chạy từ thư mục prototype bằng `node kiem-thu.cjs`. Thêm `--model-only` để chỉ kiểm thử mô hình.
- Ảnh từ các kịch bản trình duyệt nằm trong thư mục `screenshots`.
