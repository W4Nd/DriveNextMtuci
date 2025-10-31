package com.example.drivenext

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SessionManager(context: Context) {

    private var prefs: SharedPreferences = context.getSharedPreferences("DRIVE_NEXT_APP", Context.MODE_PRIVATE)

    companion object {
        const val ACCESS_TOKEN = "access_token"
        const val IS_FIRST_LAUNCH = "is_first_launch"
        const val ONBOARDING_COMPLETED = "onboarding_completed"
        const val USER_NAME = "user_name"
        const val USER_EMAIL = "user_email"
        const val USER_JOIN_DATE = "user_join_date"
        const val USER_GENDER = "user_gender"
        const val USER_GOOGLE_EMAIL = "user_google_email"
        const val THEME_MODE = "theme_mode"
        const val NOTIFICATIONS_ENABLED = "notifications_enabled"
        const val CAR_CONNECTED = "car_connected"
    }

    // Сохраняем токен
    fun saveAuthToken(token: String) {
        prefs.edit {
            putString(ACCESS_TOKEN, token)
        }
    }

    // Получаем токен
    fun fetchAuthToken(): String? {
        return prefs.getString(ACCESS_TOKEN, null)
    }

    // Альтернативный метод для совместимости (возвращает пустую строку вместо null)
    fun getToken(): String {
        return prefs.getString(ACCESS_TOKEN, "") ?: ""
    }

    // Проверяем, первый ли запуск
    fun isFirstLaunch(): Boolean {
        return prefs.getBoolean(IS_FIRST_LAUNCH, true)
    }

    // Отмечаем, что приложение уже запускалось
    fun setAppLaunched() {
        prefs.edit {
            putBoolean(IS_FIRST_LAUNCH, false)
        }
    }

    // Выход (очистка токена) - теперь используем полный выход
    fun logout() {
        completeLogout()
    }

    // Проверяем валидность токена (упрощенная версия)
    fun isTokenValid(): Boolean {
        val token = fetchAuthToken()
        return !token.isNullOrEmpty()
    }

    // Устанавливаем завершение онбординга
    fun setOnboardingCompleted(isCompleted: Boolean) {
        prefs.edit {
            putBoolean(ONBOARDING_COMPLETED, isCompleted)
        }
    }

    // Проверяем завершен ли онбординг
    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean(ONBOARDING_COMPLETED, false)
    }

    fun saveUserData(name: String, email: String) {
        prefs.edit {
            putString(USER_NAME, name)
            putString(USER_EMAIL, email)
        }
    }

    fun getUserName(): String {
        return prefs.getString(USER_NAME, "Иван Иванов") ?: "Иван Иванов"
    }

    fun getUserEmail(): String {
        return prefs.getString(USER_EMAIL, "ivan@mtuci.ru") ?: "ivan@mtuci.ru"
    }

    // Методы для настроек
    fun saveThemeMode(theme: String) {
        prefs.edit {
            putString(THEME_MODE, theme)
        }
    }

    fun getThemeMode(): String {
        return prefs.getString(THEME_MODE, "light") ?: "light"
    }

    fun saveNotificationsEnabled(enabled: Boolean) {
        prefs.edit {
            putBoolean(NOTIFICATIONS_ENABLED, enabled)
        }
    }

    fun getNotificationsEnabled(): Boolean {
        return prefs.getBoolean(NOTIFICATIONS_ENABLED, true)
    }

    fun saveCarConnected(connected: Boolean) {
        prefs.edit {
            putBoolean(CAR_CONNECTED, connected)
        }
    }

    fun isCarConnected(): Boolean {
        return prefs.getBoolean(CAR_CONNECTED, false)
    }

    // Новые методы для профиля
    fun saveUserProfileData(name: String, email: String, joinDate: String, gender: String, googleEmail: String? = null) {
        prefs.edit {
            putString(USER_NAME, name)
            putString(USER_EMAIL, email)
            putString(USER_JOIN_DATE, joinDate)
            putString(USER_GENDER, gender)
            putString(USER_GOOGLE_EMAIL, googleEmail ?: "")
        }
    }

    fun getUserJoinDate(): String {
        return prefs.getString(USER_JOIN_DATE, "Присоединился в июле 2024") ?: "Присоединился в июле 2024"
    }

    fun getUserGender(): String {
        return prefs.getString(USER_GENDER, "Мужской") ?: "Мужской"
    }

    fun getUserGoogleEmail(): String {
        return prefs.getString(USER_GOOGLE_EMAIL, "ivanov@gmail.com") ?: "ivanov@gmail.com"
    }

    // Полный выход из системы (очистка данных пользователя, но оставляем настройки приложения)
    fun completeLogout() {
        prefs.edit {
            remove(ACCESS_TOKEN)
            remove(USER_NAME)
            remove(USER_EMAIL)
            remove(USER_JOIN_DATE)
            remove(USER_GENDER)
            remove(USER_GOOGLE_EMAIL)
        }
    }}