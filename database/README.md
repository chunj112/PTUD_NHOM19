# SQL DentaFlowSwing

## Tạo một database mới từ đầu

Mở từng file trong `tao_moi` bằng SSMS và chạy theo thứ tự **01 → 07** để có đủ schema, ràng buộc xếp ca, demo tháng 12 và danh mục nha khoa mở rộng. Bộ cài dùng tên hiện tại `DENTAFLOW_SWING_DB` trong `database.properties`. File 01 dừng nếu database cùng tên đã tồn tại, để người chạy chủ động xử lý database cũ trước khi tạo lại. [Thư mục SQL tạo mới](tao_moi/)

| Bước | File | Nội dung |
|---|---|---|
| 01 | [Tạo cơ sở dữ liệu](tao_moi/01_TAO_CO_SO_DU_LIEU.sql) | Tạo database mới. |
| 02 | [Nhân sự, bệnh nhân, dịch vụ và lịch hẹn](tao_moi/02_NHAN_SU_BENH_NHAN_DICH_VU_LICH_HEN.sql) | Phòng, tài khoản, ca làm, hồ sơ, danh mục, lịch hẹn và bộ cấp mã. |
| 03 | [Khám bệnh, phác đồ và tái khám](tao_moi/03_KHAM_BENH_PHAC_DO_VA_TAI_KHAM.sql) | Phiếu khám, sơ đồ răng, gói, phác đồ, đợt, buổi và đề xuất tái khám. |
| 04 | [Khoản thu, hóa đơn và thanh toán](tao_moi/04_KHOAN_THU_HOA_DON_VA_THANH_TOAN.sql) | Khoản thu phác đồ, hóa đơn, hai loại dòng chi tiết và giao dịch thanh toán. |
| 05 | [Danh mục phòng và dịch vụ](tao_moi/05_DANH_MUC_PHONG_VA_DICH_VU.sql) | Ba phòng khám PK001–PK003, bàn lễ tân P001 và năm dịch vụ nền. |
| 06 | [Demo nghiệp vụ 02–10/12/2026](tao_moi/06_DEMO_NGHIEP_VU_20261202_20261210.sql) | Ca luân phiên, nhân sự, bệnh nhân, lịch hẹn, khám, thu ngân, phác đồ và tái khám. |
| 07 | [Dịch vụ và gói điều trị](tao_moi/07_DANH_MUC_DICH_VU_VA_GOI_DIEU_TRI.sql) | 213 dịch vụ bổ sung, 61 gói điều trị và 12 mức giá theo nhóm răng. |

Các bước **01–05** tạo đủ **32 bảng nghiệp vụ**, gồm **20 khóa chính đơn** và **12 khóa chính ghép**, cùng hai sequence cấp mã. Để tìm một bảng hoặc ràng buộc, dùng tên SQL tương ứng như `CREATE TABLE dbo.BenhNhan`, `PK_BenhNhan` hoặc `CK_PhongKham_Ma`. Mỗi file có tiêu đề đánh số cho từng nhóm câu lệnh.

Bộ tạo mới tổng hợp schema cuối từ các SQL nền và migration 01–19. Sau bước 05 đã có đủ schema và danh mục nền. Bước 06 bổ sung bộ demo tháng 12.

Demo tháng 12 gồm 13 nhân viên, 32 hồ sơ bệnh nhân, 34 lịch hẹn, 6 phiếu khám, 3 hóa đơn và 189 phân công. Một lịch đã khám của ngày 02/12 được chuyển sang 18:15 để cả ba phòng có đủ chỗ trong từng ca. Chạy lại bước 05 và 06 sau khi nạp đủ vẫn cho cùng bộ dữ liệu demo.

Nếu database đã có schema, năm dịch vụ nền và một quản lý đang làm việc, chạy riêng **file 07** để bổ sung danh mục. Khi cài mới chỉ dùng danh mục, chạy **01–05**, tạo quản lý đầu tiên bằng `TaoTaiKhoanQuanLy`, rồi chạy **07**. File 07 thêm bản ghi còn thiếu và giữ giá, mô tả, trạng thái, thành phần gói đã chỉnh.

