# Nâng cấp hủy lịch mềm

File `06_HUY_LICH_MEM.sql` bổ sung DA_HUY vào CHECK trạng thái của LichHen. Đặt/sửa/tiếp nhận giữ các liên kết hiện tại. Thao tác Hủy lịch mới đổi trạng thái và giữ các dòng dịch vụ dự kiến để tra cứu.

## Chạy bằng SSMS

1. Đóng các cửa sổ DentaFlow đang thao tác, sao lưu DENTAFLOW_SWING_DB bằng chức năng Back Up của SSMS.
2. Mở file `06_HUY_LICH_MEM.sql`, chọn đúng instance chứa DENTAFLOW_SWING_DB.
3. Execute toàn bộ file. Script tự chọn database, kiểm tra bảng/cột/trạng thái hiện có, rồi thay CHECK trong transaction.
4. Xem kết quả cuối. CK_LichHen_TrangThai phải chứa DA_HUY, is_disabled=0 và is_not_trusted=0. So sánh số lượng lịch theo trạng thái với trước nâng cấp.
5. Eclipse → F5 → Project → Clean, chạy lại KhoiDong.
6. Tạo một lịch thử qua giao diện, hủy lịch đó và xem lại bằng bộ lọc Đã hủy ở Lịch ngày/Lịch tuần. Thử đặt mới đúng khoảng giờ vừa được giải phóng.

Script hỗ trợ chạy lại trên schema phù hợp. Khi có trạng thái ngoài bốn giá trị hỗ trợ, script dừng để người quản trị xác minh. Câu kiểm tra ngày cấp số, mã bệnh nhân, khóa ngoại và dữ liệu khám tiếp tục dùng cấu trúc đang có.

## Cài mới

File 01 hiện đã bao gồm DA_HUY cho database mới. Máy đã có dữ liệu dùng nâng cấp 06. Các file 03/04/05 vẫn dành cho những database còn thiếu các nâng cấp tương ứng trước đó.

Kết quả ngày 25/11/2026 xác minh DB local đang có 3 lịch CHO_XAC_NHAN, 4 lịch DA_DEN và CHECK cũ chưa chứa DA_HUY. Lượt triển khai source đã kiểm tra migration trên bảng # tạm, giữ CHECK của bảng thật ở trạng thái trước nâng cấp. Người quản trị cần thực hiện các bước SSMS trên để bật chức năng hủy mềm trên DB đang sử dụng.


## Nâng cấp các luồng 02–06 (25/11/2026)

Sau schema nền 03/04/05 và hủy mềm 06, đọc và chạy lần lượt các file mới trong SSMS: **07_DICH_VU_THUC_HIEN → 08_SO_DO_RANG → 09_PHAC_DO_DIEU_TRI → 10_DE_XUAT_TAI_KHAM → 11_THANH_TOAN_PHAC_DO**. Đóng ứng dụng, sao lưu bằng công cụ của nhóm và kiểm tra trên database thử nghiệm được phép trước. Không chạy lại 01/02 trên database đang có dữ liệu.

Các file mới chỉ được kiểm thử runtime qua bản ánh xạ sang bảng # tạm; chưa áp dụng trên bảng nghiệp vụ thật. PENDING_DB_VALIDATION vẫn còn cho FK/bảng thường, concurrency và GUI native. Hướng dẫn đầy đủ, quyết định hai nguồn dòng hóa đơn và kết quả kiểm thử ở [FINAL_REPORT](../docs/codex-tasks/FINAL_REPORT.md); checklist thủ công ở [MANUAL_VALIDATION](../docs/codex-tasks/MANUAL_VALIDATION.md).

Cài mới: sau nền 01/02 vẫn cần 07–11. Script 06 đã nằm trong schema 01 nhưng có thể chạy lại phù hợp; DB rất cũ cần đối chiếu 03/04/05. Không nạp demo hoặc reset DB để nâng cấp.

## Nâng cấp luồng Nha sĩ và Thu ngân

Với DB đang dùng, đóng ứng dụng, sao lưu rồi áp dụng các script nâng cấp còn thiếu theo thứ tự. Sau 07–11, chạy **`12_LUOT_KHAM_VA_THU_THEO_DOT.sql`** trong SSMS. Với DB mới, chạy 01/02, sau đó chạy 07–12 theo thứ tự. Mở lại ứng dụng sau khi kiểm tra kết quả SQL.

