Rework of Leoo0x1 Morphe Patches exclusively for the pixel camera (discord remain completely untouched)

Leoo0x1's google photos restrictions removal and support to third-party galleries remain unchanged but now it:

Preserves the selected photo (Passes the actual URI of the selected filmstrip item, so the gallery can open the photo the user tapped rather than simply opening its main screen.)

Improves URI permissions (Adds the selected photo URI to the intent's ClipData and explicitly requests read access, helping the receiving gallery access the image.)

Preserves the thumbnail transition (Retains Pixel Camera's existing filmstrip and shared-element transition behavior.)

Removes the Google Photos dependency checks (Allows the review flow to proceed without requiring Google Photos to be installed, enabled, or unsuspended.)

Supports secure review actions (Keeps the camera's standard secure-review intent path.)


## * IMPORTANT MUST READ *

for the app to work properly you should patch the app with morphe patcher and in the morphe patches MUST select "Clone app" option and leave it on default settings in ANY other way the app will probably FAIL to open the thumbnails, if really you wanna try with other patchers, you must rename the package in: com.google.android.GoogleCamera.morphe and the result isn't guaranteed in this case.

### How to use these patches


Click the button below, or manually add this repo url to Morphe Manager: https://github.com/1l-M4C/morphe-patches-reworked-gallery-method

<a href="https://github.com/1l-M4C/morphe-patches-reworked-gallery-method/releases/download/v1.0.3/patches-1.0.3.mpp">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

### Leo's Patches list:

https://github.com/Leoo0x1/morphe-patches
<!-- PATCHES_START -->
> **[v1.0.4](https://github.com/1l-M4C/morphe-patches-reworked-gallery-method/releases/tag/v1.0.4)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**24 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Discord**](PATCHES.md#discord-comdiscord) | 14 | `351.11 - Stable` | [`com.discord`](https://play.google.com/store/apps/details?id=com.discord) |
| 2 | [**Pixel Camera**](PATCHES.md#pixel-camera-comgoogleandroidgooglecamera) | 9 | `11.3.038.1034874806.21` | [`com.google.android.GoogleCamera`](https://play.google.com/store/apps/details?id=com.google.android.GoogleCamera) |
| 3 | [**Universal**](PATCHES.md#universal) | 1 | — | — |
<!-- PATCHES_END -->

### Compatibility

Designed for compatible Google Pixel Camera versions supported by the Morphe patch.

The receiving gallery must support Android's standard review intents and be able to access the supplied media URI.

Note: The URI permission changes are an attempted compatibility fix and still require build and device testing.

### Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## Licenses

Leoo0x1 and 1l-M4C Patches are licensed under the [GNU General Public License v3.0](LICENSE)
