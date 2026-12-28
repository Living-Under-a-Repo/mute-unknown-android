package com.dynamicdevapps.muteunknown.core

import java.util.concurrent.ConcurrentHashMap

object PhoneMatcher {

    /**
     * Strips everything except ASCII digits.
     */
    fun normalizeDigits(input: String?): String {
        if (input.isNullOrBlank()) return ""
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Compares two phone strings flexibly:
     * - For standard numbers (>= 10 digits), matches the trailing 10 digits to tolerate country code differences.
     * - For shorter numbers, requires exact digit match.
     */
    fun phoneNumbersMatch(a: String?, b: String?): Boolean {
        val digitsA = normalizeDigits(a)
        val digitsB = normalizeDigits(b)
        if (digitsA.isEmpty() || digitsB.isEmpty()) return false
        if (digitsA == digitsB) return true
        if (digitsA.length >= 10 && digitsB.length >= 10) {
            return digitsA.takeLast(10) == digitsB.takeLast(10)
        }
        return false
    }

    /**
     * Checks whether a caller's phone number matches any user allowlist entry.
     */
    fun matchesAllowlist(rawPhone: String?, allowlist: Set<String>): Boolean {
        if (rawPhone.isNullOrBlank() || allowlist.isEmpty()) return false
        for (entry in allowlist) {
            if (phoneNumbersMatch(rawPhone, entry)) {
                return true
            }
        }
        return false
    }
}

/**
 * Tracks recent unknown incoming calls so an optional "Allow repeat callers within 15 minutes"
 * emergency bypass can ring through on the second call.
 */
class RepeatCallerTracker(
    private val windowMs: Long = 15 * 60 * 1000L
) {
    private val recentCalls = ConcurrentHashMap<String, Long>()

    fun recordAndCheckRepeat(rawPhone: String?, nowMs: Long = System.currentTimeMillis()): Boolean {
        val digits = PhoneMatcher.normalizeDigits(rawPhone)
        if (digits.isEmpty()) return false
        val key = if (digits.length >= 10) digits.takeLast(10) else digits

        pruneOld(nowMs)

        val previous = recentCalls.put(key, nowMs)
        return previous != null && (nowMs - previous) <= windowMs
    }

    private fun pruneOld(nowMs: Long) {
        val iterator = recentCalls.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (nowMs - entry.value > windowMs) {
                iterator.remove()
            }
        }
    }
}
