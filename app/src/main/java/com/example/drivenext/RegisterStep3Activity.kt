package com.example.drivenext

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.drivenext.databinding.ActivityRegisterStep3Binding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RegisterStep3Activity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterStep3Binding
    private lateinit var sessionManager: SessionManager
    private val calendar = Calendar.getInstance()

    // Переменные для хранения состояния загрузки фото
    private var isLicensePhotoUploaded = false
    private var isPassportPhotoUploaded = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterStep3Binding.inflate(layoutInflater)
        setContentView(binding.root)

        println("DEBUG: RegisterStep3Activity started")

        sessionManager = SessionManager(this)
        setupViews()
        setupTextWatchers()
    }

    private fun setupViews() {
        // Кнопка назад (стрелка) в левом верхнем углу
        binding.backButton.setOnClickListener {
            onBackPressed()
        }

        binding.nextButton.setOnClickListener {
            println("DEBUG: Next button clicked in step 3")
            performFinalRegistration()
        }

        // Фото профиля (необязательное)
        binding.profilePhotoImageView.setOnClickListener {
            // В реальном приложении здесь будет логика выбора фото
            Toast.makeText(this, "Фото профиля можно добавить позже", Toast.LENGTH_SHORT).show()
        }

        // Поле даты выдачи - обрабатываем клик по всему полю
        binding.issueDateEditText.setOnClickListener {
            showDatePicker()
        }

        // Загрузка фото водительского удостоверения - через TextView
        binding.uploadLicenseText.setOnClickListener {
            simulateLicensePhotoUpload()
        }

        // Загрузка фото паспорта - через TextView
        binding.uploadPassportText.setOnClickListener {
            simulatePassportPhotoUpload()
        }
    }

    private fun simulateLicensePhotoUpload() {
        isLicensePhotoUploaded = true
        binding.uploadLicenseText.text = "Фото загружено"
        binding.uploadLicenseText.isEnabled = false
        binding.uploadLicenseText.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))

        validateForm()
        Toast.makeText(this, "Фото водительского удостоверения загружено", Toast.LENGTH_SHORT).show()
    }

    private fun simulatePassportPhotoUpload() {
        isPassportPhotoUploaded = true
        binding.uploadPassportText.text = "Фото загружено"
        binding.uploadPassportText.isEnabled = false
        binding.uploadPassportText.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))

        validateForm()
        Toast.makeText(this, "Фото паспорта загружено", Toast.LENGTH_SHORT).show()
    }

    private fun showDatePicker() {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                calendar.set(selectedYear, selectedMonth, selectedDay)
                val dateFormat = SimpleDateFormat("dd/MM/yy", Locale.getDefault())
                val formattedDate = dateFormat.format(calendar.time)
                binding.issueDateEditText.setText(formattedDate)
                validateForm()
            },
            year, month, day
        )

        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
        datePickerDialog.show()
    }

    private fun setupTextWatchers() {
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validateForm()
            }
        }

        binding.driverLicenseEditText.addTextChangedListener(textWatcher)
        binding.issueDateEditText.addTextChangedListener(textWatcher)
    }

    private fun validateForm() {
        val driverLicense = binding.driverLicenseEditText.text.toString().trim()
        val issueDate = binding.issueDateEditText.text.toString().trim()

        val isDriverLicenseValid = driverLicense.isNotEmpty() && driverLicense.length == 10
        val isIssueDateValid = issueDate.isNotEmpty()

        val isFormValid = isDriverLicenseValid && isIssueDateValid && isLicensePhotoUploaded && isPassportPhotoUploaded

        println("DEBUG: Step3 validation - License: '$driverLicense' valid: $isDriverLicenseValid, " +
                "Date: '$issueDate' valid: $isIssueDateValid, " +
                "LicensePhoto: $isLicensePhotoUploaded, PassportPhoto: $isPassportPhotoUploaded -> FormValid: $isFormValid")

        binding.nextButton.isEnabled = isFormValid

        // Визуальная обратная связь
        if (isFormValid) {
            binding.nextButton.alpha = 1.0f
        } else {
            binding.nextButton.alpha = 0.5f
        }
    }

    private fun performFinalRegistration() {
        println("DEBUG: performFinalRegistration() started")

        // Проверка интернета
        if (!NetworkUtils.isInternetAvailable(this)) {
            println("DEBUG: No internet connection")
            showNoInternetScreen("RegisterStep3Activity")
            return
        }

        val driverLicense = binding.driverLicenseEditText.text.toString().trim()
        val issueDate = binding.issueDateEditText.text.toString().trim()

        // Финальная проверка
        if (driverLicense.isEmpty() || driverLicense.length != 10) {
            Toast.makeText(this, "Введите корректный номер водительского удостоверения (10 цифр)", Toast.LENGTH_SHORT).show()
            return
        }

        if (issueDate.isEmpty()) {
            Toast.makeText(this, "Введите дату выдачи", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isLicensePhotoUploaded) {
            Toast.makeText(this, "Загрузите фото водительского удостоверения", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isPassportPhotoUploaded) {
            Toast.makeText(this, "Загрузите фото паспорта", Toast.LENGTH_SHORT).show()
            return
        }

        println("DEBUG: All validations passed, completing registration")

        // Сохраняем данные третьего шага
        saveStep3Data(driverLicense, issueDate)

        // Завершаем регистрацию и переходим на главный экран
        completeRegistration()
    }

    private fun saveStep3Data(driverLicense: String, issueDate: String) {
        println("DEBUG: Saving step 3 data - License: $driverLicense, Date: $issueDate")
        val prefs = getSharedPreferences("RegistrationTemp", MODE_PRIVATE)
        prefs.edit().apply {
            putString("driver_license", driverLicense)
            putString("license_issue_date", issueDate)
            apply()
        }
        println("DEBUG: Step 3 data saved to SharedPreferences")
    }

    private fun completeRegistration() {
        val fakeToken = "complete_registration_token_${System.currentTimeMillis()}"
        sessionManager.saveAuthToken(fakeToken)

        val prefs = getSharedPreferences("RegistrationTemp", MODE_PRIVATE)
        prefs.edit().putBoolean("registration_complete", true).apply()

        Toast.makeText(this, "Регистрация завершена успешно!", Toast.LENGTH_SHORT).show()
        navigateToSuccessScreen()
    }

    private fun showNoInternetScreen(callingActivity: String) {
        val intent = Intent(this, NoInternetActivity::class.java)
        intent.putExtra("calling_activity", callingActivity)
        startActivity(intent)
        finish()
    }

    private fun navigateToSuccessScreen() {
        println("DEBUG: Starting RegistrationSuccessActivity")
        try {
            val intent = Intent(this, RegistrationSuccessActivity::class.java)
            startActivity(intent)
            finish() // Закрываем экран регистрации
            println("DEBUG: Successfully started RegistrationSuccessActivity")
        } catch (e: Exception) {
            println("ERROR: Failed to start RegistrationSuccessActivity: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Ошибка перехода: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}