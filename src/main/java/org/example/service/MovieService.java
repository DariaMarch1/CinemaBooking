
package org.example.service;

import org.example.model.Movie;
import org.example.storage.MovieStorage;

import java.io.IOException;
import java.util.List;

public class MovieService {

    private final MovieStorage movieStorage;

    public MovieService() {
        this.movieStorage = new MovieStorage();
    }

    public List<Movie> getAllMovies() throws IOException {
        return movieStorage.readAll();
    }

    public Movie getMovieById(int id) throws IOException {

        List<Movie> movies = movieStorage.readAll();

        for (Movie movie : movies) {
            if (movie.getId() == id) {
                return movie;
            }
        }

        return null;
    }
}
