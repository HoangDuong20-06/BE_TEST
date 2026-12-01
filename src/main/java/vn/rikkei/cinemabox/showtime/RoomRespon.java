package vn.rikkei.cinemabox.showtime;

import vn.rikkei.cinemabox.movie.MovieResponse;

public record RoomRespon(
        Long id,
        String name,
        Integer total_seats,
        Long showTimeCount) {

    public static RoomRespon from (Room r, long showTimeCount){
        return new RoomRespon(
                r.getId(), r.getName(), r.getTotalSeats(), showTimeCount
        );
    }
}
