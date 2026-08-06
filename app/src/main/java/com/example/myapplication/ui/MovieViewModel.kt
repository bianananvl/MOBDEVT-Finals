package com.example.myapplication.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.MovieDetail
import com.example.myapplication.data.MovieItem
import com.example.myapplication.data.RetrofitInstance
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class MovieUiState {
    object Idle : MovieUiState()
    object Loading : MovieUiState()
    data class Success(val movies: List<MovieItem>) : MovieUiState()
    data class Error(val message: String) : MovieUiState()
}

sealed class DetailUiState {
    object Idle : DetailUiState()
    object Loading : DetailUiState()
    data class Success(val detail: MovieDetail) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}

class MovieViewModel : ViewModel() {
    private val _searchUiState = MutableStateFlow<MovieUiState>(MovieUiState.Idle)
    val searchUiState: StateFlow<MovieUiState> = _searchUiState.asStateFlow()

    private val _homeUiState = MutableStateFlow<MovieUiState>(MovieUiState.Idle)
    val homeUiState: StateFlow<MovieUiState> = _homeUiState.asStateFlow()

    private val _detailState = MutableStateFlow<DetailUiState>(DetailUiState.Idle)
    val detailState: StateFlow<DetailUiState> = _detailState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // --- GENRE AND SORT FILTER STATE ---
    private val _selectedGenreId = MutableStateFlow<Int?>(null)
    val selectedGenreId: StateFlow<Int?> = _selectedGenreId.asStateFlow()

    private val _selectedSortBy = MutableStateFlow("popularity.desc")
    val selectedSortBy: StateFlow<String> = _selectedSortBy.asStateFlow()

    // --- PROFILE STATE ---
    private val _username = MutableStateFlow("Cinephile99")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _firstName = MutableStateFlow("John")
    val firstName: StateFlow<String> = _firstName.asStateFlow()

    private val _lastName = MutableStateFlow("Doe")
    val lastName: StateFlow<String> = _lastName.asStateFlow()

    private val _email = MutableStateFlow("johndoe@example.com")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("••••••••")
    val password: StateFlow<String> = _password.asStateFlow()

    private var searchJob: Job? = null

    // --- PROFILE MANAGEMENT FUNCTIONS ---
    fun updateProfile(
        newUsername: String,
        newFirstName: String,
        newLastName: String,
        newEmail: String,
        newPass: String
    ) {
        if (newUsername.isNotBlank()) {
            _username.value = newUsername
        }
        _firstName.value = newFirstName
        _lastName.value = newLastName
        _email.value = newEmail
        if (newPass.isNotBlank()) {
            _password.value = "•".repeat(newPass.length)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun searchMovies(query: String = searchQuery.value) {
        if (query.isBlank()) return
        _searchQuery.value = query
        _detailState.value = DetailUiState.Idle

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _searchUiState.value = MovieUiState.Loading
            try {
                val response = RetrofitInstance.api.searchMovies(query = query)
                if (response.isSuccessful && response.body() != null) {
                    val movies = response.body()?.results ?: emptyList()
                    _searchUiState.value = MovieUiState.Success(movies)
                } else {
                    val errorMessage = "Error ${response.code()}: ${response.message().ifBlank { "Failed to fetch movies" }}"
                    _searchUiState.value = MovieUiState.Error(errorMessage)
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _searchUiState.value = MovieUiState.Error("Network error: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun fetchHomeMovies(query: String = "") {
        if (_homeUiState.value is MovieUiState.Success) return

        viewModelScope.launch {
            _homeUiState.value = MovieUiState.Loading
            try {
                val response = RetrofitInstance.api.getPopularMovies()
                if (response.isSuccessful && response.body() != null) {
                    val movies = response.body()?.results ?: emptyList()
                    _homeUiState.value = MovieUiState.Success(movies)
                } else {
                    _homeUiState.value = MovieUiState.Error("Failed to load home movies (${response.code()})")
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _homeUiState.value = MovieUiState.Error("Network error: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    // --- CATEGORY FETCHING FOR MENU ITEMS ---
    fun fetchCategory(categoryType: String) {
        // Reset genre filter when switching categories
        _selectedGenreId.value = null

        viewModelScope.launch {
            _homeUiState.value = MovieUiState.Loading
            _detailState.value = DetailUiState.Idle // Close detail screen if open

            try {
                val response = when (categoryType) {
                    // Movie Categories
                    "movie_popular" -> RetrofitInstance.api.getPopularMovies()
                    "movie_now_playing" -> RetrofitInstance.api.getNowPlayingMovies()
                    "movie_upcoming" -> RetrofitInstance.api.getUpcomingMovies()
                    "movie_top_rated" -> RetrofitInstance.api.getTopRatedMovies()

                    // TV Show Categories
                    "tv_popular" -> RetrofitInstance.api.getPopularTvShows()
                    "tv_airing_today" -> RetrofitInstance.api.getAiringTodayTvShows()
                    "tv_on_the_air" -> RetrofitInstance.api.getOnTheAirTvShows()
                    "tv_top_rated" -> RetrofitInstance.api.getTopRatedTvShows()

                    else -> RetrofitInstance.api.getPopularMovies()
                }

                if (response.isSuccessful && response.body() != null) {
                    val movies = response.body()?.results ?: emptyList()
                    _homeUiState.value = MovieUiState.Success(movies)
                } else {
                    _homeUiState.value = MovieUiState.Error("Failed to load category (${response.code()})")
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _homeUiState.value = MovieUiState.Error("Network error: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    // --- GENRE FILTERING & SORTING LOGIC ---
    fun selectGenreFilter(genreId: Int?, sortBy: String = _selectedSortBy.value) {
        _selectedGenreId.value = genreId
        _selectedSortBy.value = sortBy

        viewModelScope.launch {
            _homeUiState.value = MovieUiState.Loading
            _detailState.value = DetailUiState.Idle

            try {
                val response = if (genreId != null) {
                    RetrofitInstance.api.discoverMoviesByGenre(
                        genreId = genreId,
                        sortBy = sortBy
                    )
                } else {
                    RetrofitInstance.api.getPopularMovies()
                }

                if (response.isSuccessful && response.body() != null) {
                    val movies = response.body()?.results ?: emptyList()
                    _homeUiState.value = MovieUiState.Success(movies)
                } else {
                    _homeUiState.value = MovieUiState.Error("Failed to fetch filtered movies (${response.code()})")
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _homeUiState.value = MovieUiState.Error("Error: ${e.localizedMessage ?: "Could not filter movies"}")
            }
        }
    }

    fun fetchMovieDetails(movieId: String) {
        // Convert through Double first to safely strip trailing decimals like ".0"
        val idInt = movieId.toDoubleOrNull()?.toInt()

        if (idInt == null) {
            _detailState.value = DetailUiState.Error("Invalid Movie ID")
            return
        }

        viewModelScope.launch {
            _detailState.value = DetailUiState.Loading
            try {
                val response = RetrofitInstance.api.getMovieDetails(movieId = idInt.toString())
                if (response.isSuccessful && response.body() != null) {
                    val detail = response.body()!!
                    _detailState.value = DetailUiState.Success(detail)
                } else {
                    _detailState.value = DetailUiState.Error("Failed to load details (${response.code()})")
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _detailState.value = DetailUiState.Error("Error: ${e.localizedMessage ?: "Could not fetch details"}")
            }
        }
    }

    fun clearSelectedMovie() {
        _detailState.value = DetailUiState.Idle
    }
}