package com.example.storycinemas;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.List;

public class UserManagementActivity extends AppCompatActivity {

    private LinearLayout usersContainer;
    private UserManager userManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_management);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Управление пользователями");

        userManager = new UserManager(this);
        usersContainer = findViewById(R.id.usersContainer);

        loadUsers();
    }

    private void loadUsers() {
        usersContainer.removeAllViews();

        List<User> users = userManager.getAllUsersForDisplay();

        if (users.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("Нет зарегистрированных пользователей");
            emptyText.setTextSize(16);
            emptyText.setPadding(16, 16, 16, 16);
            usersContainer.addView(emptyText);
        } else {
            for (User user : users) {
                addUserCard(user);
            }
        }
    }

    private void addUserCard(User user) {
        // Создаем карточку программно
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(32, 24, 32, 24);
        card.setBackgroundResource(android.R.drawable.editbox_background);

        ViewGroup.MarginLayoutParams params = new ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(16, 8, 16, 8);
        card.setLayoutParams(params);

        // Имя пользователя
        TextView tvUsername = new TextView(this);
        tvUsername.setText("👤 " + user.getUsername());
        tvUsername.setTextSize(18);
        tvUsername.setTypeface(null, Typeface.BOLD); // Исправлено: setTypeface вместо setTextStyle
        card.addView(tvUsername);

        // Дата создания
        TextView tvDate = new TextView(this);
        tvDate.setText("📅 Создан: " + user.getFormattedCreationDate());
        tvDate.setTextSize(14);
        tvDate.setPadding(0, 8, 0, 8);
        card.addView(tvDate);

        // Роль
        TextView tvRole = new TextView(this);
        if (userManager.isAdmin(user)) {
            tvRole.setText("👑 Администратор");
            tvRole.setTextColor(0xFFFF9800);
            tvRole.setTypeface(null, Typeface.BOLD);
        } else {
            tvRole.setText("👤 Пользователь");
            tvRole.setTextColor(0xFF666666);
        }
        tvRole.setTextSize(14);
        card.addView(tvRole);

        // Кнопка удаления
        Button btnDelete = new Button(this);
        btnDelete.setText("Удалить");
        btnDelete.setBackgroundTintList(getResources().getColorStateList(0xFFFF6B6B));
        btnDelete.setPadding(0, 24, 0, 24);

        if (userManager.isAdmin(user)) {
            btnDelete.setText("Нельзя удалить администратора");
            btnDelete.setEnabled(false);
            btnDelete.setAlpha(0.5f);
        } else {
            btnDelete.setOnClickListener(v -> deleteUser(user));
        }
        card.addView(btnDelete);

        usersContainer.addView(card);
    }

    private void deleteUser(User user) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Удаление пользователя")
                .setMessage("Вы уверены, что хотите удалить пользователя " + user.getUsername() + "?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    boolean success = userManager.deleteUser(user.getUsername());
                    if (success) {
                        Toast.makeText(this, "Пользователь удален", Toast.LENGTH_SHORT).show();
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