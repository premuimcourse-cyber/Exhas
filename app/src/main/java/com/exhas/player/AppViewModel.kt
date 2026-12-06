package com.exhas.player

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class Section<T> {
    var cats by mutableStateOf<List<Category>>(emptyList())
    var items by mutableStateOf<List<T>>(emptyList())
    var loading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var loaded = false

    fun reset() {
        cats = emptyList(); items = emptyList(); error = null; loaded = false
    }
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    val store = Store(app)

    var account by mutableStateOf(store.account())
    var info by mutableStateOf<AccountInfo?>(null)
    var loginLoading by mutableStateOf(false)
    var loginError by mutableStateOf<String?>(null)

    var favs by mutableStateOf(store.favs)
    var liveFormat by mutableStateOf(store.liveFormat)
    var buffer by mutableStateOf(store.buffer)
    var hideAdult by mutableStateOf(store.hideAdult)

    val stack = mutableStateListOf<Screen>(Screen.Home)
    val screen: Screen get() = stack.last()
    var playing by mutableStateOf<PlayRequest?>(null)

    val live = Section<Channel>()
    val movies = Section<Movie>()
    val series = Section<Show>()

    init {
        if (account != null) refreshInfo()
    }

    // ---------- navigation ----------
    fun open(s: Screen) { stack.add(s) }
    fun back() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    private fun home() { stack.clear(); stack.add(Screen.Home) }

    // ---------- auth ----------
    fun friendly(e: Throwable): String = when (e) {
        is UnknownHostException -> "Can't reach the server. Check the address and your internet connection."
        is SocketTimeoutException -> "The server took too long to respond."
        is ConnectException -> "Connection refused. Check the server address and port."
        else -> e.message ?: "Something went wrong."
    }

    fun login(serverIn: String, userIn: String, passIn: String) {
        var server = serverIn.trim()
        var user = userIn.trim()
        var pass = passIn.trim()
        // allow pasting a full get.php?username=..&password=.. link
        if (server.contains("username=")) {
            runCatching {
                val u = Uri.parse(if (server.startsWith("http")) server else "http://$server")
                user = u.getQueryParameter("username") ?: user
                pass = u.getQueryParameter("password") ?: pass
                server = "${u.scheme}://${u.authority}"
            }
        }
        if (server.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            loginError = "Enter the server URL, username and password."
            return
        }
        val acc = Account(XtreamApi.normalize(server), user, pass)
        viewModelScope.launch {
            loginLoading = true
            loginError = null
            try {
                info = XtreamApi.login(acc)
                store.saveAccount(acc)
                resetData()
                account = acc
                home()
            } catch (e: Exception) {
                loginError = friendly(e)
            }
            loginLoading = false
        }
    }

    fun logout() {
        store.clearAccount()
        playing = null
        account = null
        info = null
        resetData()
        home()
    }

    fun refreshInfo() {
        val a = account ?: return
        viewModelScope.launch {
            try { info = XtreamApi.login(a) } catch (e: Exception) { /* offline: keep going */ }
        }
    }

    fun resetData() {
        live.reset(); movies.reset(); series.reset()
    }

    // ---------- content ----------
    private fun isAdult(n: String) = Regex("adult|xxx|porn|18\\+", RegexOption.IGNORE_CASE).containsMatchIn(n)

    private fun <T> load(
        sec: Section<T>,
        force: Boolean,
        catOf: (T) -> String,
        fetchCats: suspend (Account) -> List<Category>,
        fetchItems: suspend (Account) -> List<T>
    ) {
        val a = account ?: return
        if ((sec.loaded || sec.loading) && !force) return
        viewModelScope.launch {
            sec.loading = true
            sec.error = null
            try {
                var cats = fetchCats(a)
                var items = fetchItems(a)
                if (hideAdult) {
                    val bad = cats.filter { isAdult(it.name) }.map { it.id }.toSet()
                    cats = cats.filter { it.id !in bad }
                    items = items.filter { catOf(it) !in bad }
                }
                sec.cats = cats
                sec.items = items
                sec.loaded = true
            } catch (e: Exception) {
                sec.error = friendly(e)
            }
            sec.loading = false
        }
    }

    fun loadLive(force: Boolean = false) =
        load(live, force, { it.categoryId }, { XtreamApi.liveCategories(it) }, { XtreamApi.liveStreams(it) })

    fun loadMovies(force: Boolean = false) =
        load(movies, force, { it.categoryId }, { XtreamApi.vodCategories(it) }, { XtreamApi.vodStreams(it) })

    fun loadSeries(force: Boolean = false) =
        load(series, force, { it.categoryId }, { XtreamApi.seriesCategories(it) }, { XtreamApi.seriesList(it) })

    // ---------- favorites & settings ----------
    fun toggleFav(key: String) {
        favs = if (key in favs) favs - key else favs + key
        store.favs = favs
    }

    fun clearFavs() { favs = emptySet(); store.favs = favs }
    fun setLiveFormat(f: String) { liveFormat = f; store.liveFormat = f }
    fun setBuffer(b: Int) { buffer = b; store.buffer = b }
    fun setHideAdult(v: Boolean) { hideAdult = v; store.hideAdult = v; resetData() }

    // ---------- stream URLs ----------
    private fun base(kind: String): String {
        val a = account!!
        return "${a.server}/$kind/${Uri.encode(a.user)}/${Uri.encode(a.pass)}"
    }

    fun liveUrl(c: Channel) = base("live") + "/${c.id}.$liveFormat"
    fun movieUrl(m: Movie) = base("movie") + "/${m.id}.${m.ext.ifBlank { "mp4" }}"
    fun episodeUrl(e: Episode) = base("series") + "/${e.id}.${e.ext}"

    fun catchupUrl(c: Channel, p: EpgItem): String {
        val a = account!!
        val mins = ((p.endTs - p.startTs) / 60).coerceAtLeast(1)
        val s = p.start
        val stamp = if (s.length >= 16) "${s.substring(0, 10)}:${s.substring(11, 16).replace(':', '-')}" else s
        return "${a.server}/timeshift/${Uri.encode(a.user)}/${Uri.encode(a.pass)}/$mins/$stamp/${c.id}.ts"
    }

    fun playChannel(list: List<Channel>, c: Channel) {
        playing = PlayRequest(c.name, "", true, list, list.indexOf(c).coerceAtLeast(0))
    }

    fun playUrl(title: String, url: String) {
        playing = PlayRequest(title, url, false)
    }
}
