# myMANDARIN

Android-first, offline-first language translation and learning app.

## Product commitment

The target product supports German, English, and Mandarin only. The core experience must work without an account, API key, internet connection, or payment after required offline language packs are installed.

**Strict €0 rule:** no paid APIs, paid hosting, subscriptions, trials that convert to paid plans, billing accounts, payment methods, automatic upgrades, or chargeable fallbacks. Optional online services are allowed only when they are verified as genuinely free and cannot incur charges.

## Documentation

- [Complete product and technical specification](FEATURE_SPEC.md)
- [Master feature list and release checklist](MY_FEATURE_LISTS.md)

## Current implementation notes

The repository has existing translation-provider code (including DeepL, MyMemory, and OpenRouter), Android TextToSpeech integration, Pinyin support, translation history, favorites, and vocabulary/category screens. These existing code paths are not proof of fully offline translation or guaranteed zero-cost operation.

**Important:** offline translation, fully verified free translation fallbacks, the complete multilingual offline voice system, and the full learning roadmap must be implemented and tested before they can be advertised as complete. DeepL and key-based provider integrations must not be required for the €0 core experience.

## Build

The Android project uses Gradle and GitHub Actions. Check the latest workflow run and install/test the resulting APK on a real device. A successful compile alone does not verify translation quality, offline operation, voice availability, or the zero-cost guarantee.
