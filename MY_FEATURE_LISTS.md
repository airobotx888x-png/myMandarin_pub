> **Older plan (24 Dec 2026).** The current plan is in [backlog/](backlog/README.md). This file is kept for reference and may not match the code.

# myMANDARIN – Master Feature List

This is the master backlog for all agreed features. Status is intentionally **PLANNED / NOT VERIFIED** until implementation and tests prove otherwise. Update status with evidence (commit, test, APK build, device test).

## P0 – Core translation (release blocker)
- [ ] Offline-first German ↔ English ↔ Mandarin translation.
- [ ] All six directed language pairs tested.
- [ ] Translate source into both other core languages in one action.
- [ ] Downloadable open-source model packs with licence, size, version, integrity check, progress, cancel, update, and delete.
- [ ] Airplane-mode translation after model download.
- [ ] Honest unsupported-pair and model-unavailable messages.
- [ ] Simplified / Traditional Chinese display conversion and preference.
- [ ] Language detection with manual override.
- [ ] Copy, share, edit, clear, swap, replay.
- [ ] Source/model provenance and offline/online indicator.
- [ ] Graceful handling of long text, errors, and low storage.

## P0 – Zero-cost guarantees
- [ ] Remove paid services as required dependencies for core translation.
- [ ] No payment method, billing account, paid API key, paid plan, subscription, or trial conversion.
- [ ] No paid fallback or automatic upgrade.
- [ ] Verify every optional free provider's actual terms and payment requirements.
- [ ] Enforce hard stop at free quotas; no chargeable overages.
- [ ] No private API secrets embedded in APK.
- [ ] Audit network destinations and permissions.
- [ ] Licence and attribution register for every model/dataset/asset.

## P1 – Voice and pronunciation
- [ ] Free German voice output.
- [ ] Free English voice output.
- [ ] Genuine Mandarin voice output.
- [ ] Offline voice fallback using verified Android offline voices and/or local Piper/Sherpa-ONNX models.
- [ ] Qwen optional only after proving zero-cost/no-billing operation; otherwise disabled.
- [ ] Play, stop, repeat, speed, sentence playback, voice selection.
- [ ] Local audio cache and clear-cache control.
- [ ] Pinyin with tone marks.
- [ ] Speech input with clear online/offline capability disclosure.

## P1 – Visual vocabulary
- [ ] Category and subcategory navigation.
- [ ] Initial categories: fruits, vegetables, food/drinks, shopping, household, clothing, transport, travel, places/directions, people/family, school/work, technology, money, health/doctor/pharmacy/body, emergencies, nature/weather, animals, hobbies, everyday conversation.
- [ ] Two distinct relevant image alternatives per vocabulary item.
- [ ] Select image 1, image 2, or mixed selection.
- [ ] Remember individual image choices.
- [ ] Select all / deselect all.
- [ ] Custom image selection.
- [ ] Asset licence and attribution metadata.
- [ ] Optional downloadable offline image packs.
- [ ] No repeated generic image for unrelated items.

## P1 – Vocabulary learning
- [ ] Flashcards with translation, image, audio, pronunciation, and example.
- [ ] Spaced repetition and configurable daily target.
- [ ] Personal word lists, tags, favorites, and custom categories.
- [ ] Weak-word detection and adaptive review.
- [ ] Multiple-choice quiz.
- [ ] Typing and spelling practice.
- [ ] Listening comprehension.
- [ ] Picture recognition and matching.
- [ ] Sentence-building exercises.
- [ ] Progress dashboard, accuracy, review queue, practice time, streaks.
- [ ] Optional user-controlled reminders.

## P1 – Chinese character trainer
- [ ] Simplified and Traditional character support.
- [ ] Stroke order animation.
- [ ] Guided handwriting practice.
- [ ] Radicals and character components.
- [ ] Character meaning, reading, tone, and example words.
- [ ] Pinyin for Mandarin.

## P2 – Dictionary and grammar
- [ ] Offline searchable dictionary: characters, Pinyin, German, English.
- [ ] Meanings, part of speech, examples, related words.
- [ ] Grammar explanations and sentence patterns.
- [ ] Word order, measure words, particles, common mistakes.
- [ ] Source and licence attribution for dictionary data.

## P2 – Conversation and travel
- [ ] Scripted dialogues and role-play.
- [ ] Introductions, restaurant, hotel, shopping, transport, directions, appointments, work, emergencies.
- [ ] Difficulty selection and language direction.
- [ ] Per-line audio, repeat, reveal translation.
- [ ] Offline travel phrasebook and emergency phrases.
- [ ] AI conversation only if a genuinely free provider is verified; scripted offline baseline always available.

## P2 – Camera and text tools
- [ ] Camera and gallery OCR.
- [ ] Offline-capable OCR engine where feasible.
- [ ] Crop, rotate, select, and correct recognized text.
- [ ] Send recognized text directly to translation.
- [ ] Show uncertainty and OCR errors clearly.
- [ ] Clipboard translation and Android share-sheet support.

## P1 – History, favorites, data
- [ ] Local translation history with search/filter.
- [ ] Pin, bulk-select, delete, and clear history.
- [ ] Favorites and personal vocabulary lists.
- [ ] Import/export with preview and validation.
- [ ] Duplicate handling and error reporting.
- [ ] Backup and restore with versioning and integrity checks.
- [ ] Optional encrypted backup and explicit consent for any upload.
- [ ] No account required for core use.

## P2 – UX, accessibility and reliability
- [ ] Smartphone-first layouts and readable touch targets.
- [ ] Adjustable font size and high contrast.
- [ ] Dark/light themes.
- [ ] Screen-reader and keyboard accessibility.
- [ ] Clear loading, empty, offline, error, and quota states.
- [ ] Reduced-motion support where practical.
- [ ] Low-storage, interrupted-download, corrupt-model, restart, and network-loss tests.

## Release acceptance checklist
- [ ] Human-reviewed translation reference tests for every advertised pair.
- [ ] Offline airplane-mode tests pass.
- [ ] Quota exhaustion cannot incur charges.
- [ ] Separate voice tests for each advertised spoken language.
- [ ] OCR, import/export, backup/restore, and history tests pass.
- [ ] Successful APK build.
- [ ] Real-device installation and smoke test.
- [ ] Licence, attribution, model-size, and network documentation complete.

## Status rules
Use only these evidence-based states:
- **PLANNED** – captured in backlog.
- **IN PROGRESS** – implementation started.
- **IMPLEMENTED** – code reviewed.
- **BUILT** – present in successful APK.
- **AUTOMATED-TESTED** – relevant tests pass.
- **DEVICE-TESTED** – tested on a real device.
- **VERIFIED** – all acceptance criteria pass.

Do not convert a planned feature to complete based only on documentation or a successful compile.
