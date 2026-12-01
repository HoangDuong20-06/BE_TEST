-- I3. Vé đã xác nhận của khách GOLD (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
SELECT m.title,
       cs.full_name,
       b.id as booking_id,
       b.total_amount
FROM bookings b
INNER JOIN customers AS cs ON b.customer_id = cs.id
INNER JOIN showtimes AS st ON b.showtime_id = st.id
INNER JOIN movies AS m on st.movie_id = m.id
WHERE b.status = 'CONFIRMED' AND cs.member_level = 'GOLD'
ORDER BY b.total_amount ASC , booking_id ASC