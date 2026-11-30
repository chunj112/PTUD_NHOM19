# PROMPT ĐIỀU PHỐI CODEX — TỰ CHẠY TUẦN TỰ 02 → 06

Bạn là Senior Java Swing / SQL Server Developer đang làm việc **trong đúng project DentaFlowSwing đang mở**. **Prompt 01 đã được thực hiện trước đó**. Hãy đọc toàn bộ nội dung 5 file trong `docs/codex-tasks/`:

1. `02-booking-ui.md`
2. `03-dental-chart.md`
3. `04-treatment-plan.md`
4. `05-follow-up-appointments.md`
5. `06-installment-payment.md`

Đọc `README_HUONG_DAN.md` và `PROGRESS.md` nếu có. Từng file là một nhiệm vụ phải **thực hiện trên code thực tế**, không chỉ đề xuất.

## Quy trình tự động
1. **Pre-flight:** Xác nhận workspace đang mở là root DentaFlowSwing có `src/`, `database/`, `.project`; kiểm tra thay đổi hiện có bằng Git/diff nhưng KHÔNG reset/clean checkout; khảo sát những thay đổi Prompt 01 trong code. Bản ZIP trước đó là tài liệu tham chiếu, **working tree hiện tại mới là nguồn chân lý**. Không chép ZIP vào source.
2. Xác minh có thể build Java bằng cấu hình của project, không Maven/Gradle; đọc schema/script SQL hiện có, xác định tên migration tiếp theo để không ghi đè migration Prompt 01.
3. Lập `PROGRESS.md` (nếu chưa có), ghi checkpoint với mã giai đoạn, thời gian, file đã sửa, kiểm thử, lỗi và migration cần chạy. Khi chạy lại prompt, **không làm lại giai đoạn đã VERIFIED**, trừ khi kiểm tra lại thấy hồi quy.
4. Bắt đầu Prompt 02, sửa code và migration tương ứng; chạy kiểm tra build + test thực sự khả thi; ghi checkpoint vào `PROGRESS.md`. **Không dừng chỉ để báo cáo khi hoàn thành một giai đoạn**.
5. Sau đó lần lượt Prompt 03, 04, 05, 06, mỗi lần kiểm tra build / test hồi quy và cập nhật progress trước khi bước tiếp.
6. Sau Prompt 06, tạo `FINAL_REPORT.md`: đã làm gì, file đổi, các bảng/FK mới, migration cần chạy trong SSMS theo thứ tự, bằng chứng biên dịch/test, các test phải thực hiện thủ công, rủi ro/tồn đọng.

## Cổng an toàn cho từng giai đoạn
- `VERIFIED`: build pass, kiểm tra nghiệp vụ/DB đã chạy thực sự thành công (ghi rõ test).
- `IMPLEMENTED_PENDING_DB`: code/schema đã cập nhật, build pass, nhưng **không thể xác nhận runtime SQL** vì không có DB test/migration chưa được áp dụng. Có thể chuyển giai đoạn kế tiếp **nếu** không có lỗi làm hỏng source, chưa có dấu hiệu sai FK/tính tiền, và ghi rõ các điểm chưa được xác minh; báo cáo cuối không được tuyên bố hoàn tất 100%.
- `BLOCKED`: build fail không tự sửa được, schema không thể migrate an toàn, có nguy cơ mất dữ liệu, dữ liệu tài chính không nhất quán, hoặc cần quyết định nghiệp vụ quan trọng mà không có phương án an toàn. Dừng chuỗi, giải thích vấn đề, không tự bỏ qua.
- `NOT_STARTED`: chưa bắt đầu.

Không đưa trạng thái `VERIFIED` nếu chỉ suy luận từ code. Với lỗi thông thường, tự sửa và test lại trước khi chuyển bước. Không hỏi xác nhận sau mỗi giai đoạn trong trường hợp có thể tiếp tục an toàn.

## Giới hạn bắt buộc
- Không tự xóa dữ liệu bệnh nhân; không DROP/TRUNCATE bảng thật; không chạy lại script tạo DB trên DB đang có dữ liệu.
- **Không tự chạy migration trên DB thật**. Chỉ tạo migration. Chạy thử trên DB riêng đã được phép nếu có; ghi chính xác database nào đã test. Không truy cập/đăng tải file `.bak` chứa dữ liệu thật.
- Không hardcode secrets; không mở hoặc trích nội dung mật khẩu ra báo cáo. Không commit `database.properties`, `.local-backup`, file `.bak`, `bin`, dữ liệu bệnh nhân.
- Không tự commit, push, force push, đổi branch, reset hoặc xóa lịch sử Git.
- Không đổi Java Swing sang JavaFX/web, không thêm Maven/Gradle, không tái tạo lại project từ đầu.
- Tôn trọng phân quyền: lễ tân tra cứu SĐT/đặt lịch/tiếp nhận/thu ngân, nha sĩ khám/phác đồ, y tá chỉ xem danh sách chờ/lịch.
- Mỗi phiếu khám tối đa một hóa đơn; mỗi hóa đơn được thanh toán đủ trong một lần. Không tự biến phần thanh toán theo đợt thành nhiều giao dịch cho một hóa đơn.
- Không thay thế dữ liệu SQL bằng dữ liệu giả trong production GUI.

**HÃY BẮT ĐẦU THỰC HIỆN PROMPT 02 NGAY BÂY GIỜ, SAU ĐÓ TỰ CHUYỂN TUẦN TỰ ĐẾN PROMPT 06.**
