package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.drivenext.databinding.ActivityRegisterStep2Binding
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.regex.Pattern

class RegisterStep2Activity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterStep2Binding
    private lateinit var sessionManager: SessionManager

    private val DATE_PATTERN = Pattern.compile("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[0-2])/\\d{4}$")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterStep2Binding.inflate(layoutInflater)
        setContentView(binding.root)

        println("DEBUG: RegisterStep2Activity started")

        sessionManager = SessionManager(this)
        setupViews()
        setupTextWatchers()
    }

    private fun setupViews() {
        binding.backButton.setOnClickListener {
            onBackPressed()
        }

        binding.nextButton.setOnClickListener {
            println("DEBUG: Final registration button clicked")
            performFinalRegistration()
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

        binding.lastNameEditText.addTextChangedListener(textWatcher)
        binding.firstNameEditText.addTextChangedListener(textWatcher)
        binding.birthDateEditText.addTextChangedListener(textWatcher)

        binding.genderRadioGroup.setOnCheckedChangeListener { _, _ ->
            validateForm()
        }

        // Маска для даты рождения
        binding.birthDateEditText.addTextChangedListener(object : TextWatcher {
            private var current = ""
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (s.toString() != current) {
                    val clean = s.toString().replace("/", "").replace(Regex("[^\\d]"), "")
                    var formatted = ""

                    if (clean.length >= 2) {
                        formatted = clean.substring(0, 2) + "/"
                        if (clean.length >= 4) {
                            formatted += clean.substring(2, 4) + "/"
                            if (clean.length > 4) {
                                formatted += clean.substring(4, minOf(8, clean.length))
                            }
                        } else {
                            formatted += clean.substring(2)
                        }
                    } else {
                        formatted = clean
                    }

                    current = formatted
                    binding.birthDateEditText.setText(formatted)
                    binding.birthDateEditText.setSelection(formatted.length)
                }
            }
        })
    }

    private fun validateForm() {
        val lastName = binding.lastNameEditText.text.toString().trim()
        val firstName = binding.firstNameEditText.text.toString().trim()
        val birthDate = binding.birthDateEditText.text.toString().trim()
        val isGenderSelected = binding.genderRadioGroup.checkedRadioButtonId != -1

        val isLastNameValid = lastName.isNotEmpty()
        val isFirstNameValid = firstName.isNotEmpty()
        val isBirthDateValid = validateBirthDate(birthDate)

        val isFormValid = isLastNameValid && isFirstNameValid && isBirthDateValid && isGenderSelected

        println("DEBUG: Step2 validation - LastName: $isLastNameValid, FirstName: $isFirstNameValid, BirthDate: $isBirthDateValid, Gender: $isGenderSelected -> FormValid: $isFormValid")

        binding.nextButton.isEnabled = isFormValid
    }

    private fun validateBirthDate(date: String): Boolean {
        if (date.isEmpty()) return false

        if (!DATE_PATTERN.matcher(date).matches()) {
            return false
        }

        return try {
            val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            format.isLenient = false
            format.parse(date)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun performFinalRegistration() {
        println("DEBUG: Performing final registration")

        if (!NetworkUtils.isInternetAvailable(this)) {
            showNoInternetScreen("RegisterStep2Activity")
            return
        }

        val lastName = binding.lastNameEditText.text.toString().trim()
        val firstName = binding.firstNameEditText.text.toString().trim()
        val middleName = binding.middleNameEditText.text.toString().trim()
        val birthDate = binding.birthDateEditText.text.toString().trim()
        val gender = when (binding.genderRadioGroup.checkedRadioButtonId) {
            R.id.maleRadioButton -> "Мужской"
            R.id.femaleRadioButton -> "Женский"
            else -> ""
        }

        // Финальная проверка
        if (lastName.isEmpty() || firstName.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, заполните все обязательные поля", Toast.LENGTH_SHORT).show()
            return
        }

        if (!validateBirthDate(birthDate)) {
            Toast.makeText(this, "Введите корректную дату рождения", Toast.LENGTH_SHORT).show()
            return
        }

        if (gender.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, заполните все обязательные поля", Toast.LENGTH_SHORT).show()
            return
        }

        println("DEBUG: Final registration validation passed")

        // Завершаем регистрацию
        val fakeToken = "complete_registration_token_${System.currentTimeMillis()}"
        sessionManager.saveAuthToken(fakeToken)
        saveUserData(lastName, firstName, middleName, birthDate, gender)

        Toast.makeText(this, "Регистрация завершена успешно!", Toast.LENGTH_SHORT).show()
        navigateToMain()
    }

    private fun saveUserData(lastName: String, firstName: String, middleName: String, birthDate: String, gender: String) {
        println("DEBUG: Saving user data")
        val prefs = getSharedPreferences("UserData", MODE_PRIVATE)
        prefs.edit().apply {
            putString("last_name", lastName)
            putString("first_name", firstName)
            putString("middle_name", middleName)
            putString("birth_date", birthDate)
            putString("gender", gender)
            apply()
        }
    }

    private fun showNoInternetScreen(callingActivity: String) {
        val intent = Intent(this, NoInternetActivity::class.java)
        intent.putExtra("calling_activity", callingActivity)
        startActivity(intent)
        finish()
    }

    private fun navigateToMain() {
        println("DEBUG: Navigating to MainActivity")
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }
}