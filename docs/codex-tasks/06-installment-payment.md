# PROMPT 06 — Thanh toán theo từng đợt điều trị, chống thu trùng và kiểm thử tích hợp

## Mục tiêu
Tiếp tục trên **source hiện tại sau Prompt 05**. Bổ sung cơ chế thu tiền theo buổi/đợt cho phác đồ dài hạn (ví dụ chỉnh nha), đồng thời **giữ các nguyên tắc cũ**: một `PhieuKham` có tối đa một `HoaDon`; mỗi hóa đơn được xác nhận thanh toán **một lần và đủ số tiền hóa đơn** (không thêm trả góp trên cùng một hóa đơn). Không thay đổi tiền sử đã thu, không tự xóa hóa đơn hoặc thanh toán đã xác nhận.

Các bảng gốc theo ZIP trước Prompt 01: `ChiTietPhieuKham(maCTPK,maPhieuKham,maDV,soLuong,donGiaApDung)`, `HoaDon` với UNIQUE `maPhieuKham`, `ChiTietHoaDon` có `maCTPK NOT NULL UNIQUE` và snapshot giá, `ThanhToan` có unique một lần thanh toán hợp lệ trên hóa đơn; `ThuNganBUS` và `ThuNganGUI` lập/thu đủ hóa đơn. **Kiểm tra lại schema thực tế đã thay đổi qua Prompt 01–05**.

## A. Phân biệt hai loại khoản thu — bắt buộc
1. **Dịch vụ phát sinh ngoài gói hoặc khám một lần:** lấy từ chi tiết thực hiện hợp lệ của `PhieuKham`, áp dụng giá/số lượng đã duyệt, vào hóa đơn buổi khám.
2. **Khoản thu theo phác đồ có giá tổng thỏa thuận:** là **đợt thu của kế hoạch**, không phải tự động tính lại giá toàn bộ dịch vụ niềng răng ở mỗi lần tái khám. Các đợt có số tiền, thứ tự/ngày dự kiến và có thể gắn đợt điều trị.
3. Không được thu cả **giá gói trọn** lẫn **giá dịch vụ lặp lại bên trong gói** nếu phần dịch vụ đó đã bao gồm trong gói. Phải thể hiện rõ “đã bao gồm trong phác đồ” hoặc “phát sinh ngoài gói” ở BUS và giao diện, không chỉ là text không kiểm chứng.
4. Không tự lấy chi phí **dự kiến** từ Prompt 04 làm doanh thu. Chỉ phản ánh `đã thu` khi có thanh toán thành công, trạng thái hóa đơn hợp lệ.
5. Không tạo dịch vụ giả `DV_THU_DOT` trong danh mục dịch vụ lâm sàng chỉ để xuất hóa đơn; khoản thu phác đồ phải có **nguồn dữ liệu tài chính riêng**.

## B. Mô hình dữ liệu an toàn
1. Bổ sung hoặc làm rõ `KeHoachDieuTri.tongGiaTriThoaThuan` (DECIMAL(19,2), có hiệu lực khi kế hoạch được duyệt) và sự khác nhau giữa **giá dự kiến** và **giá thỏa thuận**. Không cho giảm/sửa giá đã chốt bằng cách ghi đè các đợt đã thanh toán; nếu cần điều chỉnh, ghi nhận nghiệp vụ điều chỉnh có audit và không thay đổi lịch sử.
2. Bổ sung bảng `KhoanThuKeHoach`: mã khoản, `maKHDT`, `maDotDieuTri` nullable, thứ tự/tên, số tiền dự kiến thu, ngày dự kiến, ghi chú, trạng thái nếu thực sự cần. Có FK, CHECK số tiền không âm và quy tắc tổng các khoản được phân bổ không vượt giá trị thỏa thuận nếu không có điều chỉnh hợp lệ. Từng khoản phải có ID ổn định để chống thu trùng.
3. Để **một hóa đơn buổi khám** có cả dòng dịch vụ ngoài gói và dòng thu phác đồ, nghiên cứu migration cho `ChiTietHoaDon` với hai nguồn dòng:
   - Dòng dịch vụ: `maCTPK` như hiện tại.
   - Dòng khoản thu: `maKhoanThu` FK tới `KhoanThuKeHoach`.
   Nếu dùng mô hình này, `maCTPK` cần nullable, thêm `maKhoanThu` nullable, có `CHECK` **đúng một trong hai FK không NULL**, và **filtered UNIQUE** để một khoản thu không xuất hiện trên 2 hóa đơn. Giữ snapshot `tenDichVu`, `soLuong`, `donGiaApDung`, `thanhTien` (đối với khoản thu: `soLuong=1`, `donGiaApDung=soTienDuocDuyet`). Không hủy FK/unique cũ đang có dữ liệu; migrate an toàn, kiểm tra dữ liệu cũ trước/sau.
   - Nếu có phương án khác ít thay đổi hơn nhưng vẫn chuẩn hóa, chứng minh được bất biến tài chính và không cần dịch vụ giả, có thể chọn thay thế và ghi lý do rõ trong báo cáo.
