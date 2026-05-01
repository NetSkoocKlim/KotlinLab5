package com.example.kotlinlab5

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kotlinlab5.databinding.ActivityMainBinding
import com.example.kotlinlab5.domain.model.Airport
import com.example.kotlinlab5.presentation.adapter.FavoriteFlightAdapter
import com.example.kotlinlab5.presentation.adapter.FlightAdapter
import com.example.kotlinlab5.presentation.main.FlightSearchUiState
import com.example.kotlinlab5.presentation.main.FlightSearchViewModel
import com.example.kotlinlab5.presentation.main.FlightSearchViewModelFactory
import com.example.kotlinlab5.presentation.main.ScreenMode
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: FlightSearchViewModel by viewModels {
        FlightSearchViewModelFactory(applicationContext)
    }

    private lateinit var suggestionAdapter: ArrayAdapter<String>
    private lateinit var flightAdapter: FlightAdapter
    private lateinit var favoriteFlightAdapter: FavoriteFlightAdapter

    private var isUpdatingSearchTextFromState = false
    private var currentSuggestions: List<Airport> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupAdapters()
        setupRecyclerView()
        setupListeners()
        observeUiState()
    }

    private fun setupAdapters() {
        suggestionAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            mutableListOf()
        )

        binding.searchEditText.setAdapter(suggestionAdapter)

        flightAdapter = FlightAdapter(
            onFavoriteClick = { flight ->
                viewModel.onFavoriteClicked(flight)
            }
        )

        favoriteFlightAdapter = FavoriteFlightAdapter(
            onRemoveClick = { favoriteFlight ->
                viewModel.onFavoriteFlightRemoveClicked(favoriteFlight)
            }
        )
    }

    private fun setupRecyclerView() {
        binding.mainRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.mainRecyclerView.adapter = favoriteFlightAdapter
    }

    private fun setupListeners() {
        binding.searchEditText.doOnTextChanged { text, _, _, _ ->
            if (!isUpdatingSearchTextFromState) {
                viewModel.onSearchQueryChanged(text?.toString().orEmpty())
            }
        }

        binding.searchEditText.setOnItemClickListener { _, _, position, _ ->
            currentSuggestions.getOrNull(position)?.let(viewModel::onAirportSelected)
        }

        binding.searchButton.setOnClickListener {
            viewModel.onSearchClicked()
        }

        binding.searchEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.onSearchClicked()
                true
            } else {
                false
            }
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderState(state)
                }
            }
        }
    }

    private fun renderState(state: FlightSearchUiState) {
        updateSearchText(state.searchQuery)
        updateSuggestions(state)
        updateLoading(state.isLoading)
        updateListTitle(state)
        updateMessage(state)
        updateRecyclerView(state)
    }

    private fun updateSearchText(searchQuery: String) {
        val currentText = binding.searchEditText.text?.toString().orEmpty()

        if (currentText != searchQuery) {
            isUpdatingSearchTextFromState = true
            binding.searchEditText.setText(searchQuery, false)
            binding.searchEditText.setSelection(searchQuery.length)
            isUpdatingSearchTextFromState = false
        }
    }

    private fun updateSuggestions(state: FlightSearchUiState) {
        currentSuggestions = state.suggestions
        suggestionAdapter.clear()
        suggestionAdapter.addAll(
            state.suggestions.map { airport -> "${airport.iataCode} - ${airport.name}" }
        )
        suggestionAdapter.notifyDataSetChanged()

        val shouldShowDropdown = state.mode == ScreenMode.SUGGESTIONS &&
            state.suggestions.isNotEmpty() &&
            state.searchQuery.isNotBlank()

        if (shouldShowDropdown) {
            binding.searchEditText.showDropDown()
        } else {
            binding.searchEditText.dismissDropDown()
        }
    }

    private fun updateLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun updateListTitle(state: FlightSearchUiState) {
        binding.listTitleTextView.text = when (state.mode) {
            ScreenMode.FAVORITES -> getString(R.string.favorites_title)
            ScreenMode.SUGGESTIONS -> getString(R.string.suggestions_title)
            ScreenMode.FLIGHTS -> getString(R.string.flights_title, state.selectedDepartureCode)
            ScreenMode.EMPTY -> getString(R.string.search_results_title)
            ScreenMode.ERROR -> getString(R.string.error_title)
        }
    }

    private fun updateMessage(state: FlightSearchUiState) {
        val message = when {
            state.errorMessage != null -> state.errorMessage
            state.mode == ScreenMode.FAVORITES && state.favorites.isEmpty() ->
                getString(R.string.favorites_empty_message)
            state.mode == ScreenMode.SUGGESTIONS && state.suggestions.isEmpty() ->
                getString(R.string.suggestions_empty_message)
            state.mode == ScreenMode.FLIGHTS && state.flights.isEmpty() && !state.isLoading ->
                getString(R.string.flights_empty_message)
            else -> null
        }

        binding.messageTextView.text = message.orEmpty()
        binding.messageTextView.visibility = if (message == null) View.GONE else View.VISIBLE
    }

    private fun updateRecyclerView(state: FlightSearchUiState) {
        when (state.mode) {
            ScreenMode.FAVORITES -> {
                setAdapterIfNeeded(favoriteFlightAdapter)
                favoriteFlightAdapter.submitList(state.favorites)
                flightAdapter.submitList(emptyList())
            }

            ScreenMode.FLIGHTS -> {
                setAdapterIfNeeded(flightAdapter)
                flightAdapter.submitList(state.flights)
                favoriteFlightAdapter.submitList(emptyList())
            }

            ScreenMode.SUGGESTIONS,
            ScreenMode.EMPTY,
            ScreenMode.ERROR -> {
                clearAllLists()
            }
        }
    }

    private fun setAdapterIfNeeded(adapter: androidx.recyclerview.widget.RecyclerView.Adapter<*>) {
        if (binding.mainRecyclerView.adapter !== adapter) {
            binding.mainRecyclerView.adapter = adapter
        }
    }

    private fun clearAllLists() {
        flightAdapter.submitList(emptyList())
        favoriteFlightAdapter.submitList(emptyList())
    }
}
