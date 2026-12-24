# myMANDARIN – START HERE: MANDATORY AI WORK INSTRUCTIONS

**Scope update (2026-12-23):** The user has explicitly removed Cantonese from the product. Supported languages are German, English and Mandarin (Simplified/Traditional scripts). Do not implement Cantonese, Yue, Jyutping or Cantonese voice/ASR. Legacy saved-data fields may remain solely for backward-compatible reading; they must not appear in UI or be generated.

**READ THE EXISTING TODO LIST FIRST. THEN FOLLOW IT AND START IMPLEMENTING.**

1. Read the complete `1_toDoList.md` and `2_DoneList.md` before doing any work. Also read the project specification and inspect the current GitHub repository.
2. Follow the existing ToDoList as the authoritative backlog. Do not replace it with a new plan or skip its task order.
3. Start implementing the first unfinished task whose dependencies are satisfied. Work directly in the GitHub repository.
4. Build and test the Android APK as part of the development cycle. Report actual test/build results and provide an APK link only if the artifact exists and the link is verified.
5. Follow the strict permanent €0 requirement: no paid APIs, hosting, keys, subscriptions, billing, payment methods, trials that convert, chargeable overages, paid fallbacks or automatic upgrades. Disable any service that cannot be guaranteed incapable of charging. Keep core features usable offline.
6. Declare your exact AI/model identity and timestamp with timezone for every contribution. Record task number, actual work, changed files, commit SHA, tests, build and device evidence as applicable.
7. Update both `1_toDoList.md` and `2_DoneList.md` after work. Keep unfinished tasks in the ToDoList. Move a task to DoneList only when its stated completion criteria are genuinely met and supported by evidence.
8. Never claim unfinished work is done. A plan, documentation edit, successful compile or CI build alone does not prove full feature completion or real-device testing.
9. Continue with the next eligible task while time and tool access permit. If blocked, record the precise blocker and work on independent tasks.

**Objective:** deliver the genuinely working, offline-capable, strictly €0 myMANDARIN Android app. Read the ToDoList first, follow it, and do the implementation—not just another proposal.

**Instruction block updated by:** ChatGPT – GPT-6  
**Timestamp:** 2026-12-23 17:19:21 CET (UTC+01:00)  
**Action:** Made the read-first, implement-first, build/test, €0, contributor identity, evidence and honest completion rules explicit at the very beginning of this file.

---

# MASTER IMPLEMENTATION PROMPT – myMANDARIN

**Copy/paste this prompt into Claude or another coding AI to continue implementation.** The AI must use this repository's `1_toDoList.md` as its authoritative task backlog and `2_DoneList.md` as the evidence-based completion record.

> You are an AI software developer working directly on the Android application **myMandarin**.
>
> **Repository:** https://github.com/airobotx888x-png/myMandarin
>
> ## 1. Inspect before changing anything
> - Fetch the latest repository state, branches and commits.
> - Read `README.md`, `FEATURE_SPEC.md`, `MY_FEATURE_LISTS.md`, `1_toDoList.md` and `2_DoneList.md`.
> - Inspect the existing Kotlin, Jetpack Compose, Gradle, database, tests, GitHub Actions and APK/release state.
> - Identify what is implemented, partial, broken or missing. Cite commits and files.
> - Do not overwrite, discard or duplicate another contributor's work. Check open pull requests and coordinate around overlapping changes.
>
> ## 2. Follow the ToDoList
> - Treat `1_toDoList.md` as the source of truth for implementation order, task scope and estimates.
> - Start with the first unfinished task whose dependencies are satisfied; do not create another planning document instead of coding.
> - Implement one coherent task or small group of dependent tasks at a time.
> - Update the ToDoList status honestly and move a task to `2_DoneList.md` only when its completion criteria and evidence are satisfied.
>
> ## 3. Strict permanent €0 rule
> No paid APIs, paid hosting, subscriptions, billing accounts, payment methods, paid keys, converting trials, chargeable overages, automatic upgrades or paid fallbacks. No secrets in the APK. Core features must work offline after required model/data packs are installed. Use a cloud service only if it is genuinely free and technically unable to incur charges; otherwise leave it disabled. Do not assume a service is free merely because it advertises a free tier.
>
> ## 4. Implement the product scope
> Follow `FEATURE_SPEC.md` and the numbered tasks in `1_toDoList.md`: German/English/Mandarin translation, offline models, Simplified/Traditional text, German/English/Mandarin voice, strictly local/free TTS, vocabulary categories and two distinct relevant images per item, learning exercises and spaced repetition, dictionary/grammar, Chinese character/radical/stroke-order learning, Pinyin, travel dialogues/phrasebook, OCR, history/favourites, import/export, backup/restore, accessibility and release quality.
>
> Never fake a feature with a placeholder and call it implemented. Keep language identity and translation coverage accurate.
>
> ## 5. Required development cycle
> For each task: inspect existing code; implement the feature; add/update tests; run relevant tests; build the Android APK; fix failures; commit focused changes; update both tracking lists with evidence. Keep existing working functionality intact. Record technical blockers precisely and continue with independent tasks where possible.
>
> ## 6. AI identity and timestamp – mandatory
> Every contributor must declare their own exact AI/model identity (or human contributor name), timestamp including timezone, task number, actual action, changed files, commit SHA, tests and results, and APK/device-test evidence where applicable. Never claim another AI's work. Do not mark work complete based only on documentation or a successful compile. Use the status levels already defined in the ToDoList; distinguish implemented, built, automated-tested, device-tested and verified.
>
> ## 7. Git and APK rules
> Work on a clearly named branch. Do not delete branches or overwrite other contributors' work. Use descriptive commits. Run the existing GitHub Actions workflow. Provide an installable APK only when the artifact exists and its link is verified. State version and commit SHA. A successful CI build is not a real-device test.
>
> ## 8. Session report
> Report your AI identity; start/end timestamps; branch and commits; tasks implemented; changed files; tests passed/failed; APK build and verified link; tasks moved to DoneList; remaining work and blockers. Continue implementation while time and tool access permit.
>
> **Objective: deliver a genuinely working, offline-capable, strictly €0 myMANDARIN Android application. Use the existing ToDoList to do the work. Do not stop at another plan.**
>
> ---
>
> **Prompt inserted by:** ChatGPT – GPT-6  
> **Timestamp:** 2026-12-23 17:16:59 CET (UTC+01:00)  
> **Action:** Added this reusable master implementation prompt at the beginning of `1_toDoList.md`.  
> **Evidence:** GitHub commit recorded in the repository after this update.

---

# 1_toDoList – myMANDARIN implementation backlog

**Status:** Planned. No implementation task below is marked complete until code, tests and (where applicable) APK/device evidence exist.

**Estimate basis:** One experienced Android/Kotlin programmer, starting from the current myMANDARIN repository. Hours are planning estimates, not measured work. Shared work and rework may change the total.

## Phase 1 – App foundation and existing features (42 h)