File 07 dùng các mã `DV006`–`DV218` khi nạp vào database mới. Nếu đã chạy bản 07 dùng mã `DV07-xxx`, đóng ứng dụng rồi chạy lại file 07 để chuyển mã và các liên kết trong cùng giao dịch. Dịch vụ thêm thủ công giữ nguyên mã. Khi mã dự kiến đã có người dùng, dịch vụ mẫu được cấp mã số tiếp theo.

Sau khi nạp, mở **Quản lý → Dịch vụ** hoặc **Quản lý → Gói điều trị** để xem danh mục. Đơn giá tính bằng VND và thời lượng ghi theo một buổi đặt lịch. Với gói nhiều buổi, xem ghi chú để biết phạm vi, số lượng và những lần theo dõi đã được tính trong giá mẫu. Các nguồn tham khảo nằm đầu file 07.

### Quy tắc phân công

| Ca | Khung giờ cố định |
|---|---|
| Sáng | 08:00–12:00 |
| Chiều | 13:00–17:00 |
| Tối | 18:00–22:00 |

Hai khoảng nghỉ là 12:00–13:00 và 17:00–18:00. Mỗi ca đủ người có bảy vị trí. PK001–PK003 mỗi phòng có một nha sĩ và một y tá. P001 có một lễ tân. Mỗi nhân viên làm tối đa hai ca mỗi ngày. Khi phân công thủ công, ứng dụng tự điền giờ theo ca và tự chọn P001 cho lễ tân.

SQL kiểm tra định mức cho phân công mới hoặc đổi ca. Lịch hẹn mới phải nằm trọn trong ca có đủ nha sĩ và y tá. Khi ca còn lịch chờ tiếp nhận, có thể thay y tá ngay trên phân công đó hoặc chuyển lịch trước khi hủy phân công y tá. Demo tháng 12 xếp đủ bảy vị trí trong từng ca và luân phiên nhân viên qua các ngày.

## Nâng cấp database đang dùng

Chạy [migration 19](19_CHOT_TEN_DICH_VU_KHI_KHAM.sql) trong SSMS để lưu tên và đơn vị của dịch vụ từ lần chốt phiếu khám tiếp theo. Script giữ dữ liệu hiện có. Phiếu cũ thiếu giá trị đã chốt sẽ hiển thị tên và đơn vị hiện có trong danh mục.

Chọn database DentaFlow đang dùng trong SSMS và chạy [migration 18](18_BA_CA_VA_DINH_MUC_PHAN_CONG.sql) sau khi đã có quy tắc mã phòng PKXXX của [migration 17](17_MA_PHONG_KHAM_TU_TANG.sql). Migration 18 mở PK001–PK003 và P001, chuyển các phòng còn lại sang trạng thái ngừng hoạt động, gắn P001 cho ca lễ tân cũ đang để trống phòng và giữ mã ca, giờ ca cùng các liên kết lịch hẹn, phiếu khám. Cuối file có danh sách ca tương lai theo lịch cũ để quản lý đối chiếu.

Các mục sau ghi lại các bước nâng cấp của bộ SQL gốc.

### Hủy lịch mềm

File `06_HUY_LICH_MEM.sql` bổ sung DA_HUY vào CHECK trạng thái của LichHen. Đặt/sửa/tiếp nhận giữ các liên kết hiện tại. Thao tác Hủy lịch mới đổi trạng thái và giữ các dòng dịch vụ dự kiến để tra cứu.

### Chạy bằng SSMS

1. Đóng các cửa sổ DentaFlow đang thao tác, sao lưu DENTAFLOW_SWING_DB bằng chức năng Back Up của SSMS.
2. Mở file `06_HUY_LICH_MEM.sql`, chọn đúng instance chứa DENTAFLOW_SWING_DB.
3. Execute toàn bộ file. Script tự chọn database, kiểm tra bảng/cột/trạng thái hiện có, rồi thay CHECK trong transaction.
4. Xem kết quả cuối. CK_LichHen_TrangThai phải chứa DA_HUY, is_disabled=0 và is_not_trusted=0. So sánh số lượng lịch theo trạng thái với trước nâng cấp.
5. Eclipse → F5 → Project → Clean, chạy lại KhoiDong.
6. Tạo một lịch thử qua giao diện, hủy lịch đó và xem lại bằng bộ lọc Đã hủy ở Lịch ngày/Lịch tuần. Thử đặt mới đúng khoảng giờ vừa được giải phóng.

