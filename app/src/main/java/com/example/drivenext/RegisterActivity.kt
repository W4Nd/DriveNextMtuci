package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.drivenext.databinding.ActivityRegisterBinding
import java.util.regex.Pattern

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var sessionManager: SessionManager

    private val EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        println("DEBUG: RegisterActivity started")

        sessionManager = SessionManager(this)
        setupViews()
        setupTextWatchers()
    }

    private fun setupViews() {
        binding.backButton.setOnClickListener {
            onBackPressed()
        }

        binding.nextButton.setOnClickListener {
            println("DEBUG: Next button clicked - forced navigation")


            performRegistration()
        }
    }

    private fun setupTextWatchers() {
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validateForm()
            }
        }

        binding.emailEditText.addTextChangedListener(textWatcher)
        binding.passwordEditText.addTextChangedListener(textWatcher)
        binding.confirmPasswordEditText.addTextChangedListener(textWatcher)

        binding.termsCheckbox.setOnCheckedChangeListener { _, isChecked ->
            println("DEBUG: Checkbox changed: $isChecked")
            validateForm()
        }
    }

    private fun validateForm() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()
        val confirmPassword = binding.confirmPasswordEditText.text.toString().trim()
        val isTermsAccepted = binding.termsCheckbox.isChecked

        val isEmailValid = validateEmail(email)
        val isPasswordValid = password.length >= 6
        val isConfirmPasswordValid = password == confirmPassword && confirmPassword.isNotEmpty()

        val isFormValid = isEmailValid && isPasswordValid && isConfirmPasswordValid && isTermsAccepted

        println("DEBUG: Form validation - Email: '$email' valid: $isEmailValid, " +
                "Password: ${password.length} chars valid: $isPasswordValid, " +
                "Confirm: $isConfirmPasswordValid, Terms: $isTermsAccepted -> FormValid: $isFormValid")

        binding.nextButton.isEnabled = isFormValid
    }

    private fun validateEmail(email: String): Boolean {
        val isValid = email.isNotEmpty() && EMAIL_PATTERN.matcher(email).matches()
        println("DEBUG: Email validation: '$email' -> $isValid")
        return isValid
    }

    private fun performRegistration() {
        println("DEBUG: performRegistration() started")

        // Проверка интернета
        if (!NetworkUtils.isInternetAvailable(this)) {
            println("DEBUG: No internet connection")
            showNoInternetScreen("RegisterActivity")
            return
        }

        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()
        val confirmPassword = binding.confirmPasswordEditText.text.toString().trim()
        val isTermsAccepted = binding.termsCheckbox.isChecked

        // Финальная проверка с подробным логированием
        if (!validateEmail(email)) {
            println("DEBUG: Email validation failed for: $email")
            Toast.makeText(this, "Введите корректный адрес электронной почты", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            println("DEBUG: Password too short: ${password.length} characters")
            Toast.makeText(this, "Пароль должен содержать минимум 6 символов", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            println("DEBUG: Passwords don't match: '$password' vs '$confirmPassword'")
            Toast.makeText(this, "Пароли не совпадают", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isTermsAccepted) {
            println("DEBUG: Terms not accepted")
            Toast.makeText(this, "Необходимо согласиться с условиями обслуживания и политикой конфиденциальности", Toast.LENGTH_SHORT).show()
            return
        }

        println("DEBUG: All validations passed, saving data and navigating to step 2")

        // Сохраняем данные первого шага и переходим на второй шаг
        saveStep1Data(email, password)
        navigateToStep2()
    }

    private fun saveStep1Data(email: String, password: String) {
        println("DEBUG: Saving step 1 data - Email: $email")
        val prefs = getSharedPreferences("RegistrationTemp", MODE_PRIVATE)
        prefs.edit().apply {
            putString("email", email)
            putString("password", password)
            apply()
        }
        println("DEBUG: Data saved to SharedPreferences")
    }

    private fun navigateToStep2() {
        println("DEBUG: Starting RegisterStep2Activity")
        try {
            val intent = Intent(this, RegisterStep2Activity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            println("DEBUG: Successfully started RegisterStep2Activity")
        } catch (e: Exception) {
            println("ERROR: Failed to start RegisterStep2Activity: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Ошибка перехода: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showNoInternetScreen(callingActivity: String) {
        val intent = Intent(this, NoInternetActivity::class.java)
        intent.putExtra("calling_activity", callingActivity)
        startActivity(intent)
        finish()
    }
}