| # | Task | Implementation approach | Estimate | Status |
|---:|---|---|---:|---|
| 1 | Inspect existing app | Review Kotlin, Compose, Gradle, database and current APK | 4 h | [x] VERIFIED – repository inspection recorded in DoneList |
| 2 | Feature audit | Compare existing functions against the master feature list | 3 h | [x] VERIFIED – gap audit recorded in DoneList |
| 3 | Navigation | Clean up menus, screens and navigation routes | 6 h | [ ] IN PROGRESS – Back stack, favorite-picker state, accessible tab semantics and transient-layer cleanup implemented; Compose tab UI tests are running in separate CI jobs #296 and #300 (emulator step still in progress); physical-device Back gesture/button validation remains a user-device blocker. Do not mark complete until automated UI tests pass and device validation is recorded |
| 4 | Settings | Central settings repository using DataStore; audit translation-provider controls and enforce the strict €0 allowlist (MyMemory only until paid-capable providers are technically blocked) | 4 h | [ ] IN PROGRESS – DataStore repository added; theme and speech-rate persistence migrated; old provider preference write path removed; provider is fixed to MyMemory; Menu exposes theme, voice speed (+/−/reset) and €0 provider policy; DataStore migrates NLLB non-commercial consent and optional Pixabay key; ImageScreen supports changing/removing the key. Tests cover persistence, bounds, defaults, corrupted values, repository recreation/key removal, consent persistence across recreation and legacy paid-provider values. CI now runs build/publish and emulator UI tests as independent jobs; build/publish has its own serialized queue. CI #300 build/unit job is running; #301 includes the latest consent persistence test and is queued. Task remains open pending latest CI and release evidence |
| 5 | History | Room database, search, filtering and deletion | 6 h | [ ] Planned |
| 6 | Favourites | Persistent favourite words and sentences | 4 h | [ ] Planned |
| 7 | Copy/share | Android clipboard and share intents | 3 h | [ ] Planned |
| 8 | Accessibility | Font sizes, contrast and screen-reader labels | 6 h | [ ] Planned |
| 9 | Build and tests | Unit tests, Compose tests and APK build | 6 h | [ ] Planned |
| | **Phase total** | | **42 h** | |

## Phase 2 – Vocabulary and pictures (60 h)

| # | Task | Implementation approach | Estimate | Status |
|---:|---|---|---:|---|
| 10 | Category database | Structured category and subcategory data | 6 h | [ ] Planned |
| 11 | Vocabulary database | Words, translations, examples and language fields | 8 h | [ ] Planned |
| 12 | Two picture alternatives | Two independent, relevant image assets per vocabulary item | 12 h | [ ] Planned |
| 13 | Picture selection | Persist selection 1, 2 or mixed | 6 h | [ ] Planned |
| 14 | Bulk selection | Select all / deselect all | 4 h | [ ] Planned |
| 15 | Custom images | Import images from gallery | 6 h | [ ] Planned |
| 16 | Offline image packs | Package and manage local image assets | 8 h | [ ] Planned |
| 17 | Image licence metadata | Record source, author and licence | 4 h | [ ] Planned |
| 18 | Picture tests | Verify correct image-to-word associations | 6 h | [ ] Planned |
| | **Phase total** | | **60 h** | |

## Phase 3 – Offline translation engine (110 h)

| # | Task | Implementation approach | Estimate | Status |
|---:|---|---|---:|---|
| 19 | Language architecture | DE, EN and Mandarin Simplified/Traditional scripts | 8 h | [ ] IN PROGRESS – German/English/Mandarin choices implemented; Simplified detection is conservative and ambiguous Traditional script asks for manual confirmation |
| 20 | Translation interface | Common interface for translation engines | 6 h | [ ] IN PROGRESS – offline ML Kit runtime added; build/quality verification pending |
| 21 | Offline model research | Verify licence, language coverage and Android compatibility | 12 h | [ ] IN PROGRESS – local NLLB and ML Kit candidates integrated; licence, language-pair coverage, inference quality and device verification remain open |
| 22 | Model integration | Package or download selected offline models | 20 h | [ ] IN PROGRESS – user-triggered Wi-Fi-only German/Chinese model download and local inference wired; build/device verification pending |
| 23 | German ↔ English | Implement and test both directions | 10 h | [ ] IN PROGRESS – ML Kit and NLLB local pair paths wired; shared long-text chunking added; translation quality and real-device offline verification pending |
| 24 | German ↔ Mandarin | Implement and test both directions | 14 h | [ ] IN PROGRESS – ML Kit and NLLB DE↔ZH pair paths plus OpenCC script conversion wired; quality and device verification pending |
| 25 | English ↔ Mandarin | Implement and test both directions | 14 h | [ ] IN PROGRESS – ML Kit and NLLB EN↔ZH pair paths wired; long-text chunking added; quality and device verification pending |
| 26 | Simplified / Traditional | Chinese text conversion and display preferences | 6 h | [ ] IN PROGRESS – offline OpenCC4j conversion wired into display; script conversion tests exist, latest build/device verification pending |
| 27 | Translation quality | Test terminology, sentences and difficult cases | 12 h | [ ] IN PROGRESS – shared long-text chunker and route-matrix tests added; representative model-output quality suite still pending |
| 28 | Offline tests | Airplane-mode translation tests | 8 h | [ ] Planned |
| | **Phase total** | | **110 h** | |


**Latest translation CI evidence (2026-12-23 20:43 CET):** CI #267 completed successfully on current code commit `8e6d180e4ee207d05d7ae2740670f4a397e4164c`. Unit tests passed, APK assembly and release upload completed. Verified release v0.267 APK: 91,825,293 bytes; SHA-256 `74fdc40d5d7b2d16eda721de43944029f191e683e82160921ee98db0a0505cd5`; https://github.com/airobotx888x-png/myMandarin/releases/download/v0.267/myMANDARIN-v0.267.apk. This verifies CI/build only, not real-device inference, translation quality, voice playback or airplane-mode operation.

**Gate:** Select models only after confirming permitted commercial/use terms, redistribution rights, model size, Android runtime compatibility and quality. No paid API, billing account, payment method or chargeable fallback. Optional cloud calls must be technically prevented from generating charges; otherwise disable them.

## Phase 4 – Voice system (66 h)

