package Presentation;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import javax.swing.JFormattedTextField;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

import Movie.Auditorium;
import Movie.Movie;
import Movie.MovieService;
import Movie.Showtime;
import Movie.ShowtimeService;

public class EditShowtimePanel extends JPanel {

    private final AdminDashboard adminDashboard;
    private final ShowtimeService showtimeService;
    private final MovieService movieService;

    private Showtime showtimeToEdit;

    private JComboBox<Movie> movieComboBox;
    private JComboBox<Auditorium> auditoriumComboBox;
    private JSpinner startTimeSpinner;
    private JLabel errorLabel;
    private JLabel formTitleLabel;

    public EditShowtimePanel(AdminDashboard adminDashboard, ShowtimeService
            showtimeService, MovieService movieService) {
        this.adminDashboard = adminDashboard;
        this.showtimeService = showtimeService;
        this.movieService = movieService;
        buildUI();
    }

    private void buildUI() {
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        formTitleLabel = new JLabel("Add Showtime");
        formTitleLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(formTitleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Movie:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        movieComboBox = new JComboBox<>();
        add(movieComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        add(new JLabel("Auditorium:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        auditoriumComboBox = new JComboBox<>();
        add(auditoriumComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        add(new JLabel("Start Time:"), gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        startTimeSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editor = new JSpinner.DateEditor(startTimeSpinner, "MMM d, yyyy h:mm a");
        startTimeSpinner.setEditor(editor);
        
        editor.getFormat().setLenient(false);
        
        editor.getTextField().setFocusLostBehavior(JFormattedTextField.PERSIST);
        
        editor.getTextField().getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "saveShowtime");
        editor.getTextField().getActionMap().put("saveShowtime", new AbstractAction() {
                public void actionPerformed(ActionEvent e) { save(); }
            });
        startTimeSpinner.setPreferredSize(new Dimension(220, 28));
        add(startTimeSpinner, gbc);
 
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JLabel hintLabel = new JLabel(
                "Click the month, day, year, hour, minute or AM/PM, "
                + "then use the arrows to change it.");
        hintLabel.setForeground(Color.DARK_GRAY);
        hintLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        add(hintLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        errorLabel = new JLabel("");
        errorLabel.setForeground(Color.RED);
        add(errorLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> save());

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> adminDashboard.showShowtimeList());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, gbc);
    }

    private void loadMovies() {
        movieComboBox.removeAllItems();

        try {
            List<Movie> movies = movieService.getAllMovies();

            for (Movie movie : movies) {
                movieComboBox.addItem(movie);
            }

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Could not load movies.");
        }
    }

    private void loadAuditoriums() {
        auditoriumComboBox.removeAllItems();
 
        try {
            List<Auditorium> auditoriums = showtimeService.getAllAuditoriums();
 
            for (Auditorium auditorium : auditoriums) {
                auditoriumComboBox.addItem(auditorium);
            }
 
            if (auditoriums.isEmpty()) {
                errorLabel.setText("No auditoriums have been set up yet.");
            }
 
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Could not load auditoriums.");
        }
    }
 
    private void selectMovie(int movieId) {
        for (int i = 0; i < movieComboBox.getItemCount(); i++) {
            if (movieComboBox.getItemAt(i).getMovieId() == movieId) {
                movieComboBox.setSelectedIndex(i);
                return;
            }
        }
    }
 
    private void selectAuditorium(int auditoriumId) {
        for (int i = 0; i < auditoriumComboBox.getItemCount(); i++) {
            if (auditoriumComboBox.getItemAt(i).getAuditoriumId() == auditoriumId) {
                auditoriumComboBox.setSelectedIndex(i);
                return;
            }
        }
    }
 
    private void setStartTime(LocalDateTime time) {
        Date date = Date.from(time.withSecond(0).withNano(0).atZone(ZoneId.systemDefault()).toInstant());
        startTimeSpinner.setValue(date);
    }
 
    private LocalDateTime getStartTime() {
        Date date = (Date) startTimeSpinner.getValue();
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault()).withSecond(0).withNano(0);
    }
 
    public void prepareForAdd() {
        prepareForAdd(-1);
    }
 
    public void prepareForAdd(int movieId) {
        showtimeToEdit = null;
        formTitleLabel.setText("Add Showtime");
        errorLabel.setText("");
        loadMovies();
        loadAuditoriums();
        selectMovie(movieId);
        auditoriumComboBox.setEnabled(true);
 
        setStartTime(LocalDateTime.now().plusDays(1).withHour(19).withMinute(0));
    }
 
    public void prepareForEdit(Showtime showtime) {
        showtimeToEdit = showtime;
        formTitleLabel.setText("Edit Showtime");
        errorLabel.setText("");
        loadMovies();
        loadAuditoriums();
        selectMovie(showtime.getMovieId());
        selectAuditorium(showtime.getAuditoriumId());
 
        auditoriumComboBox.setEnabled(false);
 
        setStartTime(showtime.getStartTime());
    }
 
    private void save() {
        Movie selectedMovie = (Movie) movieComboBox.getSelectedItem();
        Auditorium selectedAuditorium = (Auditorium) auditoriumComboBox.getSelectedItem();
 
        if (selectedMovie == null || selectedAuditorium == null) {
            errorLabel.setText("A movie & auditorium must be selected.");
            return;
        }
 
        try {
            startTimeSpinner.commitEdit();
        } catch (ParseException e) {
            errorLabel.setText("Enter a valid date and time, or use the arrows to change it.");
            return;
        }
        LocalDateTime startTime = getStartTime();
 
        try {
            if (showtimeToEdit == null) {
                showtimeService.addShowtime(selectedMovie.getMovieId(), selectedAuditorium.getAuditoriumId(), startTime);
 
                JOptionPane.showMessageDialog(this, "Showtime saved. Customers can now view this showtime.",
                        "Showtime Saved", JOptionPane.INFORMATION_MESSAGE);
            } else {
                showtimeService.updateShowtime(showtimeToEdit.getShowtimeId(),
                        selectedMovie.getMovieId(), selectedAuditorium.getAuditoriumId(), startTime);
 
                JOptionPane.showMessageDialog(this, "Showtime updated.", "Showtime Updated", JOptionPane.INFORMATION_MESSAGE);
            }

            adminDashboard.showShowtimeList();

        } catch (IllegalArgumentException | IllegalStateException e) {
            errorLabel.setText(e.getMessage());

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Unable to save showtime. Please try again.");
        }
    }
}
