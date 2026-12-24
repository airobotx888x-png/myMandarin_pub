# DONE

Finished work on `branchWork`, newest first. Commits are on GitHub unless marked local.

## 24 Dec 2026 (public copy, later)

- **Version names:** the CI now names builds `1.<run number>` (public copy, 4a9c12b). Build 3 gave `myMANDARIN-v1.3.apk` at 10:45 CET.
- **Working label:** the "Working…" label is yellow on a black chip for readability (public copy, b668c2e). Device check open.
- **Split view layout:** mint entry box with black text; top half shows English and Chinese characters; bottom output shows Chinese characters, pinyin, Turkish and German pronunciation (5e3e4fc, device check open).
- **Split view output:** German pronunciation shown instead of repeating the German sentence (1c01fa1).
- **APK folder:** the public copy keeps v0.2 and v1.3, within the 3-APK limit.

## 24 Dec 2026

- **Split-screen translate:** a Split button on the translate screen opens the split view. The top half is turned upside down and shows the Chinese characters and pinyin. The bottom half is the input and result. Not built on CI yet.
- **Traditional Chinese code:** `ZH_HANT` maps to NLLB's `zho_Hant` in code (device check still open).
- **Theme restore:** the chosen theme is saved and read back on startup (device check still open).
- **Docs marked:** `FEATURE_SPEC.md` and `MY_FEATURE_LISTS.md` now point to the backlog as the current plan.
- **Workflow:** switched `branchWork` to main's working CI workflow (fa2e372). Branch1's emulator job failed before any step ran.
- **Offline-first order:** offline model is used first when ready; the online chain runs only otherwise (b8397d6).
- **Google Cloud:** official Cloud Translation v2 client. The key is sent in a header, traditional Chinese maps to `zh-TW`, and a monthly cap of 500,000 characters is enforced (e0be8ee).
- **Key fields:** DeepL and OpenRouter keys stored on the device, with a reusable Menu field and an Accept/Deny confirmation (c8c4e38).
- **OpenRouter:** client ported from main, with its error messages and default free model (c8c4e38).
- **DeepL:** client restored from main, and DeepL added as a provider (7b73ad9).
- **APK folder:** removed from the source tree. History keeps it (2c00feb).
- **Secret scan:** no API keys, tokens, private keys or keystores in any branch.
- **Public copy:** `airobotx888x-png/myMandarin_pub` created as a single-commit snapshot (907a90f). The private repository is unchanged.
- **Docs:** README rewritten; backlog folder created; the old plans moved to `backlog/archive/`.

## Earlier (from main, already on `branchWork`)

- Fruit photos: 75 bundled images, with Wikimedia photos at runtime (identical on both branches).
- Category screen: dropdown per group, parent category in the header, faded fruit backgrounds.
- History: last 50 entries, select mode, delete and clear all.
- Favourites: create, rename, delete, export and import.
- Confirm pop-ups with Accept and Deny.
- Versioned app ID, so each build installs side by side.
- Text-to-speech and speech input, Pinyin, pronunciation page.
- Offline translation through the NLLB-200 600M engine, with language detection and Chinese script conversion (from branch1).
