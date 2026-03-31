package com.example.storycinemas;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;
    private ProgressBar progressBar;
    private ImageView ivLogo;
    private UserManager userManager;
    private Animation scaleButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        userManager = new UserManager(this);

        initViews();
        loadAnimations();
        setupListeners();
    }

    private void initViews() {
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
        progressBar = findViewById(R.id.progressBar);
        ivLogo = findViewById(R.id.ivLogo);
    }

    private void loadAnimations() {
        scaleButton = AnimationUtils.loadAnimation(this, R.anim.scale_button);
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> {
            v.startAnimation(scaleButton);
            attemptRegister();
        });

        tvLogin.setOnClickListener(v -> {
            v.startAnimation(scaleButton);
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.fade_out);
        });
    }

    private void attemptRegister() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Проверка на имя администратора
        if (username.equalsIgnoreCase("admin314")) {
            etUsername.setError("Это имя зарезервировано для администратора");
            etUsername.requestFocus();
            return;
        }

        // Валидация
        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Введите имя пользователя");
            etUsername.requestFocus();
            return;
        }

        if (username.length() < 3) {
            etUsername.setError("Имя пользователя должно содержать минимум 3 символа");
            etUsername.requestFocus();
            return;
        }

        if (!username.matches("[a-zA-Z0-9а-яА-Я_]+")) {
            etUsername.setError("Имя пользователя может содержать только буквы, цифры и подчеркивание");
            etUsername.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Введите пароль");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Пароль должен содержать минимум 6 символов");
            etPassword.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            etConfirmPassword.setError("Подтвердите пароль");
            etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Пароли не совпадают");
            etConfirmPassword.requestFocus();
            return;
        }

        // Показываем прогресс
        showLoading(true);

        new android.os.Handler().postDelayed(() -> {
            boolean success = userManager.registerUser(username, password);

            if (success) {
                Toast.makeText(RegisterActivity.this, "Регистрация успешна! Теперь войдите в аккаунт.", Toast.LENGTH_LONG).show();
                showLoading(false);
                finish();
            } else {
                Toast.makeText(RegisterActivity.this, "Пользователь с таким именем уже существует", Toast.LENGTH_SHORT).show();
                showLoading(false);
            }
        }, 1000);
    }

    private void showLoading(boolean show) {
        if (show) {
            progressBar.setVisibility(View.VISIBLE);
            btnRegister.setEnabled(false);
            btnRegister.setAlpha(0.5f);
        } else {
            progressBar.setVisibility(View.GONE);
            btnRegister.setEnabled(true);
            btnRegister.setAlpha(1f);
        }
    }
}