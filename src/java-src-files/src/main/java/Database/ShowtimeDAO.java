package Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import Movie.Auditorium;
import Movie.Showtime;

public class ShowtimeDAO {

    public List<Showtime> getAllShowtimes() throws SQLException {
        String sql = """
                SELECT s.showtime_id, s.movie_id, s.auditorium_id,
                       s.start_time, s.status, m.title AS movie_title
                FROM showtime s
                JOIN movie m ON s.movie_id = m.movie_id
                ORDER BY s.start_time
                """;

        List<Showtime> showtimes = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                showtimes.add(createShowtime(resultSet));
            }
        }

        return showtimes;
    }
    
    public List<Showtime> getShowtimesByMovie(int movieId) throws SQLException {
        String sql = """
                SELECT s.showtime_id, s.movie_id, s.auditorium_id,
                       s.start_time, s.status, m.title AS movie_title
                FROM showtime s
                JOIN movie m ON s.movie_id = m.movie_id
                WHERE s.movie_id = ? AND s.status = 'ACTIVE'
                AND s.start_time > ?
                ORDER BY s.start_time
                """;
 
        List<Showtime> showtimes = new ArrayList<>();
 
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
 
            statement.setInt(1, movieId);
            statement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
 
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    showtimes.add(createShowtime(resultSet));
                }
            }
        }
 
        return showtimes;
    }
    
    public Showtime getShowtimeById(int showtimeId) throws SQLException {
        String sql = """
                SELECT s.showtime_id, s.movie_id, s.auditorium_id,
                       s.start_time, s.status, m.title AS movie_title
                FROM showtime s
                JOIN movie m ON s.movie_id = m.movie_id
                WHERE s.showtime_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, showtimeId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return createShowtime(resultSet);
                } else {
                    return null;
                }
            }
        }
    }

    public List<Auditorium> getAllAuditoriums() throws SQLException {
 
        String sql = """
                SELECT auditorium_id, name
                FROM auditorium
                ORDER BY name
                """;
 
        List<Auditorium> auditoriums = new ArrayList<>();
 
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
 
            while (resultSet.next()) {
                auditoriums.add(new Auditorium(
                        resultSet.getInt("auditorium_id"),
                        resultSet.getString("name")
                ));
            }
        }
 
        return auditoriums;
    }
    
    public boolean auditoriumExists(int auditoriumId) throws SQLException {
 
        String sql = """
                SELECT COUNT(*) AS count
                FROM auditorium
                WHERE auditorium_id = ?
                """;
 
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
 
            statement.setInt(1, auditoriumId);
 
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("count") > 0;
                }
                return false;
            }
        }
    }

    public boolean auditoriumHasSeats(int auditoriumId) throws SQLException {
        String sql = """
                SELECT COUNT(*) AS count
                FROM seat
                WHERE auditorium_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, auditoriumId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("count") > 0;
                }
                return false;
            }
        }
    }

    public List<Showtime> getActiveShowtimesByAuditorium(int auditoriumId) throws SQLException {
        String sql = """
                SELECT s.showtime_id, s.movie_id, s.auditorium_id,
                       s.start_time, s.status, m.title AS movie_title
                FROM showtime s
                JOIN movie m ON s.movie_id = m.movie_id
                WHERE s.auditorium_id = ? AND s.status = 'ACTIVE'
                ORDER BY s.start_time
                """;

        List<Showtime> showtimes = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, auditoriumId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    showtimes.add(createShowtime(resultSet));
                }
            }
        }

        return showtimes;
    }

    public void addShowtime(Showtime showtime) throws SQLException {
        String insertShowtime = """
                INSERT INTO showtime (movie_id, auditorium_id, start_time, status)
                VALUES (?, ?, ?, 'ACTIVE')
                """;

        String insertShowtimeSeats = """
                INSERT INTO showtime_seat (showtime_id, seat_id, status)
                SELECT ?, seat_id, 'AVAILABLE'
                FROM seat
                WHERE auditorium_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                int showtimeId;

                try (PreparedStatement statement = connection.prepareStatement(insertShowtime, Statement.RETURN_GENERATED_KEYS)) {

                    statement.setInt(1, showtime.getMovieId());
                    statement.setInt(2, showtime.getAuditoriumId());
                    statement.setTimestamp(3, Timestamp.valueOf(showtime.getStartTime()));
                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        keys.next();
                        showtimeId = keys.getInt(1);
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement(insertShowtimeSeats)) {
                    statement.setInt(1, showtimeId);
                    statement.setInt(2, showtime.getAuditoriumId());
                    statement.executeUpdate();
                }

                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }
 
    public void updateShowtime(Showtime showtime) throws SQLException {
        String sql = """
                UPDATE showtime
                SET movie_id = ?, auditorium_id = ?, start_time = ?
                WHERE showtime_id = ?
                """;
 
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
 
            statement.setInt(1, showtime.getMovieId());
            statement.setInt(2, showtime.getAuditoriumId());
            statement.setTimestamp(3, Timestamp.valueOf(showtime.getStartTime()));
            statement.setInt(4, showtime.getShowtimeId());
 
            statement.executeUpdate();
        }
    }
    
    public void cancelShowtime(int showtimeId) throws SQLException {
        String cancelReservations = """
                UPDATE reservation SET status = 'CANCELED'
                WHERE showtime_id = ? AND status = 'ACTIVE'
                """;
 
        String removeSeatLinks = """
                DELETE FROM reservation_seat
                WHERE reservation_id IN (
                    SELECT reservation_id FROM reservation
                    WHERE showtime_id = ?
                )
                """;
 
        String releaseSeats = """
                UPDATE showtime_seat SET status = 'AVAILABLE'
                WHERE showtime_id = ?
                """;
 
        String cancelShowtime = """
                UPDATE showtime SET status = 'CANCELED'
                WHERE showtime_id = ?
                """;
 
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
 
            try {
                try (PreparedStatement statement = connection.prepareStatement(cancelReservations)) {
                    statement.setInt(1, showtimeId);
                    statement.executeUpdate();
                }
 
                try (PreparedStatement statement = connection.prepareStatement(removeSeatLinks)) {
                    statement.setInt(1, showtimeId);
                    statement.executeUpdate();
                }
 
                try (PreparedStatement statement = connection.prepareStatement(releaseSeats)) {
                    statement.setInt(1, showtimeId);
                    statement.executeUpdate();
                }
 
                try (PreparedStatement statement = connection.prepareStatement(cancelShowtime)) {
                    statement.setInt(1, showtimeId);
                    statement.executeUpdate();
                }
 
                connection.commit();
 
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private Showtime createShowtime(ResultSet resultSet) throws SQLException {
        return new Showtime(
                resultSet.getInt("showtime_id"),
                resultSet.getInt("movie_id"),
                resultSet.getInt("auditorium_id"),
                resultSet.getTimestamp("start_time").toLocalDateTime(),
                resultSet.getString("status"),
                resultSet.getString("movie_title")
        );
    }
}