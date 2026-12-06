package com.exhas.player

import android.content.Context

class Store(ctx: Context) {
    private val p = ctx.getSharedPreferences("exhas", Context.MODE_PRIVATE)

    fun account(): Account? {
        val s = p.getString("server", null) ?: return null
        val u = p.getString("user", null) ?: return null
        val pw = p.getString("pass", null) ?: return null
        return Account(s, u, pw)
    }

    fun saveAccount(a: Account) {
        p.edit().putString("server", a.server).putString("user", a.user).putString("pass", a.pass).apply()
    }

    fun clearAccount() {
        p.edit().remove("server").remove("user").remove("pass").apply()
    }

    var favs: Set<String>
        get() = HashSet(p.getStringSet("favs", emptySet()) ?: emptySet())
        set(v) { p.edit().putStringSet("favs", HashSet(v)).apply() }

    var liveFormat: String
        get() = p.getString("fmt", "m3u8") ?: "m3u8"
        set(v) { p.edit().putString("fmt", v).apply() }

    var buffer: Int
        get() = p.getInt("buf", 1)
        set(v) { p.edit().putInt("buf", v).apply() }

    var hideAdult: Boolean
        get() = p.getBoolean("adult", true)
        set(v) { p.edit().putBoolean("adult", v).apply() }
}
