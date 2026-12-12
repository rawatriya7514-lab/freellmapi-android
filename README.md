# FreeLLMAPI for Android — standalone

**The whole FreeLLMAPI stack inside one APK.** Node.js runtime, the FreeLLMAPI
server, its SQLite database and the full dashboard — no Termux, no PC, no
`npm run dev`. Install, open, done.

```
┌──────────────────────────────────────────────┐
│                 FreeLLMAPI APK               │
│                                              │
│  WebView (dashboard)                         │
│        │  http://127.0.0.1:3001              │
│  Node.js runtime  ──  Express server         │
│        │                 │                   │
│        └──  SQLite (node:sqlite)             │
└──────────────────────────────────────────────┘
```

## What's inside

| Piece | How it ships |
| --- | --- |
| Node.js 24 (aarch64) | `lib/arm64-v8a/libnode.so` + OpenSSL, ICU, c-ares, SQLite, libc++ |
| FreeLLMAPI server | `assets/payload.zip` → extracted to `filesDir/app/server` |
| Dashboard (React SPA) | prebuilt `client/dist`, served by the same server |
| Database | `node:sqlite`, stored in `filesDir/app/data/freeapi.db` |
| Encryption key | generated on first launch, kept in SharedPreferences |

On launch the app extracts the payload once, generates an `ENCRYPTION_KEY`,
executes Node from the app's native library directory (the one place Android 10+
still allows `exec`), waits for port 3001 and loads the dashboard. The API and
dashboard are the upstream ones — same models, keys, playground, usage pages.

## Features

- **Zero setup** — no external server, no account on someone else's host
- Full dashboard and OpenAI-compatible API on `http://127.0.0.1:3001/v1`
- Persistent login, uploads, downloads, blob exports (keys backup)
- Microphone passthrough for playground dictation
- Server URL override (⋮ → Server URL) for pointing at a remote Termux/PC instance instead
- In-app server logs (⋮ → Server logs), copyable for bug reports
- Dark branded UI, adaptive icon, tablet friendly

## Install

1. Grab `FreeLLMAPI-2.0.1.apk` from [Releases](../../releases/latest).
2. Allow "install unknown apps" for your browser or file manager.
3. Open the app. First launch takes 10–30 s while the payload is extracted.
4. The dashboard opens on `http://127.0.0.1:3001`. The first-run setup code, if
   the dashboard asks for one, is in **⋮ → Server logs** (`First-run setup code:`).

> arm64 only (every current phone). First launch needs ~120 MB free for the
> extracted runtime; the APK itself is ~40 MB.

## Using the API from other apps on the phone

The embedded server listens on `127.0.0.1:3001` only. Any app on the same phone
can use it as an OpenAI-compatible endpoint:

```bash
curl http://127.0.0.1:3001/v1/models
curl http://127.0.0.1:3001/v1/chat/completions \
  -H "Authorization: Bearer <your unified key>" \
  -H "Content-Type: application/json" \
  -d '{"model":"auto","messages":[{"role":"user","content":"hi"}]}'
```

The unified key is on the dashboard's **Keys** page. Traffic stays on the device.

## Build from source

All on-device, no Gradle and no Android Studio:

```bash
# 1. Build the web dashboard
cd freellmapi
npm install --omit=optional --ignore-scripts
npm i --no-save @rolldown/binding-android-arm64@1.2.5 \
  @tailwindcss/oxide-android-arm64@4.3.0 @esbuild/android-arm64@0.28.2
(cd client && node ../node_modules/typescript/bin/tsc -b && \
  node ../node_modules/vite/bin/vite.js build)
(cd server && node ../node_modules/typescript/bin/tsc -p tsconfig.json)

# 2. Node runtime + payload
./scripts/make-native-runtime.sh   # Termux node -> lib/arm64-v8a/lib*.so
./scripts/make-payload.sh          # -> assets/payload.zip

# 3. Build + sign the APK
cd freellmapi-android
./build.sh          # -> build/FreeLLMAPI-2.0.0.apk
```

`build.sh` runs `aapt2` → `javac` → `d8` → `apksigner`, adds
`assets/payload.zip` and the patched Node runtime under `lib/arm64-v8a/`.

The release APK is signed with a local keystore at
`~/.freellmapi-keystore/release.jks`. A build signed with any other key cannot
update an existing install — uninstall first.

## Limitations

- **arm64-v8a only.** The runtime is built for 64-bit ARM devices.
- **First launch is slow** (payload extraction); later launches take 1–3 s to boot Node.
- Node runs as a child process while the app is alive; swiping the app away stops the server.
- 16 KB-page kernels (some Android 15+ devices) may refuse the 4 KB-aligned Termux runtime.
- iOS/desktop remain the upstream project's job.

## Credits

[FreeLLMAPI](https://github.com/tashfeenahmed/freellmapi) (MIT) by Tashfeen Ahmed
— server, dashboard, catalog. Node.js (MIT). This packaging is unofficial and
MIT too, see [LICENSE](LICENSE). REA (MIT) was used to inspect the built APK's
manifest and resources before release.
