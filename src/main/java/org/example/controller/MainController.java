
package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import org.example.model.Movie;
import org.example.service.MovieService;
import org.example.util.ScreenManager;

import javafx.geometry.Pos;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MainController {

    @FXML
    private HBox moviesContainer;

    @FXML
    private StackPane moviesViewport;

    @FXML
    private Button prevButton;

    @FXML
    private Button nextButton;

    private final MovieService movieService = new MovieService();

    private List<Movie> movies = new ArrayList<>();

    private int currentIndex = 0;
    private int visibleMovies = 1;

    private double cardWidth = 200;

    private static final int MAX_VISIBLE_MOVIES = 4;
    private static final double MIN_CARD_WIDTH = 160;
    private static final double MAX_CARD_WIDTH = 320;
    private static final double CARD_SPACING = 20;

    @FXML
    public void initialize() {

        Rectangle clip = new Rectangle();
        StackPane.setAlignment(moviesContainer, Pos.TOP_LEFT);
        clip.widthProperty().bind(moviesViewport.widthProperty());
        clip.heightProperty().bind(moviesViewport.heightProperty());
        moviesViewport.setClip(clip);

        try {
            movies = movieService.getAllMovies();
        } catch (IOException e) {
            showError("Не удалось загрузить список фильмов");
            e.printStackTrace();
        }

        moviesViewport.widthProperty().addListener(
                (observable, oldValue, newValue) -> layoutCarousel()
        );

        moviesViewport.heightProperty().addListener(
                (observable, oldValue, newValue) -> layoutCarousel()
        );

        layoutCarousel();
    }

    private void layoutCarousel() {

        double viewportWidth = moviesViewport.getWidth();
        double viewportHeight = moviesViewport.getHeight();

        if (viewportWidth <= 0 || viewportHeight <= 0 || movies.isEmpty()) {
            return;
        }

        // Не показываем больше четырёх постеров
        visibleMovies = Math.min(MAX_VISIBLE_MOVIES, movies.size());

        // Если окно слишком узкое, уменьшаем количество видимых карточек
        while (visibleMovies > 1 &&
                (viewportWidth - CARD_SPACING * (visibleMovies - 1))
                        / visibleMovies < MIN_CARD_WIDTH) {
            visibleMovies--;
        }

        // Рассчитываем ширину карточки по ширине окна
        double widthByViewport =
                (viewportWidth - CARD_SPACING * (visibleMovies - 1))
                        / visibleMovies;

        // Учитываем высоту области просмотра
        double widthByHeight = (viewportHeight - 110) / 1.3 + 24;

        cardWidth = Math.min(
                MAX_CARD_WIDTH,
                Math.min(widthByViewport, widthByHeight)
        );

        currentIndex = Math.min(
                currentIndex,
                Math.max(0, movies.size() - visibleMovies)
        );

        showMovies();
        updateCarousel();
    }

    private void showMovies() {

        moviesContainer.getChildren().clear();

        for (Movie movie : movies) {
            moviesContainer.getChildren().add(createMovieCard(movie));
        }
    }

    private VBox createMovieCard(Movie movie) {

        VBox card = new VBox(10);

        card.setPrefWidth(cardWidth);
        card.setMinWidth(cardWidth);
        card.setMaxWidth(cardWidth);

        card.setStyle(
                "-fx-background-color: #292d3e;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-padding: 12px;"
        );

        ImageView posterView = new ImageView();

        double posterWidth = cardWidth - 24;

        posterView.setFitWidth(posterWidth);
        posterView.setFitHeight(posterWidth * 1.3);
        posterView.setPreserveRatio(true);

        String posterPath = movie.getPoster();

        if (posterPath != null && !posterPath.isBlank()) {

            try (InputStream stream =
                         getClass().getResourceAsStream(posterPath)) {

                if (stream != null) {
                    posterView.setImage(new Image(stream));
                }

            } catch (Exception e) {
                System.out.println(
                        "Не удалось загрузить постер: " + posterPath
                );
            }
        }

        Label titleLabel = new Label(movie.getTitle());
        titleLabel.setWrapText(true);
        titleLabel.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;"
        );

        Label genreLabel = new Label(movie.getGenre());
        genreLabel.setWrapText(true);
        genreLabel.setStyle(
                "-fx-text-fill: #aaaaaa;" +
                        "-fx-font-size: 12px;"
        );

        Label ratingLabel = new Label(movie.getRating());
        ratingLabel.setStyle(
                "-fx-text-fill: #e63946;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;"
        );

        card.getChildren().addAll(
                posterView,
                titleLabel,
                genreLabel,
                ratingLabel
        );

        return card;
    }

    @FXML
    private void showPreviousMovies() {

        if (currentIndex > 0) {
            currentIndex--;
            updateCarousel();
        }
    }

    @FXML
    private void showNextMovies() {

        if (currentIndex < movies.size() - visibleMovies) {
            currentIndex++;
            updateCarousel();
        }
    }

    private void updateCarousel() {

        // Ширина всех видимых карточек вместе с промежутками
        double rowWidth =
                visibleMovies * cardWidth
                        + (visibleMovies - 1) * CARD_SPACING;

        // Центрируем ряд постеров
        double centerOffset =
                (moviesViewport.getWidth() - rowWidth) / 2;

        // Смещаем ряд при переключении фильмов
        double offset =
                currentIndex * (cardWidth + CARD_SPACING);

        moviesContainer.setTranslateX(centerOffset - offset);

        prevButton.setDisable(currentIndex == 0);

        nextButton.setDisable(
                currentIndex >= movies.size() - visibleMovies
        );
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void openSchedule() {
        try {
            ScreenManager.showScreen("schedule-view.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Не удалось открыть расписание");
        }
    }

    @FXML
    private void openMyBookings() {
        try {
            ScreenManager.showScreen("my-bookings-view.fxml");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Не удалось открыть мои бронирования");
        }
    }
}


