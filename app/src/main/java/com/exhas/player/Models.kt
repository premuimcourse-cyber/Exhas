package com.exhas.player

data class Account(val server: String, val user: String, val pass: String)

data class AccountInfo(
    val status: String,
    val expDate: String,
    val maxCons: String,
    val activeCons: String,
    val created: String,
    val trial: Boolean
)

data class Category(val id: String, val name: String)

data class Channel(
    val id: Int,
    val name: String,
    val icon: String,
    val categoryId: String,
    val archive: Boolean,
    val archiveDays: Int
)

data class Movie(
    val id: Int,
    val name: String,
    val icon: String,
    val categoryId: String,
    val ext: String,
    val rating: String
)

data class Show(
    val id: Int,
    val name: String,
    val cover: String,
    val categoryId: String,
    val rating: String,
    val plot: String
)

data class Episode(
    val id: String,
    val title: String,
    val season: Int,
    val num: Int,
    val ext: String,
    val plot: String,
    val image: String,
    val duration: String
)

data class MovieInfo(
    val plot: String,
    val genre: String,
    val year: String,
    val duration: String,
    val cast: String
)

data class EpgItem(
    val title: String,
    val description: String,
    val start: String,
    val startTs: Long,
    val endTs: Long
)

data class PlayRequest(
    val title: String,
    val url: String,
    val live: Boolean,
    val list: List<Channel> = emptyList(),
    val index: Int = 0
)

sealed interface Screen {
    data object Home : Screen
    data object Live : Screen
    data object Movies : Screen
    data object Series : Screen
    data object Catchup : Screen
    data object Favorites : Screen
    data object Settings : Screen
    data class MovieDetail(val movie: Movie) : Screen
    data class SeriesDetail(val show: Show) : Screen
    data class CatchupChannel(val channel: Channel) : Screen
}
