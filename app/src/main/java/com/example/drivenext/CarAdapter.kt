package com.example.drivenext

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CarAdapter(
    private val onBookClick: (Car) -> Unit,
    private val onDetailsClick: (Car) -> Unit
) : RecyclerView.Adapter<CarAdapter.CarViewHolder>() {

    private val cars = mutableListOf<Car>()

    fun submitList(newCars: List<Car>) {
        cars.clear()
        cars.addAll(newCars)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_car, parent, false)
        return CarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        holder.bind(cars[position])
    }

    override fun getItemCount() = cars.size

    inner class CarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val modelText: TextView = itemView.findViewById(R.id.modelText)
        private val brandText: TextView = itemView.findViewById(R.id.brandText)
        private val priceText: TextView = itemView.findViewById(R.id.priceText)
        private val transmissionText: TextView = itemView.findViewById(R.id.transmissionText)
        private val fuelText: TextView = itemView.findViewById(R.id.fuelText)
        private val bookButton: Button = itemView.findViewById(R.id.bookButton)
        private val detailsButton: Button = itemView.findViewById(R.id.detailsButton)
        private val carImage: ImageView = itemView.findViewById(R.id.carImage)

        fun bind(car: Car) {
            modelText.text = car.model
            brandText.text = car.brand
            priceText.text = "${car.price}Р в день"
            transmissionText.text = car.transmission
            fuelText.text = car.fuelType
            carImage.setImageResource(car.imageResID)

            bookButton.setOnClickListener {
                onBookClick(car)
            }

            detailsButton.setOnClickListener {
                onDetailsClick(car)
            }
        }
    }
}