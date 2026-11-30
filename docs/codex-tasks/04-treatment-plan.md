# PROMPT 04 — Quản lý phác đồ điều trị nhiều buổi

## Mục tiêu và ranh giới
Tiếp tục trên **working tree hiện tại sau Prompt 03**. Phát triển nghiệp vụ một bệnh nhân có thể có nhiều **phác đồ/kế hoạch điều trị**; mỗi kế hoạch có các **đợt/buổi dự kiến**. Nha sĩ lập, chỉnh sửa hợp lệ, theo dõi tiến độ, xem mối quan hệ với lần khám. Không viết lại phần tiếp nhận/phiếu khám, không làm thanh toán theo đợt tại bước này.

Nền tảng gốc có `BenhNhan`, `HoSoBenhAn` (một bệnh nhân–một hồ sơ), `PhieuKham` (mỗi lượt đến một phiếu), `LichHen`, `ChiTietPhieuKham`. Giữ các bảng và quan hệ đã hoạt động. Trước khi sửa, đọc `docs/codex-tasks/PROGRESS.md`, kiểm tra build, migration đã tạo nhưng chưa áp dụng, đối chiếu source với schema thực tế.

## A. Quy tắc nghiệp vụ bắt buộc
1. **Một bệnh nhân có thể có N kế hoạch điều trị**; mỗi kế hoạch thuộc đúng một bệnh nhân, được lập bởi nha sĩ, có thể gắn phiếu khám khởi tạo. Hồ sơ bệnh án vẫn tách riêng; không đưa cả kế hoạch vào một cột JSON hay chuỗi của `HoSoBenhAn`.
2. **Một kế hoạch có N đợt điều trị** có thứ tự. Mỗi đợt có tên, mô tả công việc, dịch vụ/vị trí răng dự kiến nếu có, thời lượng dự kiến, khoảng ngày mong muốn, trạng thái. Các giai đoạn kéo dài nhiều tháng không cần tạo lịch hẹn giả ngay lúc lập kế hoạch.
3. Không mặc định rằng toàn bộ các đợt đều phải thực hiện; nha sĩ có thể điều chỉnh kế hoạch theo diễn biến lâm sàng. Những đợt hoàn thành giữ nguyên bằng chứng đã khám, không sửa ngược chẩn đoán và hóa đơn.
4. Quyền quản lý nội dung lâm sàng thuộc nha sĩ. Lễ tân có thể **xem thông tin cần thiết để đặt tái khám**, nhưng không sửa chẩn đoán/phác đồ. Y tá chỉ xem lịch/chi tiết ca theo phân quyền hiện tại.
5. `KeHoachDieuTri` khác `PhieuKham`: kế hoạch là dự kiến dài hạn; mỗi lần đến vẫn tạo `PhieuKham` mới, ghi kết quả thực tế. Không tự đánh dấu đợt hoàn thành chỉ vì lịch hẹn đã tạo.
6. Tạo trạng thái rõ nghĩa, ví dụ kế hoạch: `NHAP`, `DANG_THUC_HIEN`, `TAM_DUNG`, `HOAN_THANH`, `DA_HUY`; đợt: `CHUA_LEN_LICH`, `DA_LEN_LICH`, `DANG_THUC_HIEN`, `HOAN_THANH`, `BO_QUA`. Điều chỉnh theo enum/code thực tế, tránh 2 tên chỉ cùng trạng thái. Có bảng chuyển trạng thái hợp lệ trong BUS và CHECK phù hợp trong SQL.
7. Đợt đã có lần khám/hóa đơn liên kết không được xóa vật lý; dùng trạng thái/điều chỉnh có giải thích. Không để một phiếu khám của bệnh nhân A được gắn với kế hoạch của bệnh nhân B.

## B. Database và Entity
1. Tạo migration mới, **không reset DB**; bảng tối thiểu:
   - `KeHoachDieuTri`: `maKHDT`, `maBN` FK, `maNhaSiLap` FK, `maPhieuKhamKhoiTao` nullable FK, tên kế hoạch, mục tiêu/chẩn đoán liên quan (không sao chép toàn bộ bệnh án), ngày lập, bắt đầu, kết thúc dự kiến nullable, chi phí **dự kiến** nullable, trạng thái, ghi chú, thời điểm cập nhật.
   - `DotDieuTri`: `maDot`, `maKHDT` FK, `thuTu`, tên/nội dung, `maDV` dự kiến nullable, thời lượng phút, từ/đến ngày dự kiến nullable, trạng thái, `maPhieuKhamThucHien` nullable FK, ghi chú, chi phí **dự kiến** nullable. Ràng buộc `UNIQUE(maKHDT, thuTu)` và các CHECK tích cực.