Script 12 thêm lưu nháp có phiên bản, phạm vi răng của dịch vụ, liên kết nhiều phiếu trong một đợt và thông tin phiếu chốt đợt. Các truy vấn cuối script liệt kê dữ liệu phân bổ lịch sử cần đối chiếu, nếu có. Xem [báo cáo triển khai và các bước xác nhận](../docs/BAO_CAO_TRIEN_KHAI_NHA_SI_THU_NGAN.md).

## Nâng cấp tư vấn và thỏa thuận điều trị V4

Trên DB đang dùng, sao lưu rồi chạy [script 13](13_TU_VAN_VA_THOA_THUAN_DIEU_TRI.sql) trong SSMS sau khi đã chạy script 12. Để cài mới, chạy 01/02 rồi chạy 07–13 theo thứ tự. Kiểm tra đúng database `DENTAFLOW_SWING_DB` trước khi thực thi.

1. Vào **Quản lý → Gói điều trị**. Tạo gói, chọn các dịch vụ bao gồm, nhập giá đã duyệt và bật áp dụng. Có thể để trống giá trong thời gian chờ duyệt.
2. Vào **Nha sĩ → Khám hiện tại → Tạo phác đồ**. Chọn gói và tạo các đợt cùng form, rồi chọn **Lưu & chuyển tư vấn chi phí**.
3. Vào **Lễ tân → Tư vấn điều trị**. Mở hồ sơ, chia tiền theo đợt và xác nhận khi bệnh nhân đồng ý. Tổng phân bổ phải bằng giá gói đã duyệt.
4. Trong lượt khám, liên kết với đợt đang thực hiện. Hoàn tất đợt và chốt lượt để khoản đến hạn xuất hiện ở **Thu ngân**. Dịch vụ ngoài gói được tính riêng trên cùng hóa đơn.

Phác đồ lịch sử tiếp tục dùng dữ liệu giá đã lưu. Script mới bổ sung danh mục, thành phần gói tại thời điểm chuyển tư vấn, người xác nhận thỏa thuận và chi phí theo đợt. Lượt triển khai kiểm thử trên bảng tạm SQL Server. Xác minh khóa ngoại và nâng cấp trên DB thật ở trạng thái `PENDING_DB_VALIDATION`.

## Báo giá phác đồ theo đơn vị V5

Trên database đang dùng, sao lưu và chạy [script 14](14_BAO_GIA_DIEU_TRI_THEO_DON_VI.sql) trong SSMS sau script 13. Với database mới, dùng 01/02 rồi 07–14 theo thứ tự. Script 14 giữ lịch sử giá và hóa đơn của các phác đồ cũ. Kiểm chứng trên database đang sử dụng vẫn ở trạng thái `PENDING_DB_VALIDATION`.

1. Trong **Quản lý → Dịch vụ**, bật dịch vụ dùng thử. Ví dụ, đặt Điều trị tủy đơn vị **Răng**, phạm vi **Chọn răng FDI** và giá **1.000.000 đ**.
2. Từ phiếu đang khám, chọn **Tạo phác đồ**, chọn 16, 26, 36 và đặt **2 buổi dự kiến**. Giá dự kiến là **3.000.000 đ**. Thử chọn 46 và 47 để kiểm tra giá **5.000.000 đ**, rồi bỏ hai răng đó trước khi gửi báo giá.
3. **Lễ tân → Tư vấn điều trị** xác nhận khi bệnh nhân đồng ý. Để thêm răng sau xác nhận, vào **Phác đồ điều trị → Thao tác khác → Bổ sung răng hoặc dịch vụ**. Khoản phát sinh được đặt trong một đợt riêng và xuất hiện lại ở màn tư vấn.
4. Ghi nhận lượt đầu trên răng 16 và để đợt tiếp tục. Tạo đề xuất bằng **Ngày gợi ý**, **Lý do tái khám** và **Đợt cần tiếp tục**. Sau khi chốt lượt đầu, đặt lịch từ đề xuất, tiếp nhận và bắt đầu khám. Kiểm tra hai răng còn lại được điền sẵn trong màn thêm dịch vụ.
5. Sau khi ghi nhận răng 26 và 36, thêm dịch vụ ngoài phác đồ **Lấy cao răng** giá **250.000 đ**. Chốt lượt và đợt. Thu ngân cần thu **3.250.000 đ**, trong đó **3.000.000 đ** được tính vào tiến độ phác đồ.

