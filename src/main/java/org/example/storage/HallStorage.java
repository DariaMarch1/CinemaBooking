package org.example.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import org.example.model.Hall;

import java.io.IOException;
import java.util.List;

public class HallStorage {

    private final JsonStorage<Hall> storage;

    public HallStorage() {
        storage = new JsonStorage<>(
                "data/halls.json",
                new TypeReference<List<Hall>>() {}
        );
    }

    public List<Hall> getAll() throws IOException {
        return storage.readAll();
    }

    public void saveAll(List<Hall> halls) throws IOException {
        storage.writeAll(halls);
    }
}
