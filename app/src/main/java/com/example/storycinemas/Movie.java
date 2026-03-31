package com.example.storycinemas;

import android.os.Parcel;
import android.os.Parcelable;

public class Movie implements Parcelable {
    private int id;
    private String title;
    private String year;
    private String genre;
    private String duration;
    private String description;
    private int posterResId;
    private String type;
    private double rating;
    private int trailerResId; // Ресурс трейлера
    private int movieResId;   // Ресурс полного фильма

    public Movie(int id, String title, String year, String genre,
                 String duration, String description, int posterResId,
                 String type, double rating, int trailerResId, int movieResId) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.genre = genre;
        this.duration = duration;
        this.description = description;
        this.posterResId = posterResId;
        this.type = type;
        this.rating = rating;
        this.trailerResId = trailerResId;
        this.movieResId = movieResId;
    }

    protected Movie(Parcel in) {
        id = in.readInt();
        title = in.readString();
        year = in.readString();
        genre = in.readString();
        duration = in.readString();
        description = in.readString();
        posterResId = in.readInt();
        type = in.readString();
        rating = in.readDouble();
        trailerResId = in.readInt();
        movieResId = in.readInt();
    }

    public static final Creator<Movie> CREATOR = new Creator<Movie>() {
        @Override
        public Movie createFromParcel(Parcel in) {
            return new Movie(in);
        }

        @Override
        public Movie[] newArray(int size) {
            return new Movie[size];
        }
    };

    // Геттеры
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getYear() { return year; }
    public String getGenre() { return genre; }
    public String getDuration() { return duration; }
    public String getDescription() { return description; }
    public int getPosterResId() { return posterResId; }
    public String getType() { return type; }
    public double getRating() { return rating; }
    public int getTrailerResId() { return trailerResId; }
    public int getMovieResId() { return movieResId; }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(title);
        dest.writeString(year);
        dest.writeString(genre);
        dest.writeString(duration);
        dest.writeString(description);
        dest.writeInt(posterResId);
        dest.writeString(type);
        dest.writeDouble(rating);
        dest.writeInt(trailerResId);
        dest.writeInt(movieResId);
    }
}