4. Nguồn xác định đã thu phải là **HoaDon + ThanhToan đã thành công** và các dòng `ChiTietHoaDon` tham chiếu tới khoản thu. Không lưu `daThu` dạng số có thể sửa tay trong `KeHoachDieuTri` nếu không có kiểm soát đồng bộ. Công thức: `conLai = tongGiaTriThoaThuan - tongKhoanThuKeHoachDaThanhToan` (và kiểm tra giới hạn); các dịch vụ ngoài gói tính riêng khỏi số dư gói.
5. Không thu một khoản ở hai hóa đơn; nếu hóa đơn của khoản thu **chưa thanh toán** thì không được âm thầm tạo khoản thu mới thay thế hoặc tính đã thu. Nếu cần hủy/điều chỉnh hóa đơn chưa thanh toán, làm qua nghiệp vụ có kiểm tra tham chiếu; không xóa lịch sử thanh toán thành công.
6. Tất cả tiền dùng `BigDecimal` ở Java và `DECIMAL(19,2)` ở SQL Server; không dùng `double/float`. Snapshot giá tại thời điểm lập hóa đơn, không tự thay đổi theo danh mục dịch vụ/giá kế hoạch mới.
7. Không sửa trực tiếp tiền trên form để bypass BUS. Transaction và locking thích hợp khi lập hóa đơn/xác nhận thanh toán; gọi lần hai phải từ chối hoặc idempotent theo đúng contract, không tạo giao dịch trùng.

## C. Luồng nghiệp vụ thanh toán
1. Nha sĩ hoàn tất lần khám, ghi rõ các dịch vụ thực tế trong/ngoài gói; không tự thu tiền tại màn hình nha sĩ.
2. Lễ tân mở màn hình Thu ngân: thấy **thông tin buổi khám**, các dịch vụ ngoài gói, các khoản thu phác đồ **đến hạn hoặc được chọn đúng chính sách**. Không tự đưa khoản chưa đến hạn vào hóa đơn nếu không có chủ đích/phê duyệt.
3. Khi lập hóa đơn, BUS kiểm tra phiếu khám đủ điều kiện, chưa có hóa đơn, các khoản thu được chọn chưa xuất hiện trong hóa đơn khác, tiền hợp lệ; tạo `HoaDon` và `ChiTietHoaDon` trong một transaction.
4. Khi xác nhận thu đủ hóa đơn: giữ hình thức tiền mặt/chuyển khoản hiện tại, cập nhật trạng thái và chứng từ trong transaction; một hóa đơn vẫn một lần thanh toán đủ. Chưa triển khai đặt cọc, hoàn tiền, nhiều lần trả cho một hóa đơn hoặc tích hợp cổng thanh toán trực tuyến.
5. Với phiếu khám **không có phác đồ**, luồng thu ngân và hóa đơn cũ phải hoạt động không đổi.
6. Với phác đồ giá gói nhiều buổi, theo dõi **tổng giá trị, kế hoạch các khoản thu, đã thu, còn lại**, cùng danh sách hóa đơn liên quan và trạng thái chưa thu/đã thu. Không lấy tổng giá dịch vụ khám lặp lại để tính lại giá gói.

