package org.example.model;

public class Seat {

    private int id;
    private int screeningId;
    private int row;
    private int number;
    private boolean booked;

    public Seat() {
    }

    public Seat(int id, int screeningId, int row,
                int number, boolean booked) {
        this.id = id;
        this.screeningId = screeningId;
        this.row = row;
        this.number = number;
        this.booked = booked;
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

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public boolean isBooked() {
        return booked;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }
}
