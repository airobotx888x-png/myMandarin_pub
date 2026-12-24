> **Older plan (24 Dec 2026).** The current plan is in [backlog/](backlog/README.md). This file is kept for reference and may not match the code.

# myMANDARIN – Product and Technical Specification

**Status:** Approved product scope / implementation backlog  
**Budget rule:** €0 total operating cost. No paid APIs, paid hosting, subscriptions, trials that convert to paid plans, billing accounts, payment methods, automatic upgrades, or chargeable fallbacks.

This document defines the intended complete product. A feature listed here is a requirement, not a claim that it is already implemented. Implementation status must be verified separately by code review, automated tests, APK builds, and real-device tests.

## 1. Product goal

An Android-first, offline-first language-learning and translation app for German, English and Mandarin Chinese. The core translation and learning experience must remain usable without an account, API key, internet connection, or payment.

## 2. Translation engine – highest priority

### Required language coverage
- German ↔ English.
- German ↔ Mandarin.
- English ↔ Mandarin.
- Translate one source into both other core languages in one action.
- Simplified and Traditional Chinese display modes. These are writing systems for Mandarin, not separate spoken languages.

### Offline-first behaviour
- Use downloadable, open-source on-device translation models with verified licences and documented language-pair coverage.
- Download language packs over Wi-Fi or user-approved connection; show model size, version, licence, and available storage before download.
- Keep downloaded models available in airplane mode.
- Provide clear progress, cancellation, integrity checks, model updates, and deletion controls.
- If a pair is not supported offline, say so clearly; do not fabricate a translation or silently switch languages.

### Free online enhancement (optional)
- Online providers may be offered only after verifying that the exact service and usage are genuinely free and cannot incur a charge.
- Do not require API keys for core use.
- Enforce local hard limits where applicable. When a free quota is reached, stop online requests and continue offline where supported.
- No paid fallback, billing setup, auto-upgrade, or chargeable overage.
- Provider availability must not be represented as guaranteed.

### Translation UX
- Auto-detect source language where reliable, with manual override.
- Translate, swap languages, clear, edit, copy, share, and replay.
- Show source and target language labels.
- Display offline/online provider and model provenance.
- Handle long text, network loss, unsupported pairs, rate limits, and malformed responses gracefully.
- Save history and favorites locally; allow export, import, backup, and deletion.

## 3. Voice, speech and pronunciation

- Free voice output for German, English, and Mandarin.
- Qwen voice may be used as an optional primary only if a genuinely free endpoint is verified and technically secured; otherwise it must be disabled. Never assume Qwen API access is free.
- Offline fallback using Android system TTS and/or bundled open-source engines such as Piper or Sherpa-ONNX, subject to model licence, size, device compatibility, and quality verification.
- Prefer installed offline system voices; tell the user if a voice pack must be installed. Do not silently trigger paid or metered cloud speech.
- Controls: play, pause/stop, repeat, speed, sentence playback, and voice selection.
- Cache generated audio locally with bounded storage and clear-cache controls.
- Mandarin: Pinyin with tone marks and Simplified/Traditional text display.
- Speech input: free device/on-device recognition where available; clearly disclose if a device recognizer needs internet.

## 4. Visual vocabulary and categories

- Organize vocabulary into expandable categories and subcategories.
- Initial coverage: fruits, vegetables, food and drinks, shopping, household, clothing, transport, travel, places, directions, people, family, school, work, technology, money, health, doctor, pharmacy, body, emergencies, nature, weather, animals, hobbies, and everyday conversation.
- Each vocabulary item should have its own relevant image, not a repeated generic image.
- Show two genuinely different image alternatives per item where assets are available.
- User can choose image 1, image 2, or a mixed selection; remember each choice.
- Support select-all, deselect-all, custom images, image attribution/licence metadata, and offline image packs.
- Never use an Apple as the default image for every fruit or reuse one category image for unrelated vocabulary.

## 5. Learning tools

