package com.example.myapplication.data

import com.google.gson.annotations.SerializedName

data class MovieSearchResponse(
    @SerializedName("results") val results: List<MovieItem>? = null
)

data class MovieItem(
    @SerializedName("id") private val rawId: Any,
    @SerializedName("title") val primaryTitle: String? = null,
    @SerializedName("poster_path") private val posterPath: String? = null,
    @SerializedName("vote_average") val averageRating: Double? = null,
    @SerializedName("release_date") private val rawReleaseDate: String? = null
) {
    val id: String get() = rawId.toString()
    val title: String? get() = primaryTitle
    val poster: String? get() = posterUrl
    val posterUrl: String? get() = if (!posterPath.isNullOrEmpty()) "https://image.tmdb.org/t/p/w500$posterPath" else null
    val rating: Double? get() = averageRating
    val imdbRating: Double? get() = averageRating
    val releaseYear: Int? get() = rawReleaseDate?.take(4)?.toIntOrNull()
}

data class MovieDetail(
    @SerializedName("id") private val rawId: Any,
    @SerializedName("title") val primaryTitle: String? = null,
    @SerializedName("poster_path") private val posterPath: String? = null,
    @SerializedName("overview") val plot: String? = null,
    @SerializedName("vote_average") val averageRating: Double? = null,
    @SerializedName("release_date") val rawReleaseDate: String? = null,
    @SerializedName("runtime") val runtimeMinutes: Int? = null,
    @SerializedName("genres") val genresList: List<TmdbGenre>? = null,
    @SerializedName("credits") val credits: TmdbCredits? = null
) {
    val id: String get() = rawId.toString()
    val title: String? get() = primaryTitle
    val poster: String? get() = posterUrl
    val posterUrl: String? get() = if (!posterPath.isNullOrEmpty()) "https://image.tmdb.org/t/p/w500$posterPath" else null
    val description: String? get() = plot
    val rating: Double? get() = averageRating
    val imdbRating: Double? get() = averageRating
    val year: String? get() = rawReleaseDate?.take(4)
    val releaseYear: String? get() = year
    val duration: String? get() = runtimeMinutes?.let { "$it mins" }
    val runtime: String? get() = duration
    val genre: String? get() = genresList?.joinToString(", ") { it.name }
    val genres: List<String>? get() = genresList?.map { it.name }
    val cast: List<CastMember>? get() = credits?.cast
    val actors: String? get() = credits?.cast?.take(4)?.joinToString(", ") { it.displayName ?: "" }

    // UPDATED: Now filters the crew list from TMDB for job == "Director"
    val directors: List<CrewMember>? get() = credits?.crew?.filter { it.job == "Director" }
    val director: String? get() = directors?.mapNotNull { it.name }?.joinToString(", ")
}

data class TmdbGenre(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String
)

data class TmdbCredits(
    @SerializedName("cast") val cast: List<CastMember>? = null,
    @SerializedName("crew") val crew: List<CrewMember>? = null // Added crew list
)

data class CastMember(
    @SerializedName("name") val name: String? = null,
    @SerializedName("character") val character: String? = null,
    @SerializedName("profile_path") private val profilePath: String? = null
) {
    val displayName: String? get() = name
    val fullProfileUrl: String? get() = if (!profilePath.isNullOrEmpty()) "https://image.tmdb.org/t/p/w185$profilePath" else null
}

// Added CrewMember to capture TMDB crew roles like "Director"
data class CrewMember(
    @SerializedName("id") val id: Any? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("job") val job: String? = null,
    @SerializedName("department") val department: String? = null
)