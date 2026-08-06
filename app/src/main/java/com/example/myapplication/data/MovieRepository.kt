package com.example.myapplication.data

import retrofit2.Response

class MovieRepository {
    private val api = RetrofitInstance.api

    suspend fun getPopularMovies(): Response<MovieSearchResponse> = api.getPopularMovies()

    suspend fun searchMovies(query: String): Response<MovieSearchResponse> = api.searchMovies(query)

    suspend fun getMovieDetails(movieId: String): Response<MovieDetail> = api.getMovieDetails(movieId)

    suspend fun discoverMoviesByGenre(genreId: Int, sortBy: String): Response<MovieSearchResponse> {
        return api.discoverMoviesByGenre(genreId = genreId, sortBy = sortBy)
    }

    suspend fun getCategoryMovies(categoryType: String): Response<MovieSearchResponse> {
        return when (categoryType) {
            "movie_popular" -> api.getPopularMovies()
            "movie_now_playing" -> api.getNowPlayingMovies()
            "movie_upcoming" -> api.getUpcomingMovies()
            "movie_top_rated" -> api.getTopRatedMovies()
            "tv_popular" -> api.getPopularTvShows()
            "tv_airing_today" -> api.getAiringTodayTvShows()
            "tv_on_the_air" -> api.getOnTheAirTvShows()
            "tv_top_rated" -> api.getTopRatedTvShows()
            else -> api.getPopularMovies()
        }
    }
}