- Flashcards with source, translation, image, audio, Pinyin, and example sentence.
- Spaced repetition with configurable daily goals and review scheduling.
- Personal vocabulary lists, tags, favorites, and custom categories.
- Weak-word detection and adaptive review.
- Multiple-choice, typing, listening, matching, picture recognition, and sentence-building exercises.
- Progress dashboard: words learned, review due, accuracy, practice time, and streaks; all data local.
- Daily lesson plans and optional reminders, user-controlled.

## 6. Chinese character learning

- Simplified and Traditional character display.
- Stroke order animation and guided handwriting practice.
- Character recognition/shape feedback where feasible offline.
- Radicals, components, meanings, readings, tone marks, and example words.
- Pinyin for Mandarin.
- Clearly distinguish character variants and regional usage.

## 7. Dictionary, grammar and examples

- Search dictionary by Chinese characters, Pinyin, German, or English.
- Word meanings, part of speech, pronunciation, example sentences, and related words.
- Grammar explanations for German-speaking and English-speaking learners.
- Sentence patterns, word order, measure words, particles, and common mistakes.
- Offline dictionary data with source and licence attribution.

## 8. Conversation and travel modes

- Everyday dialogues and role-play: introductions, restaurant, hotel, shopping, transport, directions, appointments, work, and emergencies.
- Selectable difficulty and language direction.
- Listen to each line, repeat, and reveal translations.
- Travel phrasebook available offline, including emergency phrases.
- No claim of live AI conversation unless an actually available free model is connected; provide scripted offline dialogues as the guaranteed baseline.

## 9. Camera and text tools

- Camera/gallery OCR for printed text, using an offline-capable engine where feasible.
- Crop, rotate, select recognized text, correct OCR errors, and send text to translation.
- Clearly indicate recognition uncertainty; never treat OCR as guaranteed.
- Clipboard translation and Android share-sheet integration.

## 10. Personal data, storage and backup

- Local-first storage for history, favorites, vocabulary, progress, image choices, and settings.
- Search, filter, pin, bulk-select, delete, and clear history.
- Import/export documented formats with preview, validation, duplicate handling, and error reporting.
- Backup and restore with versioning and integrity checks.
- Optional encrypted backup; never upload personal data without explicit consent.
- No account required for core features.

## 11. Strict €0 architecture and security

- No paid APIs, paid hosting, subscriptions, trials, paid keys, billing accounts, payment methods, or chargeable fallback paths.
- No automatic transition from free to paid usage.
- No hidden network calls that can generate costs.
- Prefer offline models and bundled/local data. Any optional cloud component must be independently verified as no-cost and technically unable to bill the user.
- Do not embed private provider secrets in the APK.
- Minimize permissions and data collection; document all network destinations.
- Open-source model and dataset licences must be checked and recorded before distribution.
- Free hosting is not automatically safe: if a provider requires a payment method or can charge overages, it is excluded.

## 12. Accessibility and usability

- Smartphone-first responsive layouts, readable text, adjustable font size, high contrast, and clear touch targets.
- Dark/light themes.
- Clear empty, loading, offline, error, and quota states.
- Keyboard, screen-reader, and reduced-motion support where practical.
- Language labels and scripts must be unambiguous.

## 13. Quality gates and acceptance tests

A release must not be called complete until:
1. Every advertised language pair has test cases with human-reviewed reference translations.
2. Downloaded offline language packs translate successfully in airplane mode.
3. Unsupported offline pairs are reported honestly.
4. Online quota exhaustion cannot trigger paid usage.
5. Voice output is tested separately for German, English and Mandarin.
7. OCR, imports, exports, backups, restore, and history have automated tests.
8. Tests cover network loss, app restart, low storage, corrupt model files, and interrupted downloads.
9. APK builds successfully and is installed and exercised on a real Android device.
10. Model licences, attribution, model sizes, and network destinations are documented.

## 14. Release status vocabulary

- **Implemented:** code exists and has been reviewed.
- **Built:** included in a successful APK build.
- **Automated-tested:** relevant automated tests pass.
- **Device-tested:** exercised on a real Android device.
- **Verified:** all acceptance criteria for the feature pass.
- **Planned:** requirement recorded, implementation not yet verified.

Never mark a feature complete merely because it appears in this specification or compiles.
