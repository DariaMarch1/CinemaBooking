
package org.example.service;

import org.example.model.Cinema;
import org.example.model.Hall;
import org.example.model.Movie;
import org.example.model.Screening;

import org.example.storage.ScreeningStorage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ScheduleService {

    private final MovieService movieService;
    private final CinemaService cinemaService;
    private final HallService hallService;
    private final ScreeningStorage screeningStorage;

    private static final LocalTime OPENING_TIME =
            LocalTime.of(10, 0);

    private static final LocalTime CLOSING_TIME =
            LocalTime.of(23, 0);

    private static final int BREAK_MINUTES = 15;

    public ScheduleService() {
        movieService = new MovieService();
        cinemaService = new CinemaService();
        hallService = new HallService();
        screeningStorage = new ScreeningStorage();
    }

    // Автоматическое создание расписания на выбранную дату
    public List<Screening> generateSchedule(LocalDate date)
            throws IOException {

        if (date == null) {
            throw new IllegalArgumentException(
                    "Необходимо указать дату"
            );
        }

        List<Movie> movies = movieService.getAllMovies();
        List<Cinema> cinemas = cinemaService.getAllCinemas();
        List<Hall> halls = hallService.getAllHalls();

        if (movies.isEmpty()) {
            throw new IllegalStateException(
                    "Список фильмов пуст"
            );
        }

        if (cinemas.isEmpty() || halls.isEmpty()) {
            throw new IllegalStateException(
                    "Не найдены кинотеатры или залы"
            );
        }

        List<Screening> allScreenings =
                screeningStorage.readAll();

        // Удаляем старое расписание только на выбранную дату
        allScreenings.removeIf(
                screening -> date.equals(screening.getDate())
        );

        int nextId = allScreenings.stream()
                .mapToInt(Screening::getId)
                .max()
                .orElse(0) + 1;

        List<Screening> generatedScreenings =
                new ArrayList<>();

        // Обходим все кинотеатры
        for (Cinema cinema : cinemas) {

            // Находим залы конкретного кинотеатра
            List<Hall> cinemaHalls =
                    hallService.getHallsByCinemaId(cinema.getId());

            // Формируем расписание для каждого зала
            for (Hall hall : cinemaHalls) {

                LocalTime currentTime = OPENING_TIME;

                // Разные залы начинают с разных фильмов
                int movieIndex =
                        Math.floorMod(hall.getId() - 1, movies.size());

                int moviesScheduled = 0;

                // Каждый фильм показываем не более одного раза
                // в конкретном зале за день
                while (moviesScheduled < movies.size()) {

                    Movie movie = movies.get(movieIndex);

                    movieIndex = (movieIndex + 1) % movies.size();
                    moviesScheduled++;

                    if (movie.getDuration() <= 0) {
                        continue;
                    }

                    // Рассчитываем время окончания
// Проверяем время окончания фильма в минутах от начала суток
                    int endMinutes =
                            currentTime.getHour() * 60
                                    + currentTime.getMinute()
                                    + movie.getDuration();

// Максимальное время окончания — 01:00 следующего дня
                    int latestEndMinutes = 25 * 60;

                    if (endMinutes > latestEndMinutes) {
                        break;
                    }

                    LocalTime endTime =
                            currentTime.plusMinutes(movie.getDuration());

                    Screening screening = new Screening(
                            nextId++,
                            movie.getId(),
                            cinema.getId(),
                            hall.getId(),
                            date,
                            currentTime,
                            movie.getDuration()
                    );

                    generatedScreenings.add(screening);

                    // Следующий фильм начнётся через 15 минут
                    int nextStartMinutes = endMinutes + BREAK_MINUTES;

                    if (nextStartMinutes >= 24 * 60) {
                        break;
                    }

                    currentTime = endTime.plusMinutes(BREAK_MINUTES);

                    if (!currentTime.isBefore(CLOSING_TIME)) {
                        break;
                    }
                }
            }
        }

        if (generatedScreenings.isEmpty()) {
            throw new IllegalStateException(
                    "Не удалось сформировать расписание"
            );
        }

        // Сохраняем новое расписание
        allScreenings.addAll(generatedScreenings);

        screeningStorage.writeAll(allScreenings);

        return generatedScreenings;
    }

    // Получение расписания на выбранную дату
    public List<Screening> getScheduleForDate(LocalDate date)
            throws IOException {

        List<Screening> screenings =
                screeningStorage.readAll();

        return screenings.stream()
                .filter(screening ->
                        date.equals(screening.getDate())
                )
                .sorted((a, b) ->
                        a.getStartTime().compareTo(b.getStartTime())
                )
                .toList();
    }

}
