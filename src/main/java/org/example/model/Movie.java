package org.example.model;

public class Movie {

    private int id;
    private String title;
    private String genre;
    private String rating;
    private String description;
    private String poster;
    private int duration;

    public Movie() {
    }

    // Старый конструктор оставляем для совместимости
    public Movie(int id, String title, String genre,
                 String rating, String description, String poster) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.rating = rating;
        this.description = description;
        this.poster = poster;
    }

    // Новый конструктор с продолжительностью фильма
    public Movie(int id, String title, String genre,
                 String rating, String description,
                 String poster, int duration) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.rating = rating;
        this.description = description;
        this.poster = poster;
        this.duration = duration;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPoster() {
        return poster;
    }

    public void setPoster(String poster) {
        this.poster = poster;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }
}


