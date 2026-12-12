# FreeLLMAPI for Android — 2.1.0 (standalone APK, ad-supported)

![FreeLLMAPI for Android — the whole LLM API stack inside one APK](https://raw.githubusercontent.com/rawatriya7514-lab/freellmapi-android/main/repo-assets/hero.png)

**10.1 billion tokens per month. 87 free LLM providers. 1,313 free model endpoints. One OpenAI-compatible endpoint — running on your phone.**

The complete FreeLLMAPI server in one APK: Node.js 24, 87 free providers, SQLite and the full React dashboard. **No Termux, no PC, no Docker, no root.**

## New in 2.1.0

- **Google Mobile Ads** — a 320×50 banner at the bottom of the dashboard plus one interstitial per app session.
  - App ID: `ca-app-pub-7925407604309207~4833017983`
  - Banner: `ca-app-pub-7925407604309207/1709382389`
  - Interstitial: `ca-app-pub-7925407604309207/7834585849`
- **Ads never touch your LLM traffic** — the server still listens on `127.0.0.1:3001`, provider keys stay in the encrypted vault and are only sent to the providers you configure. The ads SDK is not in the request path.
- **Same standalone stack** — Node.js 24.22.3, FreeLLMAPI server, dashboard, on-device SQLite. The database survives updates.
- **Reproducible build** — `scripts/fetch-admob.sh` downloads the pinned Google Mobile Ads Lite 23.6.0 dependency graph with SHA-256 verification; `build.sh` merges the AAR resources, generates the library `R` classes and dexes everything without Gradle.

## Install

1. Download **`FreeLLMAPI-2.1.0.apk`**.
2. Allow "install unknown apps" for your browser or file manager.
3. Open the app. First launch extracts ~2,700 files (10–30 s); later launches take 1–3 s.
4. The dashboard opens on `http://127.0.0.1:3001`. The first-run setup code, if asked, is in **⋮ → Server logs**.

Updates from 2.0.x install over the top: same signing key, `versionCode 4`.

## Verify

- Size: **44,856,930 bytes** (~43 MB)
- SHA-256: `8356573e1ee6ecc6d9bd904ba6f1f00a86f8c87ef1f640a602b86fa428ddfd79`
- Signature: same release key as 2.0.0 / 2.0.1, `CN=FreeLLMAPI Android`

## Ads and privacy

The banner and interstitial are served by Google Mobile Ads through Google Play services. The local API does not use the ads SDK, and provider keys are never sent to Google. The MIT-licensed source in this repository does not include Google's proprietary SDK — it is downloaded at build time by `scripts/fetch-admob.sh`.

## Requirements

- Android 7.0+ (minSdk 24), **arm64-v8a**
- ~120 MB free storage for the extracted runtime
- A device with Google Play services for ads; without them the app still runs, ads simply do not load
