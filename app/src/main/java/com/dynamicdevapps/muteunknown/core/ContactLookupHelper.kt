package com.dynamicdevapps.muteunknown.core

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.content.ContextCompat

data class CallerEvaluation(
    val isAllowed: Boolean,
    val displayName: String,
    val rawNumber: String?,
    val reason: String
)

object ContactLookupHelper {

    fun hasContactsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Checks if a phone number exists in Android Contacts using PhoneLookup.
     * Returns the contact's display name if found, or null if not found.
     */
    fun findContactNameByPhone(context: Context, rawNumber: String?): String? {
        if (rawNumber.isNullOrBlank() || !hasContactsPermission(context)) return null
        val cleaned = rawNumber.trim()
        if (cleaned.isEmpty()) return null

        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(cleaned)
        )
        val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)

        return try {
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getString(0)?.takeIf { it.isNotBlank() } ?: cleaned
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Evaluates an incoming phone number against the custom Allowlist and Android Contacts.
     */
    fun evaluateCaller(
        context: Context,
        rawNumber: String?,
        allowlist: Set<String> = emptySet()
    ): CallerEvaluation {
        val cleaned = rawNumber?.trim().orEmpty()
        if (cleaned.isEmpty()) {
            return CallerEvaluation(
                isAllowed = false,
                displayName = "Private Number",
                rawNumber = null,
                reason = "Hidden caller ID"
            )
        }

        // 1. Check custom Allowlist first
        if (PhoneMatcher.matchesAllowlist(cleaned, allowlist)) {
            val contactName = findContactNameByPhone(context, cleaned)
            return CallerEvaluation(
                isAllowed = true,
                displayName = contactName ?: cleaned,
                rawNumber = cleaned,
                reason = "In Allowlist"
            )
        }

        // 2. Check Android Contacts via PhoneLookup
        val contactName = findContactNameByPhone(context, cleaned)
        if (contactName != null) {
            return CallerEvaluation(
                isAllowed = true,
                displayName = contactName,
                rawNumber = cleaned,
                reason = "In Contacts"
            )
        }

        // 3. Not found
        val reason = if (!hasContactsPermission(context)) {
            "Contacts permission missing"
        } else {
            "Not in Contacts"
        }
        return CallerEvaluation(
            isAllowed = false,
            displayName = cleaned,
            rawNumber = cleaned,
            reason = reason
        )
    }
}
