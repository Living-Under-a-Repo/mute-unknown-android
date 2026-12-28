# Mute Unknown (Android)

**Mute Unknown** mutes incoming phone calls from anyone who is **not** in your Contacts list — while keeping full sound for your Contacts, text messages, and every other app on your phone (no Do Not Disturb required).

## How It Works

Uses Android's official **Call Screening API** (`CallScreeningService`, Android 10+):
- When an incoming call arrives, Mute Unknown checks the caller's number against your Contacts (`ContactsContract.PhoneLookup`) and your custom Allowlist.
- If the caller is **in Contacts** (or your Allowlist), the phone rings normally.
- If the caller is **not in Contacts** (or has a private/hidden number), Mute Unknown silences the ringtone for that call only (`setSilenceCall(true)`) without modifying your phone's volume or Do Not Disturb settings.

## Features

- **2-Step Setup**: Just grant Contacts permission and set Mute Unknown as your Call Screening app — no Notification Access or system workarounds required.
- **Activity Log**: See every screened call (muted vs allowed) with 1-tap *Always Allow* or *Save to Contacts*.
- **Always Allow (Exceptions)**: Add specific phone numbers that should always ring even if they aren't saved in Contacts.
- **Call Options**: Mute private/hidden caller IDs, optional 15-minute repeat-caller emergency bypass, and optional reject-to-voicemail instead of muting.
- **Number Tester**: Enter any phone number in the app to check whether it would ring or be muted.

## Requirements

- Android 10 (API 29) or higher.

## Building the APK

### Option A: GitHub Actions (No Android Studio needed)
Push this repository to GitHub. The included `.github/workflows/build-apk.yml` workflow automatically runs the unit tests and uploads `mute-unknown-apk` (`app-debug.apk`) under **Actions -> Artifacts**.

### Option B: Android Studio / Gradle locally
Open this folder in Android Studio (JDK 17, Android SDK 35) and run **Build -> Build APK(s)**, or run:
```bash
gradle testDebugUnitTest assembleDebug
```
