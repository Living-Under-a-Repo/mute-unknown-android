# Google Play Store Submission Guide — Mute Unknown

**Developer Name:** Dynamic Dev Apps  
**Support Email:** `dynamicdev.apps@gmail.com`  
**Package ID (`applicationId`):** `com.dynamicdevapps.muteunknown`  
**Live Privacy Policy URL:** https://living-under-a-repo.github.io/mute-unknown-android/privacy-policy.html

---

## 1. Store Listing Copy (Copy & Paste)

### App Name (≤30 chars)
```
Mute Unknown
```

### Short Description (≤80 chars)
```
Mute or vibrate calls from non-contacts — everything else keeps normal sound.
```
*(77 characters)*

### Full Description
```
Tired of spam calls and unknown numbers interrupting your day — without wanting to turn on Do Not Disturb and miss texts or app alerts?

Mute Unknown silences incoming phone calls from anyone who isn't in your Contacts list, while keeping full sound for your Contacts, text messages, alarms, and every other app on your phone.

HOW IT WORKS
Mute Unknown uses Android's official Call Screening API (Android 10+). When an incoming call arrives, it checks the caller against your Contacts and your custom Allowlist:
• In your Contacts (or Allowlist)? Your phone rings normally.
• Not in your Contacts? Choose whether to Mute completely, Vibrate silently (no ringtone), or Reject straight to voicemail — without changing your phone's volume or silencing other apps.

KEY FEATURES
• Choose Mute, Vibrate, or Reject — Switch between silent mute, vibration-only alerts, or voicemail rejection in one tap.
• Quick 2-Step Setup — Just grant Contacts access and set Mute Unknown as your Call Screening app. No Do Not Disturb workarounds required.
• Always Allow (Exceptions) — Add specific numbers (like a doctor's office or delivery service) that should always ring even if they aren't saved in Contacts.
• Screen Private / Hidden Numbers — Automatically mute, vibrate, or reject blocked or hidden caller IDs.
• Repeat Caller Bypass (Optional) — Let a second call from the same unknown number within 15 minutes ring through in case of an emergency.
• Screened Call Log — See every call that was muted, vibrated, rejected, or allowed, with 1-tap "Always Allow" or "Save to Contacts".
• Built-In Number Tester — Check any phone number anytime to verify whether it would ring or be screened.

PRIVACY FIRST
Mute Unknown works 100% offline. It doesn't even request Internet permission — your contacts and call screening history never leave your phone.
```

---

## 2. Store Graphics
Located in `play-store/`:
- **App Icon (512×512 PNG):** `play-store/icon-512.png`
- **Feature Graphic (1024×500 PNG):** `play-store/feature-graphic-1024x500.png`
- **Phone Screenshots (at least 2):** Snap 2–3 screenshots on your Android phone (Home, Activity, Settings).

---

## 3. Privacy Policy URL (Already Live!)
Paste this directly into Play Console → **App content → Privacy policy**:
```
https://living-under-a-repo.github.io/mute-unknown-android/privacy-policy.html
```

---

## 4. Play Console App Content & Data Safety Answers
- **App Category:** Tools (or Communication)
- **Pricing:** Free (No ads, No in-app purchases)
- **Data Safety Form:**
  - *Does your app collect or share any of the required user data types?* → **No**
  - *(Everything happens locally on-device; the app has no `INTERNET` permission.)*
- **App Access:** All functionality is available without special access / login.
- **Ads:** No, my app does not contain ads.
- **Content Rating (IARC):** Utility / Productivity → All Ages / Everyone.
- **Target Audience:** 13+ (or 18+ to avoid extra Children's Privacy compliance checks).

---

## 5. Building Your Signed Play Store `.aab` via GitHub Actions

Google Play requires a signed `.aab` bundle using a permanent upload keystore:

1. **Generate your upload keystore once** (using Java `keytool`, Android Studio, or a temporary GitHub Codespace):
   ```bash
   keytool -genkeypair -v -keystore release-upload.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
   ```
   *(Back up `release-upload.jks` and its passwords safely — never commit it to Git!)*
2. **Base64-encode the keystore:**
   - PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("release-upload.jks")) | Set-Clipboard`
   - macOS/Linux: `base64 -w 0 release-upload.jks`
3. **Add 4 Repository Secrets** in GitHub (**Settings → Secrets and variables → Actions → New repository secret**):
   - `RELEASE_KEYSTORE_BASE64`: the base64 string from step 2
   - `RELEASE_KEYSTORE_PASSWORD`: your keystore password
   - `RELEASE_KEY_ALIAS`: `upload`
   - `RELEASE_KEY_PASSWORD`: your key password
4. **Run the workflow:** GitHub → **Actions → Build Play Store Release (AAB) → Run workflow**.
5. Download `mute-unknown-playstore-aab` (`app-release.aab`) and upload it to Google Play Console!
