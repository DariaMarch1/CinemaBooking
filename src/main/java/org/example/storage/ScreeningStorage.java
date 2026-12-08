package org.example.storage;

import org.example.model.Screening;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;

public class ScreeningStorage extends JsonStorage<Screening> {

    public ScreeningStorage() {
        super(
                "data/screenings.json",
                new TypeReference<List<Screening>>() {}
        );
    }
}