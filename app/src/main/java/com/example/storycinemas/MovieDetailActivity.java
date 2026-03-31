package com.example.storycinemas;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.appbar.CollapsingToolbarLayout;

public class MovieDetailActivity extends AppCompatActivity {

    private ImageView posterImageView;
    private TextView titleTextView;
    private TextView yearTextView;
    private TextView genreTextView;
    private TextView durationTextView;
    private TextView typeTextView;
    private TextView descriptionTextView;
    private RatingBar ratingBar;
    private Button btnWatch;
    private Movie currentMovie;

    public static void start(Context context, Movie movie) {
        Intent intent = new Intent(context, MovieDetailActivity.class);
        intent.putExtra("movie", movie);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        currentMovie = getIntent().getParcelableExtra("movie");

        if (currentMovie != null) {
            initViews();
            displayMovieDetails(currentMovie);
            setupWatchButton(currentMovie);
        } else {
            Toast.makeText(this, "Ошибка загрузки фильма", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        posterImageView = findViewById(R.id.posterImageView);
        titleTextView = findViewById(R.id.titleTextView);
        yearTextView = findViewById(R.id.yearTextView);
        genreTextView = findViewById(R.id.genreTextView);
        durationTextView = findViewById(R.id.durationTextView);
        typeTextView = findViewById(R.id.typeTextView);
        descriptionTextView = findViewById(R.id.descriptionTextView);
        ratingBar = findViewById(R.id.ratingBar);
        btnWatch = findViewById(R.id.btnWatch);

        // Показываем кнопку сразу
        btnWatch.setVisibility(View.VISIBLE);
        btnWatch.setText("▶ Смотреть трейлер");
    }

    private void displayMovieDetails(Movie movie) {
        posterImageView.setImageResource(movie.getPosterResId());
        titleTextView.setText(movie.getTitle());
        yearTextView.setText("Год: " + movie.getYear());
        genreTextView.setText("Жанр: " + movie.getGenre());
        durationTextView.setText("Длительность: " + movie.getDuration());
        typeTextView.setText("Тип: " + movie.getType());
        descriptionTextView.setText(movie.getDescription());
        ratingBar.setRating((float) movie.getRating() / 2);
    }

    private void setupWatchButton(Movie movie) {
        btnWatch.setOnClickListener(v -> {
            // Запускаем просмотр трейлера на весь экран
            if (movie.getTrailerResId() != 0) {
                VideoPlayerActivity.start(this, movie.getTrailerResId(), "Трейлер: " + movie.getTitle());
            } else {
                Toast.makeText(this, "Трейлер временно недоступен", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}