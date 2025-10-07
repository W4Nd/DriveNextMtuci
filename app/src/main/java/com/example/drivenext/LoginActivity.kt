package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.drivenext.databinding.ActivityLoginBinding
import com.google.android.material.textfield.TextInputLayout
import java.util.regex.Pattern

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        setupViews()
    }

    private fun setupViews() {
        // Кнопка Войти
        binding.loginButton.setOnClickListener {
            performLoginWithValidation()
        }

        // Кнопка Войти через Google
        binding.googleLoginButton.setOnClickListener {
            performGoogleLogin()
        }

        // Текст Зарегистрироваться
        binding.registerButton.setOnClickListener {
            navigateToRegistration()
        }

        // Забыли пароль
        binding.forgotPasswordText.setOnClickListener {
            showForgotPassword()
        }
    }

    private fun performLoginWithValidation() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        performTestLogin()
    }

    private fun performTestLogin() {
        // Имитация успешного входа
        sessionManager.saveAuthToken("test_token_${System.currentTimeMillis()}")
        navigateToMain()
    }

    private fun performGoogleLogin() {
        // TODO: Реализовать Google OAuth
        // Временная имитация
        sessionManager.saveAuthToken("google_token_${System.currentTimeMillis()}")
        navigateToMain()
    }

    private fun showForgotPassword() {
        Toast.makeText(this, "Функция восстановления пароля в разработке", Toast.LENGTH_SHORT).show()
    }

    private fun navigateToRegistration() {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}