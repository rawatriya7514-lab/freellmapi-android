# FreeLLMAPI for Android — 1.0.0

First build of the unofficial Android client for a self-hosted FreeLLMAPI.

## What it is

A native WebView shell for the FreeLLMAPI dashboard. The server still runs in Termux (or on any machine you point it at); this APK gives you a real app icon, persistent login, uploads and downloads.

## Highlights

- Whole dashboard — models, keys, playground, usage — in a native window
- Persistent cookies and localStorage (no re-login every launch)
- Default server `http://127.0.0.1:3001` for the Termux setup; change it from ⋮ → Server URL
- File uploads through the Android picker (key import, playground attachments)
- Downloads via DownloadManager, plus a JS bridge for blob exports (Export keys)
- External links open in the browser, back button walks app history
- Microphone passthrough for playground dictation
- Dark branded UI and adaptive launcher icon

## Install

1. Download `FreeLLMAPI-1.0.0.apk` below.
2. Allow "install unknown apps" for your browser/file manager.
3. Start the server in Termux:

```bash
cd freellmapi
npm run dev
```

4. Open the app and tap **Retry** on the connection screen.

## Notes

- Android 7.0+ (minSdk 24, targetSdk 34)
- Package `com.rawatriya.freellmapi`, signed with v2 + v3 schemes
- SHA-256: `b9e92b3209dc5a8a084f373bfdfe3a59560283a70162715a67ded42032af915f` (also in the .sha256 asset)
- Unofficial personal build. FreeLLMAPI is MIT, © Tashfeen Ahmed.
