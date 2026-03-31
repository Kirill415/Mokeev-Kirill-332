package com.example.storycinemas;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class DetailsFragment extends Fragment {

    private static final String ARG_MOVIE = "movie";
    private Movie movie;

    private ImageView posterImageView;
    private TextView titleTextView;
    private TextView yearTextView;
    private TextView genreTextView;
    private TextView durationTextView;
    private TextView typeTextView;
    private TextView descriptionTextView;
    private RatingBar ratingBar;

    public static DetailsFragment newInstance(Movie movie) {
        DetailsFragment fragment = new DetailsFragment();
        Bundle args = new Bundle();
        args.putParcelable(ARG_MOVIE, movie);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            movie = getArguments().getParcelable(ARG_MOVIE);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_details, container, false);

        posterImageView = view.findViewById(R.id.posterImageView);
        titleTextView = view.findViewById(R.id.titleTextView);
        yearTextView = view.findViewById(R.id.yearTextView);
        genreTextView = view.findViewById(R.id.genreTextView);
        durationTextView = view.findViewById(R.id.durationTextView);
        typeTextView = view.findViewById(R.id.typeTextView);
        descriptionTextView = view.findViewById(R.id.descriptionTextView);
        ratingBar = view.findViewById(R.id.ratingBar);

        if (movie != null) {
            displayMovieDetails();
        }

        return view;
    }

    private void displayMovieDetails() {
        // Используем стандартный setImageResource вместо Glide
        posterImageView.setImageResource(movie.getPosterResId());
        titleTextView.setText(movie.getTitle());
        yearTextView.setText("Год: " + movie.getYear());
        genreTextView.setText("Жанр: " + movie.getGenre());
        durationTextView.setText("Длительность: " + movie.getDuration());
        typeTextView.setText("Тип: " + movie.getType());
        descriptionTextView.setText(movie.getDescription());
        ratingBar.setRating((float) movie.getRating() / 2);
    }
}