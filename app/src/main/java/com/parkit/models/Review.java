package com.parkit.models;

import java.io.Serializable;

public class Review implements Serializable {
    private String userName;
    private String userAvatar;
    private float rating;
    private String comment;
    private String date;

    public Review(String userName, String userAvatar, float rating, String comment, String date) {
        this.userName = userName;
        this.userAvatar = userAvatar;
        this.rating = rating;
        this.comment = comment;
        this.date = date;
    }

    // Getters
    public String getUserName() { return userName; }
    public String getUserAvatar() { return userAvatar; }
    public float getRating() { return rating; }
    public String getComment() { return comment; }
    public String getDate() { return date; }
}
