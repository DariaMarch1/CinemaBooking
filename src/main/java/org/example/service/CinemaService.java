package org.example.service;

import org.example.model.Cinema;
import org.example.storage.CinemaStorage;

import java.io.IOException;
import java.util.List;

public class CinemaService {

    private final CinemaStorage cinemaStorage;

    public CinemaService() {
        cinemaStorage = new CinemaStorage();
    }

    public List<Cinema> getAllCinemas() throws IOException {
        return cinemaStorage.getAll();
    }

    public Cinema getCinemaById(int id) throws IOException {

        return cinemaStorage.getAll()
                .stream()
                .filter(cinema -> cinema.getId() == id)
                .findFirst()
                .orElse(null);
    }
}

