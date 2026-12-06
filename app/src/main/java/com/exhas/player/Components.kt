package com.exhas.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun Logo(size: TextUnit = 34.sp) {
    Text(
        "EXHAS",
        style = TextStyle(
            brush = Brush.linearGradient(listOf(Color(0xFFA78BFA), Color(0xFFE879F9), Color(0xFFC026D3))),
            fontSize = size,
            fontWeight = FontWeight.Black,
            letterSpacing = 4.sp
        )
    )
}

@Composable
fun TopBar(title: String, onBack: () -> Unit, trailing: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
        }
        Text(
            title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        trailing()
    }
}

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    enabled: Boolean = true
) {
    val bg = if (enabled) AccentBrush else Brush.horizontalGradient(listOf(Color(0xFF4B3A6B), Color(0xFF4B3A6B)))
    Box(
        modifier
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable(enabled = enabled && !loading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
        } else {
            Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun SearchBar(value: String, onChange: (String) -> Unit, hint: String) {
    TextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        placeholder = { Text(hint, color = Lilac.copy(alpha = 0.6f)) },
        leadingIcon = { Icon(Icons.Filled.Search, null, tint = Lilac) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onChange("") }) { Icon(Icons.Filled.Close, null, tint = Lilac) }
            }
        },
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CardColor,
            unfocusedContainerColor = CardColor,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Fuchsia,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
    )
}

@Composable
fun Pill(text: String, selected: Boolean, onClick: () -> Unit) {
    val bg = if (selected) AccentBrush else Brush.linearGradient(listOf(CardColor, CardColor))
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text, color = if (selected) Color.White else Lilac,
            fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1
        )
    }
}

@Composable
fun CategoryChips(cats: List<Category>, selected: String, onSelect: (String) -> Unit) {
    val all = listOf(Category("all", "All"), Category("fav", "★ Favorites")) + cats
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(all) { c -> Pill(c.name, c.id == selected) { onSelect(c.id) } }
    }
}

@Composable
fun EmptyHint(text: String = "Nothing here yet") {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text, color = Lilac, textAlign = TextAlign.Center)
    }
}

@Composable
fun <T> LoadState(sec: Section<T>, onRetry: () -> Unit, content: @Composable () -> Unit) {
    val err = sec.error
    when {
        sec.loading && sec.items.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Fuchsia)
        }
        err != null && sec.items.isEmpty() -> Column(
            Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(err, color = Lilac, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            GradientButton("Retry", onRetry, Modifier.width(160.dp))
        }
        else -> content()
    }
}

@Composable
fun ChannelRow(c: Channel, fav: Boolean, subtitle: String?, onToggleFav: () -> Unit, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardColor)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(54.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = c.icon.ifBlank { null },
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(6.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                c.name, color = Color.White, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) Text(subtitle, color = Lilac, fontSize = 12.sp, maxLines = 1)
        }
        if (c.archive) Icon(Icons.Filled.History, null, tint = Lilac, modifier = Modifier.size(18.dp))
        IconButton(onClick = onToggleFav) {
            Icon(
                if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, "Favorite",
                tint = if (fav) Fuchsia else Lilac
            )
        }
    }
}

@Composable
fun ChannelList(
    vm: AppViewModel,
    list: List<Channel>,
    subtitle: (Channel) -> String? = { null },
    onPick: (Channel) -> Unit
) {
    if (list.isEmpty()) {
        EmptyHint()
        return
    }
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
        items(list) { c ->
            val key = "live:${c.id}"
            ChannelRow(c, vm.favs.contains(key), subtitle(c), { vm.toggleFav(key) }) { onPick(c) }
        }
    }
}

@Composable
fun PosterCard(title: String, image: String, rating: String, fav: Boolean, onClick: () -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick)) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF3B1D6E), Color(0xFF1E1038))))
        ) {
            AsyncImage(
                model = image.ifBlank { null },
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (rating.isNotBlank() && rating != "0") {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) { Text("★ $rating", color = Color(0xFFFFD166), fontSize = 11.sp) }
            }
            if (fav) {
                Icon(
                    Icons.Filled.Favorite, null, tint = Fuchsia,
                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp).size(18.dp)
                )
            }
        }
        Text(
            title, color = Color.White, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp, start = 2.dp, end = 2.dp)
        )
    }
}

@Composable
fun <T> PosterGrid(
    list: List<T>,
    favs: Set<String>,
    prefix: String,
    id: (T) -> Int,
    name: (T) -> String,
    image: (T) -> String,
    rating: (T) -> String,
    onOpen: (T) -> Unit
) {
    if (list.isEmpty()) {
        EmptyHint("Nothing found")
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(104.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(list) { t ->
            PosterCard(name(t), image(t), rating(t), favs.contains("$prefix${id(t)}")) { onOpen(t) }
        }
    }
}