Script hỗ trợ chạy lại trên schema phù hợp. Khi có trạng thái ngoài bốn giá trị hỗ trợ, script dừng để người quản trị xác minh. Câu kiểm tra ngày cấp số, mã bệnh nhân, khóa ngoại và dữ liệu khám tiếp tục dùng cấu trúc đang có.

### Ràng buộc trạng thái trong schema nền

Schema tạo mới đã bao gồm `DA_HUY`. Máy đã có dữ liệu dùng nâng cấp 06. Các file 03/04/05 dành cho những database còn thiếu các nâng cấp tương ứng trước đó.

Kết quả ngày 25/11/2026 xác minh DB local đang có 3 lịch CHO_XAC_NHAN, 4 lịch DA_DEN và CHECK cũ chưa chứa DA_HUY. Lượt triển khai source đã kiểm tra migration trên bảng # tạm, giữ CHECK của bảng thật ở trạng thái trước nâng cấp. Người quản trị cần thực hiện các bước SSMS trên để bật chức năng hủy mềm trên DB đang sử dụng.


### Nâng cấp các luồng 02–06 (25/11/2026)

Sau schema nền 03/04/05 và hủy mềm 06, đọc và chạy lần lượt các file mới trong SSMS: **07_DICH_VU_THUC_HIEN → 08_SO_DO_RANG → 09_PHAC_DO_DIEU_TRI → 10_DE_XUAT_TAI_KHAM → 11_THANH_TOAN_PHAC_DO**. Đóng ứng dụng, sao lưu bằng công cụ của nhóm và kiểm tra trên database thử nghiệm được phép trước. Không chạy lại 01/02 trên database đang có dữ liệu.

Các file mới chỉ được kiểm thử runtime qua bản ánh xạ sang bảng # tạm; chưa áp dụng trên bảng nghiệp vụ thật. PENDING_DB_VALIDATION vẫn còn cho FK/bảng thường, concurrency và GUI native. Hướng dẫn đầy đủ, quyết định hai nguồn dòng hóa đơn và kết quả kiểm thử ở [FINAL_REPORT](../docs/codex-tasks/FINAL_REPORT.md); checklist thủ công ở [MANUAL_VALIDATION](../docs/codex-tasks/MANUAL_VALIDATION.md).

Database cũ cần đối chiếu 03/04/05 trước khi chạy 07–11.

### Nâng cấp luồng Nha sĩ và Thu ngân

Với DB đang dùng, đóng ứng dụng, sao lưu rồi áp dụng các script nâng cấp còn thiếu theo thứ tự. Sau 07–11, chạy **`12_LUOT_KHAM_VA_THU_THEO_DOT.sql`** trong SSMS. Mở lại ứng dụng sau khi kiểm tra kết quả SQL.

Script 12 thêm lưu nháp có phiên bản, phạm vi răng của dịch vụ, liên kết nhiều phiếu trong một đợt và thông tin phiếu chốt đợt. Các truy vấn cuối script liệt kê dữ liệu phân bổ lịch sử cần đối chiếu, nếu có. Xem [báo cáo triển khai và các bước xác nhận](../docs/BAO_CAO_TRIEN_KHAI_NHA_SI_THU_NGAN.md).

### Nâng cấp tư vấn và thỏa thuận điều trị V4

Trên DB đang dùng, sao lưu rồi chạy [script 13](13_TU_VAN_VA_THOA_THUAN_DIEU_TRI.sql) trong SSMS sau khi đã chạy script 12. Kiểm tra đúng database `DENTAFLOW_SWING_DB` trước khi thực thi.

