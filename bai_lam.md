# Bài làm CinemaBox – Database + Backend

Họ tên:Vũ Nguyễn Hoàng Dương
Mã sinh viên:B24DTCN097
Lớp:CNTT1

## Pha 1 (không dùng AI)

Tự đánh dấu phần đã xong trước mốc 1 (chỉ để GV tham khảo, không thay cho kết quả chấm):

- [ v ] I1  - [ v ] I2  - [ v ] I3  - [ v ] Endpoint GET /api/rooms/{id}
- [ v ] F1  - [ v ] F2  - [ v ] F3  - [ v ] API khách hàng (tạo, xem, danh sách, validate, lỗi)

Ghi chú (nếu có):

## Pha 2 (được dùng AI)

### Cách bạn chống bán vượt số ghế khi nhiều người đặt cùng lúc

Sử dụng pessimistic write lock trên showtime thông qua phương thức `findByIdWithLock()` trong ShowtimeRepository. Lock này đảm bảo chỉ một thread có thể đọc và sửa showtime tại một thời điểm, ngăn chặn race condition. Ngoài ra, thêm CHECK constraint `available_seats >= 0` ở database level làm lớp bảo vệ cuối cùng. Đã kiểm chứng bằng test concurrent booking.

### Cách bạn hoàn tác khi thanh toán lỗi

Sử dụng annotation `@Transactional` trên method `createBooking()` trong BookingService. Khi cổng thanh toán ném `PaymentFailedException`, transaction tự động rollback - không lưu booking mới và không trừ available_seats. Test `paymentFailureRollbackTest` đã verify rằng sau payment fail, số booking và available_seats không thay đổi.

### Test bạn đã viết (tên lớp, tên test, mỗi test kiểm tra điều gì)

Lớp `BookingTest.java`:
- `paymentFailureRollbackTest`: Kiểm tra khi thanh toán thất bại, transaction rollback - không tạo booking và không trừ ghế
- `successfulBookingTest`: Kiểm tra booking thành công trả về 201, tạo booking, trừ available_seats đúng số lượng
- `notEnoughSeatsTest`: Kiểm tra khi không đủ ghế trả về 409 CONFLICT
- `customerNotFoundTest`: Kiểm tra khi khách không tồn tại trả về 404 NOT_FOUND
- `showtimeNotFoundTest`: Kiểm tra khi suất chiếu không tồn tại trả về 404 NOT_FOUND
- `validationFailedTest`: Kiểm tra validation quantity > 6 trả về 400 BAD_REQUEST

### Nhật ký dùng AI

| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 |  |  |  |
| 2 |  |  |  |
| 3 |  |  |  |
