# Patches

> Generated from `patches-list.json` — **v1.1.0** (`dev`) · **16 patches** across **2 apps** · back to [README](README.md)

---

## Discord (com.discord)

**Supported versions:** `351.11 - Stable`

| Patch | Details |
|---|---|
| **Block telemetry hosts** | Makes every TLS connection to Sentry, AppsFlyer, OneLink, Qualtrics, Firebase Analytics and Crashlytics fail, by adding these domains to the network security config without a trust anchor. Discord's own traffic is not affected. |
| **Disable Cronet media networking** | Makes media playback use ExoPlayer's own HTTP stack instead of the Cronet engine from Google Play services, so Google no longer sees CDN URLs and timings. |
| **Disable OTA bundle updates** | Stops Discord from downloading and applying a new JavaScript bundle at runtime. The bundle is verified with an MD5 hash from the same server, so a compromised certificate replaces the code that holds the login token. |
| **Disable Sentry crash reporting** | Stops crash reports, breadcrumbs and logcat buffers from being sent to Sentry by initialising the SDK with an empty DSN, the same way Discord's debug builds do. The SDK stays initialised, so nothing else breaks. |
| **Disable install attribution** | Stops Discord from initialising AppsFlyer and from collecting the Google Play install referrer, so installs are no longer attributed and no advertising or FCM identifiers leave the device. Regular discord.com and discord:// links still open the app. |
| **Disable installed app probing** | Stops Discord from checking whether other apps are installed and removes those apps from the manifest's package visibility list, so the app inventory cannot be used as a device fingerprint. |
| **Disable logcat capture** | Stops Discord from continuously reading the app's logcat output, which is uploaded with crash reports. Message fragments, channel IDs and URLs were part of that buffer. |
| **Disable screenshot detection** | Stops Discord from watching MediaStore for screenshots, so it no longer reads the names, paths and dates of images in shared storage. |
| **Disable touch telemetry** | Stops Discord from recording taps and inferring which conversation was touched, by making the touch analytics module inert in both directions. |
| **Harden exported components** | Stops other apps from binding Discord's RPC service, which accepts connections from any caller, and from launching its incoming call screen. Both components keep working for Discord itself. |
| **Narrow WebView file provider** | Limits the WebView's content provider to Discord's own external files directory. Its manifest root covered the whole of shared storage, so a URI grant could point at any file on the SD card. |
| **Remove Google Analytics components** | Removes the Firebase and Google Analytics background services and the datatransport upload machinery that ships with them. Push notifications are not affected; check the app after applying in case a library expects the component. |
| **Remove debug artifacts** | Deletes React Native development sample pages and coroutines debug resources that ship in the release build, and clears the internal build server address that is exposed as a string resource. |
| **Remove privacy-invasive permissions** | Removes the permissions Discord only needs for contact sync, advertising ID, install attribution, the in-call overlay and OEM cross-app data access. Reading contacts, the advertising ID and the install referrer then fail closed. |

---

## Pixel Camera (com.google.android.GoogleCamera)

**Supported versions:** `11.3.038.1034874806.21`

| Patch | Details |
|---|---|
| **Open gallery instead of Google Photos** | Makes the thumbnail and review-photo buttons open the system image gallery instead of requiring Google Photos. A plain implicit VIEW intent with MIME type image/jpeg shows Android's Open-with resolver with Just once / Always, remembers the chosen gallery, and opens the gallery's all-media browser with photos and videos, so the Photos required dialog no longer appears. |

---

## Universal

| Patch | Details |
|---|---|
| **MicroG support** | Redirects Play services to microG RE, so the app uses microG on devices without Google Play services. microG RE must be installed. Apps that refuse to run without the original Play services signature may need their own patch as well. |
