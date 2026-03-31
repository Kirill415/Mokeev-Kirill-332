package com.example.storycinemas;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class User implements Serializable {
    private String username;
    private String password;
    private long creationDate;

    // Константы для администратора
    public static final String ADMIN_USERNAME = "admin314";
    public static final String ADMIN_PASSWORD = "87Ws@qi1c";

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.creationDate = System.currentTimeMillis();
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public long getCreationDate() {
        return creationDate;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setCreationDate(long creationDate) {
        this.creationDate = creationDate;
    }

    // Проверка, является ли пользователь администратором
    public boolean isAdmin() {
        return ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password);
    }

    public String getFormattedCreationDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        sdf.setTimeZone(TimeZone.getDefault());
        return sdf.format(new Date(creationDate));
    }
}