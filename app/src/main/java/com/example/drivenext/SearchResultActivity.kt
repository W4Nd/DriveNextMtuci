package com.example.drivenext

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.drivenext.databinding.ActivitySearchResultsBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchResultsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchResultsBinding
    private lateinit var carAdapter: CarAdapter
    private val carRepository = CarRepository()

    private var currentQuery: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchResultsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Получаем поисковый запрос
        currentQuery = intent.getStringExtra("search_query") ?: ""

        setupViews()
        loadSearchResults(currentQuery)
    }

    private fun setupViews() {
        // Устанавливаем текст запроса
        binding.searchQueryText.text = "По запросу: \"$currentQuery\""

        // Настройка списка автомобилей
        carAdapter = CarAdapter(
            onBookClick = { car ->
                Toast.makeText(this, "Бронирование: ${car.brand} ${car.model}", Toast.LENGTH_SHORT).show()
            },
            onDetailsClick = { car ->
                Toast.makeText(this, "Детали: ${car.brand} ${car.model}", Toast.LENGTH_SHORT).show()
            }
        )

        binding.carsRecyclerView.apply {
            adapter = carAdapter
            layoutManager = LinearLayoutManager(this@SearchResultsActivity)
        }

        // Настройка поиска
        binding.searchView.setQuery(currentQuery, false)
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String): Boolean {
                currentQuery = query
                binding.searchQueryText.text = "По запросу: \"$currentQuery\""
                loadSearchResults(query)
                return true
            }

            override fun onQueryTextChange(newText: String): Boolean {
                return false
            }
        })

        // Кнопка повтора - правильное обращение через findViewById
        binding.errorLayout.root.findViewById<Button>(R.id.retryButton).setOnClickListener {
            loadSearchResults(currentQuery)
        }

        // Кнопка изменения поиска
        binding.emptyResultsLayout.findViewById<Button>(R.id.retrySearchButton).setOnClickListener {
            binding.searchView.isIconified = false
        }
    }

    private fun loadSearchResults(query: String) {
        showLoading()

        lifecycleScope.launch {
            try {
                delay(1500) // Имитация загрузки

                val result = carRepository.searchCars(query)
                when (result) {
                    is Result.Success -> {
                        displaySearchResults(result.data)
                    }
                    is Result.Error -> {
                        showError("Не удалось выполнить поиск. Попробуйте снова.")
                    }
                }
            } catch (e: Exception) {
                showError("Ошибка поиска")
            }
        }
    }

    private fun displaySearchResults(cars: List<Car>) {
        if (cars.isEmpty()) {
            showEmptyResults()
        } else {
            showCars(cars)
        }
        binding.resultsCountText.text = "Найдено: ${cars.size} автомобилей"
    }

    private fun showLoading() {
        binding.loadingLayout.root.visibility = View.VISIBLE
        binding.carsRecyclerView.visibility = View.GONE
        binding.errorLayout.root.visibility = View.GONE
        binding.emptyResultsLayout.visibility = View.GONE
    }

    private fun showCars(cars: List<Car>) {
        binding.loadingLayout.root.visibility = View.GONE
        binding.carsRecyclerView.visibility = View.VISIBLE
        binding.errorLayout.root.visibility = View.GONE
        binding.emptyResultsLayout.visibility = View.GONE
        carAdapter.submitList(cars)
    }

    private fun showError(message: String) {
        binding.loadingLayout.root.visibility = View.GONE
        binding.carsRecyclerView.visibility = View.GONE
        binding.errorLayout.root.visibility = View.VISIBLE
        binding.emptyResultsLayout.visibility = View.GONE

        binding.errorLayout.root.findViewById<TextView>(R.id.errorText).text = message
    }

    private fun showEmptyResults() {
        binding.loadingLayout.root.visibility = View.GONE
        binding.carsRecyclerView.visibility = View.GONE
        binding.errorLayout.root.visibility = View.GONE
        binding.emptyResultsLayout.visibility = View.VISIBLE
    }
}