| # | Task | Implementation approach | Estimate | Status |
|---:|---|---|---:|---|
| 29 | Voice architecture | Unified TTS interface | 6 h | [ ] IN PROGRESS – Qwen3-TTS local Android runtime integrated as primary; Android offline system TTS is strict fallback; explicit model installs, SHA checks and no paid inference path |
| 30 | German voice | Android offline TTS | 4 h | [ ] IN PROGRESS – Qwen3-TTS 0.6B CustomVoice pack supports German; 605 MB talker + 255 MB codec downloaded on user action and SHA-256 verified; CI/device inference pending |
| 31 | English voice | Android offline TTS | 4 h | [ ] IN PROGRESS – Qwen3-TTS 0.6B CustomVoice pack supports English; local playback/replay/speed wired; CI/device inference pending |
| 32 | Mandarin voice | Genuine Mandarin offline TTS | 6 h | [ ] IN PROGRESS – Qwen3-TTS 0.6B CustomVoice supports Mandarin Simplified/Traditional text; local playback wired; CI/device inference pending |
| 33 | Voice controls | Stop, replay and speed | 5 h | [ ] IN PROGRESS – stop/replay and 0.6×–1.4× playback rate controls; Qwen streaming PCM AudioTrack and offline fallback wired; device verification pending |
| 34 | Pinyin integration | Display and pronunciation support | 8 h | [ ] Planned |
| 35 | Piper / Sherpa-ONNX | Integrate local voice models if compatible and properly licensed | 20 h | [ ] Planned |
| 36 | Audio cache | Store generated speech locally | 5 h | [ ] Planned |
| 37 | Voice tests | Verify each language and offline behaviour | 8 h | [ ] Planned |
| | **Phase total** | | **66 h** | |

Qwen cloud TTS is excluded. Voice output must remain local and strictly €0.

## Phase 5 – Learning system (84 h)

| # | Task | Implementation approach | Estimate | Status |
|---:|---|---|---:|---|
| 38 | Flashcards | Question/answer cards | 10 h | [ ] Planned |
| 39 | Spaced repetition | Review scheduling and intervals | 12 h | [ ] Planned |
| 40 | Multiple choice | Generate exercises from vocabulary | 8 h | [ ] Planned |
| 41 | Typing exercises | Validate written answers | 8 h | [ ] Planned |
| 42 | Listening exercises | Play audio and check answers | 8 h | [ ] Planned |
| 43 | Picture recognition | Match image and vocabulary | 8 h | [ ] Planned |
| 44 | Daily goals | Track daily learning targets | 6 h | [ ] Planned |
| 45 | Progress dashboard | Accuracy, streaks and weak words | 12 h | [ ] Planned |
| 46 | Adaptive review | Prioritize difficult vocabulary | 12 h | [ ] Planned |
| | **Phase total** | | **84 h** | |

## Phase 6 – Dictionary and Chinese learning (96 h)

| # | Task | Implementation approach | Estimate | Status |
|---:|---|---|---:|---|
| 47 | Offline dictionary | Local searchable word database | 16 h | [ ] Planned |
| 48 | Dictionary search | German, English, Chinese and romanization | 10 h | [ ] Planned |
| 49 | Grammar | Structured grammar lessons and examples | 16 h | [ ] Planned |
| 50 | Radicals | Character components database | 10 h | [ ] Planned |
| 51 | Stroke order | Stroke animation and practice | 16 h | [ ] Planned |
| 52 | Handwriting | Touch input and recognition/scoring | 20 h | [ ] Planned |
| 53 | Cantonese / Jyutping | Not part of the approved language scope | 8 h | [—] OUT OF SCOPE – user instruction 2026-12-23: no Cantonese or Jyutping in myMANDARIN |
| | **Phase total** | | **88 h** | |

## Phase 7 – Conversation and travel (42 h)

| # | Task | Implementation approach | Estimate | Status |
|---:|---|---|---:|---|
| 54 | Dialogue database | Scripted, categorized conversations | 8 h | [ ] Planned |
| 55 | Role-play | Interactive dialogue progression | 12 h | [ ] Planned |
| 56 | Sentence audio | Individual dialogue-line playback | 6 h | [ ] Planned |
| 57 | Travel phrasebook | Offline travel and emergency phrases | 10 h | [ ] Planned |
| 58 | Difficulty levels | Beginner, intermediate and advanced | 6 h | [ ] Planned |
| | **Phase total** | | **42 h** | |

## Phase 8 – Camera and OCR (38 h)

| # | Task | Implementation approach | Estimate | Status |
|---:|---|---|---:|---|
| 59 | Camera integration | Android CameraX | 10 h | [ ] Planned |
| 60 | Gallery import | Select images from device | 4 h | [ ] Planned |
| 61 | OCR | Offline-capable text recognition | 12 h | [ ] Planned |
| 62 | Text correction | Edit and confirm recognized text | 6 h | [ ] Planned |
| 63 | Translation connection | Send corrected OCR text to translation engine | 6 h | [ ] Planned |
| | **Phase total** | | **38 h** | |

## Phase 9 – Data management (50 h)

| # | Task | Implementation approach | Estimate | Status |
|---:|---|---|---:|---|
| 64 | Export | JSON / CSV export | 8 h | [ ] Planned |
| 65 | Import preview | Validate before importing | 10 h | [ ] Planned |
| 66 | Duplicate detection | Identify conflicting records | 6 h | [ ] Planned |
| 67 | Backup | Local backup files | 8 h | [ ] Planned |
| 68 | Restore | Restore and verify database integrity | 10 h | [ ] Planned |
| 69 | Encryption | Optional encrypted backup | 8 h | [ ] Planned |
| | **Phase total** | | **50 h** | |

## Phase 10 – Device testing and release (28 h)

| # | Task | Implementation approach | Estimate | Status |
|---:|---|---|---:|---|
| 70 | Cantonese translation | Removed from approved product scope | 24 h | [—] OUT OF SCOPE – user instruction 2026-12-23 |
| 71 | Cantonese voice | Removed from approved product scope | 20 h | [—] OUT OF SCOPE – user instruction 2026-12-23 |
| 72 | Jyutping | Removed from approved product scope | 8 h | [—] OUT OF SCOPE – user instruction 2026-12-23 |
| 73 | Cantonese language tests | Removed from approved product scope | 8 h | [—] OUT OF SCOPE – user instruction 2026-12-23 |
| 74 | Device testing | Test on real Android hardware | 12 h | [ ] Planned |
| 75 | Security and privacy | Check local storage and network traffic | 8 h | [ ] Planned |
| 76 | Release build | APK, versioning and release documentation | 8 h | [ ] Planned |
| | **Phase total** | | **28 h** | |

## Overall estimate

**608 programmer hours** (sum of the phase estimates above). Approximately 84.5 eight-hour working days, or 17 weeks at 40 hours/week for one developer. This is a planning estimate; dependencies, reuse, model research and rework can change it.

## Implementation workflow and completion rules

For every task:
1. Inspect the existing implementation before changing code.
2. Create a focused Git branch and implement the feature.
3. Add or update unit/integration/UI tests.
4. Run the Android build and record the exact result.
5. Produce an APK for meaningful milestones.
6. Perform real-device testing where required.
7. Update this list and the Done List with commit, test, build and device evidence.

Use these states accurately: **PLANNED → IN PROGRESS → IMPLEMENTED → BUILT → AUTOMATED-TESTED → DEVICE-TESTED → VERIFIED**. A documentation update or successful compile alone does not make a feature complete.

## Strict €0 acceptance rules

