package org.example.storage;

import org.example.model.Movie;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;

public class MovieStorage extends JsonStorage<Movie> {

    public MovieStorage() {
        super(
                "data/movies.json",
                new TypeReference<List<Movie>>() {}
        );
    }
}
