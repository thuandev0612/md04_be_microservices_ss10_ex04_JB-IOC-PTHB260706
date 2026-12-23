# Bài 4 Session 10 – Thông báo hóa đơn qua Kafka

Khi thanh toán, `pharmacy-service` gửi một `OrderEvent` vào topic `medicine-stock-events`. Hai nhóm Kafka lưu vị trí đọc riêng nên cả hai service đều nhận được cùng sự kiện.

| Service | Group ID | Việc thực hiện |
| --- | --- | --- |
| [inventory-service](inventory-service/src/main/java/com/example/inventoryservice/consumer/OrderConsumer.java) | `inventory-service-group` | Lưu đơn hàng và trừ tồn kho trong PostgreSQL. |
| [notification-service](notification-service/src/main/java/com/example/notificationservice/consumer/NotificationConsumer.java) | `notification-service-group` | In mã đơn vào log để mô phỏng gửi hóa đơn cho khách hàng. |

## Chạy trong IntelliJ IDEA

1. Khởi động Kafka tại `127.0.0.1:9092` bằng `.\start-kafka.ps1` và `.\topics.ps1` của bài 1 nếu chưa chạy.
2. Mở PowerShell trong thư mục bài 4 và chạy `.\start-postgres.ps1`. Bài này dùng lại PostgreSQL 18 và dữ liệu mẫu của bài 3 tại cổng `55442`.
3. Mở `baitap4session10` bằng JDK 21. Chạy `InventoryServiceApplication` (8081), `NotificationServiceApplication` (8082) và `PharmacyServiceApplication` (8080). Nếu hai service của bài 3 vẫn đang chạy, chỉ cần chạy thêm `NotificationServiceApplication`.

## Kiểm tra một đơn hàng

1. Xem [tồn kho](http://localhost:8081/api/v1/medicines) của thuốc mã 1.
2. Mở [trang thanh toán](http://localhost:8080/), chọn thuốc mã 1, số lượng 2 và bấm **Thanh toán** một lần.
3. Tìm mã đơn vừa nhận trong [danh sách đơn hàng](http://localhost:8081/api/v1/orders) và console của Notification Service. Tải lại trang tồn kho để kiểm tra số lượng đã giảm 2.

Khi chạy lần đầu, nhóm mới có thể đọc cả đơn cũ do cấu hình `earliest`. Hai service xử lý độc lập nên dòng thông báo có thể xuất hiện trước khi kho cập nhật. Bài này chỉ ghi log mô phỏng, không gửi email thật.

[Xem kết quả chạy thử](ket-qua.txt)