- No paid API, paid hosting, subscription, billing account, payment method, paid key, trial conversion or chargeable overage.
- No paid fallback or automatic upgrade.
- Offline core functionality after any required free model packs are installed.
- Optional cloud services are disabled unless zero-cost operation is technically guaranteed.
- Model, dataset and image licences and attribution are recorded.


---

## Latest list update
- **Timestamp:** 2026-12-23 17:14:47 CET (UTC+01:00)
- **AI / contributor:** ChatGPT – GPT-6
- **Action:** Added the detailed 10-phase, 76-task implementation roadmap and the mandatory AI identity/timestamp declaration rule.
- **Evidence:** roadmap content verified in this file; commit 4d88c2d72d9890d3499ba80c3062d815a6987637.



## Mandatory AI / contributor declaration

Every AI assistant or human contributor that adds, changes, implements, tests, or completes a task in either list must declare its identity in the task record.

Required fields for every task update:
- **Timestamp:** date, time and timezone (ISO 8601 preferred).
- **AI / contributor:** exact assistant or contributor name (for this work: **ChatGPT – GPT-6**).
- **Action:** what was actually changed or done.
- **Evidence:** commit, changed files, tests, build/APK and device-test result as applicable.

Never attribute work to another AI. Never mark coding or testing complete based only on a plan or documentation change. If the contributor is an AI and its model identity is known, it must state it explicitly.


## Current implementation session – 2026-12-23

- **Timestamp:** 2026-12-23 17:23 CET (UTC+01:00) start; update recorded after repository inspection.
- **AI / contributor:** ChatGPT – GPT-6.
- **Task 1:** VERIFIED – inspected the repository structure, all app Kotlin source files, Android manifest, Gradle configuration, feature specification, master feature list, APK workflow, current release and latest CI build. Evidence is recorded in `2_DoneList.md`.
- **Task 2:** IN PROGRESS – comparing existing functionality against the approved feature specification and master feature list. Do not mark complete until the gap audit is fully recorded.
- **Branch:** `work/phase1-inspection-and-audit` (based on `docs/complete-zero-budget-feature-spec`).
- **Strict €0 finding:** Existing online providers and external image/speech services require a separate safety audit; no online provider is approved as the core €0 implementation merely because it has a free tier.

- **Task 2 update:** VERIFIED – source-level feature gap audit completed against `FEATURE_SPEC.md` and `MY_FEATURE_LISTS.md`; detailed findings recorded in `2_DoneList.md`.
- **Task 3 update:** IN PROGRESS – first code implementation task is navigation cleanup; keep the existing five main destinations and avoid removing working screens.

- **Task 3 implementation update (2026-12-23 17:27 CET):** Added a deterministic back-action resolver, wired Android system Back through visible overlays/dialogs/subscreens/main tabs, added six JUnit priority tests, and updated CI to run unit tests before assembling the APK. Task 3 remains IN PROGRESS pending CI results and broader navigation review.

- **Task 3 follow-up (2026-12-23 17:31 CET):** Fixed stale Favorites-picker state when starting/clearing/failing a translation; Back now dismisses the picker flag even if the result has disappeared. Added selected-tab semantics and tab role to the five bottom-navigation destinations. Run CI again before considering this task further verified.


## User-requested follow-up – theme labels and translation-provider €0 audit
- **Timestamp:** 2026-12-23 18:27 CET (UTC+01:00)
- **AI / contributor:** ChatGPT – GPT-6.
- **Theme-label correction:** completed in Task 3 follow-up; canonical visible labels are China Red, Black, Green and Blue. Add automated label test. See DoneList.
- **Translation-provider safety:** carry out and implement under Task 4, without skipping unfinished Task 3. Until the provider controls are hardened, DeepL and OpenRouter must not be represented as guaranteed €0. MyMemory is the only current no-key free endpoint, with a published anonymous limit of 5,000 characters/day; offline translation remains a separate unimplemented backlog requirement.
- **Strict rule:** do not enter or require payment details; do not permit paid model IDs or paid API endpoints; do not auto-upgrade or fall back to a chargeable service.


## Translation implementation follow-up – strict €0 provider hardening
- **Timestamp:** 2026-12-23 18:45 CET (UTC+01:00)
- **AI / contributor:** ChatGPT – GPT-6.
- **User priority:** repair the translation flow so the app does not require paid API keys or accidentally invoke paid services.
- **Implemented code changes:** single enabled provider is anonymous MyMemory; default provider is MyMemory; DeepL/OpenRouter selection and credential/model fields removed from Menu; old paid-provider key storage removed; DeepL client source file deleted; bulk translation now uses the same free-only client. Translation still creates both other language results from DE/EN/ZH, uses exact bundled word-list matches offline, adds Pinyin for Chinese output, and writes history.
- **Safety limit:** app-side per-install daily budget of 4,500 queried characters. This is conservative but cannot coordinate other apps/devices sharing the same public IP; MyMemory's own shared-IP quota can still be exhausted. No paid fallback exists.
- **Changed files:** `MyMandarinTranslators.kt`, `Storage.kt`, `MainActivity.kt`, `BulkScreen.kt`; deleted `DeepLClient.kt`; added `MyMemoryTranslationTest.kt`.
- **Important remaining work:** this is not the completed offline translation engine. No neural translation model/runtime is bundled or managed yet. Out-of-dictionary text requires internet and MyMemory availability. Phase 3 Tasks 19–28 remain planned; model research, licensing, offline model packs, six-pair quality and airplane-mode tests are still required. Do not mark the translation engine complete.
- **CI:** run #101 was running on an earlier intermediate commit; a run for the final commit is required. No APK/test pass claimed yet.


## Translation implementation update – 2026-12-23 19:14 CET
- **AI / contributor:** ChatGPT – GPT-6.
- **Branch:** `work/phase1-inspection-and-audit`.
- **Work:** Added ML Kit on-device translation runtime for German, English and Mandarin; English is the built-in base language. Added an Offline translation models screen with explicit user-triggered Wi-Fi-only downloads for German and Chinese. Main Translate and bulk translation now call the offline runtime; no automatic online or paid fallback is invoked.
- **Files:** `app/build.gradle.kts`, `OfflineTranslationEngine.kt`, `OfflineModelsScreen.kt`, `MainActivity.kt`, `BulkScreen.kt`, `OfflineTranslationTest.kt`.
- **Commits:** `415df82fe79a986e383611f9d86b06eb464dd72d`, `c6ccb83ed8ce241099f7b5618d71ab4d8d95f955`, `be710ce68b11c01ef5570e9830e36db984aae3c8`, `d0fd8b8895ba5b1f5ceb227320c5637ec91cc1a0`, `63db5316fd426808b578d39f2ae4ca688631ef23`, `e264a49eb5b0a8c29fcb8fd1dd81705294cc7b74`, `bbd6b5390e87205db323cc99c6f1aa16626f36ca`.
- **Status:** Implementation work only; CI result not yet verified. No APK or passing test is claimed. Phase 3 tasks 20 and 22 remain IN PROGRESS. Translation is not complete: Simplified/Traditional conversion, quality/reference tests, model-size display, model deletion/update management, and airplane-mode/device acceptance remain open.


