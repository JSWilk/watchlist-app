package de.wilk.watchlist.data

import android.content.Context
import android.content.SharedPreferences

object UserSession {
    private const val PREFS = "watchlist_prefs"
    private const val KEY_USER_ID = "user_id"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    var userId: Long?
        get() = prefs.getLong(KEY_USER_ID, -1L).takeIf { it != -1L }
        set(value) {
            prefs.edit().apply {
                if (value == null) remove(KEY_USER_ID) else putLong(KEY_USER_ID, value)
            }.apply()
        }
}
