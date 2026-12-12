# FreeLLMAPI for Android — 2.0.1 (standalone APK)

![FreeLLMAPI for Android — the whole LLM API stack inside one APK](https://raw.githubusercontent.com/rawatriya7514-lab/freellmapi-android/main/repo-assets/hero.png)

**FreeLLMAPI APK for Android** — Node.js 24, 87 free LLM providers and the full dashboard inside one 40 MB APK. No Termux, no PC, no root.

Fixes the crash from 2.0.0 and keeps the whole stack inside the APK: **Node.js runtime + FreeLLMAPI server + SQLite + dashboard**. No Termux, no PC, no setup commands.

## Fixed

- **`ERR_MODULE_NOT_FOUND: …/server/dist/docs/openapi.js`** — the payload pruner was deleting the server's compiled `docs/` folder (it is real runtime code used by the `/v1/docs` route, not documentation). Pruning is now limited to `node_modules` (docs/tests/maps/types) plus `.d.ts`/`.map` in `server/dist`, never `.js`.
- Verified by extracting **the payload from this exact APK**, running it with the shipped `libnode.so` and checking `/`, `/docs`, `/v1/docs`, `/v1/openapi.json`, `/keys`, `/v1/models` (401 as expected) and the hashed dashboard bundle (200).

## What's inside

| Piece | How it ships |
| --- | --- |
| Node.js 24 (aarch64) | `lib/arm64-v8a/libnode.so` + OpenSSL, ICU, SQLite, c-ares, libc++ |
| FreeLLMAPI server | `assets/payload.zip` → extracted once to `filesDir/app/server` |
| Dashboard (React SPA) | prebuilt `client/dist`, served by the same server |
| Database | `node:sqlite` → `filesDir/app/data/freeapi.db` |
| Encryption key | generated on first launch, kept in SharedPreferences |

## Install

1. Download `FreeLLMAPI-2.0.1.apk`.
2. Allow install from unknown sources.
3. Open — first launch extracts ~2,700 files (10–30 s), then the dashboard loads on `http://127.0.0.1:3001`.

First-run setup code, if asked, is in **⋮ → Server logs** (`First-run setup code:`).

If you installed 2.0.0, this updates over it (same signing key, versionCode 3).

## API

```bash
curl http://127.0.0.1:3001/v1/models -H "Authorization: Bearer <unified key>"
```

Key lives on the dashboard's **Keys** page.

## Notes

- 40 MB APK, arm64 only, Android 7.0+ (minSdk 24, targetSdk 34)
- APK SHA-256: `676e445ea229125659db37de8dcef467443f8ed8a0156aca5e15f0cf055c9e9b`
- Unofficial personal build. FreeLLMAPI is MIT © Tashfeen Ahmed. Node.js is MIT.