2. Phiên bản đầu có thể giới hạn **mỗi đợt ứng với tối đa một phiếu khám thực tế**; làm rõ giới hạn trong UI/tài liệu. Nếu source hiện có phù hợp mô hình khác, phải chọn một mô hình nhất quán; không tạo liên kết 1:N mơ hồ.
3. Với FK cross-table, BUS phải xác minh mã bệnh nhân/nha sĩ/phiếu khám khớp, kể cả khi FK độc lập tự nó chưa kiểm soát được quan hệ chéo. Áp dụng transaction cho lưu nhiều đợt.
4. Không dùng `FLOAT/DOUBLE` cho tiền; dùng `DECIMAL(19,2)` và `BigDecimal`. **Chưa ghi nhận doanh thu hoặc tiền đã thu** trong bảng kế hoạch ở bước này; phần thanh toán thật thuộc Prompt 06.
5. Tạo `KeHoachDieuTri` / `DotDieuTri` Entity, DAO, BUS theo cấu trúc hiện có. Không nhét SQL vào Swing. Có query lịch sử kế hoạch theo SĐT/bệnh nhân (nội bộ dùng `maBN`, lễ tân tra cứu vẫn bằng SĐT).
6. Nếu cần liên kết vị trí răng/dịch vụ dự kiến vào đợt, sử dụng mô hình rõ ràng; không dùng chuỗi ngăn cách dấu phẩy nếu còn cần tính năng truy vấn theo răng. Với phạm vi nhỏ có thể giữ phần mô tả, nhưng phải nói rõ giới hạn thay vì giả mạo dữ liệu có cấu trúc.

## C. GUI/UX
1. Trong `KhamBenhGUI`, bổ sung tab **Phác đồ điều trị** hoặc panel tương ứng, giữ nguyên các tab khác. Header cố định bệnh nhân, mã phiếu, cảnh báo dị ứng.
2. Hiển thị danh sách kế hoạch của bệnh nhân: tên, nha sĩ, trạng thái, ngày bắt đầu, tiến độ số đợt hoàn thành/tổng đợt; không đánh đồng tiến độ đợt với phần trăm hồi phục lâm sàng.
3. Form tạo/sửa kế hoạch: tên, mục tiêu, ngày dự kiến, thêm/sắp xếp đợt, dịch vụ dự kiến, thời lượng, ghi chú. Có nút Lưu nháp / Bắt đầu / Tạm dừng / Hoàn tất phù hợp quyền và trạng thái.
4. Khi mở đợt, hiển thị lịch hẹn hoặc phiếu khám thực tế nếu đã liên kết, và không cho sửa/xóa một đợt đã hoàn tất có dữ liệu khóa.
5. Giữ giao diện gọn trên laptop: bảng đợt + bảng chi tiết hoặc dialog; có empty state và validation trường dữ liệu, tiếng Việt, màu theme hiện có.

## D. Tích hợp và giới hạn giai đoạn
- Không tự tạo `LichHen` cho tất cả đợt; chỉ lưu lịch dự kiến, lịch thực tế sẽ triển khai trong Prompt 05.
- Không tự tạo hóa đơn, dòng thanh toán, hoặc số tiền còn lại. Chi phí ở đây chỉ là **ước tính**.
- Vẫn giữ `PhieuKham` riêng cho mỗi lần đến, không biến một phác đồ thành một phiếu khám kéo dài nhiều tháng.
- Với bệnh nhân không có kế hoạch điều trị, toàn bộ luồng khám thông thường vẫn hoạt động như trước.
- Với liệu trình chỉnh nha dài hạn, không tự cài số buổi, chi phí, tần suất như chỉ định y khoa chuẩn; cho nha sĩ nhập giá trị phù hợp từng bệnh nhân.

## E. Kiểm thử
- Tạo kế hoạch cho bệnh nhân, lưu nhiều đợt, reload giữ thứ tự và trạng thái.
- Một bệnh nhân có hai kế hoạch, bệnh nhân khác không xem/sửa nhầm kế hoạch.
- Sửa/xóa đợt chưa thực hiện hợp lệ; từ chối sửa/xóa đợt đã hoàn tất.
- Không tự tạo phiếu khám/hóa đơn khi lập kế hoạch.
- Hoàn tất một đợt phải liên kết đúng phiếu khám thực tế và đúng bệnh nhân; không trùng phiếu giữa các đợt trái quy tắc.
- Kiểm tra bệnh nhân không có kế hoạch, user không có quyền, DB lỗi giữa transaction.
- Build Java; test SQL trên DB thử nghiệm khi thật sự kết nối được.

## F. Bàn giao
Ghi vào `PROGRESS.md`: file sửa, schema bổ sung, quan hệ, validation/trạng thái, test PASS/FAIL/NOT_RUN, migration pending, các giới hạn. Chỉ chuyển Prompt 05 khi build pass và không còn blocker tính toàn vẹn. Nếu SQL chưa thể chạy, ghi `PENDING_DB_VALIDATION`. Không commit/push hay tự chạy migration trên DB thật.
