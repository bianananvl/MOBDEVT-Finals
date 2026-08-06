package com.example.myapplication.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MovieApiService {

    // --- EXISTING BASE ENDPOINTS ---
    @GET("3/movie/popular")
    suspend fun getPopularMovies(
        @Query("api_key") apiKey: String = "be2cec374f58a5b369bd22a0b7a5ccbd"
    ): Response<MovieSearchResponse>

    @GET("3/search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("api_key") apiKey: String = "be2cec374f58a5b369bd22a0b7a5ccbd"
    ): Response<MovieSearchResponse>

    @GET("3/movie/{id}")
    suspend fun getMovieDetails(
        @Path("id") movieId: String,
        @Query("api_key") apiKey: String = "be2cec374f58a5b369bd22a0b7a5ccbd",
        @Query("append_to_response") appendToResponse: String = "credits"
    ): Response<MovieDetail>


    // --- NEW MOVIE CATEGORIES ---
    @GET("3/movie/now_playing")
    suspend fun getNowPlayingMovies(
        @Query("api_key") apiKey: String = "be2cec374f58a5b369bd22a0b7a5ccbd"
    ): Response<MovieSearchResponse>

    @GET("3/movie/upcoming")
    suspend fun getUpcomingMovies(
        @Query("api_key") apiKey: String = "be2cec374f58a5b369bd22a0b7a5ccbd"
    ): Response<MovieSearchResponse>

    @GET("3/movie/top_rated")
    suspend fun getTopRatedMovies(
        @Query("api_key") apiKey: String = "be2cec374f58a5b369bd22a0b7a5ccbd"
    ): Response<MovieSearchResponse>


    // --- NEW TV SHOW CATEGORIES ---
    @GET("3/tv/popular")
    suspend fun getPopularTvShows(
        @Query("api_key") apiKey: String = "be2cec374f58a5b369bd22a0b7a5ccbd"
    ): Response<MovieSearchResponse>

    @GET("3/tv/airing_today")
    suspend fun getAiringTodayTvShows(
        @Query("api_key") apiKey: String = "be2cec374f58a5b369bd22a0b7a5ccbd"
    ): Response<MovieSearchResponse>

    @GET("3/tv/on_the_air")
    suspend fun getOnTheAirTvShows(
        @Query("api_key") apiKey: String = "be2cec374f58a5b369bd22a0b7a5ccbd"
    ): Response<MovieSearchResponse>

    @GET("3/tv/top_rated")
    suspend fun getTopRatedTvShows(
        @Query("api_key") apiKey: String = "be2cec374f58a5b369bd22a0b7a5ccbd"
    ): Response<MovieSearchResponse>


    // --- DISCOVER / FILTERING ENDPOINT ---
    @GET("3/discover/movie")
    suspend fun discoverMoviesByGenre(
        @Query("with_genres") genreId: Int,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("api_key") apiKey: String = "be2cec374f58a5b369bd22a0b7a5ccbd"
    ): Response<MovieSearchResponse>
}