# PSRP

PSRP streams games from your PS5 or PS4 to Android handhelds, phones and tablets with Remote Play. It is a modified version of **Momiji** v1.1.3
(https://github.com/yazanj082/momiji), which is based on **Chiaki** by Florian Märkl, **chiaki-ng** by Street Pea and the Android version by SalamiTheMan, with all their contributors.
PSRP is not affiliated with Sony Interactive Entertainment.

PSRP is free software under the GNU Affero General Public License version 3 with the OpenSSL additional permission. See `COPYING` and `LICENSES/`.
The original Momiji README is kept in `docs/UPSTREAM_README_Momiji.md`.

## What PSRP changes

See `PSRP_MODIFICATIONS.md` for the full list of modified and added files. In short: PSRP name, icon and Korean translation, controller work for Android handhelds
(vibration through the device's own motor when the controller has none that Android exposes, a read-only input device info screen with a shareable device snapshot,
a default face-button layout for the measured Retroid Pocket 5 controller) and a log line with the video profile at stream start.

## Status

Prototype. Verified only on a Retroid Pocket 5 (Android 13) with a PS5 on the LAN. Other devices are **not** verified; a device is not "supported" until it has been tested.
Device snapshots from the app (Input device info > a controller > Export record) help compare devices.

## Building

Needs JDK 17, Android SDK 36, NDK 26.1.10909125, CMake 3.22.1, and `protoc` with a matching Python `protobuf` package.

```
cd android
./gradlew :app:assemblePlayDebug
```

The third-party sources under `third-party/` and the Android native libraries are vendored copies of the versions used by Momiji v1.1.3 (upstream commit 048ae44bd34f2ab0e56a13b7fad67f2ca34e5dd1).
The upstream CMake build changes `third-party/json-c/CMakeLists.txt` and `third-party/miniupnp` files automatically; they are kept as generated.
Sign release builds with your own key; no signing keys are part of this repository.

## Contact

eunseokthomas@gmail.com