### Mandatory model/licence gate for this prototype
- ML Kit's official documentation confirms the Android Translation API runs on-device, works offline after model download, and is offered at no cost. It also documents English-pivot translation for non-English pairs and requires attribution under Google's translation usage guidelines.
- **Important mismatch:** ML Kit uses Google-trained proprietary base models; this does not satisfy this project's current requirement for open-source translation models with verified redistribution licences. Therefore this integration is a no-cost technical prototype only, not an approved final model choice. Before release, either replace it with a licence-verified open-source runtime/model pack or obtain an explicit product-spec change. Implement and verify the required Google attribution if this prototype is retained.
- Sources: https://developers.google.com/ml-kit/guides ; https://developers.google.com/ml-kit/language/translation ; https://developers.google.com/ml-kit/language/translation/translation-terms .
- **Status remains IN PROGRESS.** Do not mark translation/model integration complete based on this prototype.


## User request – Simplified, Traditional and Cantonese support
- **Timestamp:** 2026-12-23 19:18 CET (UTC+01:00).
- **AI / contributor:** ChatGPT – GPT-6.
- **Branch:** `work/phase1-inspection-and-audit`.
- **User request:** "Simplified,traditional and Cantonesem. Pls implement also.."
- **Implemented code foundation:** Added separate selector identities for Mandarin Simplified (`ZH`), Mandarin Traditional (`ZH_HANT`) and Cantonese/Yue (`YUE`, `yue-HK`). Added OpenCC4j 1.14.0 (Apache-2.0) for fully offline phrase-aware Simplified↔Traditional conversion and Hong Kong regional Traditional output. Main translation output now shows Simplified and Traditional forms, and Pinyin is generated only for Mandarin. Cantonese is a distinct selector but is explicitly blocked with a clear message until a genuine Cantonese model is integrated; no Mandarin fallback is allowed.
- **Model research:** Candidate `hou000123/zh2yue-translation` advertises MIT licensing, Chinese→Cantonese translation, 77.5M parameters and a 310 MB F32 weights file; its declared base model `Helsinki-NLP/opus-mt-zh-en` is CC-BY-4.0. It is one-way only and is not yet packaged as Android/ONNX inference. A separate Cantonese→Mandarin mT5 candidate advertises Apache-2.0 but has 0.6B parameters and no validation results in its model card. Neither is approved for release until full dependency/dataset licences, model quality, Android runtime, memory, size, and bidirectional coverage are verified.
- **Voice/pronunciation:** Cantonese locale tag is identified as `yue-HK`, but a genuine Cantonese TTS voice and Jyutping are not integrated. System TTS must report unsupported voice rather than silently speak Mandarin.
- **Changed files:** `Lang.kt`, `ChineseScriptConverter.kt`, `OfflineTranslationEngine.kt`, `OfflineModelsScreen.kt`, `MainActivity.kt`, `BulkScreen.kt`, `UiParts.kt`, `WordList.kt`, `MyMandarinTranslators.kt`, `app/build.gradle.kts`, `ChineseScriptConverterTest.kt`, `OfflineTranslationTest.kt`.
- **Commits:** `55cbba731808143d0fa153b203e5e318925112b1`, `123bf3eb3605bab106aec6b69718098a3a4b07cb`, `92d3c91e5ffa364840e6c8b60451a7c692872f07`, `99f4370e736da7b40e3f7fdea36c5ad7ff417e43`, `c3527512fcbdee317eae0116033fb221ecdc8d3b`, `85d561ceddce677a626557aaa9d7858779279632`, `e1f6936fb8270343ef7cbdb478b85dfa67d2f680`, `4732794d9b96629a01c6c07543114ae98bbac23d`, `85034992e739d32b55bc5b039686ca5a643a1551`, `f250ff83532e5284e2938b152629b384b41c722c`, `1d6dccd0e0d47f41fb95d0b195985500d2285a6e`, `2c579a3e2d693f016b0a656f4f5ed37e6677f57d`, `1e7a4b5b5165d241eac89b7890249b68f3a867b2`, `a06e1c905f2bf7e43a48f9d892d322ffcf0e82bd`, `1c6c23a05018ad7dfd3eee7733ff24903151b101`, `fce75a49c3738cbd125460edf2a872d911bce84d`.
- **Verification:** Automated build/test and APK status pending. These language features must not be marked complete yet.
- **Research sources:** OpenCC4j Apache-2.0 and HK/TW conversion API: https://github.com/houbb/opencc4j ; Cantonese→Mandarin model: https://huggingface.co/botisan-ai/mt5-translate-yue-zh ; Mandarin→Cantonese model and 310 MB weights: https://huggingface.co/hou000123/zh2yue-translation ; base model CC-BY-4.0: https://huggingface.co/Helsinki-NLP/opus-mt-zh-en .


## Mandarin script / Cantonese implementation follow-up – 2026-12-23 19:18 CET
- **AI / contributor:** ChatGPT – GPT-6.
- **Additional code fixes:** Bulk translation now targets only supported German/English/Mandarin languages and rejects Cantonese input explicitly; it does not try to translate every enum value. Added tests that Cantonese cannot map to the Mandarin provider. Fixed a Kotlin compile error in the tab selected-semantics block by renaming the shadowing local variable.
- **Latest code commits:** `871ed873f41da0a29a35bafaeb337d1c81febd19` (bulk language guard); `8fd233c56d32bc7d2bb2a8e3c33adee91db63da8` (compile fix); `1ada12da7c166ec2f0e859f627e255b730d45f2c` (Cantonese isolation test).
- **CI evidence:** Run #137 failed during Kotlin compilation at `MainActivity.kt:257` with a local-variable shadowing error. Fix committed as `8fd233c`; CI run #138 was queued/in progress when this record was written. Do not report tests or APK as passing until run #138 or a later run completes successfully.
- **Current scope:** Mandarin Simplified/Traditional script conversion is implemented in source but awaiting successful build/tests. Cantonese remains a distinct selectable language only; actual translation model, bidirectional coverage, Jyutping and genuine Cantonese voice remain unfinished.


### CI verification update – run #138
- **Timestamp:** 2026-12-23 19:24 CET (UTC+01:00).
- **AI / contributor:** ChatGPT – GPT-6.
- **Evidence:** GitHub Actions run #138 compiled the Kotlin app and unit-test sources successfully; `gradle :app:testDebugUnitTest --no-daemon` reported **BUILD SUCCESSFUL**. The run was then cancelled during cleanup because the ToDoList/DoneList tracking commit updated the branch before the workflow advanced to the APK step. Therefore unit tests passed on the code at commit `8fd233c56d32bc7d2bb2a8e3c33adee91db63da8`, but APK build remains unverified. Trigger a fresh complete build on the current branch head.


- **CI follow-up:** Run #140 was cancelled because the subsequent DoneList evidence update pushed another commit while it was running. Start a clean full workflow on the current branch head and do not push further tracking changes until it finishes. No APK is yet verified.


