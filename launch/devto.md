# dev.to article

**Title**

> How I put a Node.js LLM API server inside a 43 MB Android APK

**Tags:** android, node, opensource, ai

**Stats line (use verbatim):**

> **10.1 billion tokens per month. 87 free LLM providers. 1,313 free model endpoints. One OpenAI-compatible endpoint.**

**Cover:** `repo-assets/hero.png`

---

> **10.1 billion tokens per month. 87 free LLM providers. 1,313 free model endpoints. One OpenAI-compatible endpoint.**

FreeLLMAPI is an open-source project that aggregates free LLM provider tiers
behind a single OpenAI-compatible `/v1` endpoint. It is usually deployed with
Docker, run as a desktop app, or installed through an experimental Termux guide
on Android.

I wanted the full web dashboard on a phone without opening a terminal. So I
packaged the entire stack — Node.js 24, the Express server, the React dashboard
and SQLite — into one APK. This is a write-up of the parts that were not obvious.

## The constraint: Android won't let you exec a binary

Since Android 10, apps cannot execute binaries from their writable data
directory. This is the W^X policy: writable memory cannot be executable. Termux
gets around it by running from its own prefix with an Android 7 target SDK
workaround; a normal app has no such luxury.

There is exactly one place an app may execute code from: the **native library
directory**, populated at install time from `lib/<abi>/` inside the APK. And the
installer only extracts files whose names match `lib*.so`.

So the plan becomes:

1. Ship the Node binary as `lib/arm64-v8a/libnode.so`.
2. Rename every shared library it needs to `lib*.so` too.
3. Rewrite their `SONAME` and Node's `NEEDED` entries to the new names.
4. Set `RUNPATH=$ORIGIN` so the loader finds its siblings.
5. `exec` it from `nativeLibraryDir`.

`patchelf` does steps 3 and 4:

```bash
patchelf --replace-needed libcrypto.so.3 libcrypto.so libnode.so
patchelf --replace-needed libssl.so.3    libssl.so    libnode.so
patchelf --replace-needed libicuuc.so.79 libicuuc.so libnode.so
patchelf --set-soname libcrypto.so libcrypto.so
patchelf --set-rpath '$ORIGIN' libnode.so
```

One detail worth knowing: AOSP's `NativeLibraryHelper` chmods extracted native
libraries to `755`, so the runtime is executable without any extra step. If that
were `644`, the whole approach would fail.

## SQLite without a native build

The upstream server prefers `better-sqlite3` but already falls back to Node's
built-in `node:sqlite` when the platform is Android. That fallback is the reason
this packaging is possible at all: no node-gyp, no NDK, no prebuilt binary per
Node version.

The database lives in the app's private files directory and survives updates.

## Packaging the server and dashboard

The payload is just the built output:

```
assets/payload.zip
├── server/dist        # compiled Express server
├── client/dist        # Vite build of the React dashboard
└── node_modules       # production deps only
```

On first launch the app extracts it once (a version marker avoids re-extracting),
generates a 64-character `ENCRYPTION_KEY`, and writes it to SharedPreferences.
Then it starts:

```java
new ProcessBuilder(node.getAbsolutePath(), "server/dist/index.js")
    .directory(appDir)
    .redirectErrorStream(true)
    .start();
```

Two practical issues:

- `ProcessBuilder.Redirect.appendTo(file)` is API 26+, but the app supports
  Android 7 (API 24). Pump stdout/stderr manually into `server.log` instead.
- The dashboard is served by Express with an SPA fallback via `res.sendFile`.
  Express's `send` rejects paths containing dot-segments (dotfile protection), so
  testing under `~/.cache/...` returns 404 while the exact same build works under
  a clean path. Production paths are dot-free, but it cost an hour.

## The result

A 43 MB APK that boots Node on `127.0.0.1:3001`, loads the real dashboard in a
WebView, and exposes the real OpenAI-compatible API to other apps on the phone.
First launch extracts ~2,700 files (10–30 s); later launches take 1–3 s.

Limitations: arm64 only, Android 7+, local-only by design, and it is an
unofficial MIT build of the upstream project — not the official Play Store app.

Repo: https://github.com/rawatriya7514-lab/freellmapi-android

If you build something similar, the two things to remember are: `lib*.so` is not
a naming convention, it is the entry ticket to `exec`; and `node:sqlite` is the
cheapest database on Android.
