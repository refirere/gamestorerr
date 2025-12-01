package com.example.gamestorerr.model;

public class Game {
    private int id;
    private String title;
    private String description;
    private String genre;
    private double price;
    private double rating;
    private byte[] thumbnail;
    private byte[] screenshots;
    private int userId;

    public Game() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public byte[] getThumbnail() { return thumbnail; }
    public void setThumbnail(byte[] thumbnail) { this.thumbnail = thumbnail; }

    public byte[] getScreenshots() { return screenshots; }
    public void setScreenshots(byte[] screenshots) { this.screenshots = screenshots; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
}