package com.example.storycinemas;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class UserManager {
    private static final String TAG = "UserManager";
    private static final String PREF_NAME = "StoryCinemasPrefs";
    private static final String KEY_USERS = "users";
    private static final String KEY_CURRENT_USER = "current_user";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_ADMIN_CREATED = "admin_created";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public UserManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();

        // Создаем администратора при первом запуске
        createAdminIfNotExists();

        // Выводим всех пользователей для отладки
        printAllUsers();
    }

    // Создание администратора
    private void createAdminIfNotExists() {
        boolean adminCreated = sharedPreferences.getBoolean(KEY_ADMIN_CREATED, false);
        Log.d(TAG, "adminCreated = " + adminCreated);

        if (!adminCreated) {
            List<User> users = getAllUsers();
            Log.d(TAG, "Текущее количество пользователей: " + users.size());

            // Проверяем, нет ли уже администратора
            boolean adminExists = false;
            for (User user : users) {
                Log.d(TAG, "Найден пользователь: " + user.getUsername());
                if (user.getUsername().equals("admin314")) {
                    adminExists = true;
                    break;
                }
            }

            if (!adminExists) {
                // Создаем администратора
                User admin = new User("admin314", "87Ws@qi1c");
                users.add(admin);
                saveUsers(users);

                // Отмечаем, что администратор создан
                sharedPreferences.edit().putBoolean(KEY_ADMIN_CREATED, true).apply();
                Log.d(TAG, "Администратор создан успешно!");
            } else {
                Log.d(TAG, "Администратор уже существует");
            }
        } else {
            Log.d(TAG, "Администратор уже был создан ранее");
        }
    }

    // Вывод всех пользователей для отладки
    public void printAllUsers() {
        List<User> users = getAllUsers();
        Log.d(TAG, "=== ВСЕ ПОЛЬЗОВАТЕЛИ ===");
        if (users.isEmpty()) {
            Log.d(TAG, "Нет пользователей");
        } else {
            for (int i = 0; i < users.size(); i++) {
                User user = users.get(i);
                Log.d(TAG, "Пользователь " + (i + 1) + ": " + user.getUsername() + " / " + user.getPassword());
            }
        }
        Log.d(TAG, "======================");
    }

    // Регистрация нового пользователя
    public boolean registerUser(String username, String password) {
        List<User> users = getAllUsers();

        // Проверяем, существует ли пользователь с таким именем
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                Log.d(TAG, "Пользователь " + username + " уже существует");
                return false;
            }
        }

        // Добавляем нового пользователя
        User newUser = new User(username, password);
        users.add(newUser);
        saveUsers(users);

        Log.d(TAG, "Новый пользователь зарегистрирован: " + username);
        printAllUsers();

        return true;
    }

    // Вход пользователя
    public boolean loginUser(String username, String password) {
        List<User> users = getAllUsers();

        Log.d(TAG, "Попытка входа: " + username + " / " + password);

        for (User user : users) {
            Log.d(TAG, "Проверка пользователя: " + user.getUsername() + " / " + user.getPassword());
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                // Сохраняем текущего пользователя
                saveCurrentUser(user);
                sharedPreferences.edit().putBoolean(KEY_IS_LOGGED_IN, true).apply();
                Log.d(TAG, "Вход выполнен успешно для: " + username);
                return true;
            }
        }

        Log.d(TAG, "Ошибка входа: пользователь не найден или неверный пароль");
        return false;
    }

    // Удаление пользователя
    public boolean deleteUser(String username) {
        // Запрещаем удаление администратора
        if (username.equals("admin314")) {
            Log.d(TAG, "Попытка удалить администратора");
            return false;
        }

        List<User> users = getAllUsers();
        User userToRemove = null;

        for (User user : users) {
            if (user.getUsername().equals(username)) {
                userToRemove = user;
                break;
            }
        }

        if (userToRemove != null) {
            users.remove(userToRemove);
            saveUsers(users);

            // Если удалили текущего пользователя, выходим из аккаунта
            User currentUser = getCurrentUser();
            if (currentUser != null && currentUser.getUsername().equals(username)) {
                logout();
            }

            Log.d(TAG, "Пользователь удален: " + username);
            return true;
        }

        return false;
    }

    // Проверка, является ли пользователь администратором
    public boolean isAdmin(User user) {
        if (user == null) return false;
        boolean isAdmin = user.getUsername().equals("admin314") && user.getPassword().equals("87Ws@qi1c");
        Log.d(TAG, "isAdmin для " + user.getUsername() + ": " + isAdmin);
        return isAdmin;
    }

    // Проверка, является ли текущий пользователь администратором
    public boolean isCurrentUserAdmin() {
        User currentUser = getCurrentUser();
        return isAdmin(currentUser);
    }

    // Выход из аккаунта
    public void logout() {
        sharedPreferences.edit()
                .remove(KEY_CURRENT_USER)
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .apply();
        Log.d(TAG, "Пользователь вышел из аккаунта");
    }

    // Проверка, авторизован ли пользователь
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // Получить текущего пользователя
    public User getCurrentUser() {
        String json = sharedPreferences.getString(KEY_CURRENT_USER, "");
        if (json.isEmpty()) {
            return null;
        }
        return gson.fromJson(json, User.class);
    }

    // Получить всех пользователей
    private List<User> getAllUsers() {
        String json = sharedPreferences.getString(KEY_USERS, "");
        Log.d(TAG, "JSON users: " + json);
        if (json.isEmpty()) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<User>>(){}.getType();
        return gson.fromJson(json, type);
    }

    // Получить всех пользователей для отображения
    public List<User> getAllUsersForDisplay() {
        return getAllUsers();
    }

    // Получить всех пользователей для администратора
    public List<User> getAllUsersForAdmin() {
        return getAllUsers();
    }

    // Сохранить всех пользователей
    private void saveUsers(List<User> users) {
        String json = gson.toJson(users);
        Log.d(TAG, "Сохранение пользователей: " + json);
        sharedPreferences.edit().putString(KEY_USERS, json).apply();
    }

    // Сохранить текущего пользователя
    private void saveCurrentUser(User user) {
        String json = gson.toJson(user);
        sharedPreferences.edit().putString(KEY_CURRENT_USER, json).apply();
    }

    // Обновить даты старых пользователей
    public void updateOldUsersDates() {
        List<User> users = getAllUsers();
        boolean updated = false;

        for (User user : users) {
            if (user.getCreationDate() == 0 || user.getCreationDate() < 1577836800000L) {
                user.setCreationDate(System.currentTimeMillis());
                updated = true;
            }
        }

        if (updated) {
            saveUsers(users);

            User currentUser = getCurrentUser();
            if (currentUser != null) {
                for (User user : users) {
                    if (user.getUsername().equals(currentUser.getUsername())) {
                        saveCurrentUser(user);
                        break;
                    }
                }
            }
        }
    }
}