1. Vào **Quản lý → Gói điều trị**. Tạo gói, chọn các dịch vụ bao gồm, nhập giá đã duyệt và bật áp dụng. Có thể để trống giá trong thời gian chờ duyệt.
2. Vào **Nha sĩ → Khám hiện tại → Tạo phác đồ**. Chọn gói và tạo các đợt cùng form, rồi chọn **Lưu & chuyển tư vấn chi phí**.
3. Vào **Lễ tân → Tư vấn điều trị**. Mở hồ sơ, chia tiền theo đợt và xác nhận khi bệnh nhân đồng ý. Tổng phân bổ phải bằng giá gói đã duyệt.
4. Trong lượt khám, liên kết với đợt đang thực hiện. Hoàn tất đợt và chốt lượt để khoản đến hạn xuất hiện ở **Thu ngân**. Dịch vụ ngoài gói được tính riêng trên cùng hóa đơn.

Phác đồ lịch sử tiếp tục dùng dữ liệu giá đã lưu. Script mới bổ sung danh mục, thành phần gói tại thời điểm chuyển tư vấn, người xác nhận thỏa thuận và chi phí theo đợt. Lượt triển khai kiểm thử trên bảng tạm SQL Server. Xác minh khóa ngoại và nâng cấp trên DB thật ở trạng thái `PENDING_DB_VALIDATION`.

### Báo giá phác đồ theo đơn vị V5

Trên database đang dùng, sao lưu và chạy [script 14](14_BAO_GIA_DIEU_TRI_THEO_DON_VI.sql) trong SSMS sau script 13. Script 14 giữ lịch sử giá và hóa đơn của các phác đồ cũ. Kiểm chứng trên database đang sử dụng vẫn ở trạng thái `PENDING_DB_VALIDATION`.

1. Trong **Quản lý → Dịch vụ**, bật dịch vụ dùng thử. Ví dụ, đặt Điều trị tủy đơn vị **Răng**, phạm vi **Chọn răng FDI** và giá **1.000.000 đ**.
2. Từ phiếu đang khám, chọn **Tạo phác đồ**, chọn 16, 26, 36 và đặt **2 buổi dự kiến**. Giá dự kiến là **3.000.000 đ**. Thử chọn 46 và 47 để kiểm tra giá **5.000.000 đ**, rồi bỏ hai răng đó trước khi gửi báo giá.
3. **Lễ tân → Tư vấn điều trị** xác nhận khi bệnh nhân đồng ý. Để thêm răng sau xác nhận, vào **Phác đồ điều trị → Thao tác khác → Bổ sung răng hoặc dịch vụ**. Khoản phát sinh được đặt trong một đợt riêng và xuất hiện lại ở màn tư vấn.
4. Ghi nhận lượt đầu trên răng 16 và để đợt tiếp tục. Tạo đề xuất bằng **Ngày gợi ý**, **Lý do tái khám** và **Đợt cần tiếp tục**. Sau khi chốt lượt đầu, đặt lịch từ đề xuất, tiếp nhận và bắt đầu khám. Kiểm tra hai răng còn lại được điền sẵn trong màn thêm dịch vụ.
5. Sau khi ghi nhận răng 26 và 36, thêm dịch vụ ngoài phác đồ **Lấy cao răng** giá **250.000 đ**. Chốt lượt và đợt. Thu ngân cần thu **3.250.000 đ**, trong đó **3.000.000 đ** được tính vào tiến độ phác đồ.

### Giá theo nhóm răng và phác đồ nhiều buổi

Chạy [script 15](15_GIA_NHOM_RANG_VA_BUOI_DIEU_TRI.sql) trong SSMS sau khi DB đã có migration 14. Sao lưu database và đóng ứng dụng trước khi nâng cấp. Script 15 thêm cấu hình giá, đơn giá báo theo răng và liên kết buổi, lịch hẹn, phiếu khám. Các phác đồ đã lưu được đọc theo cấu trúc sẵn có. Bảng giá mới do Quản lý nhập từ ứng dụng.

