package org.example.model;

import java.time.LocalDate;
import java.time.LocalTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class Screening {

    private int id;
    private int movieId;
    private int cinemaId;
    private int hallId;

    private LocalDate date;
    private LocalTime startTime;
    private int duration;

    public Screening() {
    }

    public Screening(int id, int movieId, int cinemaId,
                     int hallId, LocalDate date,
                     LocalTime startTime, int duration) {
        this.id = id;
        this.movieId = movieId;
        this.cinemaId = cinemaId;
        this.hallId = hallId;
        this.date = date;
        this.startTime = startTime;
        this.duration = duration;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public int getCinemaId() {
        return cinemaId;
    }

    public void setCinemaId(int cinemaId) {
        this.cinemaId = cinemaId;
    }

    public int getHallId() {
        return hallId;
    }

    public void setHallId(int hallId) {
        this.hallId = hallId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    @JsonIgnore
    public LocalTime getEndTime() {
        return startTime.plusMinutes(duration);
    }
}

