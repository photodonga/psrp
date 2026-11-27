# PSRP modifications

This program is a modified version of **Momiji** v1.1.3 (upstream commit 048ae44bd34f2ab0e56a13b7fad67f2ca34e5dd1,
https://github.com/yazanj082/momiji), which is based on Chiaki, chiaki-ng and the Android version by SalamiTheMan.
It is licensed under the GNU Affero General Public License version 3 with the OpenSSL additional permission (see `COPYING` and `LICENSES/`).
All original copyright and license notices are kept. This file states that the work was modified, as AGPL-3.0 section 5(a) requires.

Modified on and after 2026-11-27 (PSRP prototype). Summary of changes:

- Product name, texts and icon changed to PSRP; Korean translation added; gray/colored home screen with action buttons.
- Controller work: device-motor vibration fallback with boost for controllers without Android-exposed motors, read-only input device info
  and a shareable device snapshot, default face-button layout for the measured Retroid Pocket 5 controller.
- A log line with the video profile at stream start.
- Package name `app.psrp.remoteplay`; feedback e-mail changed; issue URL removed; source link points to https://github.com/photodonga/psrp.
- README replaced by a PSRP README (the original is `docs/UPSTREAM_README_Momiji.md`); `.github/funding.yml` (upstream sponsor button) removed.

## Modified upstream files

- `android/app/build.gradle`
- `android/app/src/main/AndroidManifest.xml`
- `android/app/src/main/java/com/metallic/chiaki/common/ControllerProfiles.kt`
- `android/app/src/main/java/com/metallic/chiaki/common/Preferences.kt`
- `android/app/src/main/java/com/metallic/chiaki/main/MainActivity.kt`
- `android/app/src/main/java/com/metallic/chiaki/settings/SettingsControllerFragment.kt`
- `android/app/src/main/java/com/metallic/chiaki/settings/SettingsFragment.kt`
- `android/app/src/main/java/com/metallic/chiaki/stream/ControllerRumble.kt`
- `android/app/src/main/java/com/metallic/chiaki/stream/StreamActivity.kt`
- `android/app/src/main/java/com/metallic/chiaki/stream/StreamViewModel.kt`
- `android/app/src/main/res/drawable/console_art_ready.xml`
- `android/app/src/main/res/drawable/console_art_standby.xml`
- `android/app/src/main/res/drawable/console_art_unknown.xml`
- `android/app/src/main/res/drawable/ic_logo.xml`
- `android/app/src/main/res/layout/activity_main.xml`
- `android/app/src/main/res/layout/item_display_host.xml`
- `android/app/src/main/res/values-ar/strings.xml`
- `android/app/src/main/res/values/colors.xml`
- `android/app/src/main/res/values/strings.xml`
- `android/app/src/main/res/values/styles.xml`
- `android/app/src/main/res/xml/preferences.xml`
- `third-party/json-c/CMakeLists.txt`

## Files added by PSRP

- `android/app/src/main/java/com/metallic/chiaki/main/DeviceSnapshot.kt`
- `android/app/src/main/java/com/metallic/chiaki/main/RoughInputDevices.kt`
- `android/app/src/main/res/drawable-nodpi/psrp_brand_logo.png`
- `android/app/src/main/res/drawable/psrp_launcher_foreground.xml`
- `android/app/src/main/res/mipmap-anydpi`
- `android/app/src/main/res/mipmap-anydpi-v26/psrp_launcher.xml`
- `android/app/src/main/res/values-ko`
- `android/app/src/main/res/values/rough.xml`

Build-time side effect: `third-party/json-c/CMakeLists.txt` is changed automatically by the upstream CMake build (kept as generated).
