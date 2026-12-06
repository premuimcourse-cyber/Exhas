package com.exhas.player

import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Minimal Xtream Codes (player_api.php) client. */
object XtreamApi {
    private const val UA = "Exhas/1.0 (Android)"

    fun normalize(raw: String): String {
        var s = raw.trim().trimEnd('/').removeSuffix("/c").trimEnd('/')
        if (!s.startsWith("http://", true) && !s.startsWith("https://", true)) s = "http://$s"
        return s
    }

    private fun url(a: Account, action: String? = null, extra: String = ""): String {
        val b = StringBuilder("${a.server}/player_api.php?username=${Uri.encode(a.user)}&password=${Uri.encode(a.pass)}")
        if (action != null) b.append("&action=").append(action)
        b.append(extra)
        return b.toString()
    }

    private fun get(u: String): String {
        val c = URL(u).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 15_000
            c.readTimeout = 90_000
            c.setRequestProperty("User-Agent", UA)
            val code = c.responseCode
            if (code !in 200..299) throw IOException("Server returned HTTP $code")
            return c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }

    private fun JSONObject.s(k: String): String {
        val v = opt(k)
        return if (v == null || v == JSONObject.NULL) "" else v.toString()
    }

    private fun JSONObject.i(k: String): Int = s(k).toDoubleOrNull()?.toInt() ?: 0

    private suspend fun <T : Any> list(
        a: Account,
        action: String,
        extra: String = "",
        map: (JSONObject) -> T
    ): List<T> = withContext(Dispatchers.IO) {
        val r = try {
            JSONArray(get(url(a, action, extra)).trim())
        } catch (e: JSONException) {
            JSONArray()
        }
        (0 until r.length()).mapNotNull { idx -> r.optJSONObject(idx)?.let(map) }
    }

    private fun fmtDate(sec: String, empty: String): String {
        val t = sec.toLongOrNull() ?: return empty
        return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(t * 1000))
    }

    suspend fun login(a: Account): AccountInfo = withContext(Dispatchers.IO) {
        val txt = get(url(a))
        val o = try {
            JSONObject(txt)
        } catch (e: JSONException) {
            throw IOException("This server did not answer like an Xtream Codes server. Check the address.")
        }
        val ui = o.optJSONObject("user_info") ?: throw IOException("Invalid Xtream Codes response.")
        if (ui.s("auth") != "1") throw IOException("Wrong username or password.")
        val status = ui.s("status")
        if (status.isNotEmpty() && !status.equals("Active", true)) throw IOException("Account status: $status")
        AccountInfo(
            status = status.ifEmpty { "Active" },
            expDate = fmtDate(ui.s("exp_date"), "Unlimited"),
            maxCons = ui.s("max_connections").ifEmpty { "-" },
            activeCons = ui.s("active_cons").ifEmpty { "0" },
            created = fmtDate(ui.s("created_at"), "-"),
            trial = ui.s("is_trial") == "1"
        )
    }

    suspend fun liveCategories(a: Account) =
        list(a, "get_live_categories") { Category(it.s("category_id"), it.s("category_name")) }

    suspend fun liveStreams(a: Account) = list(a, "get_live_streams") {
        Channel(
            id = it.i("stream_id"),
            name = it.s("name"),
            icon = it.s("stream_icon"),
            categoryId = it.s("category_id"),
            archive = it.i("tv_archive") == 1,
            archiveDays = it.i("tv_archive_duration")
        )
    }

    suspend fun vodCategories(a: Account) =
        list(a, "get_vod_categories") { Category(it.s("category_id"), it.s("category_name")) }

    suspend fun vodStreams(a: Account) = list(a, "get_vod_streams") {
        Movie(
            id = it.i("stream_id"),
            name = it.s("name"),
            icon = it.s("stream_icon"),
            categoryId = it.s("category_id"),
            ext = it.s("container_extension"),
            rating = it.s("rating")
        )
    }

    suspend fun seriesCategories(a: Account) =
        list(a, "get_series_categories") { Category(it.s("category_id"), it.s("category_name")) }

    suspend fun seriesList(a: Account) = list(a, "get_series") {
        Show(
            id = it.i("series_id"),
            name = it.s("name"),
            cover = it.s("cover"),
            categoryId = it.s("category_id"),
            rating = it.s("rating"),
            plot = it.s("plot")
        )
    }

    suspend fun vodInfo(a: Account, id: Int): MovieInfo = withContext(Dispatchers.IO) {
        val o = JSONObject(get(url(a, "get_vod_info", "&vod_id=$id")))
        val i = o.optJSONObject("info")
        MovieInfo(
            plot = i?.s("plot").orEmpty().ifEmpty { i?.s("description").orEmpty() },
            genre = i?.s("genre").orEmpty(),
            year = i?.s("releasedate").orEmpty().take(4),
            duration = i?.s("duration").orEmpty(),
            cast = i?.s("cast").orEmpty()
        )
    }

    suspend fun seriesInfo(a: Account, id: Int): Map<Int, List<Episode>> = withContext(Dispatchers.IO) {
        val o = JSONObject(get(url(a, "get_series_info", "&series_id=$id")))
        val out = sortedMapOf<Int, MutableList<Episode>>()

        fun add(e: JSONObject, seasonKey: Int?) {
            val info = e.optJSONObject("info")
            val season = e.i("season").takeIf { it > 0 } ?: seasonKey ?: 1
            out.getOrPut(season) { mutableListOf() }.add(
                Episode(
                    id = e.s("id"),
                    title = e.s("title"),
                    season = season,
                    num = e.i("episode_num"),
                    ext = e.s("container_extension").ifEmpty { "mp4" },
                    plot = info?.s("plot").orEmpty(),
                    image = info?.s("movie_image").orEmpty(),
                    duration = info?.s("duration").orEmpty()
                )
            )
        }

        val eps = o.opt("episodes")
        if (eps is JSONObject) {
            eps.keys().forEach { k ->
                val arr = eps.optJSONArray(k)
                if (arr != null) {
                    for (n in 0 until arr.length()) arr.optJSONObject(n)?.let { add(it, k.toIntOrNull()) }
                }
            }
        } else if (eps is JSONArray) {
            for (n in 0 until eps.length()) {
                val x = eps.opt(n)
                if (x is JSONArray) {
                    for (m in 0 until x.length()) x.optJSONObject(m)?.let { add(it, null) }
                } else if (x is JSONObject) {
                    add(x, null)
                }
            }
        }
        out.mapValues { (_, v) -> v.sortedBy { it.num } }
    }

    private fun b64(s: String): String = try {
        String(Base64.decode(s, Base64.DEFAULT), Charsets.UTF_8)
    } catch (e: IllegalArgumentException) {
        s
    }

    private suspend fun epg(a: Account, id: Int, action: String, extra: String = ""): List<EpgItem> =
        withContext(Dispatchers.IO) {
            val o = JSONObject(get(url(a, action, "&stream_id=$id$extra")))
            val r = o.optJSONArray("epg_listings") ?: JSONArray()
            (0 until r.length()).mapNotNull { r.optJSONObject(it) }.map {
                EpgItem(
                    title = b64(it.s("title")),
                    description = b64(it.s("description")),
                    start = it.s("start"),
                    startTs = it.s("start_timestamp").toLongOrNull() ?: 0L,
                    endTs = it.s("stop_timestamp").toLongOrNull() ?: 0L
                )
            }
        }

    suspend fun shortEpg(a: Account, id: Int, limit: Int = 2) = epg(a, id, "get_short_epg", "&limit=$limit")
    suspend fun fullEpg(a: Account, id: Int) = epg(a, id, "get_simple_data_table")
}
