package Movie;
 
import java.time.LocalDateTime;
import java.sql.SQLException;
import java.util.List;
 
import Database.MovieDAO;
import Database.ShowtimeDAO;
 
public class MovieService {
 
    private static final java.time.format.DateTimeFormatter FORMAT = java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");
    
    private final MovieDAO movieDAO;
    private final ShowtimeDAO showtimeDAO;
 
    public MovieService() {
        this.movieDAO = new MovieDAO();
        this.showtimeDAO = new ShowtimeDAO();
    }
 
    public List<Movie> getAllMovies() throws SQLException {
        return movieDAO.getAllMovies();
    }

    public Movie getMovieById(int movieId) throws SQLException {
        return movieDAO.getMovieById(movieId);
    }
 
    public int addMovie(String title, String description, int durationMinutes, String rating) throws SQLException {
        validateMovie(title, durationMinutes, rating);

        Movie movie = new Movie(0, title, description, durationMinutes, rating);
        return movieDAO.addMovie(movie);
    }
 
    public void updateMovie(int movieId, String title, String description, int durationMinutes, String rating) throws SQLException {
        validateMovie(title, durationMinutes, rating);
        checkRuntimeChange(movieId, durationMinutes);

        Movie movie = new Movie(movieId, title, description, durationMinutes, rating);
        movieDAO.updateMovie(movie);
    }
 
    public void deleteMovie(int movieId) throws SQLException {
        movieDAO.deleteMovie(movieId);
    }

    private void validateMovie(String title, int durationMinutes, String rating) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("A title is required.");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration has to be a positive number.");
        }
        if (rating == null || rating.trim().isEmpty()) {
            throw new IllegalArgumentException("A rating is required.");
        }
    }
    
    private void checkRuntimeChange(int movieId, int newDuration) throws SQLException {
        LocalDateTime now = LocalDateTime.now();
 
        for (Showtime currentShowtime : showtimeDAO.getShowtimesByMovie(movieId)) {
            if (!currentShowtime.getStartTime().isAfter(now)) {
                continue;
            }
 
            LocalDateTime myEnd = currentShowtime.getStartTime().plusMinutes(newDuration);
 
            for (Showtime otherShowtime : showtimeDAO.getActiveShowtimesByAuditorium(currentShowtime.getAuditoriumId())) {
 
                if (otherShowtime.getShowtimeId() == currentShowtime.getShowtimeId()) {
                    continue;
                }
 
                Movie otherMovie = movieDAO.getMovieById(otherShowtime.getMovieId());
                if (otherMovie == null) {
                    continue;
                }
 
                int otherDuration = (otherShowtime.getMovieId() == movieId) ? newDuration : otherMovie.getDurationMinutes();
                LocalDateTime otherEnd = otherShowtime.getStartTime().plusMinutes(otherDuration);
 
                if (currentShowtime.getStartTime().isBefore(otherEnd) && myEnd.isAfter(otherShowtime.getStartTime())) {
                    throw new IllegalArgumentException("The new runtime would make the showtime at " + currentShowtime.getStartTime().format(FORMAT)
                            + " overlap another showtime in Auditorium " + currentShowtime.getAuditoriumId() + ". The movie was not changed.");
                }
            }
        }
    }
}