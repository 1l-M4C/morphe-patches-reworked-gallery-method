Rework of Leoo0x1 Morphe Patches exclusively for the pixel camera (discord remain completely untouched)

Leoo0x1's google photos restrictions removal and support to third-party galleries remain unchanged but now it:

Preserves the selected photo (Passes the actual URI of the selected filmstrip item, so the gallery can open the photo the user tapped rather than simply opening its main screen.)

Improves URI permissions (Adds the selected photo URI to the intent's ClipData and explicitly requests read access, helping the receiving gallery access the image.)

Preserves the thumbnail transition (Retains Pixel Camera's existing filmstrip and shared-element transition behavior.)

Removes the Google Photos dependency checks (Allows the review flow to proceed without requiring Google Photos to be installed, enabled, or unsuspended.)

Supports secure review actions (Keeps the camera's standard secure-review intent path.)


## * IMPORTANT MUST READ *

for the app to work properly you MUST patch the app with morphe patcher or if really you wanna try with other patchers, you must rename the package in: com.google.android.GoogleCamera.morphe in ANY other way the app will FAIL to open the thumbnails


### Compatibility

Designed for compatible Google Pixel Camera versions supported by the Morphe patch.

The receiving gallery must support Android's standard review intents and be able to access the supplied media URI.

Note: The URI permission changes are an attempted compatibility fix and still require build and device testing.

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Leoo0x1 and 1l-M4C Patches are licensed under the [GNU General Public License v3.0](LICENSE)
