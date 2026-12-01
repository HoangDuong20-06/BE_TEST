-- I2. Suất chiếu buổi tối còn ghế (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
SELECT m.title,
       r.name as room_name,
       st.start_time
FROM showtimes st
INNER JOIN movies as m ON st.movie_id = m.id
INNER JOIN rooms as r ON st.room_id = r.id
WHERE TIME(st.start_time) >= '18:00:00'
AND TIME (st.start_time) < '23:59:59'
AND st.available_seats >= '1'
ORDER BY start_time ASC , room_name ASC