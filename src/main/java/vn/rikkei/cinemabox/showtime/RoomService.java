package vn.rikkei.cinemabox.showtime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;
import vn.rikkei.cinemabox.movie.Movie;
import vn.rikkei.cinemabox.movie.MovieResponse;

import java.util.List;

@Service
@Transactional
public class RoomService {
    private final RoomRepository roomRepository;
    private final ShowtimeRepository showtimeRepository;

    public RoomService(RoomRepository roomRepository, ShowtimeRepository showtimeRepository) {
        this.roomRepository = roomRepository;
        this.showtimeRepository = showtimeRepository;
    }

    public List<RoomRespon> list() {
        List<Room> rooms = roomRepository.findAll();
        return rooms.stream()
                .map(room -> RoomRespon.from(room, showtimeRepository.countByRoom(room)))
                .toList();
    }
    public RoomRespon getById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng id=" + id));
        return RoomRespon.from(room, showtimeRepository.countByRoom(room));
    }
}
