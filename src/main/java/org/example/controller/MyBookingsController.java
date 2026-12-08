
package org.example.controller;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import org.example.model.Booking;
import org.example.model.Cinema;
import org.example.model.Movie;
import org.example.model.Screening;
import javafx.geometry.Pos;
import org.example.service.BookingService;
import org.example.service.CinemaService;
import org.example.service.MovieService;
import org.example.storage.ScreeningStorage;
import org.example.util.ScreenManager;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class MyBookingsController {

    @FXML
    private VBox bookingsContainer;

    private final BookingService bookingService = new BookingService();
    private final MovieService movieService = new MovieService();
    private final CinemaService cinemaService = new CinemaService();
    private final ScreeningStorage screeningStorage = new ScreeningStorage();

    @FXML
    public void initialize() {
        loadBookings();
    }

    private void loadBookings() {

        bookingsContainer.getChildren().clear();
        bookingsContainer.setSpacing(15);

        try {
            List<Booking> bookings = bookingService.getAllBookings();
            List<Screening> screenings = screeningStorage.readAll();
            List<Movie> movies = movieService.getAllMovies();
            List<Cinema> cinemas = cinemaService.getAllCinemas();

            if (bookings.isEmpty()) {

                Label emptyLabel = new Label("У вас пока нет купленных билетов");

                emptyLabel.setStyle(
                        "-fx-font-size: 15px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-text-fill: #ffffff;"
                );

                emptyLabel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                emptyLabel.setAlignment(Pos.CENTER);

                bookingsContainer.setAlignment(Pos.CENTER);
                bookingsContainer.getChildren().add(emptyLabel);

                return;
            }

            for (Booking booking : bookings) {

                Screening screening = screenings.stream()
                        .filter(s -> s.getId() == booking.getScreeningId())
                        .findFirst()
                        .orElse(null);

                if (screening == null) {
                    continue;
                }

                Movie movie = movies.stream()
                        .filter(m -> m.getId() == screening.getMovieId())
                        .findFirst()
                        .orElse(null);

                Cinema cinema = cinemas.stream()
                        .filter(c -> c.getId() == screening.getCinemaId())
                        .findFirst()
                        .orElse(null);

                String movieTitle = movie == null
                        ? "Фильм"
                        : movie.getTitle();

                String cinemaName = cinema == null
                        ? "Кинотеатр"
                        : cinema.getName();

                VBox card = new VBox(10);
                card.setPadding(new Insets(15));
                card.setMaxWidth(Double.MAX_VALUE);

                card.setStyle(
                        "-fx-background-color: #292d3e;" +
                                "-fx-background-radius: 10px;"
                );

                Label movieLabel = new Label(movieTitle);

                movieLabel.setStyle(
                        "-fx-text-fill: white;" +
                                "-fx-font-size: 18px;" +
                                "-fx-font-weight: bold;"
                );

                Label cinemaLabel = new Label(
                        "Кинотеатр: " + cinemaName
                );

                Label hallLabel = new Label(
                        "Зал №" + screening.getHallId()
                );

                Label dateLabel = new Label(
                        "Дата: " + screening.getDate().format(
                                DateTimeFormatter.ofPattern("dd.MM.yyyy")
                        )
                );

                Label timeLabel = new Label(
                        "Время: " + screening.getStartTime()
                );

                Label bookingNumberLabel = new Label(
                        "Бронь №" + booking.getId()
                );

                Label seatsTitle = new Label("Забронированные места:");

                seatsTitle.setStyle(
                        "-fx-text-fill: white;" +
                                "-fx-font-size: 14px;" +
                                "-fx-font-weight: bold;"
                );

                VBox seatsList = new VBox(5);

                List<Integer> seatIds = booking.getSeatIds();

                Map<Integer, StringBuilder> seatsByRow = new TreeMap<>();

                for (Integer seatId : seatIds) {

                    int row = (seatId - 1) / 10 + 1;
                    int seatNumber = (seatId - 1) % 10 + 1;

                    StringBuilder numbers = seatsByRow.computeIfAbsent(
                            row, key -> new StringBuilder()
                    );

                    if (numbers.length() > 0) {
                        numbers.append(", ");
                    }

                    numbers.append(seatNumber);
                }

                for (Map.Entry<Integer, StringBuilder> entry : seatsByRow.entrySet()) {

                    Label seatLabel = new Label(
                            entry.getKey() + " ряд, место: " + entry.getValue()
                    );

                    seatLabel.setStyle(
                            "-fx-text-fill: #cccccc;" +
                                    "-fx-font-size: 14px;"
                    );

                    seatsList.getChildren().add(seatLabel);
                }

                for (Label label : List.of(
                        cinemaLabel,
                        hallLabel,
                        dateLabel,
                        timeLabel,
                        bookingNumberLabel
                )) {
                    label.setStyle(
                            "-fx-text-fill: #cccccc;" +
                                    "-fx-font-size: 14px;"
                    );
                }

                Button cancelButton = new Button("Отменить бронь");

                cancelButton.setStyle(
                        "-fx-background-color: #b83245;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 7px;" +
                                "-fx-padding: 9px 16px;" +
                                "-fx-cursor: hand;"
                );

                cancelButton.setOnAction(event ->
                        cancelBooking(booking.getId())
                );

                card.getChildren().addAll(
                        movieLabel,
                        cinemaLabel,
                        hallLabel,
                        dateLabel,
                        timeLabel,
                        bookingNumberLabel,
                        seatsTitle,
                        seatsList,
                        cancelButton
                );

                bookingsContainer.getChildren().add(card);
            }

            if (bookingsContainer.getChildren().isEmpty()) {
                bookingsContainer.getChildren().add(
                        new Label("У вас пока нет купленных билетов!")
                );
            }

        } catch (IOException e) {
            showError("Не удалось загрузить бронирования");
            e.printStackTrace();
        }
    }

    private void cancelBooking(int bookingId) {

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Отмена бронирования");
        confirmation.setHeaderText(
                "Вы действительно хотите отменить всю бронь?"
        );
        confirmation.setContentText(
                "Все места в этой брони снова станут свободными."
        );

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        try {
            boolean cancelled =
                    bookingService.cancelBooking(bookingId);

            if (cancelled) {

                Alert alert = new Alert(Alert.AlertType.INFORMATION);

                alert.setTitle("Бронирование");
                alert.setHeaderText("Бронь успешно отменена");
                alert.setContentText(
                        "Все места снова доступны для бронирования."
                );

                alert.showAndWait();

                loadBookings();
            }

        } catch (IOException e) {
            showError("Не удалось отменить бронирование");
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


