# Bàn giao thiết kế V4

Prototype HTML chạy độc lập trong Chrome hoặc Edge với dữ liệu giả lập. Các thay đổi nằm trong thư mục này. Bản Swing, Entity, BUS, DAO và SQL Server giữ nguyên trong giai đoạn duyệt thiết kế.

## Đối chiếu bản Swing với thiết kế V4

| Phần đang có | V4 đề xuất | Tác động khi được duyệt |
|---|---|---|
| `PhacDoPanel` tạo nháp trước và mở form thêm từng đợt. | Một dialog chỉnh thông tin chung và toàn bộ đợt, lưu một lần. | Dùng một model form có các đợt tạm. `KeHoachDieuTriBUS` xác thực và lưu nguyên tử trong một giao dịch. Dùng lại ràng buộc phác đồ, thứ tự và các bảng liên kết từ script 09/12. |
| Nha sĩ có nút bắt đầu điều trị ngay sau khi lập đợt. | Lưu và chuyển **Chờ xác nhận chi phí**. Lễ tân xác nhận thỏa thuận rồi hệ thống mới mở điều trị theo gói. | Thêm trạng thái chờ trong enum và CHECK, bổ sung quyền chuyển trạng thái và hàng chờ ở GUI/BUS/DAO. Rà soát phác đồ đang điều trị hiện có trước khi áp chính sách mới. |
| `TaiChinhKeHoachPanel` cho Lễ tân nhập giá và phân bổ. | Giá theo bảng giá được duyệt. Lễ tân phân bổ trong chính sách, ghi đồng ý và người xác nhận. | Bổ sung danh mục gói, phạm vi dịch vụ và tham chiếu phiên bản giá hoặc giá đã phê duyệt. Lưu thỏa thuận, phân bổ và chuyển trạng thái trong một transaction. Dùng chứng từ hiện có để tính số đã thu. |
| Sơ đồ FDI, lịch sử và nguồn thu trong/ngoài gói đã có trong BUS/DAO. | Giữ FDI theo dịch vụ, giảm nút và yêu cầu chọn nguồn rõ ràng. | Giữ trạng thái chốt phiếu và bảng vị trí răng. Kiểm tra dịch vụ được gói bao gồm và thuộc đợt đã chọn, tránh tính phí hai lần. |
| `DeXuatTaiKhamBUS` đã nối đề xuất, lịch và phiếu mới. | Hàng chờ tái khám do Lễ tân xử lý. Đợt hiện hành có thể nối nhiều lượt. | Dùng lại logic tìm giờ trống/tiếp nhận SQL hiện có. Phân biệt trạng thái đề xuất và lịch trên thẻ đợt. Tôn trọng ca thực tế và kiểm tra khoảng giờ ở BUS. |
| `ThuNganBUS` lấy khoản đợt từ phiếu chốt, gom phí ngoài gói, khóa thu trùng. | Dùng tiếp các quy tắc đó với cổng thỏa thuận và giá đã duyệt. Hóa đơn hai cột, số dư phác đồ tách khỏi tiền lượt. | Kiểm tra đủ điều kiện từ thỏa thuận trước khi tạo khoản theo đợt. Kiểm tra cùng transaction các khóa một hóa đơn/phiếu và một thanh toán/hóa đơn. Bảo toàn hóa đơn và phân bổ lịch sử. |

Nếu triển khai, cần model lưu phạm vi và số buổi dự kiến theo đợt, gói chính, phiên bản giá tham khảo, thỏa thuận đã xác nhận và lịch sử thay đổi giá. ERD có thể tái sử dụng `KeHoachDieuTri`, `DotDieuTri`, `DotDieuTriPhieuKham`, `KhoanThuKeHoach` và bổ sung bảng giá gói/thỏa thuận sau khi chốt chi tiết. Đề xuất này là phân tích cấu trúc, chưa có migration.

## Các điểm cần duyệt trước khi triển khai

- **Phạm vi giá và duyệt ngoại lệ.** Demo có hai gói đã định giá và một gói chờ duyệt. Cần chốt ai duyệt, mức điều chỉnh hợp lệ và cách lưu lý do, nguồn giá, thời điểm hiệu lực.
- **Dịch vụ đã làm trước thỏa thuận.** Demo xử lý các dịch vụ đã thực hiện như khám lẻ và giữ lịch sử. Cần chốt nghiệp vụ kế thừa nếu phòng khám muốn chuyển khoản khám lẻ đã thu thành tín dụng của gói, hoặc bảo lưu các phác đồ đang hoạt động khi nâng cấp.
- **Sau khi đã ký.** Demo khóa chỉnh sửa trực tiếp giá, phân bổ và các đợt. Chỉnh gói, dừng có hoàn tiền hoặc sửa thỏa thuận đã ký cần luồng điều chỉnh và lưu vết riêng nếu được duyệt.
- **Tái khám và thanh toán.** Ca mô phỏng 08:00–12:00, khung giờ lưới 15 phút. Có thể tiếp nhận lịch tương lai để thử cùng phiên. Chuyển khoản chỉ mô phỏng mã, số tiền và đối chiếu thủ công; dữ liệu thực tế, SePay, QR ngân hàng và PDF nằm ngoài lần duyệt này. Bộ chọn ngày gốc của trình duyệt hiển thị theo thiết lập hệ điều hành, còn các bảng và bản tổng hợp dùng dd/MM/yyyy.
- **Khóa giao diện và tranh chấp.** Prototype mô phỏng một nha sĩ, chế độ chuyển vai trò để test và lưu trong bộ nhớ/localStorage khi trình duyệt cho phép. Quyền thực tế, xử lý đồng thời, điều kiện ca và audit cần kiểm chứng ở BUS/DB khi triển khai.

## Kiểm thử và ảnh

Chạy `node docs/ux-prototypes/dentaflow-redesign-v4/kiem-thu.cjs` từ thư mục project. Cờ `--model-only` chạy bộ nghiệp vụ không mở trình duyệt. Dùng biến `DENTAFLOW_CHROME` nếu cần chỉ định Chrome hoặc Edge.

- **7 nhóm nghiệp vụ đạt**, bao phủ A–E, gồm lưu nguyên tử, sai phân bổ, chưa đồng ý, khóa giá, hai lượt cùng đợt, thu ngoài gói, không thu trùng và giá cần duyệt.
- **5 nhóm tương tác Chrome đạt**. Trình duyệt mở trực tiếp từ `file://` và kiểm tra qua cả ba vai trò. Form tạo phác đồ được kiểm tra ở 1366×768 và 1920×1080. Không ghi nhận lỗi JavaScript trong các kịch bản này.
- Ảnh chính gồm [form tạo phác đồ](screenshots/04-tao-phac-do-1366.png), [chi tiết phác đồ](screenshots/06-chi-tiet-phac-do-1366.png), [tư vấn và phân bổ](screenshots/08-tu-van-phan-bo-1366.png) và [hóa đơn theo đợt](screenshots/11-hoa-don-theo-dot-1366.png).
