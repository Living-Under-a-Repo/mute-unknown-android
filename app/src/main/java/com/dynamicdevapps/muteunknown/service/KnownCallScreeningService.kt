package com.dynamicdevapps.muteunknown.service

import android.telecom.Call
import android.telecom.CallScreeningService
import com.dynamicdevapps.muteunknown.core.CallVibrationHelper
import com.dynamicdevapps.muteunknown.core.ContactLookupHelper
import com.dynamicdevapps.muteunknown.core.RepeatCallerTracker
import com.dynamicdevapps.muteunknown.data.ActivityEvent
import com.dynamicdevapps.muteunknown.data.FilterAction
import com.dynamicdevapps.muteunknown.data.PrefsManager
import com.dynamicdevapps.muteunknown.data.UnknownCallAction
import java.util.concurrent.Executors

class KnownCallScreeningService : CallScreeningService() {

    private val executor = Executors.newSingleThreadExecutor()

    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(callDetails, allowResponse())
            return
        }

        val prefs = PrefsManager(applicationContext)
        if (!prefs.isMasterEnabled) {
            respondToCall(callDetails, allowResponse())
            return
        }

        executor.execute {
            try {
                screenIncomingCall(callDetails, prefs)
            } catch (_: Exception) {
                // Fail open so unexpected errors never break incoming calls
                respondToCall(callDetails, allowResponse())
            }
        }
    }

    private fun screenIncomingCall(callDetails: Call.Details, prefs: PrefsManager) {
        val rawNumber = callDetails.handle?.schemeSpecificPart?.trim()
        val now = System.currentTimeMillis()
        val actionMode = prefs.unknownCallAction

        // Case 1: Private / hidden / restricted caller ID
        if (rawNumber.isNullOrEmpty()) {
            if (prefs.mutePrivateCallers) {
                applyUnknownCallAction(
                    callDetails = callDetails,
                    actionMode = actionMode,
                    callerDisplay = "Private Number",
                    rawNumber = null,
                    reason = "Hidden caller ID",
                    now = now,
                    prefs = prefs
                )
            } else {
                respondToCall(callDetails, allowResponse())
                prefs.logEvent(
                    ActivityEvent(
                        id = now,
                        timestamp = now,
                        action = FilterAction.ALLOWED,
                        callerDisplay = "Private Number",
                        rawNumber = null,
                        reason = "Private callers allowed"
                    )
                )
            }
            return
        }

        // Case 2: Contacts & Allowlist lookup
        val evaluation = ContactLookupHelper.evaluateCaller(
            context = applicationContext,
            rawNumber = rawNumber,
            allowlist = prefs.getAllowlist()
        )

        if (evaluation.isAllowed) {
            respondToCall(callDetails, allowResponse())
            prefs.logEvent(
                ActivityEvent(
                    id = now,
                    timestamp = now,
                    action = FilterAction.ALLOWED,
                    callerDisplay = evaluation.displayName,
                    rawNumber = rawNumber,
                    reason = evaluation.reason
                )
            )
            return
        }

        // Case 3: Optional emergency bypass for repeat callers within 15 minutes
        if (prefs.allowRepeatCallers && repeatCallerTracker.recordAndCheckRepeat(rawNumber, now)) {
            respondToCall(callDetails, allowResponse())
            prefs.logEvent(
                ActivityEvent(
                    id = now,
                    timestamp = now,
                    action = FilterAction.ALLOWED,
                    callerDisplay = rawNumber,
                    rawNumber = rawNumber,
                    reason = "Repeat caller (within 15m)"
                )
            )
            return
        }

        // Case 4: Unknown caller -> apply user's chosen action (Mute, Vibrate, or Reject)
        applyUnknownCallAction(
            callDetails = callDetails,
            actionMode = actionMode,
            callerDisplay = rawNumber,
            rawNumber = rawNumber,
            reason = evaluation.reason,
            now = now,
            prefs = prefs
        )
    }

    private fun applyUnknownCallAction(
        callDetails: Call.Details,
        actionMode: UnknownCallAction,
        callerDisplay: String,
        rawNumber: String?,
        reason: String,
        now: Long,
        prefs: PrefsManager
    ) {
        val reject = actionMode == UnknownCallAction.REJECT
        respondToCall(callDetails, muteOrRejectResponse(reject))

        if (actionMode == UnknownCallAction.VIBRATE) {
            CallVibrationHelper.vibrateForUnknownCall(applicationContext)
        }

        val loggedAction = when (actionMode) {
            UnknownCallAction.MUTE -> FilterAction.MUTED
            UnknownCallAction.VIBRATE -> FilterAction.VIBRATED
            UnknownCallAction.REJECT -> FilterAction.REJECTED
        }

        prefs.logEvent(
            ActivityEvent(
                id = now,
                timestamp = now,
                action = loggedAction,
                callerDisplay = callerDisplay,
                rawNumber = rawNumber,
                reason = reason
            )
        )
    }

    private fun allowResponse(): CallResponse {
        return CallResponse.Builder()
            .setDisallowCall(false)
            .setRejectCall(false)
            .setSilenceCall(false)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()
    }

    private fun muteOrRejectResponse(reject: Boolean): CallResponse {
        return CallResponse.Builder()
            .setDisallowCall(reject)
            .setRejectCall(reject)
            .setSilenceCall(true)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    companion object {
        private val repeatCallerTracker = RepeatCallerTracker()
    }
}