## Giá theo nhóm răng và phác đồ nhiều buổi

Chạy [script 15](15_GIA_NHOM_RANG_VA_BUOI_DIEU_TRI.sql) trong SSMS sau khi DB đã có migration 14. Sao lưu database và đóng ứng dụng trước khi nâng cấp. Với DB cài mới, sau 01/02 chạy các migration 07–15 theo thứ tự. Script 15 thêm cấu hình giá, đơn giá báo theo răng và liên kết buổi, lịch hẹn, phiếu khám. Các phác đồ đã lưu được đọc theo cấu trúc sẵn có. Bảng giá mới do Quản lý nhập từ ứng dụng.

1. **Quản lý → Dịch vụ**. Mở dịch vụ tính theo răng, bật **Áp dụng giá theo nhóm răng** và nhập giá từng nhóm sử dụng. Ô bỏ trống khiến lựa chọn thuộc nhóm đó chưa thể ghi theo giá chính thức.
2. **Nha sĩ → Khám hiện tại → Phác đồ điều trị**. Tạo phác đồ, chọn phạm vi trên sơ đồ răng rồi thêm hai buổi trong cùng đợt. Bật tùy chọn dùng phiếu hiện tại cho buổi đầu khi lượt khám này có thực hiện điều trị. Lưu nháp để tiếp tục sửa hoặc gửi báo giá cho Lễ tân.
3. Nếu có giá ngoại lệ kèm lý do, **Quản lý → Dịch vụ → Duyệt giá ngoại lệ** xử lý trước. **Lễ tân → Tư vấn điều trị** xác nhận khi bệnh nhân đồng ý. Phiếu đang khám sẽ được gắn vào buổi đầu nếu đã chọn ở bước 2.
4. Hoàn tất lượt đầu. Từ phiếu đã khám, tạo đề xuất cho buổi kế tiếp. **Lễ tân → Đề xuất tái khám** tự tải hàng chờ. Chọn đề xuất, đặt lịch theo giờ và ca còn trống. Nếu lịch bị hủy, chọn lại đề xuất ở trạng thái **Cần đặt lại lịch**.
5. Tiếp nhận lịch mới để tạo phiếu buổi 2. Nha sĩ ghi công việc đã làm, đánh dấu hoàn thành đợt khi đủ phạm vi và đủ buổi rồi hoàn tất phiếu. **Thu ngân** lập hóa đơn với một khoản đợt. Dịch vụ ngoài phác đồ, nếu có, được tính riêng.

Xác minh nâng cấp và khóa ngoại trên các bảng nghiệp vụ vẫn ở trạng thái `PENDING_DB_VALIDATION`. Bộ kiểm thử `tests/ChayPrompt0206.ps1 -SQL` thực hiện kịch bản trên các bảng tạm SQL Server.

## Form phác đồ ba bước

Sau script 15, chạy [script 16](16_BAN_NHAP_PHAC_DO_CHUA_DU_GIA.sql) để bật lưu nháp khi một nhóm răng chưa có giá. Script thay ràng buộc của dòng báo giá để có thể lưu phạm vi răng và số lượng với đơn giá chưa xác định. Cài mới dùng nền 01/02 và các migration 07–16 theo thứ tự. Việc gửi Lễ tân vẫn cần dự toán đầy đủ. Giá ngoại lệ đi qua hàng chờ duyệt của Quản lý.

Vào **Nha sĩ → Khám hiện tại → Phác đồ điều trị**. Điền thông tin chung và chọn thời điểm bắt đầu, thêm dịch vụ vào từng đợt rồi kiểm tra dự toán. **Lưu nháp** và **Gửi xác nhận chi phí** đều đóng form và tải chi tiết phác đồ sau khi lưu thành công. Lịch hẹn cho buổi dự kiến được lưu khi Lễ tân đặt lịch từ đề xuất tái khám.

## Thu theo dịch vụ