## D. UI/UX
- Trong `ThuNganGUI`, phân tách “Dịch vụ phát sinh ngoài gói” và “Khoản thu theo phác đồ”; có dấu nguồn và số tiền rõ. Không thể chọn trùng khoản đã thu/hóa đơn chưa xử lý.
- Trang kế hoạch (Prompt 04) hiển thị tóm tắt tiền: giá trị gói, đã thu, còn lại; nếu không có thỏa thuận giá, hiện “Chưa chốt chi phí”, không hiển thị 0đ như đã thanh toán xong.
- Giữ trạng thái hóa đơn hiện có, thông báo lỗi rõ, không hiển thị enum thô, tiền hiển thị theo VND; quy định tiền làm tròn nhất quán theo `BigDecimal`.
- Không để y tá hoặc nha sĩ thay đổi thanh toán; lễ tân xác nhận thu, quản lý có quyền xem báo cáo theo mô hình hiện tại.

## E. Test tài chính — ưu tiên cao nhất
1. **Ca khám thông thường** không phác đồ: lập hóa đơn và thu như cũ.
2. **Kế hoạch 24.000.000đ**, chia đợt 6 triệu + sáu đợt 3 triệu (dữ liệu minh họa, không phải giá thực tế): thu 3 đợt đầu → `đã thu=12.000.000`, `còn lại=12.000.000`. Một lần chưa trả tiền không được tính `đã thu`.
3. Tái khám chỉnh nha có dịch vụ nằm trong gói: không tự tính thêm giá gốc dịch vụ. Nếu có dịch vụ ngoài gói, hóa đơn chỉ tính khoản ngoài gói và khoản thu phác đồ đã chọn.
4. Không thể lập hai hóa đơn cho một phiếu khám; không thể thu trùng một khoản theo phác đồ; không thể xác nhận một hóa đơn hai lần.
5. Giá danh mục thay đổi sau khi hóa đơn đã trả: không đổi các dòng hóa đơn cũ hoặc `đã thu`.
6. Tổng các khoản theo gói vượt giá đã chốt → từ chối/chờ điều chỉnh có kiểm soát.
7. Lỗi SQL giữa tạo hóa đơn + chi tiết → rollback hoàn toàn; lỗi SQL giữa xác nhận thanh toán + cập nhật trạng thái → rollback.
8. Không sửa/xóa chi tiết đã gắn hóa đơn hợp lệ; kiểm tra phân quyền thu ngân; chỉ dữ liệu dev/test, không giao dịch trên bệnh nhân thật.

## F. Kiểm thử toàn dự án và cập nhật tài liệu
- Chạy đường đi: tìm SĐT → đặt lịch nhiều dịch vụ → tiếp nhận → danh sách chờ y tá → nha sĩ khám → sơ đồ răng → lập phác đồ → đề xuất tái khám → lễ tân đặt lịch → lần khám tiếp → hóa đơn buổi khám → thanh toán đợt → xem lịch sử + số dư.
- Thêm test lỗi: hủy lịch mềm, trùng giờ, 2 nhân viên thao tác đồng thời, cùng dịch vụ nhiều răng, hóa đơn đã thanh toán, thiếu migration.
- Cập nhật README, ERD, Class Diagram/Use Case liên quan nếu dự án có sẵn tài liệu; nếu không có file gốc, tạo ghi chú mô hình để nhóm cập nhật báo cáo, không tự khẳng định đã sửa sơ đồ trong file không tồn tại.
- Viết `docs/codex-tasks/FINAL_REPORT.md` tóm tắt schema, hướng chạy từng migration theo thứ tự, file đổi, kết quả build/test thật, hạn chế và việc bắt buộc kiểm tra thủ công.

## G. Kết thúc
Đánh dấu từng giai đoạn trong `PROGRESS.md` theo bằng chứng thực tế. **Không tự chạy migration trên DB thật**, không DROP/DELETE dữ liệu, không commit/push, không giả khai test PASS. Nếu chưa được chạy SQL trên DB thử nghiệm, ghi `PENDING_DB_VALIDATION` và chỉ tuyên bố code/schema đã chuẩn bị xong, không tuyên bố ứng dụng đã hoàn thiện 100%.
