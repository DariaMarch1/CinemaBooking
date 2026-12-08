package org.example.storage;

import org.example.model.Booking;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;

public class BookingStorage extends JsonStorage<Booking> {

    public BookingStorage() {
        super(
                "data/bookings.json",
                new TypeReference<List<Booking>>() {}
        );
    }
}
