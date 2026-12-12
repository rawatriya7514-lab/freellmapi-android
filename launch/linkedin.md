# LinkedIn

**Post**

I put an entire LLM API gateway inside an Android APK.

Not a client that talks to someone else's server — the server itself:

10.1 billion tokens per month. 87 free LLM providers. 1,313 free model endpoints. One OpenAI-compatible endpoint.

• Node.js 24 runtime
• 87 free LLM providers
• Full web dashboard
• SQLite database
• Encrypted API keys

All on the phone. 43 MB. No Termux, no PC, no Docker, no root.

The hard part wasn't the app. It was Android's security model. Since Android 10,
an app can't execute a binary from its own writable storage. The one allowed
location is the native library directory, and the installer only extracts files
named `lib*.so`.

So the Node runtime ships as `libnode.so`, with its shared-library names and
dependencies rewritten by `patchelf`, and it is executed from
`nativeLibraryDir` — the same mechanism Android uses for native libraries.

Why bother? Because FreeLLMAPI (65k+ stars on GitHub) aggregates free LLM tiers
behind one OpenAI-compatible endpoint. Running it used to require Docker, a PC, or
a full Termux `npm install` on the phone. Now it's a one-tap install.

It's an unofficial MIT build of the upstream open-source project. Local-only by
design: the API binds `127.0.0.1`, so keys and prompts don't leave the device.

Repo and APK in the first comment. 👇

**First comment**

https://github.com/rawatriya7514-lab/freellmapi-android

Arm64, Android 7+, ~130 MB installed. First launch extracts ~2,700 files, so give
it 10–30 seconds. Feedback welcome — especially crash logs, I'll fix them.
