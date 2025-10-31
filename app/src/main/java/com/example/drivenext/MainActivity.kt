package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.drivenext.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var carAdapter: CarAdapter
    private val carRepository = CarRepository()
    private lateinit var searchView: SearchView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViews()
        setupBottomNavigation()
        loadCars()
        updateBottomNavigationColors(true, false, false)
    }

    private fun setupViews() {
        // Настройка RecyclerView
        carAdapter = CarAdapter(
            onBookClick = { car -> navigateToBooking(car) },
            onDetailsClick = { car -> navigateToDetails(car) }
        )

        binding.carsRecyclerView.apply {
            adapter = carAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }

        // Настройка SearchView
        searchView = binding.searchView

        // Обработчик ввода текста
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String): Boolean {
                performSearch(query)
                // Сворачиваем поле после поиска
                searchView.isIconified = true
                return true
            }

            override fun onQueryTextChange(newText: String): Boolean {
                return false
            }
        })

        // Обработчик изменения состояния (свернуто/развернуто)
        searchView.setOnQueryTextFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                searchView.isIconified = true
            }
        }

        // Кнопка повтора при ошибке
        binding.errorLayout.root.findViewById<Button>(R.id.retryButton).setOnClickListener {
            loadCars()
        }
    }

    private fun setupBottomNavigation() {
        // Обработчики кликов
        binding.bottomNavHome.setOnClickListener {
            //на главной, просто обновляем цвета
            updateBottomNavigationColors(true, false, false)
        }

        binding.bottomNavFavorites.setOnClickListener {
            Toast.makeText(this, "Раздел 'Избранное' в разработке", Toast.LENGTH_SHORT).show()
            updateBottomNavigationColors(false, true, false)
        }

        binding.bottomNavSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            updateBottomNavigationColors(false, false, true)
        }

        // начальное состояние (главное)
        updateBottomNavigationColors(true, false, false)
    }

    private fun updateBottomNavigationColors(
        homeSelected: Boolean,
        favoritesSelected: Boolean,
        settingsSelected: Boolean
    ) {
        // цвет главной
        if (homeSelected) {
            binding.bottomNavHomeIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_selected))
            binding.bottomNavHomeText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_selected))
        } else {
            binding.bottomNavHomeIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
            binding.bottomNavHomeText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
        }

        // цвет избранного
        if (favoritesSelected) {
            binding.bottomNavFavoritesIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_selected))
            binding.bottomNavFavoritesText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_selected))
        } else {
            binding.bottomNavFavoritesIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
            binding.bottomNavFavoritesText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
        }

        // цвет настроек
        if (settingsSelected) {
            binding.bottomNavSettingsIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_selected))
            binding.bottomNavSettingsText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_selected))
        } else {
            binding.bottomNavSettingsIcon.setColorFilter(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
            binding.bottomNavSettingsText.setTextColor(ContextCompat.getColor(this, R.color.bottom_nav_unselected))
        }
    }

    private fun loadCars() {
        showLoading()

        lifecycleScope.launch {
            try {
                val result = carRepository.getCars()
                when (result) {
                    is Result.Success -> {
                        showCars(result.data)
                    }
                    is Result.Error -> {
                        showError("Не удалось загрузить данные. Попробуйте снова.")
                    }
                }
            } catch (e: Exception) {
                showError("Ошибка: ${e.message ?: "Неизвестная ошибка"}")
            }
        }
    }

    private fun performSearch(query: String) {
        if (query.isBlank()) return

        val intent = Intent(this@MainActivity, SearchResultsActivity::class.java)
        intent.putExtra("search_query", query)
        startActivity(intent)
    }

    private fun showLoading() {
        binding.loadingLayout.root.visibility = View.VISIBLE
        binding.carsRecyclerView.visibility = View.GONE
        binding.errorLayout.root.visibility = View.GONE
    }

    private fun showCars(cars: List<Car>) {
        binding.loadingLayout.root.visibility = View.GONE
        binding.carsRecyclerView.visibility = View.VISIBLE
        binding.errorLayout.root.visibility = View.GONE

        carAdapter.submitList(cars)
    }

    private fun showError(message: String) {
        binding.loadingLayout.root.visibility = View.GONE
        binding.carsRecyclerView.visibility = View.GONE
        binding.errorLayout.root.visibility = View.VISIBLE

        binding.errorLayout.root.findViewById<TextView>(R.id.errorText).text = message
    }

    override fun onResume() {
        super.onResume()
        updateBottomNavigationColors(true, false, false)
    }

    // ЗАГЛУШКА для бронирования
    private fun navigateToBooking(car: Car) {
        Toast.makeText(
            this,
            "Бронирование: ${car.brand} ${car.model} за ${car.price}Р/день",
            Toast.LENGTH_SHORT
        ).show()
    }

    // ЗАГЛУШКА для деталей автомобиля
    private fun navigateToDetails(car: Car) {
        Toast.makeText(
            this,
            "Детали: ${car.brand} ${car.model} (${car.transmission}, ${car.fuelType})",
            Toast.LENGTH_SHORT
        ).show()
    }
}