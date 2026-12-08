package org.example.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import org.example.model.Cinema;

import java.io.IOException;
import java.util.List;

public class CinemaStorage {

    private final JsonStorage<Cinema> storage;

    public CinemaStorage() {
        storage = new JsonStorage<>(
                "data/cinemas.json",
                new TypeReference<List<Cinema>>() {}
        );
    }

    public List<Cinema> getAll() throws IOException {
        return storage.readAll();
    }

    public void saveAll(List<Cinema> cinemas) throws IOException {
        storage.writeAll(cinemas);
    }
}