Sau script 16, dùng [script 17](17_DICH_VU_THEO_DOI_TRONG_PHAC_DO.sql) nếu database chưa có cột `dbo.DichVu.theoDoiTrongPhacDo`. Sao lưu rồi mở [script 18](18_THU_THEO_DICH_VU.sql). Script 18 dùng database đang chọn ở cửa sổ query trong SSMS. Kiểm tra tên database và cột cần thiết bằng truy vấn đọc sau.

```sql
SELECT DB_NAME() AS DatabaseHienTai,
       COL_LENGTH(N'dbo.DichVu', N'theoDoiTrongPhacDo') AS CotScript17,
       COL_LENGTH(N'dbo.KeHoachDieuTri', N'thuTheoDichVu') AS CotScript18;
```

`CotScript17 = 1` cho biết điều kiện để chạy 18 đã có. `CotScript17 = NULL` kèm sai tên database thì chọn lại database. Nếu đang ở đúng database và truy vấn với tài khoản quản trị vẫn trả về `NULL`, chạy script 17 trước. Sau khi chạy thành công script 18, `CotScript18` trả về `1`.

## Chỉnh nha và hóa đơn phác đồ

Với cài đặt mới, chạy script 01 và 02 trên database mới rồi áp dụng các migration 03–22 theo thứ tự. Với database đang sử dụng, sao lưu, đóng ứng dụng và chạy tiếp từ migration đầu tiên còn thiếu. Script 21 cần schema đến 20. Script 22 chuẩn bị danh mục chỉnh nha và chạy sau 21.

1. Chạy [23 đối soát](23_DOI_SOAT_HOA_DON_PHAC_DO.sql) trước khi nâng cấp và lưu số liệu hóa đơn, giao dịch theo phiếu.
2. Chạy [21 cấu trúc](21_CHINH_NHA_HOA_DON_PHAC_DO.sql) rồi [22 danh mục](22_SEED_DICH_VU_CHINH_NHA.sql).
3. Chạy lại [23 đối soát](23_DOI_SOAT_HOA_DON_PHAC_DO.sql) trước khi phát sinh nghiệp vụ mới. Đối chiếu số hóa đơn, số giao dịch, tổng tiền và mốc giao dịch theo phiếu. Hai kết quả cuối phải trống. Bảng danh mục hiển thị bốn dịch vụ mặc định nếu cài mới.
4. Mở ứng dụng, xác nhận một phác đồ mới và lập hóa đơn từ **Thu ngân → Theo phác đồ**. Có thể xác nhận nhiều giao dịch trên hóa đơn này. Tiền khám lẻ vẫn được thu đủ theo hóa đơn của lượt khám.

Script 21 giữ các chứng từ và quy tắc tính phí của phác đồ đã có. Script 22 sử dụng thời lượng mặc định 30 phút cho một buổi tham khảo, tổng số buổi và ngày khám được chọn trong phác đồ. Khi gặp dịch vụ trùng tên nhưng có nhóm hoặc phạm vi khác, seed báo lỗi để người quản lý đối chiếu danh mục. Các mức giá đã được Quản lý sửa sẽ được giữ khi chạy lại seed.


## Danh mục thuốc, đơn thuốc và ảnh X-quang

Sau khi kiểm tra các migration trước đã đầy đủ, sao lưu rồi chạy [24_THUOC_DON_THUOC_XQUANG.sql](24_THUOC_DON_THUOC_XQUANG.sql). Cài đặt mới chạy tập lệnh cài đặt và các bản nâng cấp đến 22, sau đó chạy 24. Script 23 là kiểm tra đối soát, không tạo cấu trúc.

Chạy [kiểm tra schema 24](checks/24_KIEM_TRA_THUOC_DON_THUOC_XQUANG.sql) trong đúng database để kiểm tra năm bảng, khóa ngoại và khóa duy nhất. Khởi tạo thuốc từ **Quản lý → Quản lý thuốc**. Hồ sơ và chứng từ trước đây vẫn dùng dữ liệu đã lưu. Thông tin cơ sở trên đơn lấy từ tệp `resources/common/phongkham.properties`.

Trạng thái `PENDING_DB_VALIDATION`. Script 24 chưa được thực thi trên cơ sở dữ liệu đang dùng.
