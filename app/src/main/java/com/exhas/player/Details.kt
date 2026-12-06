package com.exhas.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
private fun FavButton(fav: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(54.dp).clip(RoundedCornerShape(16.dp)).background(CardColor).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, "Favorite",
            tint = if (fav) Fuchsia else Lilac
        )
    }
}

@Composable
private fun PosterBox(url: String, title: String, modifier: Modifier) {
    Box(
        modifier
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF3B1D6E), Color(0xFF1E1038))))
    ) {
        AsyncImage(
            model = url.ifBlank { null }, contentDescription = title,
            contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun MovieDetailScreen(vm: AppViewModel, m: Movie) {
    var info by remember { mutableStateOf<MovieInfo?>(null) }
    LaunchedEffect(m.id) {
        val a = vm.account ?: return@LaunchedEffect
        runCatching { info = XtreamApi.vodInfo(a, m.id) }
    }
    val key = "movie:${m.id}"
    Column(Modifier.fillMaxSize()) {
        TopBar("Movie", vm::back)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row {
                PosterBox(m.icon, m.name, Modifier.width(130.dp))
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(m.name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    val meta = listOfNotNull(
                        m.rating.takeIf { it.isNotBlank() && it != "0" }?.let { "★ $it" },
                        info?.year?.takeIf { it.isNotBlank() },
                        info?.duration?.takeIf { it.isNotBlank() }
                    ).joinToString("  •  ")
                    if (meta.isNotEmpty()) Text(meta, color = Lilac, fontSize = 13.sp)
                    val genre = info?.genre.orEmpty()
                    if (genre.isNotBlank()) {
                        Text(genre, color = Lilac.copy(alpha = 0.8f), fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                GradientButton("▶  Play", { vm.playUrl(m.name, vm.movieUrl(m)) }, Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                FavButton(vm.favs.contains(key)) { vm.toggleFav(key) }
            }
            val plot = info?.plot.orEmpty()
            if (plot.isNotBlank()) Text(plot, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp, lineHeight = 21.sp)
            val cast = info?.cast.orEmpty()
            if (cast.isNotBlank()) Text("Cast: $cast", color = Lilac, fontSize = 13.sp)
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun SeriesDetailScreen(vm: AppViewModel, show: Show) {
    var seasons by remember { mutableStateOf<Map<Int, List<Episode>>?>(null) }
    var err by remember { mutableStateOf<String?>(null) }
    var season by remember { mutableIntStateOf(-1) }

    LaunchedEffect(show.id) {
        val a = vm.account ?: return@LaunchedEffect
        try {
            val m = XtreamApi.seriesInfo(a, show.id)
            seasons = m
            season = m.keys.firstOrNull() ?: -1
        } catch (e: Exception) {
            err = vm.friendly(e)
        }
    }
    val key = "series:${show.id}"
    val eps = seasons?.get(season).orEmpty()

    Column(Modifier.fillMaxSize()) {
        TopBar("Series", vm::back)
        LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Row {
                    PosterBox(show.cover, show.name, Modifier.width(120.dp))
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(show.name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        if (show.rating.isNotBlank() && show.rating != "0") {
                            Text("★ ${show.rating}", color = Color(0xFFFFD166), fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        FavButton(vm.favs.contains(key)) { vm.toggleFav(key) }
                    }
                }
            }
            if (show.plot.isNotBlank()) {
                item { Text(show.plot, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp, lineHeight = 21.sp) }
            }
            item {
                val m = seasons
                when {
                    err != null -> Text(err.orEmpty(), color = Color(0xFFFCA5A5))
                    m == null -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Fuchsia)
                    }
                    m.isEmpty() -> Text("No episodes found.", color = Lilac)
                    else -> LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(m.keys.toList()) { s -> Pill("Season $s", s == season) { season = s } }
                    }
                }
            }
            items(eps) { e ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardColor)
                        .clickable { vm.playUrl("${show.name}  S${e.season}E${e.num}", vm.episodeUrl(e)) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(Violet, Fuchsia))),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.PlayArrow, null, tint = Color.White) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${e.num}. ${e.title}", color = Color.White, fontWeight = FontWeight.SemiBold,
                            maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                        if (e.duration.isNotBlank()) Text(e.duration, color = Lilac, fontSize = 12.sp)
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun CatchupChannelScreen(vm: AppViewModel, c: Channel) {
    var rows by remember { mutableStateOf<List<Any>?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(c.id) {
        val a = vm.account ?: return@LaunchedEffect
        try {
            val now = System.currentTimeMillis() / 1000
            val days = if (c.archiveDays > 0) c.archiveDays else 7
            val minTs = now - days * 86400L
            val past = XtreamApi.fullEpg(a, c.id)
                .filter { it.endTs in 1L until now && it.startTs >= minTs }
                .sortedByDescending { it.startTs }
            val out = mutableListOf<Any>()
            var day = ""
            for (p in past) {
                val d = p.start.take(10)
                if (d != day) { day = d; out.add(d) }
                out.add(p)
            }
            rows = out
        } catch (e: Exception) {
            err = vm.friendly(e)
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(c.name, vm::back)
        val list = rows
        when {
            err != null -> EmptyHint(err.orEmpty())
            list == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Fuchsia)
            }
            list.isEmpty() -> EmptyHint("No replay available for this channel right now.")
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list) { r ->
                    if (r is String) {
                        Text(r, color = Fuchsia, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                    } else if (r is EpgItem) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CardColor)
                                .clickable { vm.playUrl("${c.name} • ${r.title}", vm.catchupUrl(c, r)) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (r.start.length >= 16) r.start.substring(11, 16) else "",
                                color = Lilac, fontWeight = FontWeight.Bold, modifier = Modifier.width(56.dp)
                            )
                            Text(
                                r.title, color = Color.White, modifier = Modifier.weight(1f),
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                            Icon(Icons.Filled.PlayArrow, null, tint = Lilac)
                        }
                    }
                }
            }
        }
    }
}
