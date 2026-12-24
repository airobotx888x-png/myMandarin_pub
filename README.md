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
