package com.exhas.player

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.view.View
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun Context.findActivity(): Activity? {
    var c: Context = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

private fun fmtTime(ts: Long, raw: String = ""): String = when {
    ts > 0 -> SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts * 1000))
    raw.length >= 16 -> raw.substring(11, 16)
    else -> ""
}

@Composable
private fun LivePill(text: String) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(AccentBrush)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) { Text(text, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun NowCard(p: EpgItem, nowSec: Long) {
    val total = (p.endTs - p.startTs).coerceAtLeast(1L)
    val prog = ((nowSec - p.startTs).toFloat() / total).coerceIn(0f, 1f)
    val minsLeft = ((p.endTs - nowSec) / 60).coerceAtLeast(0L)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Color(0x557C3AED), Color(0x55C026D3))))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LivePill("ON NOW")
            Spacer(Modifier.weight(1f))
            Text("${fmtTime(p.startTs, p.start)} – ${fmtTime(p.endTs)}", color = Lilac, fontSize = 12.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text(p.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = prog,
            color = Fuchsia,
            trackColor = Color.White.copy(alpha = 0.18f),
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50))
        )
        Text("$minsLeft min left", color = Lilac, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
        if (p.description.isNotBlank()) {
            Text(
                p.description, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, lineHeight = 19.sp,
                maxLines = 5, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

@Composable
private fun UpNextRow(p: EpgItem) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardColor)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            fmtTime(p.startTs, p.start), color = Fuchsia, fontWeight = FontWeight.Bold,
            fontSize = 14.sp, modifier = Modifier.width(58.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(p.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (p.description.isNotBlank()) {
                Text(
                    p.description, color = Lilac, fontSize = 12.sp, maxLines = 2,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        Text(fmtTime(p.endTs), color = Lilac.copy(alpha = 0.7f), fontSize = 12.sp)
    }
}

/** The area shown under the video when a live channel plays: channel header + EPG. */
@Composable
private fun EpgPanel(channel: Channel, epg: List<EpgItem>?, nowSec: Long, fav: Boolean, onFav: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = channel.icon.ifBlank { null }, contentDescription = null,
                    contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(5.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    channel.name, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                LivePill("LIVE")
            }
            IconButton(onClick = onFav) {
                Icon(
                    if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, "Favorite",
                    tint = if (fav) Fuchsia else Lilac
                )
            }
        }

        if (epg == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Fuchsia, modifier = Modifier.size(32.dp))
            }
        } else {
            val upcoming = epg.filter { it.endTs > nowSec }.sortedBy { it.startTs }
            if (upcoming.isEmpty()) {
                EmptyHint("No program guide available for this channel.")
            } else {
                val cur = upcoming.firstOrNull { nowSec >= it.startTs }
                val next = if (cur != null) upcoming.filter { it.startTs > cur.startTs } else upcoming
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (cur != null) item { NowCard(cur, nowSec) }
                    if (next.isNotEmpty()) {
                        item {
                            Text(
                                "UP NEXT", color = Fuchsia, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp, modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                            )
                        }
                        items(next) { UpNextRow(it) }
                    }
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(vm: AppViewModel, req: PlayRequest, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val activity = remember { ctx.findActivity() }
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    // Live channels play in a split layout (video on top, EPG below) in portrait; everything else is full screen.
    val full = !req.live || landscape

    var idx by remember { mutableIntStateOf(req.index) }
    val channel = if (req.live) req.list.getOrNull(idx) else null
    val url = if (channel != null) vm.liveUrl(channel) else req.url
    val title = channel?.name ?: req.title

    var error by remember { mutableStateOf<String?>(null) }
    var retry by remember { mutableIntStateOf(0) }
    var barVisible by remember { mutableStateOf(true) }
    var epg by remember { mutableStateOf<List<EpgItem>?>(null) }
    var nowSec by remember { mutableLongStateOf(System.currentTimeMillis() / 1000) }
    val current = epg?.firstOrNull { nowSec >= it.startTs && nowSec < it.endTs }

    val exo = remember {
        val http = DefaultHttpDataSource.Factory()
            .setUserAgent("Exhas/1.0 (Android)")
            .setAllowCrossProtocolRedirects(true)
        val lb = DefaultLoadControl.Builder()
        when (vm.buffer) {
            0 -> lb.setBufferDurationsMs(1500, 15000, 1000, 1500)
            2 -> lb.setBufferDurationsMs(10000, 60000, 2500, 5000)
            else -> lb.setBufferDurationsMs(5000, 30000, 1500, 3000)
        }
        ExoPlayer.Builder(ctx)
            .setMediaSourceFactory(DefaultMediaSourceFactory(http))
            .setLoadControl(lb.build())
            .build()
    }

    // player + window lifetime
    DisposableEffect(Unit) {
        val listener = object : Player.Listener {
            override fun onPlayerError(e: PlaybackException) {
                error = e.errorCodeName
            }
        }
        exo.addListener(listener)

        val lifecycle = (activity as? LifecycleOwner)?.lifecycle
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) exo.pause() }
        lifecycle?.addObserver(observer)

        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        if (!req.live) activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        onDispose {
            exo.removeListener(listener)
            lifecycle?.removeObserver(observer)
            exo.release()
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            controller?.show(WindowInsetsCompat.Type.systemBars())
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // hide system bars only when full screen
    DisposableEffect(full) {
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (full) controller?.hide(WindowInsetsCompat.Type.systemBars())
        else controller?.show(WindowInsetsCompat.Type.systemBars())
        onDispose { }
    }

    LaunchedEffect(url, retry) {
        error = null
        exo.setMediaItem(MediaItem.fromUri(url))
        exo.prepare()
        exo.playWhenReady = true
    }

    // EPG for the playing channel (refreshed every 5 minutes)
    LaunchedEffect(channel?.id) {
        epg = null
        val a = vm.account
        if (channel == null || a == null) return@LaunchedEffect
        while (true) {
            epg = runCatching { XtreamApi.shortEpg(a, channel.id, 8) }.getOrDefault(epg ?: emptyList())
            delay(300_000)
        }
    }

    // clock tick so the progress bar and "on now" stay correct
    LaunchedEffect(Unit) {
        while (true) {
            nowSec = System.currentTimeMillis() / 1000
            delay(15_000)
        }
    }

    BackHandler {
        if (req.live && landscape) {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            onClose()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(if (full) Brush.verticalGradient(listOf(Color.Black, Color.Black)) else BgBrush)
    ) {
        Box(
            if (full) Modifier.fillMaxSize()
            else Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black)
        ) {
            AndroidView(
                factory = { c ->
                    PlayerView(c).apply {
                        player = exo
                        useController = true
                        setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
                        setControllerVisibilityListener(
                            PlayerView.ControllerVisibilityListener { v -> barVisible = v == View.VISIBLE }
                        )
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            if (barVisible) {
                Row(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)))
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        val now = current?.title.orEmpty()
                        if (now.isNotBlank()) {
                            Text("Now: $now", color = Lilac, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (req.live && req.list.size > 1) {
                        IconButton(onClick = { idx = (idx - 1 + req.list.size) % req.list.size }) {
                            Icon(Icons.Filled.SkipPrevious, "Previous channel", tint = Color.White)
                        }
                        IconButton(onClick = { idx = (idx + 1) % req.list.size }) {
                            Icon(Icons.Filled.SkipNext, "Next channel", tint = Color.White)
                        }
                    }
                    if (req.live) {
                        IconButton(onClick = {
                            activity?.requestedOrientation =
                                if (landscape) ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                else ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        }) {
                            Icon(
                                if (full) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                "Toggle full screen", tint = Color.White
                            )
                        }
                    }
                }
            }

            val err = error
            if (err != null) {
                Column(
                    Modifier.align(Alignment.Center).background(Color.Black.copy(alpha = 0.78f)).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("This stream can't be played", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(err, color = Lilac, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 2.dp, bottom = 10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GradientButton("Retry", { retry++ }, Modifier.width(110.dp))
                        if (req.live) {
                            val other = if (vm.liveFormat == "m3u8") "ts" else "m3u8"
                            GradientButton(
                                if (other == "ts") "Try MPEG-TS" else "Try HLS",
                                { vm.setLiveFormat(other) }, Modifier.width(140.dp)
                            )
                        }
                    }
                }
            }
        }

        if (!full && channel != null) {
            val favKey = "live:${channel.id}"
            EpgPanel(channel, epg, nowSec, vm.favs.contains(favKey)) { vm.toggleFav(favKey) }
        }
    }
}
