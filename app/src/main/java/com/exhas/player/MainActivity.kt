package com.exhas.player

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ExhasTheme { ExhasApp() } }
    }
}

@Composable
fun ExhasApp(vm: AppViewModel = viewModel()) {
    Box(Modifier.fillMaxSize().background(BgBrush)) {
        if (vm.account == null) {
            LoginScreen(vm)
        } else {
            BackHandler(enabled = vm.stack.size > 1 && vm.playing == null) { vm.back() }
            when (val s = vm.screen) {
                Screen.Home -> HomeScreen(vm)
                Screen.Live -> LiveScreen(vm)
                Screen.Movies -> MoviesScreen(vm)
                Screen.Series -> SeriesScreen(vm)
                Screen.Catchup -> CatchupScreen(vm)
                Screen.Favorites -> FavoritesScreen(vm)
                Screen.Settings -> SettingsScreen(vm)
                is Screen.MovieDetail -> MovieDetailScreen(vm, s.movie)
                is Screen.SeriesDetail -> SeriesDetailScreen(vm, s.show)
                is Screen.CatchupChannel -> CatchupChannelScreen(vm, s.channel)
            }
            vm.playing?.let { PlayerScreen(vm, it) { vm.playing = null } }
        }
    }
}
