package com.example.storycinemas;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.VideoView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class VideoPlayerActivity extends AppCompatActivity {

    private VideoView videoView;
    private ProgressBar progressBar;
    private ImageView ivPlayPause;
    private ImageView ivBack;
    private ImageView ivExit;
    private LinearLayout controlsLayout;
    private TextView tvTitle;
    private TextView tvCurrentTime;
    private TextView tvDuration;
    private SeekBar seekBar;

    private Handler handler = new Handler();
    private int currentPosition = 0;
    private boolean isVideoPrepared = false;
    private String videoTitle;
    private Runnable hideControlsRunnable;
    private Runnable updateSeekBarRunnable;

    private static final String EXTRA_VIDEO_RES_ID = "video_res_id";
    private static final String EXTRA_VIDEO_TITLE = "video_title";

    public static void start(Context context, int videoResId, String title) {
        Intent intent = new Intent(context, VideoPlayerActivity.class);
        intent.putExtra(EXTRA_VIDEO_RES_ID, videoResId);
        intent.putExtra(EXTRA_VIDEO_TITLE, title);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);

        // Полноэкранный режим
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        int videoResId = getIntent().getIntExtra(EXTRA_VIDEO_RES_ID, 0);
        videoTitle = getIntent().getStringExtra(EXTRA_VIDEO_TITLE);

        if (videoResId == 0) {
            Toast.makeText(this, "Видео не найдено", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupVideoView(videoResId);
        setupControls();
    }

    private void initViews() {
        videoView = findViewById(R.id.videoView);
        progressBar = findViewById(R.id.progressBar);
        ivPlayPause = findViewById(R.id.ivPlayPause);
        ivBack = findViewById(R.id.ivBack);
        ivExit = findViewById(R.id.ivExit);
        controlsLayout = findViewById(R.id.controlsLayout);
        tvTitle = findViewById(R.id.tvTitle);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvDuration = findViewById(R.id.tvDuration);
        seekBar = findViewById(R.id.seekBar);

        if (videoTitle != null) {
            tvTitle.setText(videoTitle);
        }

        // Скрываем контроллеры через 3 секунды
        hideControlsRunnable = () -> controlsLayout.setVisibility(View.GONE);

        // Обновление SeekBar
        updateSeekBarRunnable = new Runnable() {
            @Override
            public void run() {
                if (videoView != null && isVideoPrepared && videoView.isPlaying()) {
                    int currentPosition = videoView.getCurrentPosition();
                    int duration = videoView.getDuration();

                    seekBar.setProgress(currentPosition);
                    tvCurrentTime.setText(formatTime(currentPosition));

                    handler.postDelayed(this, 1000);
                }
            }
        };
    }

    private void setupControls() {
        // Нажатие на экран - показать/скрыть контроллеры
        videoView.setOnClickListener(v -> {
            if (controlsLayout.getVisibility() == View.VISIBLE) {
                controlsLayout.setVisibility(View.GONE);
                handler.removeCallbacks(hideControlsRunnable);
            } else {
                controlsLayout.setVisibility(View.VISIBLE);
                handler.postDelayed(hideControlsRunnable, 3000);
            }
        });

        // Кнопка Play/Pause
        ivPlayPause.setOnClickListener(v -> {
            if (videoView.isPlaying()) {
                pauseVideo();
            } else {
                playVideo();
            }
        });

        // Кнопка Назад
        ivBack.setOnClickListener(v -> {
            finish();
        });

        // Кнопка Выход
        ivExit.setOnClickListener(v -> {
            finish();
        });

        // SeekBar
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && isVideoPrepared) {
                    videoView.seekTo(progress);
                    tvCurrentTime.setText(formatTime(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                handler.removeCallbacks(hideControlsRunnable);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                handler.postDelayed(hideControlsRunnable, 3000);
            }
        });
    }

    private void setupVideoView(int videoResId) {
        try {
            String uriPath = "android.resource://" + getPackageName() + "/" + videoResId;
            Uri videoUri = Uri.parse(uriPath);

            videoView.setVideoURI(videoUri);

            videoView.setOnPreparedListener(mp -> {
                isVideoPrepared = true;
                progressBar.setVisibility(View.GONE);
                mp.setLooping(false);

                int duration = videoView.getDuration();
                seekBar.setMax(duration);
                tvDuration.setText(formatTime(duration));

                // Показываем контроллеры на 3 секунды
                controlsLayout.setVisibility(View.VISIBLE);
                handler.postDelayed(hideControlsRunnable, 3000);

                // Запускаем обновление SeekBar
                handler.post(updateSeekBarRunnable);

                // Если была сохранена позиция, восстанавливаем
                if (currentPosition > 0) {
                    videoView.seekTo(currentPosition);
                }

                playVideo();
            });

            videoView.setOnCompletionListener(mp -> {
                ivPlayPause.setImageResource(android.R.drawable.ic_media_play);
                controlsLayout.setVisibility(View.VISIBLE);
                handler.removeCallbacks(hideControlsRunnable);
                handler.removeCallbacks(updateSeekBarRunnable);
            });

            videoView.setOnErrorListener((mp, what, extra) -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Ошибка воспроизведения видео", Toast.LENGTH_LONG).show();
                return false;
            });

            progressBar.setVisibility(View.VISIBLE);

        } catch (Exception e) {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Ошибка загрузки видео: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void playVideo() {
        if (isVideoPrepared) {
            videoView.start();
            ivPlayPause.setImageResource(android.R.drawable.ic_media_pause);
        }
    }

    private void pauseVideo() {
        if (videoView.isPlaying()) {
            videoView.pause();
            ivPlayPause.setImageResource(android.R.drawable.ic_media_play);
            controlsLayout.setVisibility(View.VISIBLE);
            handler.removeCallbacks(hideControlsRunnable);
        }
    }

    private String formatTime(int milliseconds) {
        int seconds = milliseconds / 1000;
        int minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (videoView != null && videoView.isPlaying()) {
            currentPosition = videoView.getCurrentPosition();
            videoView.pause();
        }
        handler.removeCallbacks(updateSeekBarRunnable);
        handler.removeCallbacks(hideControlsRunnable);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentPosition > 0 && isVideoPrepared && !videoView.isPlaying()) {
            videoView.seekTo(currentPosition);
        }
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}