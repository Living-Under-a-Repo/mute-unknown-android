package com.dynamicdevapps.muteunknown.data

import org.json.JSONObject

enum class UnknownCallAction {
    MUTE,
    VIBRATE,
    REJECT
}

enum class FilterAction {
    MUTED,
    VIBRATED,
    ALLOWED,
    REJECTED
}

data class ActivityEvent(
    val id: Long,
    val timestamp: Long,
    val action: FilterAction,
    val callerDisplay: String,
    val rawNumber: String?,
    val reason: String
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("timestamp", timestamp)
        put("action", action.name)
        put("callerDisplay", callerDisplay)
        put("rawNumber", rawNumber ?: JSONObject.NULL)
        put("reason", reason)
    }

    companion object {
        fun fromJson(obj: JSONObject): ActivityEvent? {
            return try {
                ActivityEvent(
                    id = obj.optLong("id", System.currentTimeMillis()),
                    timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                    action = FilterAction.valueOf(obj.getString("action")),
                    callerDisplay = obj.optString("callerDisplay", "Unknown"),
                    rawNumber = obj.optString("rawNumber")
                        .takeIf { it.isNotEmpty() && !obj.isNull("rawNumber") },
                    reason = obj.optString("reason", "")
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}
