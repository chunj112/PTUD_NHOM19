# Kiểm tra bắt buộc trên database thử nghiệm và GUI

Các kiểm tra dưới đây còn pending. Bộ test bảng `#` không kiểm chứng FK thật, thao tác native hoặc hai kết nối cùng lúc.

## Chuẩn bị

1. Dùng database/instance thử nghiệm đã được nhóm cho phép; quản trị viên tự sao lưu và chạy migration theo FINAL_REPORT. Không chạy lại 01 trên DB có dữ liệu.
2. Cấu hình local, JDK21, Eclipse Refresh/Clean. Giữ giờ hệ thống, tạo ca hợp lệ qua giao diện. Mọi thao tác chuyên môn phải trong ca.
3. Dùng bệnh nhân test không phải thông tin thật. Không cần token ngân hàng; chuyển khoản vẫn xác nhận thủ công sau đối chiếu.

## Kịch bản chính

| Bước | Kết quả cần đối chiếu |
|---|---|
| Lễ tân tra SĐT trống/sai/không có/đã có | Không tải tất cả bệnh nhân; thông tin cũ không quay lại khi query chậm |
| Tìm tên dịch vụ, chọn một/nhiều dịch vụ | Giá chỉ tham khảo; tổng thời lượng và kết thúc đúng; dịch vụ đủ dài trong ca |
| Đặt, sửa, hủy mềm; đặt lại cùng giờ | Không tự xung đột chính lịch sửa; lịch hủy không chiếm giờ; lịch cũ còn khi lọc Đã hủy |
| Nhấn Lưu hai lần / ngắt mạng trước ghi | Không ghi trùng; lỗi giữ input; thành công reset form và giữ bộ lọc điều hướng |
| Tiếp nhận người mới / người đã có | Tạo hồ sơ lâu dài đúng một lần; tạo phiếu mới + STT trong transaction; không tiếp nhận trùng |
| Y tá và nha sĩ làm mới danh sách | Đúng phòng/ca/quyền; y tá không thay trạng thái; nha sĩ chỉ một phiếu đang khám |
| Mở dịch vụ đăng ký | Chưa phát sinh chi tiết thực hiện/hóa đơn; chỉ Thêm vào phiếu + Lưu mới ghi |
| Lưu/đổi xác nhận dịch vụ, xóa DV001 | Không tự thêm lại; chưa xác nhận không được thu; hoàn tất/hóa đơn khóa sửa |
| Ghi hai răng, liên kết một dòng dịch vụ | Răng đúng FDI, một/nhiều/bỏ chọn, số lượng không tự đổi, tổng tiền đúng |
| Xem sơ đồ lần khám cũ / bệnh nhân khác | Lần cũ chỉ đọc, bệnh nhân khác bị chặn; ghi chú cũ giữ nguyên |
| Tạo hai kế hoạch, nhiều đợt | Thứ tự/chi phí dự kiến/lý do bỏ qua đúng; không tạo lịch/hóa đơn tự động |
| Tạo đề xuất trong/ngoài phác đồ | Chưa giữ chỗ; lễ tân tìm SĐT, chọn đề xuất, chọn ca/giờ đúng khoảng |
| Hủy lịch tái khám rồi đặt lại | Một lịch hiệu lực/đề xuất; lịch hủy giữ lại; check-in liên kết đúng đợt qua maLH |
| Bắt đầu/hoàn tất khám tái khám | Đợt chuyển đang thực hiện/hoàn thành theo phiếu; không tự hoàn thành cả kế hoạch |

## Kịch bản tài chính

1. Nha sĩ tạo kế hoạch đang thực hiện. Lễ tân mở **Thu ngân → Chi phí phác đồ**, tìm SĐT, chốt giá 24.000.000; thêm khoản 6.000.000 và sáu khoản 3.000.000. Đây là dữ liệu kiểm thử, không phải giá/chỉ định y khoa.
2. Kiểm tra tổng khoản không vượt giá gói. Giá đã chốt/khoản đã lưu không có chức năng sửa ghi đè. Khoản tương lai không tự vào hóa đơn.
3. Ở nha sĩ: chọn kế hoạch, chọn dòng dịch vụ rồi **Đưa vào gói đã chọn**. Thêm dịch vụ ngoài gói riêng. Hoàn tất khám.
4. Lễ tân chọn phiếu: phần dịch vụ trong gói có phí buổi bằng 0; chọn rõ khoản đến hạn. Lập hóa đơn có dịch vụ ngoài gói + khoản thu, kiểm tra tổng trước khi xác nhận.
5. Chưa thanh toán: khoản phải bị giữ ở hóa đơn đó nhưng “đã thu” vẫn 0. Không lập lại hóa đơn của phiếu hoặc dùng khoản ở hóa đơn khác.
6. Thu đủ bằng tiền mặt hoặc chuyển khoản đã đối chiếu. Kiểm tra chứng từ và trạng thái cập nhật cùng transaction. Nha sĩ/y tá không được xác nhận tiền.
7. Sau khi thu ba khoản đầu: **đã thu gói 12.000.000, còn lại 12.000.000**; tiền dịch vụ ngoài gói tính riêng. Giá danh mục thay đổi không đổi hóa đơn cũ.
8. Xuất PDF: hai nguồn dòng xuất hiện rõ, tổng đúng; giữ thông tin phòng khám/lễ tân/nha sĩ/chẩn đoán của bản cũ. Kiểm tra tiếng Việt, nhiều trang, thông báo không có đường dẫn.

## Các kiểm tra kỹ thuật còn thiếu

- FK thật: sai phiếu/bệnh nhân, sai đợt/kế hoạch, xóa dịch vụ có hóa đơn, cascade chỉ liên kết răng; không xóa dữ liệu thật để thử.
- Hai cửa sổ/hai kết nối đồng thời: đặt cùng giờ, đặt cùng đề xuất, bắt đầu hai phiếu, lập hai hóa đơn, thu cùng khoản. Chỉ một giao dịch được nhận.
- Mất kết nối thực tế giữa transaction; không chỉ CHECK giả lập lỗi SQL.
- Native GUI 1366×768/DPI 100–150%: tab, splitter, form, bàn phím, combobox ngày, xác nhận, nút bị khóa và khôi phục khi lỗi.
- Thiếu từng migration: chức năng mới báo tên script cần chạy; luồng cũ đọc dữ liệu không bị tạo dữ liệu giả.
- Đối soát báo cáo doanh thu với chứng từ. Báo cáo “Giá trị dịch vụ” là giá trị lâm sàng, không thay thế doanh thu đã thu.

Chỉ chuyển trạng thái giai đoạn sang VERIFIED sau khi ghi lại bằng chứng những kiểm tra DB/GUI phù hợp trên môi trường thử nghiệm được phép.
