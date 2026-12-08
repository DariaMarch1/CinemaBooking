package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import org.example.model.Screening;
import org.example.model.Booking;
import org.example.model.Seat;
import org.example.model.Movie;
import org.example.service.BookingService;
import org.example.service.MovieService;
import org.example.storage.ScreeningStorage;
import org.example.util.ScreenManager;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BookingController {

    @FXML
    private Label screeningInfo;

    @FXML
    private VBox seatsContainer;

    private final BookingService bookingService = new BookingService();
    private final MovieService movieService = new MovieService();
    private final ScreeningStorage screeningStorage = new ScreeningStorage();

    private int screeningId;

    private final List<Seat> selectedSeats = new ArrayList<>();

    public void setScreeningId(int screeningId) {
        this.screeningId = screeningId;
        loadScreeningInfo();
        loadSeats();
    }

    private void loadScreeningInfo() {

        try {
            Screening screening = screeningStorage.readAll().stream()
                    .filter(s -> s.getId() == screeningId)
                    .findFirst()
                    .orElse(null);

            if (screening == null) {
                screeningInfo.setText("Выбор мест");
                return;
            }

            Movie movie = movieService.getAllMovies().stream()
                    .filter(m -> m.getId() == screening.getMovieId())
                    .findFirst()
                    .orElse(null);

            String title = movie == null ? "Фильм" : movie.getTitle();

            screeningInfo.setText(
                    title + " | " +
                            screening.getDate().format(
                                    DateTimeFormatter.ofPattern("dd.MM.yyyy")
                            ) +
                            " | " + screening.getStartTime() +
                            " | Зал №" + screening.getHallId()
            );

        } catch (IOException e) {
            showError("Не удалось загрузить информацию о сеансе");
            e.printStackTrace();
        }
    }

    private void loadSeats() {

        try {
            seatsContainer.getChildren().clear();
            selectedSeats.clear();

            List<Seat> seats =
                    bookingService.getSeatsForScreening(screeningId);

            for (int row = 1; row <= 8; row++) {

                HBox rowBox = new HBox(10);
                rowBox.setAlignment(javafx.geometry.Pos.CENTER);

                for (Seat seat : seats) {

                    if (seat.getRow() != row) {
                        continue;
                    }

                    Button seatButton = new Button(
                            seat.isBooked()
                                    ? "✕"
                                    : String.valueOf(seat.getNumber())
                    );

                    seatButton.setPrefSize(46, 46);
                    seatButton.setMinSize(46, 46);
                    seatButton.setMaxSize(46, 46);

                    if (seat.isBooked()) {

                        seatButton.setStyle(
                                "-fx-background-color: #2864c7;" +
                                        "-fx-text-fill: white;" +
                                        "-fx-font-weight: bold;" +
                                        "-fx-background-radius: 7px;"
                        );

                        seatButton.setDisable(true);

                    } else {

                        seatButton.setStyle(
                                "-fx-background-color: white;" +
                                        "-fx-text-fill: #2864c7;" +
                                        "-fx-border-color: #2864c7;" +
                                        "-fx-border-width: 2px;" +
                                        "-fx-background-radius: 7px;" +
                                        "-fx-border-radius: 7px;"
                        );

                        seatButton.setOnAction(
                                event -> toggleSeat(seat, seatButton)
                        );
                    }

                    rowBox.getChildren().add(seatButton);
                }

                seatsContainer.getChildren().add(rowBox);
            }

        } catch (IOException e) {
            showError("Не удалось загрузить места");
            e.printStackTrace();
        }
    }

    private void toggleSeat(Seat seat, Button button) {

        if (selectedSeats.contains(seat)) {

            selectedSeats.remove(seat);

            button.setStyle(
                    "-fx-background-color: white;" +
                            "-fx-text-fill: #2864c7;" +
                            "-fx-border-color: #2864c7;" +
                            "-fx-border-width: 2px;" +
                            "-fx-background-radius: 7px;" +
                            "-fx-border-radius: 7px;"
            );

        } else {

            selectedSeats.add(seat);

            button.setStyle(
                    "-fx-background-color: #2864c7;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 7px;"
            );
        }
    }

    @FXML
    private void bookSelectedSeats() {

        if (selectedSeats.isEmpty()) {
            showError("Сначала выберите места");
            return;
        }

        StringBuilder seatInfo = new StringBuilder();

        List<Integer> seatIds = new ArrayList<>();

        for (Seat seat : selectedSeats) {

            seatIds.add(seat.getId());

            seatInfo.append(seat.getRow())
                    .append(" ряд, место ")
                    .append(seat.getNumber())
                    .append("\n");
        }

        int bookedCount = selectedSeats.size();

        try {

            // Создаём одну бронь на все выбранные места
            Booking booking = bookingService.createBooking(screeningId, seatIds);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);

            alert.setTitle("Бронирование");
            alert.setHeaderText("Билеты успешно забронированы");

            alert.setContentText(
                    "Номер брони: " + booking.getId() +
                            "\nКоличество билетов: " + bookedCount +
                            "\n\nЗабронированные места:\n" + seatInfo
            );

            alert.showAndWait();

            loadSeats();

        } catch (IOException | IllegalArgumentException e) {

            showError(e.getMessage());
            loadSeats();
        }
    }

    @FXML
    private void goBack() {

        try {
            ScreenManager.showScreen("schedule-view.fxml");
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
