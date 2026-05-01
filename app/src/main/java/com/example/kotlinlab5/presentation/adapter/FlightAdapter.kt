package com.example.kotlinlab5.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.kotlinlab5.R
import com.example.kotlinlab5.databinding.ItemFlightBinding
import com.example.kotlinlab5.domain.model.Flight

class FlightAdapter(
    private val onFavoriteClick: (Flight) -> Unit
) : ListAdapter<Flight, FlightAdapter.FlightViewHolder>(FlightDiffCallback) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FlightViewHolder {
        val binding = ItemFlightBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return FlightViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: FlightViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position))
    }

    inner class FlightViewHolder(
        private val binding: ItemFlightBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(flight: Flight) {
            binding.routeTextView.text = "${flight.departureCode} -> ${flight.arrivalCode}"
            binding.destinationNameTextView.text = flight.arrivalName
            binding.flightNumberTextView.text = flight.flightNumber
            binding.favoriteButton.text = binding.root.context.getString(
                if (flight.isFavorite) R.string.favorite_filled else R.string.favorite_outline
            )

            binding.favoriteButton.setOnClickListener {
                onFavoriteClick(flight)
            }
        }
    }

    private object FlightDiffCallback : DiffUtil.ItemCallback<Flight>() {
        override fun areItemsTheSame(
            oldItem: Flight,
            newItem: Flight
        ): Boolean {
            return oldItem.flightNumber == newItem.flightNumber
        }

        override fun areContentsTheSame(
            oldItem: Flight,
            newItem: Flight
        ): Boolean {
            return oldItem == newItem
        }
    }
}
