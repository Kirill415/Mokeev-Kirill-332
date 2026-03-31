package com.example.storycinemas;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private List<Movie> movies;
    private OnMovieClickListener listener;
    private int lastPosition = -1;

    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
    }

    public MovieAdapter(List<Movie> movies, OnMovieClickListener listener) {
        this.movies = movies;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movies.get(position);
        holder.bind(movie, listener);

        // Анимация появления элемента
        setAnimation(holder.itemView, position);
    }

    private void setAnimation(View view, int position) {
        if (position > lastPosition) {
            view.setAlpha(0f);
            view.setTranslationY(100f);
            view.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(400)
                    .setStartDelay(position * 50)
                    .start();
            lastPosition = position;
        }
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    public void updateList(List<Movie> newList) {
        movies = newList;
        lastPosition = -1;
        notifyDataSetChanged();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        private ImageView posterImageView;
        private TextView titleTextView;
        private TextView yearTextView;
        private TextView genreTextView;
        private RatingBar ratingBar;
        private TextView typeTextView;
        private CardView cardView;
        private Animation scaleAnimation;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            posterImageView = itemView.findViewById(R.id.posterImageView);
            titleTextView = itemView.findViewById(R.id.titleTextView);
            yearTextView = itemView.findViewById(R.id.yearTextView);
            genreTextView = itemView.findViewById(R.id.genreTextView);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            typeTextView = itemView.findViewById(R.id.typeTextView);
            cardView = itemView.findViewById(R.id.cardView);
            scaleAnimation = AnimationUtils.loadAnimation(itemView.getContext(), R.anim.scale_button);
        }

        public void bind(Movie movie, OnMovieClickListener listener) {
            posterImageView.setImageResource(movie.getPosterResId());
            titleTextView.setText(movie.getTitle());
            yearTextView.setText(movie.getYear());
            genreTextView.setText(movie.getGenre());
            ratingBar.setRating((float) movie.getRating() / 2);
            typeTextView.setText(movie.getType());

            // Анимация при нажатии на карточку
            cardView.setOnClickListener(v -> {
                v.startAnimation(scaleAnimation);
                listener.onMovieClick(movie);
            });

            // Анимация при наведении (для TV/мыши)
            cardView.setOnHoverListener((v, event) -> {
                float targetScale = event.getAction() == android.view.MotionEvent.ACTION_HOVER_ENTER ? 1.05f : 1f;
                v.animate()
                        .scaleX(targetScale)
                        .scaleY(targetScale)
                        .setDuration(200)
                        .start();
                return false;
            });
        }
    }
}