# Launch kit — FreeLLMAPI for Android

Ready-to-paste copy for the channels that can actually move a GitHub repo.
Rules of engagement: **help first, link second**. Never post the same text in
two subreddits on the same day, always disclose that this is an unofficial
packaging, and answer every comment for the first two hours.

## Stats line (use verbatim everywhere)

> **10.1 billion tokens per month. 87 free LLM providers. 1,313 free model endpoints. One OpenAI-compatible endpoint.**

## Positioning (one sentence)

> The whole FreeLLMAPI stack — Node.js, 87 free LLM providers and the dashboard —
> inside one 43 MB Android APK. No Termux, no PC, no Docker.

## The three hooks that work

1. **Constraint removed:** "FreeLLMAPI normally needs Docker or Termux. This runs
   it from a normal APK."
2. **Absurd-but-true detail:** "A `libnode.so` executed from Android's native
   library directory, because that is the only place Android 10+ still allows
   `exec`."
3. **Free vs premium:** "The official app puts the API server behind Premium.
   This is the MIT server, packaged and unlocked."

## Sequence (10 days)

| Day | Channel | Why |
| --- | --- | --- |
| 1 | X thread + LinkedIn | seed the link, get early feedback |
| 2 | r/selfhosted | best-fit audience, allows project posts with context |
| 3 | r/LocalLLaMA | model/router crowd, high intent |
| 5 | Show HN | weekday morning US time, technical hook |
| 6 | r/androidapps + r/termux | "APK" and "no Termux" angles |
| 7 | dev.to article | long-form, gets indexed and cited |
| 8–10 | Upstream discussions + awesome lists | evergreen traffic |

Post between **14:00–17:00 UTC** for US morning + EU afternoon overlap.
Reply to every comment within the first 2 hours — early engagement decides reach.

## Assets

- Hero image: [`repo-assets/hero.png`](../repo-assets/hero.png)
- Release link: https://github.com/rawatriya7514-lab/freellmapi-android/releases/latest
- One-line proof: "Verified by extracting the payload from the APK and booting
  the server: `/`, `/docs`, `/v1/docs`, `/keys` all 200."

## Files

- [`show-hn.md`](show-hn.md)
- [`reddit.md`](reddit.md)
- [`x-thread.md`](x-thread.md)
- [`linkedin.md`](linkedin.md)
- [`devto.md`](devto.md)
- [`checklist.md`](checklist.md)
