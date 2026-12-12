# FreeLLMAPI for Android — 2.0.0 (standalone)

Now the whole stack lives in the APK: **Node.js runtime + FreeLLMAPI server + SQLite + dashboard**. No Termux, no PC, no setup commands.

## What changed

- **Embedded Node.js 24 runtime** (`lib/arm64-v8a/libnode.so` with OpenSSL, ICU, c-ares, SQLite and libc++), executed from the app's native library directory.
- **Embedded server + dashboard** in `assets/payload.zip`, extracted on first launch.
- **On-device SQLite** via Node's built-in `node:sqlite` (the upstream Android path).
- **Encryption key** generated on first launch and kept in SharedPreferences.
- **Boot screen** with live progress, retry, server URL override and a **copyable server log viewer** (⋮ → Server logs).
- Fixed version metadata (2 / 2.0.0) so updates install over old builds.
- Signed v2 + v3 with the same key as 1.0.0.

## Install

1. Download `FreeLLMAPI-2.0.0.apk`.
2. Allow install from unknown sources.
3. Open — first launch extracts ~27 MB / 2,100 files (10–30 s), then the dashboard loads on `http://127.0.0.1:3001`.

First-run setup code, if asked, is in **⋮ → Server logs** (`First-run setup code:`).

## API

The phone is the server:

```bash
curl http://127.0.0.1:3001/v1/models -H "Authorization: Bearer <unified key>"
```

Key lives on the dashboard's Keys page.

## Notes

- 40 MB APK, arm64 only, Android 7.0+ (minSdk 24, targetSdk 34)
- APK SHA-256: `0bdf75fbc457c081d539a218088c931b94a55c348ca58b9aa65846b51475936c`
- Unofficial personal build. FreeLLMAPI is MIT © Tashfeen Ahmed. Node.js is MIT.
