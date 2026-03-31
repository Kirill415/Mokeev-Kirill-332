package com.example.storycinemas;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MovieAdapter movieAdapter;
    private List<Movie> movieList;
    private List<Movie> filteredList;
    private UserManager userManager;
    private Animation scaleAnimation;
    private ImageView ivSearch, ivAdminPanel, ivProfile, ivLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userManager = new UserManager(this);

        // Обновляем даты для старых пользователей
        userManager.updateOldUsersDates();

        // Проверяем, авторизован ли пользователь
        if (!userManager.isLoggedIn()) {
            startLoginActivity();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Загружаем анимацию
        scaleAnimation = AnimationUtils.loadAnimation(this, R.anim.scale_button);

        // Находим кнопки в Toolbar
        ivSearch = findViewById(R.id.ivSearch);
        ivAdminPanel = findViewById(R.id.ivAdminPanel);
        ivProfile = findViewById(R.id.ivProfile);
        ivLogout = findViewById(R.id.ivLogout);

        // Показываем панель администратора только для админа
        if (userManager.isCurrentUserAdmin()) {
            ivAdminPanel.setVisibility(View.VISIBLE);
        } else {
            ivAdminPanel.setVisibility(View.GONE);
        }

        // Обработка нажатий
        setupClickListeners();

        // Показываем приветствие
        User currentUser = userManager.getCurrentUser();
        if (currentUser != null) {
            getSupportActionBar().setTitle("СториСинемас");
            getSupportActionBar().setSubtitle("Добро пожаловать, " + currentUser.getUsername() + "!");
        }

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        initializeMovies();

        movieAdapter = new MovieAdapter(filteredList, movie -> {
            MovieDetailActivity.start(this, movie);
        });

        recyclerView.setAdapter(movieAdapter);

        // Анимация появления контента
        animateContent();
    }

    private void setupClickListeners() {
        ivSearch.setOnClickListener(v -> {
            v.startAnimation(scaleAnimation);
            showSearchDialog();
        });

        ivAdminPanel.setOnClickListener(v -> {
            v.startAnimation(scaleAnimation);
            Intent intent = new Intent(MainActivity.this, AdminPanelActivity.class);
            startActivity(intent);
        });

        ivProfile.setOnClickListener(v -> {
            v.startAnimation(scaleAnimation);
            showProfileDialog();
        });

        ivLogout.setOnClickListener(v -> {
            v.startAnimation(scaleAnimation);
            showLogoutDialog();
        });
    }

    private void showSearchDialog() {
        // Создаем кастомный диалог для поиска
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("🔍 Поиск фильмов и сериалов");

        // Создаем EditText для ввода поискового запроса
        final EditText searchInput = new EditText(this);
        searchInput.setHint("Введите название или жанр...");
        searchInput.setPadding(50, 30, 50, 30);
        searchInput.setTextSize(16);

        builder.setView(searchInput);

        builder.setPositiveButton("Найти", (dialog, which) -> {
            String query = searchInput.getText().toString().trim();
            filterMovies(query);
        });

        builder.setNegativeButton("Отмена", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.setNeutralButton("Сбросить", (dialog, which) -> {
            filterMovies("");
            Toast.makeText(this, "Поиск сброшен", Toast.LENGTH_SHORT).show();
        });

        AlertDialog dialog = builder.create();
        dialog.show();

        // Устанавливаем фокус на поле ввода и показываем клавиатуру
        searchInput.requestFocus();
    }

    private void animateContent() {
        View content = findViewById(R.id.recyclerView);
        content.setAlpha(0f);
        content.animate()
                .alpha(1f)
                .setDuration(800)
                .start();
    }

    private void initializeMovies() {
        movieList = new ArrayList<>();

        // Фильмы
        movieList.add(new Movie(1, "Дюна: Часть вторая", "2024",
                "Научная фантастика, Боевик", "2h 46m",
                "Пол Атрейдес объединяется с Чанни и фрименами, чтобы отомстить заговорщикам, уничтожившим его семью.",
                R.drawable.dune_poster, "Фильм", 8.7,
                R.raw.trailer_dune2, R.raw.movie_dune2));

        movieList.add(new Movie(2, "Оппенгеймер", "2023",
                "Биография, Драма", "3h 00m",
                "История американского физика Роберта Оппенгеймера, который руководил Манхэттенским проектом.",
                R.drawable.oppenheimer_poster, "Фильм", 8.9,
                R.raw.trailer_oppenheimer, R.raw.movie_oppenheimer));

        movieList.add(new Movie(3, "Барби", "2023",
                "Комедия, Приключения", "1h 54m",
                "Барби и Кен отправляются в путешествие в реальный мир.",
                R.drawable.barbie_poster, "Фильм", 7.8,
                R.raw.trailer_barbie, R.raw.movie_barbie));

        movieList.add(new Movie(4, "Джон Уик 4", "2023",
                "Боевик, Триллер", "2h 49m",
                "Джон Уик находит способ обрести свободу от организации 'Высокий стол'.",
                R.drawable.johnwick_poster, "Фильм", 8.5,
                R.raw.trailer_johnwick, R.raw.movie_johnwick));

        // Сериалы
        movieList.add(new Movie(5, "Одни из нас", "2023",
                "Драма, Ужасы", "Сезон 1",
                "В постапокалиптическом мире выживший и девочка-подросток путешествуют через США.",
                R.drawable.lastofus, "Сериал", 8.9,
                R.raw.trailer_lastofus, R.raw.movie_lastofus));

        movieList.add(new Movie(6, "Мандалорец", "2019-2023",
                "Научная фантастика, Приключения", "3 сезона",
                "Одинокий мандалорец-охотник за головами путешествует по далеким уголкам галактики.",
                R.drawable.mandalorian, "Сериал", 8.7,
                R.raw.trailer_mandalorian, R.raw.movie_mandalorian));

        movieList.add(new Movie(7, "Очень странные дела", "2016-2025",
                "Ужасы, Научная фантастика", "5 сезонов",
                "Группа детей сталкивается с таинственными сверхъестественными событиями.",
                R.drawable.strangerthings, "Сериал", 8.8,
                R.raw.trailer_strangerthings, R.raw.movie_strangerthings));

        movieList.add(new Movie(8, "Корона", "2016-2023",
                "Драма, История", "6 сезонов",
                "История правления королевы Елизаветы II.",
                R.drawable.crown, "Сериал", 8.6,
                R.raw.trailer_crown, R.raw.movie_crown));

        movieList.add(new Movie(9, "Терминатор", "1984",
                "Боевик, Научная фантастика", "1h 48m",
                "История противостояния солдата Кайла Риза и киборга-терминатора, прибывших в 1984 год из" +
                        " пост-апокалиптического будущего, где миром правят машины-убийцы, а человечество находится на грани" +
                        " вымирания..",
                R.drawable.terminator, "Фильм", 8.8,
                R.raw.trailer_strangerthings, R.raw.movie_strangerthings));

        movieList.add(new Movie(10, "Уэнздей", "2022-2025",
                "Драма, Ужасы", "2 сезона",
                "Уэнздей, дочь Гомеса и Мортиши Аддамс, учится в академии Nevermore. Ей предстоит освоить" +
                        " экстрасенсорные способности, чтобы остановить местного серийного убийцу и раскрыть тайну родителей.",
                R.drawable.wednesday, "Сериал", 8.6,
                R.raw.trailer_crown, R.raw.movie_crown));


        filteredList = new ArrayList<>(movieList);
    }

    private void filterMovies(String query) {
        filteredList.clear();

        if (TextUtils.isEmpty(query)) {
            // Если запрос пустой, показываем все фильмы
            filteredList.addAll(movieList);
            Toast.makeText(this, "Показаны все фильмы и сериалы", Toast.LENGTH_SHORT).show();
        } else {
            String lowerCaseQuery = query.toLowerCase();
            int foundCount = 0;

            for (Movie movie : movieList) {
                if (movie.getTitle().toLowerCase().contains(lowerCaseQuery) ||
                        movie.getGenre().toLowerCase().contains(lowerCaseQuery) ||
                        movie.getType().toLowerCase().contains(lowerCaseQuery) ||
                        movie.getYear().toLowerCase().contains(lowerCaseQuery)) {
                    filteredList.add(movie);
                    foundCount++;
                }
            }

            if (foundCount > 0) {
                Toast.makeText(this, "Найдено: " + foundCount + " результатов", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Ничего не найдено по запросу: " + query, Toast.LENGTH_LONG).show();
            }
        }

        movieAdapter.updateList(filteredList);
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Выход из аккаунта")
                .setMessage("Вы уверены, что хотите выйти?")
                .setPositiveButton("Выйти", (dialog, which) -> {
                    performLogout();
                })
                .setNegativeButton("Отмена", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void performLogout() {
        View rootView = findViewById(android.R.id.content);
        rootView.animate()
                .alpha(0f)
                .scaleX(0.9f)
                .scaleY(0.9f)
                .setDuration(500)
                .withEndAction(() -> {
                    userManager.logout();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                    Toast.makeText(MainActivity.this, "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .start();
    }

    private void showProfileDialog() {
        User currentUser = userManager.getCurrentUser();
        if (currentUser != null) {
            String creationDate = currentUser.getFormattedCreationDate();
            String userRole = userManager.isAdmin(currentUser) ? "👑 Администратор" : "👤 Пользователь";

            new MaterialAlertDialogBuilder(this)
                    .setTitle("Профиль пользователя")
                    .setMessage("👤 Имя пользователя: " + currentUser.getUsername() + "\n\n" +
                            "📅 Аккаунт создан: " + creationDate + "\n\n" +
                            "⭐ Роль: " + userRole + "\n\n" +
                            "ℹ️ Статус: Активен")
                    .setPositiveButton("OK", null)
                    .setIcon(android.R.drawable.ic_dialog_info)
                    .show();
        }
    }

    private void startLoginActivity() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}