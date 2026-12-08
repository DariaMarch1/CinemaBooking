package org.example.service;

import org.example.model.Hall;
import org.example.storage.HallStorage;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class HallService {

    private final HallStorage hallStorage;

    public HallService() {
        hallStorage = new HallStorage();
    }

    public List<Hall> getAllHalls() throws IOException {
        return hallStorage.getAll();
    }

    public List<Hall> getHallsByCinemaId(int cinemaId) throws IOException {

        return hallStorage.getAll()
                .stream()
                .filter(hall -> hall.getCinemaId() == cinemaId)
                .collect(Collectors.toList());
    }

    public Hall getHallById(int id) throws IOException {

        return hallStorage.getAll()
                .stream()
                .filter(hall -> hall.getId() == id)
                .findFirst()
                .orElse(null);
    }
}
