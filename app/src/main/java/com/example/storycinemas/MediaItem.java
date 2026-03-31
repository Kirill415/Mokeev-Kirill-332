package com.example.storycinemas.models;

import android.os.Parcel;
import android.os.Parcelable;

public class MediaItem implements Parcelable {
    private int id;
    private String title;
    private String originalTitle;
    private String year;
    private String rating;
    private String genre;
    private String description;
    private String posterUrl;
    private String backdropUrl;
    private String duration;
    private String type; // "movie" or "series"
    private int seasons; // for series
    private int episodes; // for series

    public MediaItem(int id, String title, String originalTitle, String year,
                     String rating, String genre, String description,
                     String posterUrl, String backdropUrl, String duration,
                     String type) {
        this.id = id;
        this.title = title;
        this.originalTitle = originalTitle;
        this.year = year;
        this.rating = rating;
        this.genre = genre;
        this.description = description;
        this.posterUrl = posterUrl;
        this.backdropUrl = backdropUrl;
        this.duration = duration;
        this.type = type;
        this.seasons = 0;
        this.episodes = 0;
    }

    protected MediaItem(Parcel in) {
        id = in.readInt();
        title = in.readString();
        originalTitle = in.readString();
        year = in.readString();
        rating = in.readString();
        genre = in.readString();
        description = in.readString();
        posterUrl = in.readString();
        backdropUrl = in.readString();
        duration = in.readString();
        type = in.readString();
        seasons = in.readInt();
        episodes = in.readInt();
    }

    public static final Creator<MediaItem> CREATOR = new Creator<MediaItem>() {
        @Override
        public MediaItem createFromParcel(Parcel in) {
            return new MediaItem(in);
        }

        @Override
        public MediaItem[] newArray(int size) {
            return new MediaItem[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(title);
        dest.writeString(originalTitle);
        dest.writeString(year);
        dest.writeString(rating);
        dest.writeString(genre);
        dest.writeString(description);
        dest.writeString(posterUrl);
        dest.writeString(backdropUrl);
        dest.writeString(duration);
        dest.writeString(type);
        dest.writeInt(seasons);
        dest.writeInt(episodes);
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getOriginalTitle() { return originalTitle; }
    public void setOriginalTitle(String originalTitle) { this.originalTitle = originalTitle; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public String getBackdropUrl() { return backdropUrl; }
    public void setBackdropUrl(String backdropUrl) { this.backdropUrl = backdropUrl; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getSeasons() { return seasons; }
    public void setSeasons(int seasons) { this.seasons = seasons; }

    public int getEpisodes() { return episodes; }
    public void setEpisodes(int episodes) { this.episodes = episodes; }
}