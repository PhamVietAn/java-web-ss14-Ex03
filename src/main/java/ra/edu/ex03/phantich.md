### Báo cáo phân tích và thiết kế giải pháp

1. Phân tích bài toán (I/O):
- Input: Mã sản phẩm (productId), Mã khách hàng (userId), Số lượng mua (quantity).
- Output:
    + Thành công: Trừ kho thành công và tạo mã đơn hàng.
    + Thất bại: Trả về thông báo "Hết hàng" hoặc "Hệ thống đang bận, vui lòng thử lại sau".

2. Đề xuất giải pháp:
- Sử dụng Optimistic Locking với annotation `@Version` trong Entity Product.
- Cơ chế hoạt động: Khi 2 Thread (A và B) cùng đọc dòng sản phẩm có stock = 1 và version = 1. Thread A trừ stock về 0, version tăng lên 2 và commit thành công. Khi Thread B cố gắng commit (cũng với version = 1 mà nó đọc lúc đầu), hệ thống sẽ phát hiện version trong database hiện tại (là 2) đã khác với version B đang giữ (là 1). Hibernate sẽ ném ra `OptimisticLockException` và chặn Thread B lại, ngăn chặn việc bán lố.

3. Thiết kế các bước (Flowchart gạch dòng):
- Bước 1: Mở Session và bắt đầu Transaction.
- Bước 2: Truy vấn Product theo ID.
- Bước 3: Kiểm tra tồn kho (stock >= quantity).
    + Nếu không đủ: Throw Exception "Hết hàng", Rollback.
    + Nếu đủ: Sang Bước 4.
- Bước 4: Trừ stock của Product và gọi update.
- Bước 5: Tạo mới Entity Order và gọi save.
- Bước 6: Commit Transaction.
- Bước 7: Bắt lỗi ngoại lệ. Nếu gặp `OptimisticLockException`, in ra "Hệ thống đang bận...". Các lỗi khác xử lý tương ứng.
- Bước 8: Đóng Session.