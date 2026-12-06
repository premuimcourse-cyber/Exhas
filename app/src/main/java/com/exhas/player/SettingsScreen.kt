package com.exhas.player

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun Group(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(CardColor).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title.uppercase(), color = Fuchsia, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        content()
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Lilac, fontSize = 14.sp)
        Spacer(Modifier.padding(6.dp))
        Text(
            value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false)
        )
    }
}

@Composable
private fun ActionRow(text: String, onClick: () -> Unit) {
    Text(
        text, color = Color.White, fontSize = 15.sp,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 8.dp)
    )
}

@Composable
fun SettingsScreen(vm: AppViewModel) {
    val acc = vm.account ?: return
    val info = vm.info
    val ctx = LocalContext.current
    var confirmLogout by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        TopBar("Settings", vm::back)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Group("Account") {
                InfoRow("Status", info?.status ?: "-")
                InfoRow("Expires", info?.expDate ?: "-")
                InfoRow("Connections", "${info?.activeCons ?: "-"} / ${info?.maxCons ?: "-"}")
                InfoRow("Created", info?.created ?: "-")
                InfoRow("Username", acc.user)
                InfoRow("Server", acc.server.substringAfter("://"))
            }

            Group("Playback") {
                Text("Live stream format", color = Color.White, fontSize = 14.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { Pill("HLS (m3u8)", vm.liveFormat == "m3u8") { vm.setLiveFormat("m3u8") } }
                    item { Pill("MPEG-TS", vm.liveFormat == "ts") { vm.setLiveFormat("ts") } }
                }
                Text("Buffer", color = Color.White, fontSize = 14.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { Pill("Fast start", vm.buffer == 0) { vm.setBuffer(0) } }
                    item { Pill("Balanced", vm.buffer == 1) { vm.setBuffer(1) } }
                    item { Pill("Stable", vm.buffer == 2) { vm.setBuffer(2) } }
                }
                Text("Buffer changes apply the next time you open a stream.", color = Lilac.copy(alpha = 0.7f), fontSize = 12.sp)
            }

            Group("Content") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Hide adult categories", color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Switch(
                        checked = vm.hideAdult,
                        onCheckedChange = { vm.setHideAdult(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Violet)
                    )
                }
                ActionRow("Refresh account & content") {
                    vm.resetData(); vm.refreshInfo()
                    Toast.makeText(ctx, "Content will reload", Toast.LENGTH_SHORT).show()
                }
                ActionRow("Clear all favorites") {
                    vm.clearFavs()
                    Toast.makeText(ctx, "Favorites cleared", Toast.LENGTH_SHORT).show()
                }
            }

            Group("About") {
                InfoRow("App", "Exhas 1.0")
                InfoRow("Login type", "Xtream Codes")
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF7F1D4B).copy(alpha = 0.55f))
                    .clickable { confirmLogout = true }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color.White)
                Spacer(Modifier.padding(6.dp))
                Text("Log out", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Log out?") },
            text = { Text("You will need to enter your Xtream Codes details again.") },
            confirmButton = { TextButton(onClick = { confirmLogout = false; vm.logout() }) { Text("Log out", color = Fuchsia) } },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Cancel") } }
        )
    }
}
