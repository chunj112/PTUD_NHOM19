# Hướng dẫn dùng bộ 5 prompt tiếp theo của DentaFlowSwing

## Bộ file gồm
- `00-CODEX-ORCHESTRATOR.md`: một lệnh điều phối cho Codex.
- `02-booking-ui.md`: tối ưu đặt lịch, chuyển dịch vụ dự kiến sang nha sĩ.
- `03-dental-chart.md`: sơ đồ răng 32 răng và liên kết dịch vụ với răng.
- `04-treatment-plan.md`: phác đồ/đợt điều trị nhiều buổi.
- `05-follow-up-appointments.md`: nha sĩ đề xuất tái khám, lễ tân đặt lịch.
- `06-installment-payment.md`: thu tiền theo đợt, giữ một hóa đơn/buổi.
- `PROGRESS.md`: nhật ký Codex cập nhật sau mỗi chặng.

## Cài trên Windows
1. Đóng/cất bản ZIP source cũ; không giải nén lại source cũ đè project đã làm Prompt 01.
2. Tìm thư mục **project thực tế đang mở trong Codex/Eclipse**, có `src`, `database`, `.project` (ví dụ `D:\HK5\PTUD\Code\PTUD_NHOM19` hoặc `D:\HK5\PTUD\Code\DentaFlowSwing`). Không đoán tên folder nếu máy đã đổi.
3. Giải nén `DentaFlow_Codex_Prompts_02-06.zip`. Bên trong có thư mục `docs/codex-tasks`.
4. Chép/merge **chỉ** `docs/codex-tasks` vào root project; không ghi đè thư mục `src`, `database`, `.git`, `.project`.
5. Kiểm tra tồn tại đường dẫn `<project-root>/docs/codex-tasks/02-booking-ui.md` và đầy đủ các file khác.
6. Mở lại **cùng cuộc trò chuyện Codex đã chạy Prompt 01** và chắc chắn workspace/path Codex trỏ đúng project hiện tại.
7. Dán toàn bộ `00-CODEX-ORCHESTRATOR.md` vào ô chat Codex, gửi **một lần**. Hoặc dùng lệnh ngắn ở cuối tài liệu này.
8. Codex phải đọc và thực hiện tuần tự 02→06, cập nhật `PROGRESS.md`/`FINAL_REPORT.md`. Kiểm tra nội dung tiến độ sau mỗi lần truy cập; các thay đổi SQL trên DB thật vẫn phải tự kiểm tra/chạy thủ công theo hướng dẫn migration.

## Lệnh ngắn để dán vào Codex

```text
Prompt 01 đã chạy xong. Hãy mở và đọc đầy đủ docs/codex-tasks/00-CODEX-ORCHESTRATOR.md trong root project DentaFlowSwing hiện tại. Sau đó THỰC HIỆN tuần tự Prompt 02→06 theo đúng file, cập nhật PROGRESS.md, build/test ở mỗi chặng và tự chuyển chặng khi không có blocker. Không ghi đè thay đổi Prompt 01, không tự chạy migration trên DB thật, không commit/push, không giả nhận test PASS. Chỉ dừng nếu BLOCKED hoặc đã hoàn thành Prompt 06 và FINAL_REPORT.md.
```

## Nếu Codex bị ngắt/quá giới hạn phiên
Gửi trong **cùng** conversation:

```text
Hãy đọc docs/codex-tasks/PROGRESS.md và working tree hiện tại; kiểm tra lại kết quả đã có, KHÔNG làm lại giai đoạn VERIFIED. Tiếp tục từ giai đoạn đầu tiên NOT_STARTED / IMPLEMENTED_PENDING_DB chưa hoàn thiện theo 00-CODEX-ORCHESTRATOR.md. Giữ các quy tắc an toàn, cập nhật PROGRESS.md và tiếp tục tuần tự.
```

## Các bước bạn cần thực hiện thủ công
- Sao lưu bản đang chạy và DB SQL Server trước migration; sử dụng DB thử nghiệm nếu có.
- Chạy **script migration Codex tạo** theo thứ tự trong SSMS sau khi đọc kỹ; nếu cần xác nhận từ bạn, Codex phải dừng ở điểm rủi ro.
- Kiểm thử GUI thực tế sau mỗi chặng quan trọng: lịch, sơ đồ răng, tái khám, thu ngân; đối chiếu với kết quả SQL.
- Chỉ commit/push khi đã review file thay đổi, không commit `database.properties`, `.local-backup`, `.bak`, `bin` hoặc dữ liệu cá nhân.

## Lưu ý
- Thư mục này chỉ chứa **tài liệu prompt**, không chứa source code, thư viện JAR hoặc database thật.
- Tên phương thức/SQL ở mỗi prompt là **đầu mối từ ZIP mốc trước Prompt 01**; Codex phải xác minh trạng thái thực của code hiện tại.
- Prompt 06 **không** có nghĩa chia một hóa đơn thành nhiều khoản trả: mỗi lần khám có hóa đơn riêng, được thanh toán đủ một lần; phác đồ có các khoản thu theo từng đợt.
- Chạy chuỗi trong một lượt Codex dài có thể gặp giới hạn context, phiên hoặc quyền thao tác; `PROGRESS.md` giúp tiếp tục nếu bị gián đoạn. Không có gì bảo đảm Codex sẽ tự chạy không gián đoạn trong mọi môi trường.
