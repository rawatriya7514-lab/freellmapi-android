# FreeLLMAPI for Android

Unofficial Android client for a **self-hosted [FreeLLMAPI](https://github.com/tashfeenahmed/freellmapi)** instance.

FreeLLMAPI is a web dashboard served by its own Node server. This project wraps that dashboard in a native Android WebView so you get a real app icon, persistent login, file uploads, downloads and back navigation — while the server keeps running in Termux on the same phone (or anywhere on your LAN).

```
┌────────────────────┐        HTTP         ┌──────────────────────────┐
│  FreeLLMAPI APK    │  ───────────────▶   │  FreeLLMAPI server       │
│  (WebView shell)   │   127.0.0.1:3001    │  Termux / laptop / NAS   │
└────────────────────┘                     └──────────────────────────┘
```

## Features

- Full FreeLLMAPI dashboard (models, keys, playground, usage) in a native app window
- Persistent cookies + localStorage, so you stay signed in
- Configurable server URL (localhost, LAN IP, or a remote host)
- File uploads (keys import, attachments) via the Android file picker
- Downloads go to `Downloads/` through the system DownloadManager
- External links open in your browser, back button walks the app history
- Microphone permission passthrough for the playground dictation feature
- Dark UI that matches the FreeLLMAPI brand, adaptive launcher icon
- No analytics, no ads, no network calls of its own

## Requirements

- Android 7.0 (API 24) or newer
- A running FreeLLMAPI server — see the [Termux guide](https://github.com/tashfeenahmed/freellmapi/blob/main/docs/en/install/02-android-termux.md)

```bash
pkg install -y nodejs-lts git
git clone https://github.com/tashfeenahmed/freellmapi.git
cd freellmapi
npm install --no-audit --no-fund
npm run dev
```

## Install

1. Download the APK from [Releases](../../releases/latest).
2. Allow install from unknown sources when prompted.
3. Open the app. With the server running in Termux, the default `http://127.0.0.1:3001` just works.

If your server runs elsewhere, open the menu (⋮) → **Server URL** and enter it, e.g. `http://192.168.1.20:3001`.

> The first launch shows a connection screen with a **Retry** button until the server is reachable. That is expected — the APK is only the client.

## Build from source

Everything is built on-device in Termux, no Gradle and no Android Studio:

```bash
pkg install -y openjdk-21 rsvg-convert aapt2 apksigner d8 zip
# plus an Android SDK with platform 35 and build-tools 34.0.0
# (create ~/android-sdk or export ANDROID_HOME)

git clone https://github.com/rawatriya7514-lab/freellmapi-android.git
cd freellmapi-android
./build.sh
# -> build/FreeLLMAPI-1.0.0.apk
```

`build.sh` runs `aapt2` (resources) → `javac` (Java 8 target) → `d8` (dex) → `apksigner` (v2/v3 signature). Icons are rasterised from `icons/*.svg` by `scripts/make_icons.py`.

The release APK is signed with a local keystore at `~/.freellmapi-keystore/release.jks`. Builds signed with a different key cannot be installed over an existing install — uninstall first.

## Project layout

```
AndroidManifest.xml          app manifest (INTERNET, cleartext for LAN/localhost)
java/…/MainActivity.java     WebView shell, settings, uploads, downloads
res/                         layout, dark theme, strings, launcher icons
icons/                       SVG sources for the brand icon
scripts/make_icons.py        SVG → mipmap-*/ rasters
build.sh                     the whole build pipeline
```

## Disclaimer

This is a personal, unofficial build. The FreeLLMAPI name, logo and dashboard belong to the [FreeLLMAPI project](https://github.com/tashfeenahmed/freellmapi) (MIT). This wrapper code is MIT as well — see [LICENSE](LICENSE). No keys or data leave your device except to the server you configure.
