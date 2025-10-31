package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import com.example.drivenext.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setupUserData()
        setupSettings()
        setupClickListeners()
        setupBottomNavigation()
        setupBackPressedHandler()
    }

    private fun setupUserData() {
        binding.userName.text = sessionManager.getUserName()
        binding.userEmail.text = sessionManager.getUserEmail()
    }

    private fun setupSettings() {
        binding.themeSwitch.isChecked = sessionManager.getThemeMode() == "dark"
        binding.notificationsSwitch.isChecked = sessionManager.getNotificationsEnabled()
    }

    private fun setupBottomNavigation() {
        //активная вкладку (Настройки)
        updateBottomNavigationColors(false, false, true)

        // Обработчики кликов
        binding.bottomNavHome.setOnClickListener {
            navigateToMain()
        }

        binding.bottomNavFavorites.setOnClickListener {
            navigateToFavorites()
        }

        binding.bottomNavSettings.setOnClickListener {
            // Мы уже в настройках
            updateBottomNavigationColors(false, false, true)
        }
    }

    private fun updateBottomNavigationColors(
        homeSelected: Boolean,
        favoritesSelected: Boolean,
        settingsSelected: Boolean
    ) {
        // Главная
        if (homeSelected) {
            binding.bottomNavHomeIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_selected))
            binding.bottomNavHomeText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_selected))
        } else {
            binding.bottomNavHomeIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
            binding.bottomNavHomeText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
        }

        // Избранное
        if (favoritesSelected) {
            binding.bottomNavFavoritesIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_selected))
            binding.bottomNavFavoritesText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_selected))
        } else {
            binding.bottomNavFavoritesIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
            binding.bottomNavFavoritesText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
        }

        // Настройки
        if (settingsSelected) {
            binding.bottomNavSettingsIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_selected))
            binding.bottomNavSettingsText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_selected))
        } else {
            binding.bottomNavSettingsIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
            binding.bottomNavSettingsText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    private fun navigateToFavorites() {
        Toast.makeText(this, "Раздел 'Избранное' в разработке", Toast.LENGTH_SHORT).show()
    }

    private fun setupClickListeners() {
        // Профиль пользователя
        binding.profileSection.setOnClickListener {
            navigateToProfile()
        }

        // Меню настроек
        binding.menuBookings.setOnClickListener {
            navigateToBookings()
        }

        binding.menuConnectCar.setOnClickListener {
            navigateToConnectCar()
        }

        binding.menuHelp.setOnClickListener {
            navigateToHelp()
        }

        binding.menuInvite.setOnClickListener {
            navigateToInvite()
        }

        // Переключатели
        binding.themeSwitch.setOnCheckedChangeListener { _, isChecked ->
            saveThemeSetting(isChecked)
        }

        binding.notificationsSwitch.setOnCheckedChangeListener { _, isChecked ->
            saveNotificationSetting(isChecked)
        }
    }

    override fun onResume() {
        super.onResume()
        updateBottomNavigationColors(false, false, true)
    }

    private fun setupBackPressedHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateToMain()
            }
        })
    }

    private fun navigateToProfile() {
        val intent = Intent(this, ProfileActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun navigateToBookings() {
        Toast.makeText(this, "Экран бронирований в разработке", Toast.LENGTH_SHORT).show()
    }

    private fun navigateToConnectCar() {
        Toast.makeText(this, "Подключение автомобиля в разработке", Toast.LENGTH_SHORT).show()
    }

    private fun navigateToHelp() {
        Toast.makeText(this, "Раздел помощи в разработке", Toast.LENGTH_SHORT).show()
    }

    private fun navigateToInvite() {
        try {
            val inviteIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Присоединяйся к DriveNext! Скачай приложение по ссылке: [ссылка]")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(inviteIntent, "Пригласить друга"))
        } catch (e: Exception) {
            Toast.makeText(this, "Не удалось открыть диалог приглашения", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveThemeSetting(isDarkMode: Boolean) {
        val themeMode = if (isDarkMode) "dark" else "light"
        sessionManager.saveThemeMode(themeMode)

        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        Toast.makeText(this, "Тема изменена", Toast.LENGTH_SHORT).show()
    }

    private fun saveNotificationSetting(isEnabled: Boolean) {
        sessionManager.saveNotificationsEnabled(isEnabled)
        val message = if (isEnabled) "Уведомления включены" else "Уведомления выключены"
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}