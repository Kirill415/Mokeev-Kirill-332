package com.example.storycinemas;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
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

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvForgotPassword;
    private ProgressBar progressBar;
    private ImageView ivLogo;
    private UserManager userManager;
    private Animation scaleButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userManager = new UserManager(this);

        // Принудительно создаем администратора и выводим всех пользователей
        forceCreateAdmin();

        // Проверяем, не авторизован ли уже пользователь
        if (userManager.isLoggedIn()) {
            startMainActivity();
            return;
        }

        initViews();
        loadAnimations();
        setupListeners();
        showAdminHint();
    }

    private void forceCreateAdmin() {
        // Принудительное создание администратора
        Log.d(TAG, "Принудительная проверка администратора");

        // Пытаемся залогиниться как администратор
        boolean adminExists = userManager.loginUser("admin314", "87Ws@qi1c");

        if (adminExists) {
            Log.d(TAG, "Администратор уже существует и может войти");
            // Если администратор существует, но мы не хотим быть залогинены, выходим
            userManager.logout();
        } else {
            Log.d(TAG, "Администратор не найден, создаем принудительно");

            // Создаем администратора напрямую через SharedPreferences
            android.content.SharedPreferences prefs = getSharedPreferences("StoryCinemasPrefs", MODE_PRIVATE);
            String usersJson = prefs.getString("users", "");

            java.util.List<User> users = new java.util.ArrayList<>();
            com.google.gson.Gson gson = new com.google.gson.Gson();

            if (!usersJson.isEmpty()) {
                com.google.gson.reflect.TypeToken<java.util.List<User>> typeToken =
                        new com.google.gson.reflect.TypeToken<java.util.List<User>>() {};
                users = gson.fromJson(usersJson, typeToken.getType());
                if (users == null) {
                    users = new java.util.ArrayList<>();
                }
            }

            // Проверяем, есть ли уже admin314
            boolean adminFound = false;
            for (User user : users) {
                if (user.getUsername().equals("admin314")) {
                    adminFound = true;
                    break;
                }
            }

            if (!adminFound) {
                // Создаем администратора
                User admin = new User("admin314", "87Ws@qi1c");
                users.add(admin);
                String newJson = gson.toJson(users);
                prefs.edit().putString("users", newJson).apply();
                Log.d(TAG, "Администратор принудительно создан: admin314 / 87Ws@qi1c");

                // Отмечаем, что администратор создан
                prefs.edit().putBoolean("admin_created", true).apply();
            } else {
                Log.d(TAG, "Администратор уже есть в списке");
            }
        }

        // Выводим всех пользователей для отладки
        userManager.printAllUsers();
    }

    private void initViews() {
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        progressBar = findViewById(R.id.progressBar);
        ivLogo = findViewById(R.id.ivLogo);
    }

    private void loadAnimations() {
        scaleButton = AnimationUtils.loadAnimation(this, R.anim.scale_button);
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> {
            v.startAnimation(scaleButton);
            attemptLogin();
        });

        tvRegister.setOnClickListener(v -> {
            v.startAnimation(scaleButton);
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_left, R.anim.fade_out);
        });

        tvForgotPassword.setOnClickListener(v -> {
            v.startAnimation(scaleButton);
            showForgotPasswordDialog();
        });
    }

    private void showAdminHint() {
        // Показываем подсказку о существовании администратора
        new Handler().postDelayed(() -> {
            Toast.makeText(this, "🔐 Администратор: admin314", Toast.LENGTH_LONG).show();
        }, 500);
    }

    private void attemptLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        Log.d(TAG, "Попытка входа: " + username + " / " + password);

        // Валидация
        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Введите имя пользователя");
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

        // Показываем прогресс
        showLoading(true);

        new Handler().postDelayed(() -> {
            boolean success = userManager.loginUser(username, password);
            Log.d(TAG, "Результат входа: " + success);

            if (success) {
                Toast.makeText(LoginActivity.this, "Вход выполнен успешно!", Toast.LENGTH_SHORT).show();

                User currentUser = userManager.getCurrentUser();
                if (currentUser != null && userManager.isAdmin(currentUser)) {
                    Toast.makeText(LoginActivity.this, "👑 Добро пожаловать, Администратор!", Toast.LENGTH_LONG).show();
                }

                startMainActivity();
                finish();
            } else {
                Toast.makeText(LoginActivity.this, "Неверное имя пользователя или пароль", Toast.LENGTH_SHORT).show();
                showLoading(false);

                // Дополнительная подсказка для администратора
                if (username.equals("admin314")) {
                    Toast.makeText(LoginActivity.this, "Пароль администратора: 87Ws@qi1c", Toast.LENGTH_LONG).show();
                }
            }
        }, 1000);
    }

    private void showLoading(boolean show) {
        if (show) {
            progressBar.setVisibility(View.VISIBLE);
            btnLogin.setEnabled(false);
            btnLogin.setAlpha(0.5f);
        } else {
            progressBar.setVisibility(View.GONE);
            btnLogin.setEnabled(true);
            btnLogin.setAlpha(1f);
        }
    }

    private void showForgotPasswordDialog() {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle("Восстановление пароля")
                .setMessage("Для восстановления пароля свяжитесь с поддержкой:\nsupport@storycinemas.com\n\n" +
                        "🔐 Данные администратора:\n" +
                        "Логин: admin314\n" +
                        "Пароль: 87Ws@qi1c")
                .setPositiveButton("OK", null)
                .setIcon(android.R.drawable.ic_dialog_info)
                .show();
    }

    private void startMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_up, R.anim.fade_out);
        finish();
    }
}