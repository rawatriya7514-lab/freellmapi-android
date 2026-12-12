# Show HN

**Title**

> Show HN: FreeLLMAPI server running entirely on an Android phone

**First line of the text:**

> **10.1 billion tokens per month. 87 free LLM providers. 1,313 free model endpoints. One OpenAI-compatible endpoint.**

**URL**

> https://github.com/rawatriya7514-lab/freellmapi-android

**Text**

FreeLLMAPI (https://github.com/tashfeenahmed/freellmapi, ~65k stars) aggregates
free LLM tiers behind one OpenAI-compatible `/v1` endpoint. It normally runs via
Docker, a desktop app, or an experimental Termux setup.

I wanted it on a phone with no terminal, so I packaged the whole stack into one
APK: Node.js 24, the server, the React dashboard and SQLite. Install, open, the
server boots on `127.0.0.1:3001`, and the dashboard loads in a WebView.

The interesting part is how Android lets you execute a runtime at all. Since
Android 10, apps cannot `exec` binaries from writable storage. The one allowed
location is the native library directory, and the installer only extracts files
named `lib*.so`. So the Node binary ships as `libnode.so`, every `NEEDED`/`SONAME`
entry is rewritten with `patchelf`, and the app execs it from `nativeLibraryDir`
(mode 755, per AOSP). SQLite is Node's built-in `node:sqlite`, so there is no
native database build.

What works: the full dashboard (models, keys, usage, playground), the
OpenAI-compatible API, encrypted key storage, routing/failover, persistent data
across updates, and a copyable server log inside the app.

Limitations, honestly: arm64 only, Android 7+, ~43 MB APK / ~130 MB installed,
first launch takes 10–30 s to extract, and the server binds `127.0.0.1` only —
this is not a LAN server. It is an unofficial MIT build of the upstream project;
the official Play Store app is a separate native client with a premium LAN mode.

I verified the release by extracting `payload.zip` from the APK itself and
booting the shipped `libnode.so`: `/`, `/docs`, `/v1/docs`, `/keys` return 200,
protected APIs return 401 as expected.

Happy to answer questions about the packaging, `patchelf`, or W^X on Android.
