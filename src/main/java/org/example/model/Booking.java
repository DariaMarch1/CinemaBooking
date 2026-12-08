package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Booking {

    private int id;
    private int screeningId;
    private List<Integer> seatIds = new ArrayList<>();
    private LocalDateTime bookingDate;

    public Booking() {
    }

    public Booking(int id, int screeningId,
                   List<Integer> seatIds,
                   LocalDateTime bookingDate) {
        this.id = id;
        this.screeningId = screeningId;
        this.seatIds = new ArrayList<>(seatIds);
        this.bookingDate = bookingDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getScreeningId() {
        return screeningId;
    }

    public void setScreeningId(int screeningId) {
        this.screeningId = screeningId;
    }

    public List<Integer> getSeatIds() {
        return seatIds;
    }

    public void setSeatIds(List<Integer> seatIds) {
        this.seatIds = seatIds == null
                ? new ArrayList<>()
                : new ArrayList<>(seatIds);
    }

    // Поддержка старых записей в JSON
    @JsonProperty(value = "seatId", access = JsonProperty.Access.WRITE_ONLY)
    public void setLegacySeatId(int seatId) {
        if (seatIds == null) {
            seatIds = new ArrayList<>();
        }

        if (!seatIds.contains(seatId)) {
            seatIds.add(seatId);
        }
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }
}
