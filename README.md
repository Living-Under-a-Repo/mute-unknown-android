# Mute Unknown (Android)

**Mute Unknown** (by **Dynamic Dev Apps**) mutes, vibrates, or rejects incoming phone calls from anyone who is **not** in your Contacts list — while keeping full sound for your Contacts, text messages, and every other app on your phone (no Do Not Disturb required).

- **Package ID:** `com.dynamicdevapps.muteunknown`
- **Privacy Policy:** https://living-under-a-repo.github.io/mute-unknown-android/privacy-policy.html

## How It Works

Uses Android's official **Call Screening API** (`CallScreeningService`, Android 10+):
- When an incoming call arrives, Mute Unknown checks the caller's number against your Contacts (`ContactsContract.PhoneLookup`) and your custom Allowlist.
- If the caller is **in Contacts** (or your Allowlist), the phone rings normally.
- If the caller is **not in Contacts** (or has a private/hidden number), Mute Unknown applies your chosen action (**Mute**, **Vibrate**, or **Reject**) without modifying your phone's volume or Do Not Disturb settings.

## Features

- **Mute, Vibrate, or Reject:** Switch unknown-caller behavior in 1 tap from the Home screen or Settings.
- **2-Step Setup:** Grant Contacts permission and set Mute Unknown as your Call Screening app — no Notification Access or system workarounds required.
- **Activity Log:** See every screened call (muted, vibrated, rejected, or allowed) with 1-tap *Always Allow* or *Save to Contacts*.
- **Always Allow (Exceptions):** Add specific phone numbers that should always ring even if they aren't saved in Contacts.
- **Call Options:** Screen private/hidden caller IDs and optional 15-minute repeat-caller emergency bypass.
- **Number Tester:** Enter any phone number in the app to check how it would be handled.
- **100% Offline:** Does not request `INTERNET` permission — your contacts and history never leave your phone.

## Requirements

- Android 10 (API 29) or higher.

## Building

- **Debug APK (CI):** Push to `main` — `.github/workflows/build-apk.yml` runs unit tests and uploads `mute-unknown-apk` (`app-debug.apk`).
- **Play Store Release `.aab` (CI):** Configure signing secrets per `play-store/STORE_LISTING.md` and run `.github/workflows/build-release-aab.yml`.
- **Local Gradle / Android Studio:**
  ```bash
  gradle testDebugUnitTest assembleDebug
  ```
