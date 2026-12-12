<div align="center">

<img src="repo-assets/hero.png" alt="FreeLLMAPI for Android — the whole LLM API stack inside one APK" width="100%">

# FreeLLMAPI for Android — standalone APK

**10.1 billion tokens per month. 87 free LLM providers. 1,313 free model endpoints. One OpenAI-compatible endpoint — running on your phone. Node.js 24 and the complete dashboard inside one APK. No Termux, no PC, no Docker, no root.**

[![Release](https://img.shields.io/github/v/release/rawatriya7514-lab/freellmapi-android?style=flat&logo=github&color=7C5CFF)](../../releases/latest)
[![Downloads](https://img.shields.io/github/downloads/rawatriya7514-lab/freellmapi-android/total?style=flat&logo=github&color=22D3EE)](../../releases)
[![License: MIT](https://img.shields.io/badge/License-MIT-86EFAC.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-7.0%2B%20arm64-3DDC84?logo=android&logoColor=white)](#requirements)
[![Stars](https://img.shields.io/github/stars/rawatriya7514-lab/freellmapi-android?style=flat&logo=github&color=yellow)](../../stargazers)

**[⬇ Download the APK](../../releases/latest)** · **[Website](https://rawatriya7514-lab.github.io/freellmapi-android/)** · **[How it works](#how-it-works)** · **[FAQ](#faq)** · **[Build from source](#build-from-source)**

</div>

---

## What is this?

This is **FreeLLMAPI packaged as a standalone Android app**. The APK contains a
Node.js 24 runtime, the FreeLLMAPI server, its SQLite database and the full React
dashboard. On first launch everything is extracted into the app's private storage,
the server starts on `http://127.0.0.1:3001`, and the dashboard opens in a WebView.

In plain terms: **your phone becomes the server**. You get the same dashboard,
OpenAI-compatible `/v1` API, model catalog, key vault, usage tracking and
playground that the upstream project serves from Docker or a PC — running
entirely on the device. LLM requests go straight from your phone to the free
providers you configure; the only third-party traffic is the Google Mobile Ads
banner and interstitial.

> FreeLLMAPI aggregates free tiers from dozens of providers behind one
> OpenAI-compatible endpoint. The upstream project currently reports **87 free
> providers** and **1,313 free model endpoints**, with smart routing and
> automatic failover. This repository only packages that stack for Android.

## Why this build?

| | **This APK** | Termux guide | Docker / PC | Official Play app |
| --- | --- | --- | --- | --- |
| Setup | Install APK, open | `pkg install`, `npm install` | Docker host + compose | Install APK |
| Needs a PC | **No** | No | **Yes** | No |
| Full web dashboard | **Yes** | Yes | Yes | Native chat UI |
| OpenAI-compatible API on the phone | **Yes, free** | Yes | Yes | Premium feature |
| Root required | **No** | No | No | No |
| Cost | **Free (MIT)** | Free | Free | Free chat / paid API |
| Start every time | **One tap** | Manual command | Container | App |

- The **[Termux guide](https://github.com/tashfeenahmed/freellmapi/blob/main/docs/en/install/02-android-termux.md)**
  is experimental, needs ~1 GB free and an `npm install` on the phone.
- The **official Play Store app** is a polished native chat client; its
  "phone as an API server" mode is part of Premium.
- **This APK** is the self-hosted web stack in a box: full dashboard and API,
  no premium gate, no terminal.

## Features

- **One-tap FreeLLMAPI server on Android** — Node.js starts with the app, stops when you leave.
- **87 free LLM providers, one endpoint** — OpenAI-compatible `POST /v1/chat/completions`, plus embeddings, images and audio where the upstream supports them.
- **Smart routing + failover** — automatically picks a model with quota left and retries the next provider on rate limits.
- **Encrypted key vault** — provider keys are encrypted at rest; the encryption key is generated on first launch and never leaves the device.
- **Full dashboard** — Models, Keys, Usage, Playground, logs and settings, served locally.
- **On-device SQLite** — `node:sqlite`, no native database build, database survives updates.
- **No root, no Termux, no PC, no Docker** — a normal APK install (sideload).
- **Works with any Android LLM client** — point apps on the same phone at `http://127.0.0.1:3001/v1`.
- **Server URL override** — switch the WebView to a remote Termux/PC instance if you prefer.
- **Copyable server logs** — `⋮ → Server logs`, for debugging without ADB.
- **Ad-supported builds** — a small Google Mobile Ads banner and one interstitial
  per session keep the APK free; LLM traffic and provider keys never touch the
  ads SDK.

## Install

1. Download **`FreeLLMAPI-2.1.0.apk`** from [Releases](../../releases/latest).
2. Allow "install unknown apps" for your browser or file manager.
3. Open the app. First launch extracts ~2,700 files (10–30 s); later launches boot in 1–3 s.
4. The dashboard opens on `http://127.0.0.1:3001`. If it asks for a setup code,
   open **⋮ → Server logs** and copy the line `First-run setup code: …`.
5. Add your free provider keys on the **Keys** page, or keep the keyless providers.

> **Requirements:** Android 7.0+ (minSdk 24), **arm64-v8a** (every current phone),
> ~120 MB free storage for the extracted runtime. The APK itself is ~43 MB.

## Use the API

The embedded server listens on `127.0.0.1:3001` only — other apps on the same
phone can use it, the network cannot. Grab the unified key from the dashboard's
**Keys** page:

```bash
curl http://127.0.0.1:3001/v1/models \
  -H "Authorization: Bearer $FREEAPI_KEY"

curl http://127.0.0.1:3001/v1/chat/completions \
  -H "Authorization: Bearer $FREEAPI_KEY" \
  -H "Content-Type: application/json" \
  -d '{"model":"auto","messages":[{"role":"user","content":"Explain Android W^X in one line."}]}'
```

Python (OpenAI SDK):

```python
from openai import OpenAI
client = OpenAI(base_url="http://127.0.0.1:3001/v1", api_key="sk-…")
print(client.chat.completions.create(
    model="auto",
    messages=[{"role": "user", "content": "hi"}],
).choices[0].message.content)
```

## Works with your tools

Anything that speaks the OpenAI protocol can point at the local endpoint —
coding agents, chat frontends, SDKs. Copy the unified key from the dashboard's
**Keys** page and set **base URL** to `http://127.0.0.1:3001/v1`:

| Tool | Where to set it |
| --- | --- |
| **Cursor** | Settings → Models → OpenAI-compatible override |
| **Cline / Roo Code** | Provider: "OpenAI Compatible" in VS Code settings |
| **SillyTavern** | API → Chat Completion → Custom (OpenAI-compatible) |
| **Open WebUI** | Settings → Connections → OpenAI API |
| **LangChain** | `ChatOpenAI(base_url="http://127.0.0.1:3001/v1", api_key=…)` |
| **Python / Node OpenAI SDK** | `OpenAI(base_url="http://127.0.0.1:3001/v1", api_key=…)` |
| **Any app on the phone** | Loopback `127.0.0.1:3001` is reachable from every app |

## How it works

```
┌─────────────────────────────────────────────────────┐
│                    FreeLLMAPI APK                   │
│                                                     │
│  WebView ── http://127.0.0.1:3001 ──┐               │
│                                     ▼               │
│  lib/arm64-v8a/libnode.so  →  FreeLLMAPI server     │
│  (Node 24 + OpenSSL, ICU,           │               │
│   SQLite, c-ares, libc++)           ▼               │
│                              node:sqlite database   │
│                              filesDir/app/data      │
└─────────────────────────────────────────────────────┘
```

1. The APK ships Node and the built server/dashboard as `assets/payload.zip`.
2. `ServerManager` extracts the payload once (versioned marker), generates a
   64-hex `ENCRYPTION_KEY` in SharedPreferences, and executes
   `libnode.so server/dist/index.js`.
3. Node runs from `nativeLibraryDir` — the only location Android 10+ still
   allows an app to execute binaries from (mode `755` per AOSP), so no root and
   no `exec` from writable storage.
4. The app waits for port 3001 and loads the dashboard. `⋮` has reload, server
   URL, external browser and logs.

## FAQ

### Is there a FreeLLMAPI APK for Android?

Yes. This repository ships a standalone APK that contains the complete
FreeLLMAPI server and dashboard, not just a remote client. Download it from
[Releases](../../releases/latest).

### Can I run FreeLLMAPI on Android without Termux?

Yes — that is exactly what this build is for. The Node.js runtime, server and
dashboard are inside the APK, so there is no `pkg install`, no `npm install` and
no terminal. Install the APK and open it.

### Is this the official FreeLLMAPI app?

No. This is an **unofficial, MIT-licensed packaging** of the open-source
[FreeLLMAPI](https://github.com/tashfeenahmed/freellmapi) server by Tashfeen
Ahmed. The official Android app on Google Play is a separate native chat client.
This build is for people who want the full self-hosted dashboard and API on the
phone with no premium gate.

### Do I need root, a PC, Docker or a server?

No. No root, no PC, no Docker, no VPS. A normal sideloaded APK is enough. The
phone does all the work.

### Which models and providers does it support?

The upstream catalog — currently about **87 free providers** and **1,313 free
model endpoints**, including Google AI Studio (Gemini), OpenRouter free models,
Groq, Cerebras, Mistral AI, GitHub Models, Hugging Face, SambaNova, Cohere,
Cloudflare Workers AI and NVIDIA NIM, plus any custom OpenAI-compatible
endpoint you add. The router picks a model with quota left and fails over
automatically — 10.1 billion free tokens per month behind one local `/v1`.

### Is it really free?

Yes. The app is free and MIT-licensed. The upstream project also has a paid
premium feed for earlier catalog access, but this build does not require it and
contains no paywall.

### Where are my API keys stored?

Provider keys are encrypted in the on-device SQLite database. The encryption key
is generated on first launch and kept in the app's private SharedPreferences.
Keys are sent only to the providers you configure — the API path has no
analytics and no third-party relay (ads load separately through Google Mobile
Ads).

### Can my laptop use the phone's API over Wi-Fi?

Not by default: the server binds `127.0.0.1` on purpose, because the dashboard
can export keys. For LAN access, use the upstream Termux guide with
`HOST=0.0.0.0`, or point this app's WebView at that remote server via
**⋮ → Server URL**.

### Why is the APK 43 MB?

It contains a full Node.js 24 runtime (`libnode.so` + OpenSSL, ICU, SQLite,
c-ares, libc++) and the built dashboard. After installation the extracted app is
~130 MB. There is no download-on-first-run trick.

### Which Android versions and devices are supported?

Android 7.0 and newer on **arm64-v8a** devices (essentially every phone since
2017). Some Android 15+ devices with 16 KB memory pages may reject the 4 KB
aligned runtime — see [Limitations](#limitations).

### How do I update?

Install the newer APK over the old one. All releases use the same signing key and
the database is preserved. If you switch to a build signed with a different key,
uninstall first.

### Does the app show ads?

Yes, since 2.1.0. A Google Mobile Ads banner sits at the bottom of the
dashboard and one interstitial is shown per app session. Ads are loaded by
Google Play services and are independent of the local API: requests to
`127.0.0.1:3001` never go through the ads SDK, and provider keys are never sent
to Google. If you build from source, `scripts/fetch-admob.sh` downloads the
pinned SDK (SHA-256 verified); the MIT-licensed source itself does not include
Google's proprietary SDK.

### Is it safe to install?

The full source is in this repository, including the build scripts that assemble
the payload and patch the runtime. You can rebuild the APK yourself and compare
the SHA-256 published in each release. No analytics of our own, no background
service beyond the local server. The only third-party SDK is Google Mobile Ads
(a banner and one interstitial per session, see the FAQ).

## Limitations

- **arm64-v8a only** — the bundled runtime is 64-bit ARM.
- **Android 7.0+** — minSdk 24, targetSdk 34.
- **First launch is slow** (~2,700 files), later launches are 1–3 s.
- **Local only** — the server binds `127.0.0.1`; use Termux for LAN mode.
- **Lifetime of the app process** — swiping the app away stops the server.
- **16 KB page kernels** (some Android 15+ devices) may refuse the 4 KB-aligned
  Termux runtime.
- **Unofficial** — issues about the packaging belong here, not upstream.

## Build from source

Everything builds on-device in Termux — no Gradle, no Android Studio.

```bash
# 0. Prereqs
pkg install nodejs-lts git patchelf rsvg-convert zip unzip openjdk-17

# 1. Build the upstream dashboard + server
git clone https://github.com/tashfeenahmed/freellmapi.git ~/freellmapi
cd ~/freellmapi
npm install --omit=optional --ignore-scripts --no-audit --no-fund
npm i --no-save @rolldown/binding-android-arm64@1.2.5 \
  @tailwindcss/oxide-android-arm64@4.3.0 @esbuild/android-arm64@0.28.2
(cd client && node ../node_modules/typescript/bin/tsc -b && \
  node ../node_modules/vite/bin/vite.js build)
(cd server && node ../node_modules/typescript/bin/tsc -p tsconfig.json)

# 2. Package the APK
git clone https://github.com/rawatriya7514-lab/freellmapi-android.git
cd freellmapi-android
./scripts/make-native-runtime.sh   # Termux node -> lib/arm64-v8a/lib*.so (patchelf)
./scripts/make-payload.sh          # server + dashboard + prod deps -> assets/payload.zip
./build.sh                         # aapt2 -> javac -> d8 -> apksigner
```

`build.sh` needs an Android SDK with `platforms/android-35` and
`build-tools/34.0.0`, plus the signing keystore at
`~/.freellmapi-keystore/release.jks` (or set `KS_PASS` and edit the path).

## SEO / AI discovery

This repository is written to be found by both search engines and AI assistants:
facts are stated directly, the FAQ answers real questions, and
[`llms.txt`](llms.txt) gives language models a compact, citable summary. If you
write about it, link to the release page and mention "FreeLLMAPI Android APK" or
"run FreeLLMAPI without Termux" — those are the phrases people actually search.

**Keywords:** FreeLLMAPI Android, FreeLLMAPI APK, FreeLLMAPI without Termux,
FreeLLMAPI on phone, free LLM API Android, OpenAI-compatible API Android,
self-hosted LLM gateway Android, run LLM API on Android, free AI API no credit
card, 87 free LLM providers, Node.js on Android, on-device AI gateway.

## Credits

- [FreeLLMAPI](https://github.com/tashfeenahmed/freellmapi) — server, dashboard,
  catalog, docs. MIT © Tashfeen Ahmed.
- [Node.js](https://nodejs.org/) — runtime. MIT.
- [REA](https://github.com/morluto/rea) — used to inspect the built APK's
  manifest and resources before release. MIT.

This packaging is unofficial and MIT-licensed too — see [LICENSE](LICENSE).
