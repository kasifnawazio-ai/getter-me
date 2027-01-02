# Infinix Note 12 X670 device profile

This fork's release APK is a personal-use build for the Infinix Note 12 with model code **X670** (including the X670-GL firmware family). It is not a general-purpose Getter distribution.

## Hardware identity

| Item | Device profile |
|---|---|
| Model code | X670 |
| Product name | Infinix Note 12 G96 |
| SoC | MediaTek Helio G96 / MT6781 |
| CPU | 2 × Arm Cortex-A76 up to 2.05 GHz + 6 × Arm Cortex-A55 up to 2.00 GHz |
| GPU | Arm Mali-G57 MC2 |
| RAM | 8 GB listed on the official product specification; memory/extended-RAM configuration can vary |
| Storage | 128 GB or 256 GB variants |
| Display | 6.7-inch FHD+ AMOLED, 1080 × 2400 |
| Battery | 5,000 mAh, 33 W charging |
| Wireless | Wi-Fi 802.11 a/b/g/n/ac; 2G/3G/4G |
| Expandability | Dual nano-SIM + microSD slot; official product page lists microSD expansion up to 2 TB |
| Sensors | G-sensor, e-compass, gyroscope, light, proximity and fingerprint sensor |

The official Infinix Note 12 G96 specification identifies model X670, the Helio G96 platform, CPU/GPU, display, memory and connectivity. A separate device database records the matching MT6781 / Mali-G57 MC2 platform. See sources below.

## Software profile

- The product launched with Android 12 / XOS 10.6.
- An OTA catalogue for product X670-GL records Android 13 firmware builds, with build 240224V556 dated 24 February 2024.
- This personal-use build therefore sets **minSdk 33 (Android 13)**. It keeps targetSdk 35 and does not cap maxSdk, so later Android versions remain eligible.
- The exact installed XOS build can vary by region and OTA history. Check **Settings → My Phone / About phone** on the handset before diagnosing a device-specific issue.

## Build decisions

- Package ID stays `com.getter.me`, preserving update compatibility with the existing Getter ME installation.
- The production ABI split includes only `arm64-v8a`; the universal APK is disabled.
- No `armeabi-v7a` or `x86_64` release APK is produced. Debug builds are CI/development outputs and are not published.
- The release update manifest lists only `arm64-v8a` and deliberately has no universal fallback. The updater will not offer this APK to a device whose reported ABI list does not contain `arm64-v8a`.
- Release CI verifies exactly one APK, the application ID, the Android 13 minimum SDK and the APK signature.
- The on-device smoke-test script checks the reported manufacturer/model, ABI and SDK before installing.

## What is intentionally not hard-coded

GPU model, screen dimensions, sensors, RAM capacity, storage size, radio bands and battery specifications do not determine the APK's CPU ABI. Android already provides runtime APIs and hardware abstraction layers for these capabilities. The app should continue to query or adapt to them at runtime instead of compiling in device-specific workarounds without a measured problem.

**Compatibility scope note:** ABI and minimum-SDK constraints make the release suitable for the X670's ARM64 / Android 13 profile, but Android does not provide a reliable manifest flag that locks an APK to one exact retail model. Other ARM64 Android 13+ devices may still be able to install it. This is a personal-use release, not a device-authentication mechanism.

## Sources

1. [Infinix — Note 12 G96 official specifications](https://www.infinix.pl/pages/specs-note-12-g96)
2. [OTA Checker — Infinix NOTE 12 X670 / X670-GL firmware history](https://otachecker.com/device/Infinix/Infinix-X670)
3. [Mobile-review — Infinix Note 12 G96 (X670) review and hardware summary](https://mobile-review.com/all/reviews/smartphones/obzor-smartfona-infinix-note-12-g96-x670/)
4. [SpecDeviceInfo — Infinix X670 raw device profile](https://specdeviceinfo.com/devices/infinix/infinix-x670-77694/)
