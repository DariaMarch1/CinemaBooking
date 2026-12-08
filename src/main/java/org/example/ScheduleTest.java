
package org.example;

import org.example.model.Cinema;
import org.example.model.Hall;
import org.example.model.Movie;
import org.example.service.CinemaService;
import org.example.service.HallService;
import org.example.service.MovieService;
import java.io.File;

import java.util.List;

public class ScheduleTest {

    public static void main(String[] args) throws Exception {

        System.out.println("Путь к проекту: " +
                new File(".").getAbsolutePath());

        System.out.println("cinemas.json существует: " +
                new File("data/cinemas.json").exists());

        System.out.println("halls.json существует: " +
                new File("data/halls.json").exists());

        System.out.println("movies.json существует: " +
                new File("data/movies.json").exists());

        MovieService movieService = new MovieService();
        CinemaService cinemaService = new CinemaService();
        HallService hallService = new HallService();

        List<Movie> movies = movieService.getAllMovies();
        List<Cinema> cinemas = cinemaService.getAllCinemas();
        List<Hall> halls = hallService.getAllHalls();

        System.out.println("Фильмы: " + movies.size());
        System.out.println("Кинотеатры: " + cinemas.size());
        System.out.println("Залы: " + halls.size());

        for (Movie movie : movies) {
            System.out.println(
                    movie.getTitle() + " — "
                            + movie.getDuration() + " минут"
            );
        }

        for (Cinema cinema : cinemas) {
            System.out.println(
                    cinema.getName() + ": "
                            + hallService.getHallsByCinemaId(cinema.getId()).size()
                            + " залов"
            );
        }
    }
}
