# myMANDARIN

Android-first translation app for German, English and Mandarin. It translates between the three languages, shows Pinyin, and reads text aloud.

## Product rules

- **Languages:** German, English and Mandarin only.
- **Core experience:** works without an account, without an API key and without payment, once the offline language packs are installed.
- **€0 rule:** no paid APIs, paid hosting, subscriptions, trials that convert to paid plans, billing accounts, payment methods, or chargeable fallbacks.
- **Optional online services:** allowed only if they are verified as free and cannot incur charges.

> **Open conflict:** the Google Cloud Translation option needs a billing account. It can incur charges above its free limit, so it breaks the €0 rule as written. See [DECISIONS.md](backlog/DECISIONS.md) (D-3).

## Status

- Translation order: the offline model is used first when it is ready. Otherwise the app tries Google Cloud (optional key), DeepL (optional key), OpenRouter (optional key) and MyMemory (no key), and falls back to the offline model if all of them fail.
- Keys are stored on the device only. They are never committed.
- Built APKs are produced by CI. The repository keeps only the 3 newest in `myAPK/`.
- Nothing above has been verified on a device yet.

Details: [backlog/TODO.md](backlog/TODO.md) (open work) and [backlog/DONE.md](backlog/DONE.md) (finished work).

## Offline model installation

1. Open **Menu → Offline translation models**.
2. Choose the shared folder under **Downloads/myMandarin/models**. Android asks for folder access; grant read/write access.
3. Download the NLLB translation model and, if voice output is needed, the Qwen voice pack. Interrupted NLLB and Qwen downloads keep bounded partial files so retry can resume. Shared copies are verified when published and restored; Qwen's private GGUF files are SHA-256 checked before the first voice inference in each app process. Damaged files are invalidated and restored from a valid shared copy or downloaded again.
4. Every public CI build uses its workflow run number as its version and Android application ID, so different build APKs can be installed side by side instead of replacing one another. Each installation has its own app settings and private working cache. On first use in each APK, select the same shared folder again if Android requests permission. The app copies the verified model into that APK's private working cache for inference.
5. The model list shows the model revision, creation time and app version that originally downloaded it.

**Storage note:** the shared archive is the reusable master copy. Each installed APK version still needs its own private working copy. The Offline models screen has separate confirmed actions to delete this APK's local NLLB/Qwen copy or to delete the shared master. Deleting a local copy does not affect the shared master or other APK versions; deleting the shared master affects every APK version using that folder. Each side-by-side APK is a separate Android app installation with its own settings.

**ML Kit note:** Android ML Kit language packs are managed by Google Play services and cannot be relocated by this app into the shared Downloads folder. They are separate from the NLLB and Qwen packs.

**Recovery:** if a shared file fails its size or SHA-256 check, it is treated as incomplete and must be downloaded again. A network interruption during a model download leaves a partial file for the next retry; a checksum mismatch discards the corrupt partial file. Keep enough free space for both the shared archive and the app-private working copy.

## Documentation

- [Backlog index](backlog/README.md)
- [Open work](backlog/TODO.md)
- [Finished work](backlog/DONE.md)
- [Decisions](backlog/DECISIONS.md)
- [Release checklist](backlog/RELEASE_CHECKLIST.md)
- [Product and technical specification](FEATURE_SPEC.md)
- [Feature list](MY_FEATURE_LISTS.md)
- [Changelog](CHANGELOG.md)
- [Third-party notices](THIRD_PARTY_NOTICES.md)

## Build

The app uses Gradle, and CI runs on GitHub Actions. Each push builds a debug APK, named by its run number (`v0.<run number>`).

A successful build does not prove translation quality, offline operation, voice availability or the €0 guarantee. Install the APK on a real device and test those.