1. **Quản lý → Dịch vụ**. Mở dịch vụ tính theo răng, bật **Áp dụng giá theo nhóm răng** và nhập giá từng nhóm sử dụng. Ô bỏ trống khiến lựa chọn thuộc nhóm đó chưa thể ghi theo giá chính thức.
2. **Nha sĩ → Khám hiện tại → Phác đồ điều trị**. Tạo phác đồ, chọn phạm vi trên sơ đồ răng rồi thêm hai buổi trong cùng đợt. Bật tùy chọn dùng phiếu hiện tại cho buổi đầu khi lượt khám này có thực hiện điều trị. Lưu nháp để tiếp tục sửa hoặc gửi báo giá cho Lễ tân.
3. Nếu có giá ngoại lệ kèm lý do, **Quản lý → Dịch vụ → Duyệt giá ngoại lệ** xử lý trước. **Lễ tân → Tư vấn điều trị** xác nhận khi bệnh nhân đồng ý. Phiếu đang khám sẽ được gắn vào buổi đầu nếu đã chọn ở bước 2.
4. Hoàn tất lượt đầu. Từ phiếu đã khám, tạo đề xuất cho buổi kế tiếp. **Lễ tân → Đề xuất tái khám** tự tải hàng chờ. Chọn đề xuất, đặt lịch theo giờ và ca còn trống. Nếu lịch bị hủy, chọn lại đề xuất ở trạng thái **Cần đặt lại lịch**.
5. Tiếp nhận lịch mới để tạo phiếu buổi 2. Nha sĩ ghi công việc đã làm, đánh dấu hoàn thành đợt khi đủ phạm vi và đủ buổi rồi hoàn tất phiếu. **Thu ngân** lập hóa đơn với một khoản đợt. Dịch vụ ngoài phác đồ, nếu có, được tính riêng.

Xác minh nâng cấp và khóa ngoại trên các bảng nghiệp vụ vẫn ở trạng thái `PENDING_DB_VALIDATION`. Bộ kiểm thử `tests/ChayPrompt0206.ps1 -SQL` thực hiện kịch bản trên các bảng tạm SQL Server.

### Form phác đồ ba bước

Sau script 15, chạy [script 16](16_BAN_NHAP_PHAC_DO_CHUA_DU_GIA.sql) để bật lưu nháp khi một nhóm răng chưa có giá. Script thay ràng buộc của dòng báo giá để có thể lưu phạm vi răng và số lượng với đơn giá chưa xác định. Việc gửi Lễ tân vẫn cần dự toán đầy đủ. Giá ngoại lệ đi qua hàng chờ duyệt của Quản lý.

Vào **Nha sĩ → Khám hiện tại → Phác đồ điều trị**. Điền thông tin chung và chọn thời điểm bắt đầu, thêm dịch vụ vào từng đợt rồi kiểm tra dự toán. **Lưu nháp** và **Gửi xác nhận chi phí** đều đóng form và tải chi tiết phác đồ sau khi lưu thành công. Lịch hẹn cho buổi dự kiến được lưu khi Lễ tân đặt lịch từ đề xuất tái khám.

### Mã phòng khám tự tăng

Schema 01 hiện cấp mã từ `PK001` đến `PK999`. Khi tạo phòng bằng SQL, chỉ truyền `tenPhong` và các trường tùy chọn. `SeqPhongKham` cấp số tăng dần và dừng khi hết dải ba chữ số.

```sql
INSERT dbo.PhongKham(tenPhong) OUTPUT inserted.maPhong
VALUES (N'Phòng khám 03');
```

Với database đang sử dụng, đóng DentaFlow, sao lưu và chạy [migration 17](17_MA_PHONG_KHAM_TU_TANG.sql) trong SSMS. Mã hợp lệ được giữ nguyên. Mã cũ như `PK01` giữ số cũ nếu mã ba chữ số tương ứng đang trống. Các mã dài như `PK261201` được cấp mã còn trống. Migration cập nhật mã trên cả phân công và phiếu khám trong cùng giao dịch. Bảng kết quả liệt kê mã cũ và mã mới. Dữ liệu nền và demo tìm phòng theo tên, nên có thể chạy lại sau nâng cấp.
