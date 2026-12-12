# Reddit

One subreddit per day. Read the rules of each before posting — some require
flair, some restrict self-promotion to weekly threads. Always disclose that this
is an unofficial packaging and that the upstream project is MIT.

Use this exact line somewhere in every post:

> **10.1 billion tokens per month. 87 free LLM providers. 1,313 free model endpoints. One OpenAI-compatible endpoint.**

---

## r/selfhosted

**Title**

> I put FreeLLMAPI (Node + server + dashboard) inside a single Android APK — no Termux, no PC

**Body**

FreeLLMAPI aggregates dozens of free LLM providers behind one OpenAI-compatible
`/v1` endpoint. The usual options are Docker, a desktop app, or an experimental
Termux setup that needs `npm install` on the phone.

I wanted the full web dashboard on a phone with zero terminal work, so I built a
standalone APK. It ships a Node.js 24 runtime as `lib/arm64-v8a/libnode.so` (the
only place Android 10+ still allows `exec`), the built server and dashboard as
`assets/payload.zip`, and uses Node's built-in `node:sqlite`.

On first launch it extracts ~2,700 files to the app's private storage, generates
an encryption key, starts the server on `127.0.0.1:3001`, and opens the
dashboard. Everything stays on the phone; no third-party host.

What you get: full dashboard (models, keys, usage, playground), OpenAI-compatible
API, encrypted keys, routing/failover, persistent DB across updates.

Caveats: arm64 only, Android 7+, ~43 MB APK, first launch 10–30 s, local-only
(`127.0.0.1`), and it is an **unofficial MIT packaging** — not the official Play
Store app.

Repo + APK: https://github.com/rawatriya7514-lab/freellmapi-android

Feedback welcome, especially from people who tried the Termux route.

---

## r/LocalLLaMA

**Title**

> FreeLLMAPI on Android without Termux: Node runtime + 87 free providers in one APK

**Body**

The upstream FreeLLMAPI project (~65k stars) routes free tiers from ~87 providers
behind one `/v1` endpoint. Getting it running on Android used to mean Termux,
F-Droid, `npm install`, and ~1 GB of storage.

I packaged the whole thing into an APK instead: Node 24, the server, the React
dashboard, SQLite. It boots on `127.0.0.1:3001` and you use the normal dashboard.

Technical bit people here might like: Android 10+ blocks `exec` from app data, so
the runtime is shipped as `libnode.so` with `patchelf`-rewritten `NEEDED`/`SONAME`
entries and executed from `nativeLibraryDir`. Database is `node:sqlite`, so no
`better-sqlite3` build.

Works with any local client by pointing it at `http://127.0.0.1:3001/v1`.
Arm64 only, Android 7+, local-only by design.

Repo: https://github.com/rawatriya7514-lab/freellmapi-android

Not affiliated with upstream — MIT packaging of their server.

---

## r/androidapps

**Title**

> FreeLLMAPI — run an OpenAI-compatible LLM API server on your phone (43 MB APK, no root)

**Body**

This is a standalone APK that runs the FreeLLMAPI server and dashboard on-device.
No root, no Termux, no PC. Open the app, wait for the local server to boot, and
the full dashboard loads.

- 87 free LLM providers behind one `/v1` endpoint
- Smart routing + failover, encrypted API keys
- Dashboard with models, keys, usage and playground
- Data stays on the phone; API is local only (`127.0.0.1:3001`)
- Android 7+, arm64, ~43 MB

It is an unofficial MIT build of the open-source FreeLLMAPI project (the official
Play Store app is a different, native chat client).

APK: https://github.com/rawatriya7514-lab/freellmapi-android/releases/latest

---

## r/termux

**Title**

> I turned my FreeLLMAPI Termux setup into a standalone APK — here's what broke and how

**Body**

I ran FreeLLMAPI in Termux for a while. It works, but it needs Node, `npm install`,
~1 GB, and a manual `npm run dev` every time. So I packaged the built server into
an APK with a bundled Node runtime.

Things that bit me, in case anyone else tries:

- Android 10+ blocks `exec` from `$HOME` / app data. The only allowed location is
  `nativeLibraryDir`, and the installer only extracts `lib*.so`. So `node` ships
  as `libnode.so`.
- Every shared library needs its `SONAME` and the runtime's `NEEDED` entries
  rewritten with `patchelf`, plus `RUNPATH=$ORIGIN`.
- `better-sqlite3` is a dead end on Android; upstream already falls back to
  `node:sqlite`.
- `ProcessBuilder.Redirect` is API 26+, so stdout/stderr pumping has to be manual
  for minSdk 24.
- `sendFile` (Express static fallback) rejects paths containing dot-segments —
  harmless in production, confusing when testing under `~/.cache`.

Arm64 only, Android 7+, local-only. Repo and APK:
https://github.com/rawatriya7514-lab/freellmapi-android
