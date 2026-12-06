package com.exhas.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ChannelBrowser(
    vm: AppViewModel,
    title: String,
    filter: (Channel) -> Boolean,
    subtitle: (Channel) -> String?,
    onPick: (Channel, List<Channel>) -> Unit
) {
    LaunchedEffect(Unit) { vm.loadLive() }
    val sec = vm.live
    var cat by rememberSaveable { mutableStateOf("all") }
    var q by rememberSaveable { mutableStateOf("") }
    val favs = vm.favs
    val list = remember(sec.items, cat, q, favs) {
        sec.items.filter { c ->
            filter(c) &&
                (cat == "all" || (cat == "fav" && favs.contains("live:${c.id}")) || c.categoryId == cat) &&
                (q.isBlank() || c.name.contains(q, ignoreCase = true))
        }
    }
    Column(Modifier.fillMaxSize()) {
        TopBar(title, vm::back) {
            IconButton(onClick = { vm.loadLive(true) }) { Icon(Icons.Filled.Refresh, "Refresh", tint = Color.White) }
        }
        SearchBar(q, { q = it }, "Search channels")
        Spacer(Modifier.height(10.dp))
        CategoryChips(sec.cats, cat) { cat = it }
        Spacer(Modifier.height(6.dp))
        LoadState(sec, { vm.loadLive(true) }) {
            ChannelList(vm, list, subtitle) { c -> onPick(c, list) }
        }
    }
}

@Composable
fun LiveScreen(vm: AppViewModel) =
    ChannelBrowser(vm, "Live TV", { true }, { null }) { c, list -> vm.playChannel(list, c) }

@Composable
fun CatchupScreen(vm: AppViewModel) =
    ChannelBrowser(
        vm, "Catch-up", { it.archive },
        { if (it.archiveDays > 0) "Replay the last ${it.archiveDays} days" else "Replay available" }
    ) { c, _ -> vm.open(Screen.CatchupChannel(c)) }

@Composable
fun <T> PosterBrowser(
    title: String,
    vm: AppViewModel,
    sec: Section<T>,
    prefix: String,
    id: (T) -> Int,
    cat: (T) -> String,
    name: (T) -> String,
    image: (T) -> String,
    rating: (T) -> String,
    onOpen: (T) -> Unit,
    onRetry: () -> Unit
) {
    var selected by rememberSaveable { mutableStateOf("all") }
    var q by rememberSaveable { mutableStateOf("") }
    val favs = vm.favs
    val list = remember(sec.items, selected, q, favs) {
        sec.items.filter { t ->
            (selected == "all" || (selected == "fav" && favs.contains("$prefix${id(t)}")) || cat(t) == selected) &&
                (q.isBlank() || name(t).contains(q, ignoreCase = true))
        }
    }
    Column(Modifier.fillMaxSize()) {
        TopBar(title, vm::back) {
            IconButton(onClick = onRetry) { Icon(Icons.Filled.Refresh, "Refresh", tint = Color.White) }
        }
        SearchBar(q, { q = it }, "Search $title")
        Spacer(Modifier.height(10.dp))
        CategoryChips(sec.cats, selected) { selected = it }
        LoadState(sec, onRetry) {
            PosterGrid(list, favs, prefix, id, name, image, rating, onOpen)
        }
    }
}

@Composable
fun MoviesScreen(vm: AppViewModel) {
    LaunchedEffect(Unit) { vm.loadMovies() }
    PosterBrowser(
        "Movies", vm, vm.movies, "movie:",
        { it.id }, { it.categoryId }, { it.name }, { it.icon }, { it.rating },
        { vm.open(Screen.MovieDetail(it)) }
    ) { vm.loadMovies(true) }
}

@Composable
fun SeriesScreen(vm: AppViewModel) {
    LaunchedEffect(Unit) { vm.loadSeries() }
    PosterBrowser(
        "Series", vm, vm.series, "series:",
        { it.id }, { it.categoryId }, { it.name }, { it.cover }, { it.rating },
        { vm.open(Screen.SeriesDetail(it)) }
    ) { vm.loadSeries(true) }
}

@Composable
fun FavoritesScreen(vm: AppViewModel) {
    LaunchedEffect(Unit) {
        vm.loadLive(); vm.loadMovies(); vm.loadSeries()
    }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val favs = vm.favs
    Column(Modifier.fillMaxSize()) {
        TopBar("Favorites", vm::back)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { Pill("Channels", tab == 0) { tab = 0 } }
            item { Pill("Movies", tab == 1) { tab = 1 } }
            item { Pill("Series", tab == 2) { tab = 2 } }
        }
        Spacer(Modifier.height(8.dp))
        when (tab) {
            0 -> {
                val l = vm.live.items.filter { "live:${it.id}" in favs }
                ChannelList(vm, l) { c -> vm.playChannel(l, c) }
            }
            1 -> PosterGrid(
                vm.movies.items.filter { "movie:${it.id}" in favs }, favs, "movie:",
                { it.id }, { it.name }, { it.icon }, { it.rating }, { vm.open(Screen.MovieDetail(it)) }
            )
            else -> PosterGrid(
                vm.series.items.filter { "series:${it.id}" in favs }, favs, "series:",
                { it.id }, { it.name }, { it.cover }, { it.rating }, { vm.open(Screen.SeriesDetail(it)) }
            )
        }
    }
}
