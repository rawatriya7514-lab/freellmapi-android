# X / Twitter thread

**1/7**

Your phone can run the whole LLM API stack.

Not a client. The actual server:

10.1 billion tokens/month. 87 free LLM providers. 1,313 free model endpoints. One OpenAI-compatible endpoint.

• Node.js 24
• 87 free LLM providers
• Full dashboard
• SQLite

All inside one 43 MB APK. No Termux, no PC, no Docker.

---

**2/7**

FreeLLMAPI aggregates free tiers behind one OpenAI-compatible `/v1` endpoint.

Normally: Docker, a desktop app, or an experimental Termux setup.

Now: install an APK, open it, the server boots on `127.0.0.1:3001`.

---

**3/7**

The weird part is how Android lets you run Node at all.

Since Android 10, apps can't `exec` binaries from writable storage. The only
allowed place is the native library directory — and the installer only extracts
files named `lib*.so`.

So Node ships as `libnode.so`. 🧵

---

**4/7**

Every shared library gets its `SONAME` rewritten and the runtime's `NEEDED`
entries patched with `patchelf`, plus `RUNPATH=$ORIGIN`.

The app execs it from `nativeLibraryDir` (mode 755 per AOSP).

No root. No hack. Just packaging.

---

**5/7**

Database is Node's built-in `node:sqlite`, so there's no `better-sqlite3` build on
the phone.

Keys are encrypted at rest. The encryption key is generated on first launch and
never leaves the device.

---

**6/7**

What works:

• Full dashboard: models, keys, usage, playground
• OpenAI-compatible API on `127.0.0.1:3001`
• Routing + failover across providers
• Data survives updates
• Copyable server logs in-app

---

**7/7**

Limits, honestly:

• arm64 only, Android 7+
• 43 MB APK, 10–30 s first launch
• Local-only (no LAN)
• Unofficial MIT build of the upstream project

Repo + APK 👇
https://github.com/rawatriya7514-lab/freellmapi-android

If you try it, tell me what breaks.
