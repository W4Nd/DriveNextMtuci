package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.drivenext.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setupUserData()
        setupClickListeners()
        setupBottomNavigation()
        setupBackPressedHandler()
    }

    private fun setupUserData() {
        binding.userName.text = sessionManager.getUserName()
        binding.userEmail.text = sessionManager.getUserEmail()
        binding.userJoinDate.text = sessionManager.getUserJoinDate()
        binding.userGender.text = sessionManager.getUserGender()
        binding.userGoogleEmail.text = sessionManager.getUserGoogleEmail()
    }

    private fun setupBottomNavigation() {
        // Устанавливаем активную вкладку (Настройки, так как профиль открыт из настроек)
        updateBottomNavigationColors(false, false, true)

        // Обработчики кликов
        binding.bottomNavHome.setOnClickListener {
            navigateToMain()
        }

        binding.bottomNavFavorites.setOnClickListener {
            navigateToFavorites()
        }

        binding.bottomNavSettings.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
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

    private fun navigateToSettings() {
        finish() // Просто закрываем профиль и возвращаемся в настройки
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun setupClickListeners() {
        // Аватар - загрузка нового аватара
        binding.userAvatar.setOnClickListener {
            showChangeAvatarDialog()
        }

        // Плюсик на аватаре - тоже для смены аватара
        binding.avatarChangeIndicator.setOnClickListener {
            showChangeAvatarDialog()
        }

        // Смена пароля
        binding.changePasswordSection.setOnClickListener {
            showChangePasswordDialog()
        }

        // Выход из профиля
        binding.logoutButton.setOnClickListener {
            performLogout()
        }
    }

    private fun setupBackPressedHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        })
    }

    private fun showChangeAvatarDialog() {
        Toast.makeText(this, "Функция смены аватара в разработке", Toast.LENGTH_SHORT).show()
        // TODO: Реализовать диалог выбора/загрузки аватара
    }

    private fun showChangePasswordDialog() {
        Toast.makeText(this, "Функция смены пароля в разработке", Toast.LENGTH_SHORT).show()
        // TODO: Реализовать диалог смены пароля
    }

    private fun performLogout() {
        // Полный выход из системы
        sessionManager.completeLogout()

        // Показываем сообщение
        Toast.makeText(this, "Вы вышли из профиля", Toast.LENGTH_SHORT).show()

        // Переходим на экран входа (LoginActivity)
        val intent = Intent(this, LoginActivity::class.java)

        // Очищаем back stack чтобы пользователь не мог вернуться назад
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

        // Закрываем текущую активность
        finish()
    }
}