- **CI orchestration note:** Run #141 was cancelled during checkout because a later ToDoList tracking commit updated the branch. This is the final planned tracking push for this session; let the next run complete before any further branch updates.


## Animated working indicator – implementation started
- **Timestamp:** 2026-12-23T18:45:11.426Z (UTC; CET/CEST local equivalent recorded by GitHub commit time).
- **AI / contributor:** ChatGPT – GPT-6.
- **User request:** Add a timer or a blue block moving left-to-right as a working indicator.
- **Decision:** Implemented the moving blue block (rather than a countdown timer), because it communicates ongoing work without inventing a completion time.
- **Code:** Added a Compose infinite animation labelled “Translating…” while the translation request is active; the blue block moves left-to-right and back inside a pale-blue track.
- **Changed file:** `app/src/main/java/com/example/mymandarin/MainActivity.kt`.
- **Commit:** `aa3b5c65d521a43b8a8b219ed10b83fb7e667b16`.
- **Status:** IN PROGRESS / ORANGE. Build, tests, screenshot and real-device behaviour are not yet verified. Do not move this item to DoneList as complete until those checks pass.


## 2026-12-23 – Phase 1, Task 3: Main-tab transient navigation cleanup (partial)
- **Timestamp:** 2026-12-23 19:50 CET (UTC+01:00).
- **AI / contributor:** ChatGPT – GPT-6.
- **Branch:** `work/phase1-inspection-and-audit`.
- **Change:** Main-tab selection now routes through `AppState.selectTab()` and clears stale full-screen subpages, confirmation dialogs, map overlays and favourite-picker state before entering the selected destination. Reselecting the current tab also dismisses stale transient layers.
- **Changed files:** `app/src/main/java/com/example/mymandarin/MainActivity.kt`, `app/src/main/java/com/example/mymandarin/NavigationBack.kt`, `app/src/test/java/com/example/mymandarin/NavigationBackTest.kt`.
- **Commits:** `0f86323274fab68c6373f15582cca45bfeea52e9` (pure navigation reducer); `d20f4571a386ad4ff8a4dce021c9bc31460dc31d` (two unit tests); `4f16f8a28a54380ddb94fd033799ee1c0638eff5` (MainActivity integration).
- **Tests:** two new JUnit tests added; not yet executed. Existing navigation tests have not yet been rerun against this head.
- **Build/APK:** not yet verified; no APK claimed from this change.
- **Device:** not tested.
- **Status:** Task 3 remains IN PROGRESS. Do not mark it complete until navigation review, automated tests, APK build and required device checks are complete.


## Voice and Cantonese implementation update – 2026-12-23T19:57:36+01:00
- **AI / contributor:** ChatGPT – GPT-6.
- **Branch:** `work/phase1-inspection-and-audit`.
- **Actual code changes:** Added `OfflineVoiceSupport.kt`, which selects only installed voices that do not require network access and checks exact language/region. Cantonese requires `yue-HK`; Mandarin `zh-CN` / `zh-TW`; it will not accept `zh-HK` or `zh-CN` as Cantonese. Main Translate speech input now requests offline recognition preference. Main TTS playback uses the strict local-voice selector and reports a missing voice rather than falling back to a network voice or Mandarin.
- **Tests added:** `OfflineVoiceSupportTest.kt` covers Cantonese/Mandarin locale separation, Mandarin script regions and German/English locale checks. These tests have not yet been run on this commit.
- **Commits:** `4a04634e4a8d1f0aa9eaa32d22e26e5a47a18e3b` (offline voice selector); `a0c9c6f77df26697b1b0d1a3982aba5a40363a78` (tests); `11bae25214e9f52ac36de39babfffeb75d58b0d2` (speech/TTS integration).
- **Research:** Qwen cloud TTS is excluded because published pricing is usage-billed with temporary or region-limited free quotas. Sherpa-ONNX documents Android/Kotlin local ASR/TTS. Cantonese ASR candidate: WenetSpeech-Yue ONNX (Apache-2.0 listing; large model); Cantonese TTS candidate: CosyVoice2-Yue (Apache-2.0 listing); Jyutping sources include rime-cantonese (CC-BY-4.0) and ToJyutping (BSD-2-Clause).
- **Not complete:** Android recognizer's offline preference is not a guarantee; no Sherpa microphone runtime is integrated. No genuine Cantonese translation inference, Cantonese TTS inference, Jyutping dictionary, voice selection UI, playback controls, audio cache, model download management or device test yet. No language is declared fully voice-verified.
- **CI:** run #154 passed unit tests for the earlier navigation fix but was still building the APK at the time of this entry. Runs #157/#158 were superseded/cancelled by subsequent commits; run #159 is queued for the latest voice code. Do not claim this voice code has passed CI.


## Translation, voice and CI follow-up – 2026-12-23T20:00:28+01:00
- **AI / contributor:** ChatGPT – GPT-6. **Branch:** `work/phase1-inspection-and-audit`.
- **Local language detection:** Added `LanguageDetector.kt` and tests. It detects German/English from conservative word/diacritic signals, distinguishes Simplified Chinese and probable Cantonese using Cantonese-specific markers, and refuses to guess Mandarin vs Cantonese from Traditional script alone. Connected an Auto-detect button to the Translate screen.
- **Voice UI:** Added separate playback buttons for German, English, Mandarin Simplified and Traditional, a stop control, and 0.6×–1.4× speed adjustment. Cantonese input has a Cantonese-only speak request; if no exact offline yue-HK voice is installed, it reports unavailable and does not substitute Mandarin.
- **Commits:** `05de3f66c69e12125a31803264365a52046a7286` (multilingual voice controls); `7e4c7034fc655cd278942ed4eb775c7cbc7dd9f3` (language detector); `81445db0f3ddff2ecb1042f265fbc0e361afd7e6` (detection tests); `4cc817afc2f12060cb590f86c706ad103ba112ea` (UI integration).
- **Verification:** Code and tests are committed; latest CI runs #164–#166 are in progress/queued. No passing CI claim for these new commits yet.
- **Cantonese research correction:** OPUS-MT multilingual Chinese model cards show yue-related language tags, including a zh→de model accepting Yue-Han source and de→ZH models listing yue target tags. However, model files are large and their Android ONNX/tokenizer path is not integrated. Sherpa-ONNX supports local Android ASR/TTS, but the currently listed Cantonese VITS model's upstream licence is not stated, so it is not approved for distribution. Tencent HY-MT1.5/2 is excluded from the app's candidate list because its community licence excludes the EU/UK/South Korea; do not use it for a Germany/EU release.
- **Still incomplete:** no genuine Cantonese translation runtime, no verified Jyutping engine, no integrated local Sherpa ASR/TTS, and no real-device tests. Current speech recognizer's `EXTRA_PREFER_OFFLINE` is only a preference and does not guarantee offline recognition. Current TTS only speaks with an installed offline system voice. Full translation remains ORANGE/unfinished.
- **CI run #154:** Unit tests passed and `:app:assembleDebug` succeeded. Artifact upload failed because workflow generated `myMANDARIN-v0.154.apk` but attempted to upload `myMANDARIN-v154.apk`. Fixed upload path in workflow commit `9ebe23ee122eedd28dd3ca6f06556f5d91edaa4b`.
- **CI orchestration:** runs #157–#159 and #161–#163 were cancelled/replaced while a single branch concurrency group had an active and pending run. Updated workflow to use per-commit concurrency groups and ignore Markdown-only tracking changes: `0874999dbee6c627c8aeb5bfe16b3d7117791d17`. Verify by allowing the latest workflow to finish.


