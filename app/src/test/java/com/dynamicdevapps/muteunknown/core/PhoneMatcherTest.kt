package com.dynamicdevapps.muteunknown.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneMatcherTest {

    @Test
    fun normalizeDigits_stripsFormatting() {
        assertEquals("15551234567", PhoneMatcher.normalizeDigits("+1 (555) 123-4567"))
        assertEquals("5550199", PhoneMatcher.normalizeDigits("555-0199"))
        assertEquals("", PhoneMatcher.normalizeDigits(null))
    }

    @Test
    fun phoneNumbersMatch_handlesCountryCodesAndLocalNumbers() {
        assertTrue(PhoneMatcher.phoneNumbersMatch("+1 (555) 867-5309", "555-867-5309"))
        assertTrue(PhoneMatcher.phoneNumbersMatch("555-0199", "5550199"))
        assertFalse(PhoneMatcher.phoneNumbersMatch("555-111-2222", "555-111-2223"))
        assertFalse(PhoneMatcher.phoneNumbersMatch("", "555-111-2222"))
    }

    @Test
    fun matchesAllowlist_matchesFormattedAndCountryCodeVariants() {
        val allowlist = setOf("555-867-5309", "+44 20 7946 0958")
        assertTrue(PhoneMatcher.matchesAllowlist("+15558675309", allowlist))
        assertTrue(PhoneMatcher.matchesAllowlist("(555) 867-5309", allowlist))
        assertTrue(PhoneMatcher.matchesAllowlist("+442079460958", allowlist))
        assertFalse(PhoneMatcher.matchesAllowlist("+15550009999", allowlist))
    }

    @Test
    fun repeatCallerTracker_allowsSecondCallWithinWindow() {
        val tracker = RepeatCallerTracker(windowMs = 15 * 60 * 1000L)
        val t0 = 1_000_000L
        assertFalse(tracker.recordAndCheckRepeat("+1 (555) 111-2222", t0))
        assertTrue(tracker.recordAndCheckRepeat("555-111-2222", t0 + 5 * 60 * 1000L))
        // After window expires, resets
        assertFalse(tracker.recordAndCheckRepeat("555-111-2222", t0 + 25 * 60 * 1000L))
    }
}
