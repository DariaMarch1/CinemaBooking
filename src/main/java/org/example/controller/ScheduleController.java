
package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import org.example.model.Cinema;
import org.example.model.Movie;
import org.example.model.Screening;
import org.example.service.CinemaService;
import org.example.service.MovieService;
import org.example.service.ScheduleService;
import org.example.util.ScreenManager;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class ScheduleController {

    @FXML
    private ComboBox<Cinema> cinemaComboBox;

    @FXML
    private DatePicker datePicker;

    @FXML
    private VBox scheduleContainer;

    private final CinemaService cinemaService = new CinemaService();
    private final MovieService movieService = new MovieService();
    private final ScheduleService scheduleService = new ScheduleService();

    // Запоминаем последние выбранные параметры
    private static int selectedCinemaId = -1;
    private static LocalDate selectedDate = null;

    @FXML
    public void initialize() {

        cinemaComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cinema cinema) {
                return cinema == null ? "" : cinema.getName();
            }

            @Override
            public Cinema fromString(String string) {
                return null;
            }
        });

        // Если дата уже выбиралась, восстанавливаем её
        if (selectedDate == null) {
            selectedDate = LocalDate.now().plusDays(1);
        }

        datePicker.setValue(selectedDate);

        try {
            cinemaComboBox.getItems().setAll(cinemaService.getAllCinemas());

            // Восстанавливаем последний выбранный кинотеатр
            Cinema savedCinema = cinemaComboBox.getItems().stream()
                    .filter(c -> c.getId() == selectedCinemaId)
                    .findFirst()
                    .orElse(null);

            if (savedCinema != null) {
                cinemaComboBox.setValue(savedCinema);
            } else if (!cinemaComboBox.getItems().isEmpty()) {
                cinemaComboBox.getSelectionModel().selectFirst();
            }

            if (cinemaComboBox.getValue() != null) {
                selectedCinemaId = cinemaComboBox.getValue().getId();
            }

            // Обновление при смене кинотеатра
            cinemaComboBox.valueProperty().addListener(
                    (observable, oldValue, newValue) -> {
                        if (newValue != null) {
                            selectedCinemaId = newValue.getId();
                        }
                        showSchedule();
                    }
            );

            // Обновление при смене даты
            datePicker.valueProperty().addListener(
                    (observable, oldValue, newValue) -> {
                        if (newValue != null) {
                            selectedDate = newValue;
                        }
                        showSchedule();
                    }
            );

            showSchedule();

        } catch (IOException e) {
            showError("Не удалось загрузить кинотеатры");
            e.printStackTrace();
        }
    }

    @FXML
    private void showSchedule() {

        Cinema cinema = cinemaComboBox.getValue();
        LocalDate date = datePicker.getValue();

        scheduleContainer.getChildren().clear();

        if (cinema == null || date == null) {
            return;
        }

        try {
            List<Screening> screenings =
                    scheduleService.getScheduleForDate(date);

            if (screenings.isEmpty()) {
                screenings = scheduleService.generateSchedule(date);
            }

            List<Movie> movies = movieService.getAllMovies();

            int cinemaId = cinema.getId();

            for (Screening screening : screenings) {

                if (screening.getCinemaId() != cinemaId) {
                    continue;
                }

                Movie movie = movies.stream()
                        .filter(m -> m.getId() == screening.getMovieId())
                        .findFirst()
                        .orElse(null);

                if (movie == null) {
                    continue;
                }

                Button session = new Button(
                        screening.getStartTime()
                                + " — "
                                + movie.getTitle()
                                + " (" + screening.getDuration() + " мин.)"
                );

                session.setStyle(
                        "-fx-text-fill: white;" +
                                "-fx-font-size: 16px;" +
                                "-fx-padding: 12px;" +
                                "-fx-background-color: #343a50;" +
                                "-fx-background-radius: 8px;" +
                                "-fx-cursor: hand;"
                );

                session.setMaxWidth(Double.MAX_VALUE);

                session.setOnAction(event ->
                        openBooking(screening.getId())
                );

                scheduleContainer.getChildren().add(session);
            }

            if (scheduleContainer.getChildren().isEmpty()) {
                scheduleContainer.getChildren().add(
                        new Label("На выбранную дату сеансов нет")
                );
            }

        } catch (IOException e) {
            showError("Не удалось загрузить расписание");
            e.printStackTrace();
        }
    }

    private void openBooking(int screeningId) {
        try {
            ScreenManager.showScreen(
                    "booking-view.fxml",
                    controller -> {
                        BookingController bookingController =
                                (BookingController) controller;

                        bookingController.setScreeningId(screeningId);
                    }
            );

        } catch (IOException e) {
            showError("Не удалось открыть выбор мест");
            e.printStackTrace();
        }
    }

    @FXML
    private void goBack() {
        try {
            ScreenManager.showScreen("main-view.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
