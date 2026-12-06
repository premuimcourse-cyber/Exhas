package com.exhas.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun Tile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    c1: Color,
    c2: Color,
    modifier: Modifier,
    height: Dp = 124.dp,
    onClick: () -> Unit
) {
    Box(
        modifier
            .height(height)
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(c1, c2)))
            .clickable(onClick = onClick)
    ) {
        Icon(
            icon, null, tint = Color.White.copy(alpha = 0.2f),
            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).size(height * 0.72f)
        )
        Column(Modifier.align(Alignment.TopStart).padding(18.dp)) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
        }
    }
}

@Composable
fun HomeScreen(vm: AppViewModel) {
    val acc = vm.account ?: return
    val info = vm.info
    val active = info == null || info.status.equals("Active", true)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Logo(30.sp)
                Text("Welcome back, ${acc.user}", color = Lilac, fontSize = 13.sp)
            }
            IconButton(onClick = { vm.open(Screen.Settings) }) {
                Icon(Icons.Filled.Settings, "Settings", tint = Color.White)
            }
        }

        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(CardColor).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(10.dp).clip(CircleShape)
                    .background(if (active) Color(0xFF34D399) else Color(0xFFF87171))
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(info?.status ?: "Connected", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Expires: ${info?.expDate ?: "-"}", color = Lilac, fontSize = 12.sp)
            }
            if (info != null) {
                Text("${info.activeCons}/${info.maxCons} connections", color = Lilac, fontSize = 12.sp)
            }
        }

        Tile(
            "Live TV", "All your channels, by category", Icons.Filled.LiveTv,
            Violet, Fuchsia, Modifier.fillMaxWidth(), 150.dp
        ) { vm.open(Screen.Live) }

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Tile("Movies", "VOD library", Icons.Filled.Movie, Indigo, Violet, Modifier.weight(1f)) {
                vm.open(Screen.Movies)
            }
            Tile("Series", "Shows & seasons", Icons.Filled.Tv, Color(0xFFA21CAF), Color(0xFFEC4899), Modifier.weight(1f)) {
                vm.open(Screen.Series)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Tile("Catch-up", "Replay past programs", Icons.Filled.History, Color(0xFF5B21B6), Color(0xFF4338CA), Modifier.weight(1f)) {
                vm.open(Screen.Catchup)
            }
            Tile("Favorites", "Your saved picks", Icons.Filled.Favorite, Color(0xFFBE185D), Color(0xFF9333EA), Modifier.weight(1f)) {
                vm.open(Screen.Favorites)
            }
        }
        Tile(
            "Settings", "Account, playback & more", Icons.Filled.Settings,
            Color(0xFF3B0764), Color(0xFF6D28D9), Modifier.fillMaxWidth(), 96.dp
        ) { vm.open(Screen.Settings) }
    }
}