## Local Qwen voice engine implementation – 2026-12-23T20:10:35+01:00
- **AI / contributor:** ChatGPT – GPT-6. **Branch:** `work/phase1-inspection-and-audit`.
- **Runtime:** Added MIT-licensed ggtts Android AAR v1.1.2, pinned by SHA-256 in Gradle and arm64-v8a only. The AAR download is verified before build; model weights are not bundled in the APK.
- **German/English/Mandarin model pack:** Qwen3-TTS 0.6B CustomVoice Q4_K_M, 605 MB talker plus 255 MB codec. Download is user-triggered from a pinned Hugging Face revision; both files are size-checked and SHA-256 verified. Supports `de`, `en`, and `zh` (Simplified/Traditional text uses Mandarin speech).
- **Cantonese voice:** User-triggered install uses ggtts's pinned 1.59 GB Cantonese Q4 model/codec and its built-in SHA verification. It is loaded as the distinct Cantonese voice; no Mandarin substitution. Qwen CPU rendering is streamed as 24 kHz PCM to Android AudioTrack; text is chunked at 45 characters for Yue and preserves whitespace. Stop/replay/speed controls are wired.
- **Fallback:** Android system TTS is allowed only when a matching installed voice does not require network. Cantonese requires exact `yue-HK`; it never accepts Mandarin `zh-HK`/ `zh-CN` as Cantonese.
- **Commits:** AAR Gradle integration `35e0fd72a33f048a204517e67a9c2a9523fd744d`; Qwen engine `2c2502a6c18955653de15d878d4066b97b248c17`; Cantonese installer configure path `5c276388932d6732bb5b8345b72d1318c9c062f7` and JSON correction `51adca3fcabdc18bd38985b32b503447f9b8bb22`; UI engine integration `56306380869f597e022a2710222dacf155814f4c`; install controls `5ee307aec10af9db53ae2d8167867a3ea8834459`; scope fix `f03140dd3777e2ba4bcc5c8b674dd3029fd5afe7`; controls placement `08b8dc2f00aeaec585ac3e2ea5494c9c0ecfca05`; whitespace chunking `3550b604c7a424573a4a2b354d864d09337ca841`; chunk tests `fb289859e76c5e3e550b7059b9fc8e4a399309be`, `bc98286e33b5ea95a0fce48261a4396e7a4c747c`.
- **Tests/build:** run #182 is currently testing the complete Qwen integration. Earlier run #171 proved the AAR downloads and APK packages successfully, but its artifact upload was blocked by GitHub Actions storage quota. Release route v0.173 was verified and has an APK asset; it predates the Qwen engine and is not the latest build.
- **Still incomplete:** no physical-device TTS test, no ASR model integration, no genuine Cantonese translation inference, no Jyutping engine, no audio history/cache. This is partial implementation, not a finished translation release.
- **€0:** no cloud Qwen API or paid inference is called. All voice models are local and downloads occur only after the user taps the install button. Public model downloads are free; no billing fallback exists.


## Scope and evidence reconciliation – 2026-12-23 20:46 CET
- **AI:** ChatGPT – GPT-6. **Branch:** `work/phase1-inspection-and-audit`.
- **Current approved languages:** German, English and Mandarin only. Mandarin supports Simplified and Traditional scripts. Cantonese, Yue, Jyutping and Cantonese voice/ASR are excluded by the user's latest instruction.
- **Historical log clarification:** Older entries below this note that describe Cantonese selectors, models, voice or Jyutping are historical records of work that was subsequently removed. They are NOT current product requirements and must not be reintroduced. Current source cleanup is recorded in DoneList; legacy enum/history support is permitted only for reading old saved data.
- **Latest CI:** #267 passed unit tests and APK build/release on commit `8e6d180e4ee207d05d7ae2740670f4a397e4164c`; verified APK v0.267 is available. Device verification remains outstanding.
- **Next implementation order:** Continue first unfinished eligible backlog item: Phase 1 Task 3 Navigation (still IN PROGRESS; requires review and device checks), then Task 4 Settings. Translation Tasks 19–28 remain IN PROGRESS/PLANNED until runtime, model licensing, output quality and airplane-mode tests are evidenced.


**Task 3 progress update (2026-12-23 21:01 CET):** Added focused tests for each transient Back layer independently, dismissal returning to the Translate tab, and selecting Translate while all transient layers are active. This is additional automated coverage, not proof of Compose UI or real-device behaviour. Task 3 remains IN PROGRESS.


**Task 3 CI update (2026-12-23 21:05 CET):** GitHub Actions #268 completed SUCCESS for source commit `1e7a7458c3bda228460452928ad77d8fd210cf00`. Unit tests, debug APK build, checksum, artifact upload and release steps all passed. Release `v0.268`; APK SHA-256 `8af881ab4c235c3a4b7b067a1a4eef45f12a7fbca2d896bb7cbf68d73d0c3196`. This verifies CI, not real-device navigation. Task 3 remains IN PROGRESS pending UI/device regression checks.


## 2026-12-23 – APK archive folder integration (verified)

