<div align="center">

<picture>
  <source media="(max-width: 640px)" srcset="docs/assets/banner-small.svg" />
  <img src="docs/assets/banner.svg" width="100%" alt="Getter. Downloads, videos and browsing in one free app." />
</picture>

<br />

**Personal-use Getter ME build for the Infinix Note 12 (X670 / X670-GL).**

No ads. No tracking. No paywalls.

[![Latest release](https://img.shields.io/github/v/release/kasifnawazio-ai/getter-me?style=flat-square&labelColor=101a2d&label=latest&color=7C83FD)](https://github.com/kasifnawazio-ai/getter-me/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/kasifnawazio-ai/getter-me/total?style=flat-square&labelColor=101a2d&label=downloads&color=2D87FF)](https://github.com/kasifnawazio-ai/getter-me/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/kasifnawazio-ai/getter-me/build.yml?branch=redesign/settings-navigation&style=flat-square&labelColor=101a2d&label=build)](https://github.com/kasifnawazio-ai/getter-me/actions/workflows/build.yml)
[![Android 13+](https://img.shields.io/badge/Android-13%2B-3DDC84?style=flat-square&labelColor=101a2d&logo=android&logoColor=white)](#install)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue?style=flat-square&labelColor=101a2d)](LICENSE)

<br />

<a href="https://github.com/kasifnawazio-ai/getter-me/releases/latest"><img src="docs/assets/button-download.svg" alt="Download X670 APK" height="64" /></a>

<br />

[Screenshots](#screenshots) · [Features](#features) · [Install](#install) · [Permissions](#permissions) · [Verify](#verify-your-download) · [Build](#building-from-source) · [Report a bug](#report-a-bug) · [Credits](#credits)

</div>

---

## Screenshots

<div align="center">

<img src="docs/screenshots/1-connections.webp" width="49%" alt="Nerd Mode showing one download split into 32 connections, each with its own progress bar." />
<img src="docs/screenshots/2-video.webp" width="49%" alt="Video found on a web page, with a choice of qualities from 1080p60 to 480p." />
<img src="docs/screenshots/5-resume.webp" width="49%" alt="A download at 76 percent, with pause, resume and Stream Now." />
<img src="docs/screenshots/6-shield.webp" width="49%" alt="Ad and Popup Shield with 37 trackers blocked and a filter list of 241,830 domains." />
<img src="docs/screenshots/7-debrid.webp" width="49%" alt="Debrid settings with a field for the Real-Debrid key." />
<img src="docs/screenshots/8-themes.webp" width="49%" alt="Getter in six of its dark and light themes." />

<sub>Tap an image to see it full size. The film shown, Big Buck Bunny, is © Blender Foundation, <a href="https://creativecommons.org/licenses/by/3.0/">CC BY 3.0</a>.</sub>

</div>

---

## Features

**Fast downloads**
- Splits each file into up to 32 connections
- Pause and resume anytime, even after closing the app
- Stream videos in VLC while they download
- Queue, batch import, scheduler and per-download speed limits
- Checks finished files against a website's checksum

**Debrid support**
- Works with your own Real-Debrid or AllDebrid account
- Links from Rapidgator, 1Fichier, Mega, Turbobit, Nitroflare and 15 other file hosts download through it automatically
- Add your key in **Settings > Network & Data**

**Browser and video downloader**
- Blocks ads, popups and invisible click traps, with filter lists such as HaGeZi, OISD and AdGuard
- Finds videos and playlists on a page and downloads them in the quality you pick, using yt-dlp and FFmpeg
- Saves subtitles inside the video, in the languages you choose
- Incognito tabs, bookmarks, and a Lite mode for heavy websites

**Private and safe**
- No ads, no analytics, no tracking
- Scans downloaded files and warns about risky ones
- Encrypted DNS (Cloudflare, Google, AdGuard, Quad9), HTTP and SOCKS5 proxies
- Wi-Fi-only mode and daily mobile data caps
- Website logins, encrypted on your phone

**Appearance & personal configuration**
- Material 3 Expressive interface with Google Sans Flex variable typography
- System, Light and Dark modes with wallpaper-derived Material You colours and a consistent fallback palette
- English (India) interface, while media audio and subtitle language choices remain independent
- Backup and restore of settings, bookmarks and download lists

---

## Install

This is a **personal-use, device-specific build** for the **Infinix Note 12 X670 / X670-GL**.

1. Download the single `Getter-vX.Y.Z-arm64-v8a.apk` file from the [latest Getter ME release](https://github.com/kasifnawazio-ai/getter-me/releases/latest).
2. Open the APK on the X670 and allow **Install unknown apps** for the file manager or browser if Android asks.
3. Tap **Install**. Existing Getter ME data is retained when updating the same package.

**Compatibility requirements:** Infinix Note 12 X670 / X670-GL, Android 13 (API 33) or newer, and 64-bit ARM (`arm64-v8a`). The release contains no universal, 32-bit ARM, or x86 APK and is not intended for other devices.

> [!NOTE]
> The release signing key remains the same, so this build can update the earlier Getter ME installation without changing its package ID (`com.getter.me`). Play Protect may still show its standard warning for apps installed outside Google Play.

**Updating:** Getter checks the fork's release manifest and offers compatible updates in **Settings > App Updates**.

**Recommended:** [VLC for Android](https://play.google.com/store/apps/details?id=org.videolan.vlc) for streaming videos while they download.

---

## Permissions

Getter never asks for your location, contacts, camera or microphone.

| Permission | Why Getter needs it |
| --- | --- |
| Internet, network state | Download files, and follow your Wi-Fi-only and mobile data settings |
| Notifications (Android 13+) | Show progress, with pause and cancel buttons |
| Storage (Android 10 and older) | Save files to your Download folder. Newer versions don't need it |
| Foreground service, wake lock | Keep transfers running while the screen is off |
| Ignore battery optimization | Stop Android from pausing long downloads. Optional |
| Exact alarms (Android 12+) | Start scheduled downloads on time. Optional |
| Run at startup | Set your schedules again after a restart, and continue interrupted downloads |
| Install apps | Install Getter updates you accept, and APKs you download and open |

---

## Verify your download

Every release lists the SHA-256 of each APK in its notes. To check your copy:

```powershell
# Windows
certutil -hashfile Getter-vX.Y.Z.apk SHA256
```

```bash
# macOS / Linux
sha256sum Getter-vX.Y.Z.apk
```

All official releases are signed with the same key. Check an APK with `apksigner verify --print-certs Getter-vX.Y.Z.apk`. The certificate SHA-256 is:

```
b54c2520283b1e205c5637656ff322e58364caa2151fd9294c9275d74fa012ee
```

---

## Building from source

1. Install Android Studio, or JDK 17+ and the Android SDK.
2. Clone this repository and open its root folder.
3. Debug build:
   ```
   ./gradlew assembleDebug
   ```
4. Release build (optional): copy `keystore.properties.example` to `keystore.properties`, fill in your own keystore, then run `./gradlew assembleRelease`.

Builds you make yourself show a one-time "Unofficial build" notice, because they aren't signed with the official Getter key. Everything still works.

To prepare the single X670 `arm64-v8a` release APK, its update manifest, checksum and notes, run `./gradlew prepareGitHubRelease`.

---

## Report a bug

Found a bug, stall or layout glitch? [Open an issue](https://github.com/Boostryx/getter/issues/new/choose) and include:

1. Your phone model and Android version
2. Your Getter version (shown in **Settings > App Updates**)
3. Steps to reproduce, plus screenshots if you can

Feature ideas are welcome too. For security problems, see the [security policy](SECURITY.md). To help with the code, read [CONTRIBUTING.md](CONTRIBUTING.md).

---

## Supporters

Getter is built and maintained by one developer in their spare time. It is free, and every feature is available to everyone. If it helps you, you can [support it on Gumroad](https://boostryx.gumroad.com/l/getter). Donations are optional and unlock nothing.

Thank you to everyone who chose to be listed:

<!-- SUPPORTERS:START -->
_No names yet. You could be the first!_
<!-- SUPPORTERS:END -->

[See every supporter](SUPPORTERS.md)

---

## Credits

| Project | Used for | License |
| --- | --- | --- |
| [yt-dlp](https://github.com/yt-dlp/yt-dlp) and [youtubedl-android](https://github.com/yausername/youtubedl-android) | Video extraction | Unlicense / GPL-3.0 |
| [FFmpeg](https://ffmpeg.org/) | Merging audio and video, MP3 conversion | LGPL-2.1+ / GPL |
| Jetpack Compose, Room, WebKit and Kotlin Coroutines | UI, storage, browser and concurrency | Apache-2.0 |
| [Mister Download Manager](https://github.com/anefzaoui/misterdownloadmanager) | Browser link capture script and file-type list (adapted) | GPL-3.0-or-later |
| Google Sans Flex | App typography (variable weight, roundedness, optical size and grade) | [OFL-1.1](app/src/main/assets/licenses/GoogleSansFlex-OFL.txt) |

Copyright notices and details are in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## License

Getter is free software under the [GNU General Public License v3.0](LICENSE). You can use, study, change and share it. Any version you distribute must also be open source under GPL-3.0, keep the original copyright notices, and credit this project.
