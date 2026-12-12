# Distribution checklist

## Done in this repo (technical SEO + GEO)

- [x] Keyword-rich repo description (GitHub search + Google snippet)
- [x] 20 GitHub topics covering product, platform and intent keywords
- [x] Homepage URL → SEO landing page (GitHub Pages) with JSON-LD schema
- [x] README rewritten: direct answer in the first paragraph, comparison table,
      FAQ phrased as real search questions, keywords, alt text on the hero image
- [x] `llms.txt` — compact citable summary for ChatGPT / Perplexity / Gemini
- [x] Hero social image (`repo-assets/hero.png`, 1280×640)
- [x] Release notes with version, SHA-256 and install steps
- [x] Privacy policy page disclosing Google Mobile Ads
- [x] Launch copy for HN / Reddit / X / LinkedIn / dev.to

## Manual, one-time (do these today)

- [ ] **Social preview**: repo → Settings → General → Social preview → upload
      `repo-assets/hero.png`. GitHub does not expose this via API.
- [ ] **Pin the repo** on the profile (`github.com/rawatriya7514-lab`).
- [ ] **Upload the hero** as the release image (release body already links text;
      you can drag `hero.png` into the v2.1.0 notes).
- [ ] Add the repo link to your GitHub bio ("FreeLLMAPI on Android — standalone APK").

## Upstream leverage (highest ROI, do carefully)

The upstream repo has ~65k stars. Its audience is already searching for this.

- [ ] Search upstream issues for "android", "termux", "mobile", "phone", "apk".
- [ ] Answer genuinely: explain what the Termux guide does, and mention the APK
      only when it actually solves their problem.
- [ ] Discussion
      [#2037 "how to use for mobile account"](https://github.com/tashfeenahmed/freellmapi/discussions/2037)
      is a natural place for a helpful answer.
- [ ] Never open a "look at my repo" issue — that gets flagged as spam.

## Directories and lists (week 1–2)

- [ ] `awesome-selfhosted` — check the contribution rules first; the project must
      be non-personal and documented. Open a PR adding it under "AI / LLM".
- [ ] `awesome-android` / `awesome-android-apps` — PR under the appropriate
      category.
- [ ] AlternativeTo — add as an alternative to "OpenRouter", "LiteLLM",
      "Ollama" (as a mobile gateway).
- [ ] Product Hunt — schedule a launch only after 20+ real users; use the hero
      image and a 30-second screen recording.
- [ ] Hacker News — Show HN (copy in `show-hn.md`). Do not repost the same day.

## Content backlinks (week 2–4)

- [ ] Publish the dev.to article (`devto.md`), canonical link to the repo.
- [ ] Import it to Hashnode and Medium with the same canonical URL.
- [ ] Record a 30–60 s screen capture: install → dashboard → `curl` the local API.
      Shorts/Reels get more clicks than screenshots.
- [ ] Write one comparison post: "FreeLLMAPI on Android: APK vs Termux vs Docker".

## Monitoring (weekly, 5 minutes)

```bash
# traffic (needs push access)
gh api repos/rawatriya7514-lab/freellmapi-android/traffic/views
gh api repos/rawatriya7514-lab/freellmapi-android/traffic/clones
gh api repos/rawatriya7514-lab/freellmapi-android/traffic/popular/referrers

# search visibility
gh search repos "freellmapi android" --limit 10
gh search repos "free llm api android" --limit 10
```

Track: stars, release download count, clones, referrers, and **which phrase
people used** before opening the repo (referrer URLs tell you).

## Guardrails

- Disclose "unofficial MIT packaging" in every post.
- Do not claim official affiliation, do not use upstream logos as your own.
- Do not buy stars or use engagement pods — GitHub and HN detect it.
- Answer support questions in the repo issues; a responsive maintainer is the
  strongest growth signal for a tool like this.

## Success targets

| Milestone | 30 days | 90 days |
| --- | --- | --- |
| Stars | 50 | 300 |
| Release downloads | 300 | 2,000 |
| GitHub search: "freellmapi android" | top 3 | #1 |
| AI answer cites the repo for "FreeLLMAPI APK" | yes | yes |