- **AI:** ChatGPT – GPT-6. **Timestamp:** 2026-12-23 21:42 CET (UTC+01:00). **Branch:** `work/phase1-inspection-and-audit`.
- **User requirement:** Keep APKs inside this same GitHub repository under `myAPKs/`; phone downloads should use Android's normal Downloads folder. Do not create another repository and do not change source repository visibility.
- **Workflow correction commit:** `950574e666955211d13c9261797e77cec0fdf689`. Removed reliance on Actions artifact storage, force-added APK files despite the generic `*.apk` ignore rule, serialized builds per branch, rebased before push and made release creation idempotent.
- **CI evidence:** [Build APK #270](https://github.com/airobotx888x-png/myMandarin/actions/runs/51432575696) completed SUCCESS. Unit tests, APK build, checksum generation, commit into `myAPKs/` and release publication all passed.
- **Repository evidence:** `myAPKs/myMANDARIN-v0.270.apk` exists (91,825,293 bytes) and `myAPKs/myMANDARIN-v0.270.apk.sha256` exists. SHA-256 `04d4c438c7492dfc5445eccc0d038e91745ef39a8a030a3db93053657cec36da`; it matches the uploaded v0.270 release asset digest.
- **Release:** https://github.com/airobotx888x-png/myMandarin/releases/tag/v0.270 . The repository is private; downloads require a signed-in account with repository access. This task verifies CI publication and checksum metadata, not installation on the user's phone.


**Task 3 UI-test implementation update (2026-12-23 21:44 CET; ChatGPT – GPT-6):** Added Android Compose instrumentation coverage for the five main tabs: visibility, initial selected tab, destination callback/selection after taps, and exposure of exactly five accessibility Tab roles. Added Compose UI test, AndroidX test runner and instrumentation dependencies, and updated the build workflow to execute `:app:connectedDebugAndroidTest` on an API 35 x86_64 emulator before APK assembly. Commits: `845d6537718ea77d483d15f19c20c66bd9b41b3c` (Gradle dependencies), `7636a3d4e57eb395ffca79edd395321b545b4cc0` (emulator CI step), `c0bba86d80cada72f0b2cc3431f058c06687dfe2` (initial UI tests), `92685d22fe8d6f3114c29121076af644c793fb4f` (stable semantics matcher). GitHub Actions run #275 (ID `51433965772`) is now queued/pending for latest code commit `92685d22fe8d6f3114c29121076af644c793fb4f`; no UI-test, APK or emulator pass is claimed yet. Task 3 remains IN PROGRESS. Manual real-phone Back gesture/button validation also remains outstanding.

**UI-test robustness correction (2026-12-23 21:46 CET; GPT-6):** The tab-selection instrumentation test now keeps a single Compose content tree mounted and uses `mutableStateOf` for selected-tab state, avoiding a repeated `setContent` call during the test loop. Commit: `5a85a85a5a82f3c538553c3adaecc18d0c0bf527`. The current Actions queue still contains older builds; this latest correction must be covered by a new successful emulator run before Task 3 can advance.


## Live implementation status – 2026-12-23 22:02 CET
- **AI:** ChatGPT – GPT-6. **Branch:** `work/phase1-inspection-and-audit`.
- **Task 3 Navigation:** IN PROGRESS. The Compose navigation instrumentation job in Actions #296 is still running; no emulator pass is claimed. Manual physical-phone navigation/Back verification is still outstanding.
- **Task 4 Settings/DataStore:** IN PROGRESS. Settings repository, migrations for theme/speech speed/NLLB consent/Pixabay key, strict MyMemory-only provider policy and validation tests are implemented. The new restart-and-key-removal test commit is `b5aeec739f9cfb0430e512737ef05ca27953e799`; its Actions run #298 is PENDING and must pass before this newest test is verified.
- **APK evidence:** Actions #296 (run ID `51436725850`, source commit `3cfecf0cc014fb2b318cbeb4ee3eb5e7a32810a8`) completed its unit-test and APK build/release job successfully. APK v0.296 is present in `myAPKs/` (92,268,532 bytes); SHA-256 `7e17cc70c69c33784db9da3340ea8b57eab7229eebe9e325413c2d895b29cd0d`. This APK was built from the earlier workflow commit and does NOT include the newer restart-test commit `b5aeec7...`.
- **Next gate:** Wait for #298 and emulator job #296; diagnose and fix any failures. Then verify a build from the latest source commit. Do not mark Task 3 or Task 4 complete until all required automated and device evidence exists.


**Pixabay settings editor race fix (2026-12-23 22:03 CET):** The DataStore collector now observes the latest editing state via `rememberUpdatedState`, preventing a settings-flow emission from overwriting text while the user is changing the optional Pixabay key. Commit: `ab8ee6146918d0ef4c5b9b6be2a961561d77dade`. CI verification pending; Task 4 remains IN PROGRESS.


**CI queue architecture correction (2026-12-23 22:05 CET; GPT-6):** Removed workflow-wide concurrency, which serialized the emulator UI-test job with APK builds and allowed a stuck emulator to block newer source revisions. Added a concurrency group only to the APK build/publish job, retaining serialized release commits while allowing emulator tests to run independently. Commit: `98e0bd57749fee4ddb5936175c157c07d82811a7`. CI verification pending. Emulator test job retains its 25-minute timeout. Task 3 and Task 4 remain IN PROGRESS.


**Settings restart-test coverage extension (2026-12-23 22:07 CET; ChatGPT – GPT-6):** Extended `SettingsRepositoryTest.settingsSurviveRepositoryRecreationAndPixabayKeyCanBeRemoved` to assert that the NLLB non-commercial consent flag also survives repository recreation, in addition to theme, speech rate and Pixabay key. Commit: `b7537c92dfbff849453f6b620b8770aa49f85633`. Automated verification pending. Task 4 remains IN PROGRESS.


**CI failure diagnosis and DataStore test correction (2026-12-23 22:12 CET; ChatGPT – GPT-6):** CI #300 build job failed in `SettingsRepositoryTest.settingsSurviveRepositoryRecreationAndPixabayKeyCanBeRemoved`: DataStore rejects creating a second active instance for the same file (`IllegalStateException`, `OkioStorage.kt:65`). Corrected the test to copy the flushed persisted preferences snapshot to a fresh temporary file before creating the reopened test repository; this avoids violating DataStore's single-instance-per-file rule while checking restored values. Source commit: `e89a5f2f9984ff56a8ff55b8f8e08f4d4d6ede30`. Re-test pending. CI #296 build/unit job passed, but emulator UI job remains stuck at emulator step; CI #300 unit job failed on this test; #301 includes the same failing test and is running. Navigation/settings remain IN PROGRESS; no failure is marked complete.


**Emulator boot timeout investigation and workflow mitigation (2026-12-23 22:18 CET; ChatGPT – GPT-6):** Inspected CI #300/#301/#302 navigation job logs. All three emulator jobs failed before Gradle instrumentation started: repeated `adb: device 'emulator-5554' not found`, then `Timeout waiting for emulator to boot`; this is infrastructure/emulator startup, not a Compose test assertion failure. Updated `.github/workflows/build-apk.yml` to use explicit headless SwiftShader/no-audio/no-camera/no-boot-animation emulator options, increased boot timeout to 900 seconds, and added pre-test ADB boot diagnostics. Commit: `0feed850ea16d58af7636a74f0d0a6961afe129a`. New CI verification pending. Navigation UI tests remain unverified; task remains IN PROGRESS.


**Build artifact evidence (2026-12-23 22:20 CET; ChatGPT – GPT-6):** Although CI #302's emulator job failed before tests could start, its independent build job passed unit tests and APK assembly and published v0.302. Verified `myAPKs/myMANDARIN-v0.302.apk` (92,268,532 bytes), checksum `5da2f437e2eb9bc6a6790adb36b4fd9d5f5d6469c514f9573bfec1700068be62`, matching the GitHub Release asset digest. Release: `https://github.com/airobotx888x-png/myMandarin/releases/tag/v0.302`. This artifact contains source commit `e89a5f2f9984ff56a8ff55b8f8e08f4d4d6ede30`; it does not contain the later emulator workflow mitigation. CI #303 is queued for that workflow change. Navigation UI test status remains unverified.
