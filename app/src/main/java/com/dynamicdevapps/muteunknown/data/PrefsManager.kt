package com.dynamicdevapps.muteunknown.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import java.util.Calendar

class PrefsManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isMasterEnabled: Boolean
        get() = prefs.getBoolean(KEY_MASTER_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_MASTER_ENABLED, value).apply()

    var mutePrivateCallers: Boolean
        get() = prefs.getBoolean(KEY_MUTE_PRIVATE_CALLERS, true)
        set(value) = prefs.edit().putBoolean(KEY_MUTE_PRIVATE_CALLERS, value).apply()

    var rejectInsteadOfMuteCalls: Boolean
        get() = prefs.getBoolean(KEY_REJECT_UNKNOWN_CALLS, false)
        set(value) = prefs.edit().putBoolean(KEY_REJECT_UNKNOWN_CALLS, value).apply()

    var allowRepeatCallers: Boolean
        get() = prefs.getBoolean(KEY_ALLOW_REPEAT_CALLERS, false)
        set(value) = prefs.edit().putBoolean(KEY_ALLOW_REPEAT_CALLERS, value).apply()

    fun getAllowlist(): Set<String> {
        return prefs.getStringSet(KEY_ALLOWLIST, emptySet())?.toSet() ?: emptySet()
    }

    fun addToAllowlist(entry: String) {
        val cleaned = entry.trim()
        if (cleaned.isEmpty()) return
        val updated = getAllowlist().toMutableSet()
        updated.add(cleaned)
        prefs.edit().putStringSet(KEY_ALLOWLIST, updated).apply()
    }

    fun removeFromAllowlist(entry: String) {
        val updated = getAllowlist().toMutableSet()
        updated.remove(entry)
        prefs.edit().putStringSet(KEY_ALLOWLIST, updated).apply()
    }

    @Synchronized
    fun logEvent(event: ActivityEvent) {
        val current = getActivityLog().toMutableList()
        current.add(0, event)
        val trimmed = if (current.size > MAX_LOG_SIZE) current.subList(0, MAX_LOG_SIZE) else current
        val array = JSONArray()
        for (item in trimmed) {
            array.put(item.toJson())
        }
        prefs.edit().putString(KEY_ACTIVITY_LOG, array.toString()).apply()
    }

    @Synchronized
    fun getActivityLog(): List<ActivityEvent> {
        val raw = prefs.getString(KEY_ACTIVITY_LOG, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            val result = ArrayList<ActivityEvent>(array.length())
            for (i in 0 until array.length()) {
                val item = ActivityEvent.fromJson(array.getJSONObject(i))
                if (item != null) result.add(item)
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun clearActivityLog() {
        prefs.edit().remove(KEY_ACTIVITY_LOG).apply()
    }

    fun getTodayStats(): TodayStats {
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        var callsMuted = 0
        var callsAllowed = 0

        for (event in getActivityLog()) {
            if (event.timestamp < startOfDay) break
            if (event.action == FilterAction.ALLOWED) {
                callsAllowed++
            } else {
                callsMuted++
            }
        }
        return TodayStats(callsMuted, callsAllowed)
    }

    fun registerListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
    }

    data class TodayStats(
        val callsMuted: Int,
        val callsAllowed: Int
    )

    companion object {
        private const val PREFS_NAME = "mute_unknown_prefs"
        private const val MAX_LOG_SIZE = 200

        private const val KEY_MASTER_ENABLED = "master_enabled"
        private const val KEY_MUTE_PRIVATE_CALLERS = "mute_private_callers"
        private const val KEY_REJECT_UNKNOWN_CALLS = "reject_unknown_calls"
        private const val KEY_ALLOW_REPEAT_CALLERS = "allow_repeat_callers"
        private const val KEY_ALLOWLIST = "allowlist"
        private const val KEY_ACTIVITY_LOG = "activity_log"
    }
}
