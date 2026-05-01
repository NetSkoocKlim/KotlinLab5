package com.example.kotlinlab5.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.kotlinlab5.databinding.ItemFavoriteFlightBinding
import com.example.kotlinlab5.domain.model.FavoriteFlight

class FavoriteFlightAdapter(
    private val onRemoveClick: (FavoriteFlight) -> Unit
) : ListAdapter<FavoriteFlight, FavoriteFlightAdapter.FavoriteFlightViewHolder>(
    FavoriteFlightDiffCallback
) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FavoriteFlightViewHolder {
        val binding = ItemFavoriteFlightBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return FavoriteFlightViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: FavoriteFlightViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position))
    }

    inner class FavoriteFlightViewHolder(
        private val binding: ItemFavoriteFlightBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(favoriteFlight: FavoriteFlight) {
            binding.favoriteRouteTextView.text =
                "${favoriteFlight.departureCode} -> ${favoriteFlight.arrivalCode}"
            binding.favoriteAirportsTextView.text =
                "${favoriteFlight.departureName} - ${favoriteFlight.arrivalName}"
            binding.favoriteFlightNumberTextView.text = favoriteFlight.flightNumber

            binding.removeFavoriteButton.setOnClickListener {
                onRemoveClick(favoriteFlight)
            }
        }
    }

    private object FavoriteFlightDiffCallback : DiffUtil.ItemCallback<FavoriteFlight>() {
        override fun areItemsTheSame(
            oldItem: FavoriteFlight,
            newItem: FavoriteFlight
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: FavoriteFlight,
            newItem: FavoriteFlight
        ): Boolean {
            return oldItem == newItem
        }
    }
}
