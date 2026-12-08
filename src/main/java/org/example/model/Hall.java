package org.example.model;

public class Hall {

    private int id;
    private int cinemaId;
    private int rows;
    private int seatsPerRow;

    public Hall() {
    }

    public Hall(int id, int cinemaId, int rows, int seatsPerRow) {
        this.id = id;
        this.cinemaId = cinemaId;
        this.rows = rows;
        this.seatsPerRow = seatsPerRow;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCinemaId() {
        return cinemaId;
    }

    public void setCinemaId(int cinemaId) {
        this.cinemaId = cinemaId;
    }

    public int getRows() {
        return rows;
    }

    public void setRows(int rows) {
        this.rows = rows;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    public void setSeatsPerRow(int seatsPerRow) {
        this.seatsPerRow = seatsPerRow;
    }
}
