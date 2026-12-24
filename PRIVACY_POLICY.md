# DIVYA PANCHANG – PRIVACY POLICY

**Effective Date:** December 22, 2026  
**App Name:** Divya Panchang (`com.aistudio.divyapanchang.vkmpqt`)  
**Edition / Theme:** Saffron Divine  
**Produced By:** BBHAGTI  
**Creator / Developer:** Ratnesh Kumar  
**Contact Email:** ratneshtiwari91514@gmail.com  
**Official YouTube Channel:** https://www.youtube.com/@bbhagti  
**Official YouTube Channel ID:** `UC-jFPd1RZlmyVSQacAHqfiA`  

---

## 1. Introduction & Scope
This Privacy Policy applies specifically to the **Divya Panchang** Android application. Divya Panchang provides Hindu Panchang (Drik Ganita & Lahiri Ayanamsha), a 1000–3000 AD Hindu Calendar (Bihar, Maithil, and Tirhut traditions), Kundli & Ashtakoota matching, Muhurat windows, offline Mantra & Aarti texts, local devotional reminders, and curated devotional content strictly from the official **BBHAGTI** YouTube channel.

Divya Panchang is an independent application and is **not certified by YouTube or endorsed by Google**.

## 2. Data Collection & How Data Is Used
Divya Panchang **does not require user accounts, sign-in, or cloud registration**, and we do **not** operate any backend server that collects, stores, profiles, or sells your personal data.

- **Kundli Birth Details** *(name, date, time, birthplace)*: Entered voluntarily and stored **locally only** in Room Database for on-device chart and Ashtakoota calculations. Never uploaded or shared.
- **Location Coordinates**: Used on-device to calculate sunrise, sunset, moonrise, moonset, Panchang, and Muhurat. Default city is **Motihari, East Champaran, Bihar, India**. Optional `ACCESS_COARSE_LOCATION` permission is requested only when you explicitly tap "Use Device Location".
- **Preferences, Favorites & Reminders**: Language, theme, motion mode, Japa counts, notification toggles, saved Kundlis, and custom reminders are stored **locally only** in Room Database and Jetpack DataStore.
- **BBHAGTI YouTube Network Requests**: Standard HTTPS requests are sent directly to Google LLC / YouTube only when browsing the BBHAGTI Bhakti Zone, checking for new `@bbhagti` videos, loading thumbnails, or opening playback.

## 3. Permissions
- **`INTERNET` & `ACCESS_NETWORK_STATE`**: Used for BBHAGTI YouTube catalog sync, thumbnails, new-video checks (YouTube Data API v3 or public channel Atom/RSS feed), and opening official YouTube playback. Core Panchang, Calendar (1000–3000 AD), Kundli, Muhurat, and Mantra modules work offline.
- **`ACCESS_COARSE_LOCATION`** *(Optional, runtime)*: Used only if you explicitly choose device city detection.
- **`POST_NOTIFICATIONS`** *(Optional, runtime on Android 13+)*: Used strictly for Daily Panchang (default 6:00 AM), Ekadashi, Pradosh, festival, custom reminders, and BBHAGTI new-video alerts.
- **`RECEIVE_BOOT_COMPLETED` (plus `TIME_SET` / `TIMEZONE_CHANGED`)**: Keeps local 6:00 AM Daily Panchang, BBHAGTI check, and custom reminder schedules accurate after device restart or clock/timezone changes.
- **`VIBRATE`**: Used for notification alerts and optional tactile feedback during Japa counting.

Divya Panchang does **not** request contacts, SMS, call logs, camera, microphone, photos, or broad external storage permissions.

## 4. Notifications & Background Checks
- **Daily Panchang Update (6:00 AM):** Calculated locally on your device from your chosen city and regional tradition; no personal data is transmitted.
- **BBHAGTI New Video Alerts:** Uses Android WorkManager (only when internet is connected) to check strictly for new uploads on channel `UC-jFPd1RZlmyVSQacAHqfiA` via YouTube Data API v3 or YouTube's public RSS feed (`https://www.youtube.com/feeds/videos.xml?channel_id=UC-jFPd1RZlmyVSQacAHqfiA`). The last notified video ID is saved locally in DataStore solely to prevent duplicate notifications.

## 5. Data Sharing & Third-Party Services
We do **not** sell, rent, or trade user data, and we do **not** bundle advertising SDKs (such as AdMob) or third-party behavioral analytics/tracking SDKs.

The only third party contacted by the app is **Google LLC / YouTube** when online features or links are used:
- **YouTube Data API v3 & Public Channel RSS Feed** (strictly scoped to `UC-jFPd1RZlmyVSQacAHqfiA`)
- **Official YouTube Playback / App Links**
- **Google Play Services Location / Geocoder** *(optional, only on explicit user request)*

These services are governed by:
- **Google Privacy Policy:** https://policies.google.com/privacy
- **YouTube Terms of Service:** https://www.youtube.com/t/terms

## 6. Local Backup, Data Retention & Deletion
- Delete individual Kundlis or reminders directly inside the app.
- Delete all local app data anytime via **Android Settings → Apps → Divya Panchang → Storage → Clear Storage** or by uninstalling the app. Since there are no accounts or developer servers, uninstalling deletes all app data permanently.
- Local JSON backup/restore uses Android **Storage Access Framework (SAF)** strictly at the location you select.

## 7. Data Security
All network requests use encrypted **HTTPS (TLS)**. Please protect your device with a screen lock and safeguard any JSON backup files you choose to export.

## 8. Children's Privacy
Divya Panchang is a general devotional and Panchang utility and is not designed to knowingly collect personal information from children under 13 (or the applicable age of consent in your region).

## 9. Changes to This Privacy Policy
This policy may be updated when app features, integrated services, or legal requirements change, reflected in both this document and the in-app Privacy Policy screen with an updated effective date.

## 10. Contact Information
- **Produced By:** BBHAGTI  
- **Creator / Developer:** Ratnesh Kumar  
- **Email:** ratneshtiwari91514@gmail.com  
- **Official YouTube:** https://www.youtube.com/@bbhagti
