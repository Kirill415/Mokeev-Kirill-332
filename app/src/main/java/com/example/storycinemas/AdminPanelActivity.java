package com.example.storycinemas;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.List;

public class AdminPanelActivity extends AppCompatActivity {

    private static final String TAG = "AdminPanel";
    private LinearLayout usersContainer;
    private UserManager userManager;
    private Button btnRefresh;
    private TextView tvAdminInfo;
    private ScrollView scrollView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_admin_panel);

            Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Панель администратора");

            userManager = new UserManager(this);

            // Проверяем, является ли текущий пользователь администратором
            if (!userManager.isCurrentUserAdmin()) {
                Toast.makeText(this, "Доступ запрещен. Только для администратора!", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            initViews();
            setupListeners();
            loadUsers();

        } catch (Exception e) {
            Log.e(TAG, "Ошибка в onCreate: " + e.getMessage());
            Toast.makeText(this, "Ошибка загрузки панели администратора", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            usersContainer = findViewById(R.id.usersContainer);
            btnRefresh = findViewById(R.id.btnRefresh);
            tvAdminInfo = findViewById(R.id.tvAdminInfo);
            scrollView = findViewById(R.id.scrollView);

            User currentUser = userManager.getCurrentUser();
            if (currentUser != null && tvAdminInfo != null) {
                tvAdminInfo.setText("👑 Вы вошли как: " + currentUser.getUsername() + "\n" +
                        "📅 Аккаунт создан: " + currentUser.getFormattedCreationDate());
            }
        } catch (Exception e) {
            Log.e(TAG, "Ошибка в initViews: " + e.getMessage());
        }
    }

    private void setupListeners() {
        if (btnRefresh != null) {
            btnRefresh.setOnClickListener(v -> {
                loadUsers();
                Toast.makeText(this, "Список обновлен", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void loadUsers() {
        try {
            if (usersContainer == null) return;

            usersContainer.removeAllViews();

            List<User> users = userManager.getAllUsersForDisplay();

            if (users == null || users.isEmpty()) {
                addEmptyState();
            } else {
                addStatsCard(users);
                for (User user : users) {
                    addUserCard(user);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Ошибка в loadUsers: " + e.getMessage());
            Toast.makeText(this, "Ошибка загрузки пользователей", Toast.LENGTH_SHORT).show();
        }
    }

    private void addEmptyState() {
        TextView emptyText = new TextView(this);
        emptyText.setText("Нет зарегистрированных пользователей");
        emptyText.setTextSize(16);
        emptyText.setPadding(16, 16, 16, 16);
        emptyText.setTextColor(0xFF666666);
        emptyText.setGravity(android.view.Gravity.CENTER);
        usersContainer.addView(emptyText);
    }

    private void addStatsCard(List<User> users) {
        try {
            LinearLayout statsCard = new LinearLayout(this);
            statsCard.setOrientation(LinearLayout.VERTICAL);
            statsCard.setPadding(24, 24, 24, 24);
            statsCard.setBackgroundColor(0xFFF0F0F0);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(16, 8, 16, 8);
            statsCard.setLayoutParams(params);

            // Заголовок статистики
            TextView tvStatsTitle = new TextView(this);
            tvStatsTitle.setText("📊 Статистика");
            tvStatsTitle.setTextSize(18);
            tvStatsTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            tvStatsTitle.setTextColor(0xFFFF6B6B);
            statsCard.addView(tvStatsTitle);

            // Количество пользователей
            TextView tvTotalUsers = new TextView(this);
            tvTotalUsers.setText("👥 Всего пользователей: " + users.size());
            tvTotalUsers.setTextSize(14);
            tvTotalUsers.setPadding(0, 12, 0, 4);
            statsCard.addView(tvTotalUsers);

            // Количество обычных пользователей
            int normalUsers = 0;
            int admins = 0;
            for (User user : users) {
                if (userManager.isAdmin(user)) {
                    admins++;
                } else {
                    normalUsers++;
                }
            }

            TextView tvNormalUsers = new TextView(this);
            tvNormalUsers.setText("👤 Обычных пользователей: " + normalUsers);
            tvNormalUsers.setTextSize(14);
            tvNormalUsers.setPadding(0, 4, 0, 4);
            statsCard.addView(tvNormalUsers);

            TextView tvAdmins = new TextView(this);
            tvAdmins.setText("👑 Администраторов: " + admins);
            tvAdmins.setTextSize(14);
            tvAdmins.setPadding(0, 4, 0, 0);
            statsCard.addView(tvAdmins);

            usersContainer.addView(statsCard);
        } catch (Exception e) {
            Log.e(TAG, "Ошибка в addStatsCard: " + e.getMessage());
        }
    }

    private void addUserCard(User user) {
        try {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(24, 24, 24, 24);
            card.setBackgroundColor(0xFFFFFFFF);

            // Добавляем тень через elevation
            card.setElevation(4);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(16, 8, 16, 8);
            card.setLayoutParams(params);

            // Имя пользователя
            TextView tvUsername = new TextView(this);
            tvUsername.setText("👤 " + user.getUsername());
            tvUsername.setTextSize(16);
            tvUsername.setTypeface(null, android.graphics.Typeface.BOLD);
            card.addView(tvUsername);

            // Дата создания
            TextView tvDate = new TextView(this);
            tvDate.setText("📅 Создан: " + user.getFormattedCreationDate());
            tvDate.setTextSize(12);
            tvDate.setPadding(0, 8, 0, 4);
            tvDate.setTextColor(0xFF666666);
            card.addView(tvDate);

            // Роль
            TextView tvRole = new TextView(this);
            if (userManager.isAdmin(user)) {
                tvRole.setText("⭐ Роль: Администратор");
                tvRole.setTextColor(0xFFFF9800);
            } else {
                tvRole.setText("📌 Роль: Пользователь");
                tvRole.setTextColor(0xFF666666);
            }
            tvRole.setTextSize(12);
            card.addView(tvRole);

            // Кнопка удаления
            Button btnDelete = new Button(this);
            btnDelete.setText("Удалить пользователя");
            btnDelete.setBackgroundTintList(getResources().getColorStateList(0xFFFF6B6B));
            btnDelete.setPadding(0, 20, 0, 20);

            if (userManager.isAdmin(user)) {
                btnDelete.setText("Нельзя удалить администратора");
                btnDelete.setEnabled(false);
                btnDelete.setAlpha(0.5f);
            } else {
                btnDelete.setOnClickListener(v -> deleteUser(user));
            }
            card.addView(btnDelete);

            usersContainer.addView(card);
        } catch (Exception e) {
            Log.e(TAG, "Ошибка в addUserCard: " + e.getMessage());
        }
    }

    private void deleteUser(User user) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Удаление пользователя")
                .setMessage("Вы уверены, что хотите удалить пользователя " + user.getUsername() + "?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    boolean success = userManager.deleteUser(user.getUsername());
                    if (success) {
                        Toast.makeText(this, "Пользователь " + user.getUsername() + " удален", Toast.LENGTH_SHORT).show();
                        loadUsers();
                    } else {
                        Toast.makeText(this, "Не удалось удалить пользователя", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}