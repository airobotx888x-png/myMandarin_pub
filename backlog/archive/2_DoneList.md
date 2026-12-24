# 2_DoneList – completed work

Only work actually completed is listed here. A documentation task is not evidence that the corresponding app feature has been implemented.

## 2026-12-23

- **Timestamp:** 2026-12-23 17:14:47 CET (UTC+01:00)
- **AI / contributor:** ChatGPT – GPT-6


- [x] **Create the detailed myMANDARIN implementation roadmap.**
  - Added the 10-phase implementation plan and 76 task-level entries to `1_toDoList.md`.
  - Added programmer-hour estimates and implementation approaches.
  - Recorded the planning estimate of 676 programmer hours.
  - Added the strict €0 constraints, implementation workflow and evidence-based completion rules.
  - Evidence: commit on branch `docs/complete-zero-budget-feature-spec` (see GitHub commit history).

**Important:** The app implementation tasks remain PLANNED in `1_toDoList.md`. They have not been moved to Done because no corresponding code, tests, APK or device verification has been completed by this documentation change.

- **Timestamp:** 2026-12-23 17:19:21 CET (UTC+01:00)
- **AI / contributor:** ChatGPT – GPT-6
- [x] **Add mandatory read-first / implement-first instructions at the top of `1_toDoList.md`.**
  - Explicitly requires the coding AI to read both tracking lists before work, follow the existing backlog, and begin the first eligible unfinished implementation task.
  - Requires direct GitHub work, APK build and tests, strict €0 safeguards, AI identity/timestamp declarations, evidence-based updates to both lists, and forbids marking unfinished work complete.
  - **Changed file:** `1_toDoList.md`.
  - **Evidence:** ToDoList commit `d2870f2225c508d8884a7a4574ca59f10aa9510e`.
  - **Scope note:** This completes the documentation/instruction update only. No Android feature code, APK build, or app tests were performed by this change.


## Mandatory AI / contributor declaration

Every AI assistant or human contributor that adds, changes, implements, tests, or completes a task in either list must declare its identity in the task record.

Required fields for every task update:
- **Timestamp:** date, time and timezone (ISO 8601 preferred).
- **AI / contributor:** exact assistant or contributor name (for this work: **ChatGPT – GPT-6**).
- **Action:** what was actually changed or done.
- **Evidence:** commit, changed files, tests, build/APK and device-test result as applicable.

Never attribute work to another AI. Never mark coding or testing complete based only on a plan or documentation change. If the contributor is an AI and its model identity is known, it must state it explicitly.


## 2026-12-23 – Phase 1, Task 1: Inspect existing app

- **Status:** VERIFIED (inspection task only; this does not verify the app's feature completeness).
- **AI / contributor:** ChatGPT – GPT-6.
- **Timestamp:** 2026-12-23 17:23 CET (UTC+01:00).
- **Branch:** `work/phase1-inspection-and-audit`.
- **Repository:** `airobotx888x-png/myMandarin`.
- **Inspected:** `README.md`, `FEATURE_SPEC.md`, `MY_FEATURE_LISTS.md`, Gradle root/app configuration, `settings.gradle.kts`, `gradle.properties`, Android manifest, all 14 Kotlin source files under `app/src/main/java/com/example/mymandarin/`, assets tree, and `.github/workflows/build-apk.yml`.
- **Existing architecture observed:**
  - Kotlin + Jetpack Compose Android app; Gradle 8.10.2 workflow, JDK 17, Android Gradle Plugin 8.7.3, Kotlin 2.0.21, compile/target SDK 35, min SDK 24.
  - Five bottom navigation tabs: Translate, Category, Favorites, History, Menu.
  - Local preferences and JSON-backed history/favorites/photo selection use Android SharedPreferences; Room and DataStore are not currently used.
  - Translation providers include DeepL (default), MyMemory (online service with a stated daily character quota), and OpenRouter (API key required; model default is labelled `:free`). No offline translation model/runtime or model pack is present in the inspected source tree.
  - Language enum currently contains German, English and Mandarin only. No separate Cantonese language, Jyutping, or Simplified/Traditional conversion implementation was found in the inspected files.
  - Android system TextToSpeech is used; no bundled offline voice model is present. Speech input launches the Android recognizer intent.
  - Fruit assets include two numbered image files per fruit in the current assets tree. Other word/category image display relies in part on online Wikimedia image lookup; optional Pixabay access requires a user API key. The current image choice storage is a single URL per German word.
  - Import/export currently covers favorites via clipboard JSON; bulk import reads text/CSV/TSV and calls DeepL batch translation. This is not the full import/export/backup/restore scope in the feature specification.
  - The inspected repository tree contains no app unit-test or instrumentation-test source set.
- **Build/APK evidence:** GitHub Actions run #72 completed successfully for commit `5e6539067e3ce8d2d0fd7ede847f1ed133d1928f`; release `v0.72` contains `myMANDARIN-v0.72.apk` (10,717,391 bytes). This proves a CI APK build only, not automated tests or real-device testing.
- **Important €0 risk identified:** DeepL and OpenRouter are key-based network services; a model label ending in `:free` is not a technical no-billing guarantee. MyMemory is also online and quota-limited, not offline. These services must not be treated as the guaranteed €0 core path. The current source inspection does not establish an enforceable no-charge guarantee for optional cloud calls.
- **Changed files in this session:** `1_toDoList.md`, `2_DoneList.md` (tracking updates only).
- **Commit for ToDoList update:** `1e197a5a41ec7f39b087c5b79bb154a4ef11528f`.
- **Tests/device evidence:** No tests were run by this inspection update; no real device was available. Existing CI run #72 is recorded above and is not claimed as feature verification.

**Next task:** Phase 1, Task 2 – complete the source-level feature gap audit against `FEATURE_SPEC.md` and `MY_FEATURE_LISTS.md`. Task 2 remains IN PROGRESS in the ToDoList.


## 2026-12-23 – Phase 1, Task 2: Feature audit

- **Status:** VERIFIED (source-level audit; not a claim that planned features are implemented).
- **AI / contributor:** ChatGPT – GPT-6.
- **Timestamp:** 2026-12-23 17:24 CET (UTC+01:00).
- **Compared:** inspected Kotlin implementation and repository assets against `FEATURE_SPEC.md`, `MY_FEATURE_LISTS.md`, and the 76-task `1_toDoList.md`.
- **Audit results:**
  - **Translation:** online DeepL/MyMemory/OpenRouter provider paths exist; exact word-list lookup can return local dictionary matches. No offline neural translation runtime or downloadable model-pack lifecycle exists. Six language-pair coverage, dual-target provenance, robust offline fallback and airplane-mode acceptance are not established.
  - **Zero-cost safeguards:** no code-level guard disables key-based or potentially metered providers. OpenRouter's default model name contains `:free`, but that alone does not guarantee no billing. DeepL key selection may use paid or free endpoints; MyMemory has a stated daily quota. Therefore none is approved as the guaranteed core €0 engine.
  - **Voice:** Android TextToSpeech is invoked for Chinese and can be used for German/English through system voices. There is no bundled/offline model management, language-specific voice readiness flow, playback controls/speed selector, or verified voice-pack matrix in the inspected code. Speech recognition delegates to an installed Android recognizer and is not guaranteed offline.
  - **Vocabulary/images:** categories and CSV word list exist. Two bundled image alternatives are present for fruit assets; the current UI does not yet demonstrate two distinct bundled choices for every vocabulary item across all required categories. Non-fruit word imagery and image search can depend on Wikimedia network access; Pixabay requires a user key. The saved photo map stores one selected URL per German word.
  - **Learning system:** no flashcard scheduler, spaced repetition, quiz suite, listening/picture matching exercise engine, adaptive review, daily goal or progress dashboard found in the inspected source.
  - **Chinese learning:** Pinyin generation and pronunciation help exist. No stroke-order animation, handwriting practice, radical database, Traditional/Simplified preference/conversion or separate Cantonese/Jyutping implementation found.
  - **Dictionary/grammar:** local word-list matching exists, but no full searchable licensed offline dictionary, grammar lesson database or examples engine was found.
  - **Conversation/travel:** no structured role-play or offline travel phrasebook implementation found.
  - **Camera/OCR:** no CameraX or OCR implementation found.
  - **History/favorites/data:** SharedPreferences-backed history (capped at 50) and favorite lists exist; favorites can be copied/shared as JSON and imported from clipboard. Bulk import reads text/CSV/TSV and calls DeepL batch translation. Full validated import preview, general JSON/CSV export, duplicate handling, versioned backup/restore and encrypted backup are not established.
  - **Accessibility/reliability:** some custom Compose UI and theme options exist, but adjustable font scaling, screen-reader coverage, contrast audit and automated accessibility checks are not established.
  - **Testing/release:** no app test source set was found in the inspected tree. CI workflow runs a Gradle debug APK build and commits/releases the APK; it does not run unit/UI tests or prove real-device behaviour.
- **Priority conclusion:** Phase 1 navigation cleanup is the next eligible coding task. Settings, history/favorites, copy/share, accessibility and broader test coverage remain later Phase 1 tasks in the existing order.
- **Changed files:** `1_toDoList.md`, `2_DoneList.md` (audit/status documentation only).
- **Evidence:** source files listed in the Task 1 inspection record; feature-spec and feature-list content reviewed. ToDoList status updated to VERIFIED for Task 2.
- **No tests or APK build were run as part of this audit.** Do not interpret this audit as app feature verification.

**Next:** Phase 1, Task 3 – Navigation. Preserve the existing Translate, Category, Favorites, History and Menu destinations while improving the navigation structure and back behaviour.


## 2026-12-23 – Phase 1, Task 3: Navigation (partial implementation; task remains open)

- **AI / contributor:** ChatGPT – GPT-6.
- **Timestamp:** 2026-12-23 17:27 CET (UTC+01:00).
- **Branch:** `work/phase1-inspection-and-audit`.
- **Implemented subtask:** Android system Back now follows the visible navigation stack in priority order: dismiss the Favorites picker, close the map overlay, dismiss a confirmation dialog, close a full-screen subpage, then return a non-home main tab to Translate. At the Translate home tab, Back is left to Android's default activity behaviour.
- **Changed code:** added `app/src/main/java/com/example/mymandarin/NavigationBack.kt`; updated `MainActivity.kt` with `BackHandler` and centralized `AppState.navigateBack()`.
- **Automated tests added:** `app/src/test/java/com/example/mymandarin/NavigationBackTest.kt` contains six JUnit cases for overlay priority, map/dialog/subscreen order, return-to-home, and default Back behaviour.
- **Build pipeline changed:** added JUnit 4.13.2 and changed `.github/workflows/build-apk.yml` to run `:app:testDebugUnitTest` before `:app:assembleDebug`; added per-branch workflow concurrency to prevent overlapping APK build jobs.
- **Implementation commits:** `7e071c066d6bf0690369cecc6df403eae1130869` (resolver), `91bc3d8ea2fd288df74fea28b139f1e5ef50f619` (tests), `92a71b2651b1baa1edb6be327a97b16b0bce56fc` (JUnit dependency), `07da782c8f73e81c375ff60cac28998f2249319f` (BackHandler wiring), `1482108ee10bdee69a56ed6fe9af9d6cdb8d92f7` (CI unit-test step), `89c4486a5741068f0813ef1bdfcf2e1747dbaea7` (workflow concurrency).
- **Tracking update commit:** `89db8c0069a5b70909aa0b8b56ded29b1b0204d8`.
- **CI status at record time:** GitHub Actions run #82 (`51381514755`) was in progress; Gradle setup succeeded and the unit-test step had started. No test pass, APK build success, or device test is claimed yet.
- **Scope:** this is a partial navigation improvement. The broader Task 3 menu/screen/route cleanup remains IN PROGRESS and must not be moved to Done until reviewed and tested.



## 2026-12-23 – Phase 1, Task 3: Follow-up navigation fixes

- **AI / contributor:** ChatGPT – GPT-6.
- **Timestamp:** 2026-12-23 17:31 CET (UTC+01:00).
- **Branch:** `work/phase1-inspection-and-audit`.
- **Changes:** Fixed stale Favorites-picker navigation state: starting a translation, clearing the input/result, or receiving a translation failure now closes the picker; Back also dismisses the picker flag even if its result has become null. Added accessibility tab role and selected-state semantics to each of the five bottom navigation destinations.
- **Changed file:** `app/src/main/java/com/example/mymandarin/MainActivity.kt`.
- **Commits:** `0252c60ec30c31a9c06077d6e87b7abd84d24234` (picker state); `d31f6b43c524c471ecd531f2f7f25c34de0ea75f` (tab semantics).
- **APK evidence from prior state:** Workflow run #84 succeeded, including unit tests and debug APK build. It produced release `v0.84`, asset `myMANDARIN-v0.84.apk`, 10,717,391 bytes, SHA-256 `1387d61cefec5d5f98772174a739209e882bc6007ed215636a105982675abbf0`. This APK contains the initial BackHandler implementation at commit `85c1a5b40c0fcb9a7dd12c61538640ed91473a42`; it does **not** contain the follow-up changes in this entry.
- **Current verification:** New CI is required for the follow-up changes; no compile/test pass is claimed yet. No real-device navigation test has been performed.
- **Tracking update commit:** `cf0694a2b82f0fe9eaf97562a860981dd990bbfa`.
- **Task status:** Task 3 remains IN PROGRESS. Full navigation review and real-device verification are still outstanding.


## User-requested theme-label consistency correction
- **Timestamp:** 2026-12-23 18:27 CET (UTC+01:00)
- **AI / contributor:** ChatGPT – GPT-6.
- **Branch:** work/phase1-inspection-and-audit.
- **Change:** Standardised visible theme labels in `app/src/main/java/com/example/mymandarin/AppTheme.kt`: `China Red`, `Black`, `Green`, `Blue`. Internal enum identifiers and stored preference keys remain unchanged, so existing saved themes remain compatible.
- **Test added:** `app/src/test/java/com/example/mymandarin/AppThemeLabelTest.kt` asserts all four exact labels.
- **Commits:** `7b47dfdff623d04ad3023adf56bdf08438f9c485` (labels); `849829257e661bdf322a254b67e4675b7bff2009` (test).
- **Build/test status:** CI has not yet verified these commits. No APK is claimed from this change. Task 3 remains IN PROGRESS.

## Translation-provider €0 audit – findings only, implementation pending Task 4
- **Timestamp:** 2026-12-23 18:27 CET (UTC+01:00)
- **AI / contributor:** ChatGPT – GPT-6.
- **MyMemory:** the app uses the anonymous GET endpoint without a key. Official usage documentation states 5,000 characters/day anonymously. This is a free, quota-limited online service, not offline translation.
- **DeepL:** the app accepts an unrestricted DeepL API key and selects the paid API host for keys not ending in `:fx`. The current code does not verify plan type or prevent a paid key. DeepL's own documentation distinguishes free and paid API plans and describes usage-based billing for paid plans. Therefore the current UI/code cannot guarantee €0.
- **OpenRouter:** the app lets the user edit the model ID freely and sends requests with a general API key. A `:free` model has $0 model pricing and rate limits, but the same key/API can access paid models; the current app does not enforce a free-only model allowlist or prevent paid billing. Therefore the current UI/code cannot guarantee €0.
- **Action required:** Under Task 4, remove/disable DeepL and OpenRouter from the selectable app flow until the code can technically guarantee no paid endpoint/model and no payment details. Keep MyMemory as an explicitly labelled limited online option, and continue the separate offline translation-engine work in Phase 3.
- **Sources:** MyMemory usage limits https://mymemory.translated.net/doc/usagelimits.php ; DeepL API plans https://support.deepl.com/hc/en-us/articles/360021200939-DeepL-API-plans ; OpenRouter free models https://openrouter.ai/collections/free-models ; OpenRouter pricing https://openrouter.ai/pricing/ .
- **No provider code changed in this audit.** No paid-service claim is made. Task 4 remains PLANNED and Task 3 remains IN PROGRESS.


## 2026-12-23 – Translation runtime repair (strict €0 online path; offline engine still incomplete)
- **Timestamp:** 2026-12-23 18:45 CET (UTC+01:00).
- **AI / contributor:** ChatGPT – GPT-6.
- **Branch:** `work/phase1-inspection-and-audit`.
- **Work performed:** Replaced the provider dispatch with one key-free MyMemory client for DE↔EN, DE↔ZH (zh-CN), EN↔ZH. The main Translate flow still requests both other languages in one action, uses exact bundled word-list matches before network access, adds Pinyin when Chinese text is available, and persists translation history. Bulk import translation now uses the same provider.
- **€0 safeguards:** removed DeepL/OpenRouter from selectable provider enum and Menu UI; removed saved API-key/model settings accessors; deleted `DeepLClient.kt`; no paid API, key, model ID, paid fallback or auto-upgrade is reachable from the translation feature. Added a conservative local 4,500-character/day app budget. This is only a per-install limiter; the provider's anonymous quota is shared by public IP and cannot be guaranteed across other apps/devices.
- **Files changed:** `app/src/main/java/com/example/mymandarin/MyMandarinTranslators.kt`, `Storage.kt`, `MainActivity.kt`, `BulkScreen.kt`; deleted `DeepLClient.kt`; added `app/src/test/java/com/example/mymandarin/MyMemoryTranslationTest.kt`.
- **Test added:** checks all three MyMemory language-code mappings and the conservative daily-budget constant. Automated test/build pending CI.
- **Commit chain:** `93e1c763`, `ea93d323`, `463c6017`, `7ef15b32`, `60a0d203`, `0977bba7`, `957bce4f`, `d365e98a`, `ac6143f3`.
- **Not complete:** no on-device neural model, downloadable model pack, offline free-form translation, auto-detection, Simplified/Traditional conversion, or Cantonese engine was implemented. Exact entries in the bundled vocabulary list can be translated offline; arbitrary new text cannot. Do not call this the full offline translation engine and do not mark Phase 3 complete.
- **Verification:** GitHub Actions run #101 was in progress for an earlier intermediate commit. The final commit still needs CI, APK and real-device validation. No APK is claimed from this change.


## 2026-12-23 – Offline translation runtime foundation (partial; not feature-complete)
- **Timestamp:** 2026-12-23 19:14 CET (UTC+01:00).
- **AI / contributor:** ChatGPT – GPT-6.
- **Branch:** `work/phase1-inspection-and-audit`.
- **Completed coding actions:** Added ML Kit's on-device translation dependency and a runtime for German, English and Chinese; added model readiness checks and user-triggered Wi-Fi-only model downloads for German and Chinese; connected the main Translate and bulk-import translation flows to the on-device engine; added a unit test for language-code mapping.
- **Files:** `app/build.gradle.kts`; `app/src/main/java/com/example/mymandarin/OfflineTranslationEngine.kt`; `OfflineModelsScreen.kt`; `MainActivity.kt`; `BulkScreen.kt`; `app/src/test/java/com/example/mymandarin/OfflineTranslationTest.kt`.
- **Commits:** `415df82fe79a986e383611f9d86b06eb464dd72d`, `c6ccb83ed8ce241099f7b5618d71ab4d8d95f955`, `be710ce68b11c01ef5570e9830e36db984aae3c8`, `d0fd8b8895ba5b1f5ceb227320c5637ec91cc1a0`, `63db5316fd426808b578d39f2ae4ca688631ef23`, `e264a49eb5b0a8c29fcb8fd1dd81705294cc7b74`, `bbd6b5390e87205db323cc99c6f1aa16626f36ca`.
- **Verification:** GitHub Actions was queued for an intermediate commit; the final commit's workflow result is not yet confirmed. No successful build, test pass, APK, or real-device test is claimed.
- **Limitations still open:** Simplified/Traditional conversion; automatic language detection; human-reviewed translation quality across all six directions; visible model size/version/licence and storage estimates; model deletion/update/cancellation/integrity management; airplane-mode and real-device tests. The complete translation feature remains IN PROGRESS.


- **Additional compliance finding (2026-12-23 19:14 CET):** Official Google documentation describes ML Kit on-device APIs as no-cost and offline-capable after model download, but its translation uses Google-trained base models and has mandatory attribution guidance. The current product spec requires open-source models with verified licences. Consequently this ML Kit integration is recorded only as a no-cost prototype and is **not accepted as the final model** until the licence/attribution gate is resolved or an open-source runtime replaces it. Sources: https://developers.google.com/ml-kit/guides ; https://developers.google.com/ml-kit/language/translation ; https://developers.google.com/ml-kit/language/translation/translation-terms .


## 2026-12-23 – Mandarin script variants and Cantonese identity foundation (partial)
- **Timestamp:** 2026-12-23 19:18 CET (UTC+01:00).
- **AI / contributor:** ChatGPT – GPT-6.
- **Branch:** `work/phase1-inspection-and-audit`.
- **Implemented:** Added separate `Mandarin · Simplified`, `Mandarin · Traditional`, and `Cantonese · Hong Kong` language identifiers and selector labels. Added OpenCC4j 1.14.0 (Apache-2.0) for offline Simplified↔Traditional and Hong Kong regional Traditional conversion. Wired conversion into the translation engine, main output and Pinyin display; added tests for script conversion and Cantonese identity. Cantonese is deliberately rejected by translation until a genuine Yue model is integrated, preventing false Mandarin substitution.
- **Cantonese model research:** A Chinese→Cantonese candidate is MIT-labelled and 77.5M parameters/310 MB F32; it is one-way and needs Android inference conversion. A separate Cantonese→Mandarin mT5 candidate is Apache-2.0-labelled but 0.6B parameters and has no reported validation results. Neither is yet approved for the app.
- **Changed files:** `Lang.kt`, `ChineseScriptConverter.kt`, `OfflineTranslationEngine.kt`, `OfflineModelsScreen.kt`, `MainActivity.kt`, `BulkScreen.kt`, `UiParts.kt`, `WordList.kt`, `MyMandarinTranslators.kt`, `app/build.gradle.kts`, `ChineseScriptConverterTest.kt`, `OfflineTranslationTest.kt`.
- **Commits:** `55cbba731808143d0fa153b203e5e318925112b1`, `123bf3eb3605bab106aec6b69718098a3a4b07cb`, `92d3c91e5ffa364840e6c8b60451a7c692872f07`, `99f4370e736da7b40e3f7fdea36c5ad7ff417e43`, `c3527512fcbdee317eae0116033fb221ecdc8d3b`, `85d561ceddce677a626557aaa9d7858779279632`, `e1f6936fb8270343ef7cbdb478b85dfa67d2f680`, `4732794d9b96629a01c6c07543114ae98bbac23d`, `85034992e739d32b55bc5b039686ca5a643a1551`, `f250ff83532e5284e2938b152629b384b41c722c`, `1d6dccd0e0d47f41fb95d0b195985500d2285a6e`, `2c579a3e2d693f016b0a656f4f5ed37e6677f57d`, `1e7a4b5b5165d241eac89b7890249b68f3a867b2`, `a06e1c905f2bf7e43a48f9d892d322ffcf0e82bd`, `1c6c23a05018ad7dfd3eee7733ff24903151b101`, `fce75a49c3738cbd125460edf2a872d911bce84d`.
- **Verification:** CI build and unit tests have not yet been confirmed for the current branch head. No APK or device-test pass is claimed. Task 26 and Cantonese Tasks 70–73 remain open.
- **Research sources:** https://github.com/houbb/opencc4j ; https://huggingface.co/hou000123/zh2yue-translation ; https://huggingface.co/Helsinki-NLP/opus-mt-zh-en ; https://huggingface.co/botisan-ai/mt5-translate-yue-zh .


## 2026-12-23 – Follow-up safeguards and CI compile repair
- **Timestamp:** 2026-12-23 19:18 CET (UTC+01:00).
- **AI / contributor:** ChatGPT – GPT-6.
- **Branch:** `work/phase1-inspection-and-audit`.
- **Changes:** Restricted bulk translation to DE/EN/Mandarin targets and added a clear unsupported-state for Cantonese source input. Added an explicit unit test ensuring Yue cannot be mapped to the Mandarin model. Fixed the Kotlin tab-semantics local variable shadowing that caused CI compile failure.
- **Commits:** `871ed873f41da0a29a35bafaeb337d1c81febd19`, `1ada12da7c166ec2f0e859f627e255b730d45f2c`, `8fd233c56d32bc7d2bb2a8e3c33adee91db63da8`.
- **CI:** Run #137 failed at `MainActivity.kt:257` with "'val' cannot be reassigned"; fix committed. Run #138 is pending/in progress. No passing test/build or APK is claimed.


## CI verification – unit tests passed; APK build not yet run
- **Timestamp:** 2026-12-23 19:24 CET (UTC+01:00).
- **AI / contributor:** ChatGPT – GPT-6.
- **Evidence:** GitHub Actions run #138 compiled main Kotlin and test Kotlin successfully. The log records `BUILD SUCCESSFUL in 1m 3s` for `gradle :app:testDebugUnitTest --no-daemon`. This confirms the unit-test task passed on code commit `8fd233c56d32bc7d2bb2a8e3c33adee91db63da8`.
- **Limitation:** The workflow was cancelled during cleanup after the test task and before the APK build step. Therefore no APK artifact or APK build success is claimed. A fresh workflow is required on the current branch head.
- **Related fix:** Run #137 exposed a pre-existing Kotlin tab-semantics shadowing compile error at `MainActivity.kt:257`; fixed in `8fd233c56d32bc7d2bb2a8e3c33adee91db63da8`.


## Incomplete implementation evidence – animated working indicator
- **Timestamp:** 2026-12-23T18:45:11Z (ChatGPT – GPT-6).
- **Change committed:** `MainActivity.kt` now contains a blue moving-block Compose indicator shown while translation is running. Commit: `aa3b5c65d521a43b8a8b219ed10b83fb7e667b16`.
- **Important status:** This is an implementation record only, NOT a completed DoneList task. It remains ORANGE in `1_toDoList.md` pending CI compile/tests, visual review and device verification. No claim of verified UI behaviour is made yet.


## 2026-12-23 – Phase 1, Task 3: Main-tab transient navigation cleanup (implementation evidence only)
- **Timestamp:** 2026-12-23 19:50 CET (UTC+01:00).
- **AI / contributor:** ChatGPT – GPT-6.
- **Implementation:** Added a pure navigation-state reducer and connected main-tab selection to clear stale transient layers (subpage, dialog, map and favourite picker).
- **Tests added:** `selectingAnotherTabClearsTransientNavigationLayers` and `reselectingCurrentTabAlsoDismissesStaleOverlays`.
- **Files:** `MainActivity.kt`, `NavigationBack.kt`, `NavigationBackTest.kt`.
- **Commits:** `0f86323274fab68c6373f15582cca45bfeea52e9`, `d20f4571a386ad4ff8a4dce021c9bc31460dc31d`, `4f16f8a28a54380ddb94fd033799ee1c0638eff5`.
- **Verification:** Tests have been added but not run; APK build and real-device behaviour are not verified. This is not a completed Task 3 entry and remains IN PROGRESS in the ToDoList.


## 2026-12-23 – Navigation CI compile failure and correction (not complete)
- **Timestamp:** 2026-12-23 (CET, UTC+01:00).
- **AI / contributor:** ChatGPT – GPT-6.
- **Branch:** `work/phase1-inspection-and-audit`.
- **Evidence:** GitHub Actions runs #152 and #153 failed in `:app:compileDebugKotlin` because `MainActivity.kt` imported Compose `offset` from `androidx.compose.ui.draw` instead of `androidx.compose.foundation.layout`. Both runs skipped APK build and artifact upload.
- **Correction:** Fixed the import in `app/src/main/java/com/example/mymandarin/MainActivity.kt`.
- **Commit:** `ab996b3115a001461abde05900478a84bfe97987`.
- **Status:** Correction committed; new CI verification, APK build and device checks are pending. Navigation remains IN PROGRESS; no APK success is claimed.


## 2026-12-23 – Voice safety foundation (partial; not complete)
- **Timestamp:** 2026-12-23T19:57:36+01:00 (UTC+01:00).
- **AI / contributor:** ChatGPT – GPT-6.
- **Branch:** `work/phase1-inspection-and-audit`.
- **Changes:** Added exact-locale, offline-only Android TTS voice selection; Yue is accepted only for `yue-HK`, Traditional Mandarin only for `zh-TW`, Simplified Mandarin only for `zh-CN`. The main playback function refuses network-required voices and explicitly refuses Mandarin substitution for Cantonese. Speech recognition requests offline mode preference.
- **Files:** `OfflineVoiceSupport.kt`, `MainActivity.kt`, `OfflineVoiceSupportTest.kt`.
- **Commits:** `4a04634e4a8d1f0aa9eaa32d22e26e5a47a18e3b`, `a0c9c6f77df26697b1b0d1a3982aba5a40363a78`, `11bae25214e9f52ac36de39babfffeb75d58b0d2`.
- **Tests/build/device:** tests added but pending CI; no APK or real-device voice test claimed.
- **Remaining:** this is only a safety foundation. Device TTS voice presence is not guaranteed; no Sherpa offline ASR/TTS runtime, Cantonese TTS, Jyutping, audio cache, pause/replay/speed controls, or Cantonese translation inference is complete.
- **Research URLs:** https://github.com/k2-fsa/sherpa-onnx ; https://huggingface.co/ASLP-lab/Cosyvoice2-Yue ; https://huggingface.co/jackuh02/WenetSpeech-Yue-ASR-ONNX ; https://github.com/rime/rime-cantonese ; https://github.com/CanCLID/ToJyutping ; https://docs.qwencloud.com/developer-guides/getting-started/pricing .


## 2026-12-23 – Translation detection, voice controls and CI packaging follow-up (partial)
- **Timestamp:** 2026-12-23T20:00:28+01:00 (UTC+01:00).
- **AI / contributor:** ChatGPT – GPT-6.
- **Language detection:** Added conservative local German/English/Simplified-Chinese/Cantonese detection. Traditional Chinese is not automatically called Mandarin because the script is also used for Cantonese; ambiguous cases require a manual choice. Added unit tests and an Auto-detect button.
- **Voice playback:** Added DE/EN/Mandarin Simplified/Traditional buttons, stop and speed controls; added Cantonese input playback request. Playback uses only exact-locale, non-network Android voices; Cantonese is never substituted with Mandarin.
- **Commits:** `05de3f66c69e12125a31803264365a52046a7286`, `7e4c7034fc655cd278942ed4eb775c7cbc7dd9f3`, `81445db0f3ddff2ecb1042f265fbc0e361afd7e6`, `4cc817afc2f12060cb590f86c706ad103ba112ea`.
- **CI #154 evidence:** Unit tests passed; debug APK assembly succeeded; upload failed due to mismatched filename. Corrected upload path in `9ebe23ee122eedd28dd3ca6f06556f5d91edaa4b`. The new workflow per-commit concurrency/path-ignore fix is `0874999dbee6c627c8aeb5bfe16b3d7117791d17`.
- **Status:** These are partial implementation records, not a completed translation release. Latest tests for these commits remain pending; APK artifact and device behaviour remain unverified. Cantonese translation inference, Jyutping, model-backed offline ASR/TTS, audio cache and real-device tests are still open.
- **Research sources:** https://k2-fsa.github.io/sherpa/onnx/ ; https://k2-fsa.github.io/sherpa/onnx/pretrained_models/offline-ctc/index.html ; https://huggingface.co/Helsinki-NLP/opus-mt-zh-de ; https://huggingface.co/Helsinki-NLP/opus-mt-de-ZH ; https://huggingface.co/Helsinki-NLP/opus-mt-en-zh ; https://huggingface.co/Helsinki-NLP/opus-mt-zh-en ; https://huggingface.co/tencent/HY-MT1.5-1.8B-GGUF/blob/main/License.txt .


## 2026-12-23 – Local Qwen3-TTS runtime and Cantonese voice path (partial)
- **Timestamp:** 2026-12-23T20:10:35+01:00 (UTC+01:00). **AI:** ChatGPT – GPT-6. **Branch:** `work/phase1-inspection-and-audit`.
- **Implemented:** MIT-licensed ggtts Android AAR v1.1.2 added through a Gradle download task with pinned SHA-256; arm64-v8a target. Added `QwenVoiceEngine.kt` with local Qwen3-TTS inference, PCM streaming to AudioTrack, stop, speed and text chunking. General Qwen 0.6B CustomVoice model files are downloaded only on user action from a pinned HF revision and SHA-256 checked (605 MB talker + 255 MB codec). Cantonese install uses the AAR's pinned 1.59 GB Hong Kong Yue model and verified model download; no Mandarin substitution. Android system TTS is a strict offline fallback only.
- **Tests added:** `QwenVoiceChunkingTest.kt` checks Cantonese chunk length, punctuation, whitespace preservation and empty text. CI run #182 is currently running tests for the latest code. No TTS audio quality or device playback is marked green.
- **Key commits:** `35e0fd72a33f048a204517e67a9c2a9523fd744d`, `2c2502a6c18955653de15d878d4066b97b248c17`, `5c276388932d6732bb5b8345b72d1318c9c062f7`, `51adca3fcabdc18bd38985b32b503447f9b8bb22`, `56306380869f597e022a2710222dacf155814f4c`, `5ee307aec10af9db53ae2d8167867a3ea8834459`, `f03140dd3777e2ba4bcc5c8b674dd3029fd5afe7`, `08b8dc2f00aeaec585ac3e2ea5494c9c0ecfca05`, `3550b604c7a424573a4a2b354d864d09337ca841`, `fb289859e76c5e3e550b7059b9fc8e4a399309be`, `bc98286e33b5ea95a0fce48261a4396e7a4c747c`.
- **CI packaging:** Run #169 showed tests and APK assembly pass; upload failed due GitHub Actions artifact-storage quota, not build code. The release route was enabled to continue when artifact storage is full. Verified public release v0.173 contains `myMANDARIN-v0.173.apk` (55,103,626 bytes), but it predates the Qwen implementation.
- **Not complete:** latest Qwen code still needs CI, APK release, installation, model download and real-device playback verification. Offline ASR, Cantonese translation and Jyutping remain open.
- **Sources:** https://github.com/dandelion-love/ggtts ; https://huggingface.co/CC-TM/Qwen3-TTS-GGUF/tree/9c57e72bc889ca381fe5e463dd9e22e8201e01fa ; https://huggingface.co/jmtl/hk-cantonese-cc0-qwen3-tts-GGUF ; https://huggingface.co/Serveurperso/Qwen3-TTS-GGUF .


## 2026-12-23 – Translation scope narrowed to German, English and Mandarin
- **AI:** ChatGPT – GPT-6. **Timestamp:** 2026-12-23 (CET, UTC+01:00). **Branch:** `work/phase1-inspection-and-audit`.
- **User instruction:** No Cantonese. Active product scope is German, English and Mandarin, with Simplified/Traditional Chinese display. Cantonese, Yue and Jyutping are excluded from UI and new translation/voice output. Legacy history fields/enum compatibility may remain only to avoid breaking older local data.
- **Code changes:** Main translation now requests only DE/EN/ZH outputs; removed Cantonese selector chips, output rows, voice controls and model-screen entries. Language picker is restricted to the four supported display choices (DE, EN, Mandarin Simplified, Mandarin Traditional). Traditional Chinese auto-detection now selects the Traditional Mandarin script choice. Bulk translation follows the same scope. The NLLB preference persistence method was renamed to avoid a Kotlin JVM setter-signature clash observed in CI.
- **Changed commits:** `25c852ed5c0e948dd826c84d836b88a43546323c`, `d6cc484bdbb9b12ca4fd1d0fd3ad9267b3b03360`, `4a83de6ba15ef3a844a5b62cdca5c36c7cc79f40`, `f2bad5753a7326231561397427074f6d850cc11f`, `d3497dd52836799e6d8a8cece655016b38230897`, `be8fcb112e66da97b9a3cca7ab85caeb7d65b182`, `a33c431b3a9819c6f5217272ff1b17cf791a8734`, `da4d5dda43b2b2beeab27220855d53258f388947`, `8f81de34f037b4299780b67161f9b34d8681d063`, `0289a4085662ed3d74647a28a5bdb45c92557089`, `a8bb15bbe5f70a36de1b197dffb0b4b318a3c456`, `290c53854f15f0c01fad825c369943ac35b99f02`.
- **CI evidence:** Earlier run #215 failed at Kotlin compilation due duplicate JVM signature for `setNllbLicenseAccepted(Boolean)`; the property delegate already generates that setter. The explicit persistence method was renamed. Runs #224–#228 were queued/in progress during this update; no passing build or APK is claimed yet.
- **Translation status:** Not complete. Offline ML Kit and NLLB code paths exist, but all language-pair combinations, model downloads, output quality, low-memory behaviour, offline ASR and voice playback still need successful automated and real-device verification. The NLLB model is CC-BY-NC-4.0 and must only be used within that licence; the default ML Kit route remains available without accepting that licence.
- **€0 status:** No paid API or paid fallback was added. Model downloads are user-triggered and guarded to unmetered Wi-Fi. Strict zero-cost and no-billing claims remain subject to full network/dependency audit.


## 2026-12-23 – Translation route matrix and language-scope cleanup
- **AI:** ChatGPT – GPT-6. **Branch:** `work/phase1-inspection-and-audit`. **Timestamp:** 2026-12-23 (CET, UTC+01:00).
- Added `TranslationPlan.kt` and `TranslationPlanTest.kt` to define and test all supported directions: DE→EN/ZH, EN→DE/ZH, Mandarin Simplified→DE/EN and Mandarin Traditional→DE/EN. Main and bulk translation now share this route matrix.
- Removed the Jyutping engine, its dictionary assets and its unit test. Removed Cantonese voice installation and active offline voice matching. Updated language detector and script/voice tests to German, English and Mandarin only. A deprecated internal `Lang.YUE` enum value and legacy history fields remain only so older saved data can be read; they are excluded from selectors, translation routes, model management and speech output.
- **Additional commits:** `7f72082ccb8a4416703f347fc286563c080e2955`, `aa9874ef89cf6c100c315f2c2461e5e97a574d4c`, `53ce586ce15dfa65fd16d370159701b34bac1f46`, `dc468247b3753fa532e882af3026b06dc14d35ac`, `f9b193fb577fddde82d8238f026c0b00d04a1cf4`, `ee72a5ac9c2bfba11f6f5adb553179be6b083add`, `fc70794d8a01346d52bb7c37eaebdd2704fbc680`, `ab78542cdc02fd3ea386ad94dafa1c908a959709`, `88446138bd1b11494477ec6ec35d1740cee45a04`, `c72fd28333ccdcc5af39d9ac5a4cef12ce9322a1`, `e668b1a6d2c9ea245ab21ebf8eaedafaf3eacc8b`, `6c52c6ece8c6e79e49a21c1bae2a6f8e7c374093`, `64d8d2a0aa54eea6e336e2906bdb5dc7ce5a9c3c`, `c65abb3eee8472a7cfb659282cf19c8f54a5c0b2`, `7e703665170ef160ceaefc03c3484df19b3e9ae8`, `3c547d001a1f23aa7e44d6f5715646855f3368e7`, `0f79699fd1658e8a8f548adf9987c68f26d0e3ef`, `032e3fea888277398bd3a9b24f733f7bc4b93a3e`.
- **CI:** Run #237 failed on a malformed expression-body edit in `OfflineVoiceSupport.kt`; corrected in commit `7e703665170ef160ceaefc03c3484df19b3e9ae8`. Latest run #245 was queued at the time of this record; no successful tests, APK build or device test is claimed.
- **Translation remains unfinished:** ML Kit model-pair execution, NLLB inference, real translation examples/quality, offline mode, model storage/cancellation and real-device voice/ASR need verification. No task is marked complete based only on code presence.


## 2026-12-23 – Long-text handling and first passing automated suite
- **AI:** ChatGPT – GPT-6. **Branch:** `work/phase1-inspection-and-audit`. **Current code head:** `0c012e0c198ff9d81b6f1fd9d5c60273e5dfb750`.
- Added shared `TranslationTextChunker.kt` and tests to split long text at sentence/word boundaries without dropping punctuation, whitespace or line breaks. Both ML Kit and NLLB local engines now use it rather than sending an oversized block or silently truncating NLLB input at the tokenizer limit.
- Added route-matrix tests for all supported language directions and updated script detection so Traditional Chinese requires manual confirmation when the script alone is ambiguous.
- **CI #245:** Unit-test step passed on commit `032e3fea888277398bd3a9b24f733f7bc4b93a3e`; debug APK assembly was still in progress at the last check. This run predates the long-text chunker and final Traditional-script confirmation changes. Latest code CI #252 was queued; no successful build for the current head is claimed.
- **Commits:** `1c191dfab41b2620e15cb3ebb58569e65e043e6c`, `2b36a871f28986a00976b9a87b2fbf5824aed7ee`, `8277a569952c5e27d5f6e1577bad4cdf503db8fa`, `4742408d63265fb26d71e76e1af982b1f474af24`, `0c012e0c198ff9d81b6f1fd9d5c60273e5dfb750`, `4fd85f10a055a0d9c891e99f81b14ac0e47ed798`, `d5213b10211d855673e306ef0f85ddff1084b063`.
- **Not complete:** No real-device model download/inference test, no representative translation-quality validation, no airplane-mode acceptance test, and no APK from the current head. Keep Phase 3 tasks open.


## 2026-12-23 20:41 CET – Verified baseline APK and current verification
- **AI:** ChatGPT – GPT-6. **Branch:** `work/phase1-inspection-and-audit`. **Current code head:** `3f243a23cb50f6dbdf88d86f81ada003d3ac2b75`.
- **CI #245:** completed successfully on `032e3fea888277398bd3a9b24f733f7bc4b93a3e`: unit tests passed, debug APK assembled, checksum generated, release created. Verified release `v0.245`, APK size 91,808,909 bytes, SHA-256 `9a9bb0f6e7030056506548a7efd3784b60b6431754044101ca97124d8c35aa56`. URL: https://github.com/airobotx888x-png/myMandarin/releases/download/v0.245/myMANDARIN-v0.245.apk
- **Version caveat:** v0.245 predates shared long-text chunking, final Traditional-script manual confirmation and the latest no-Cantonese detector/test cleanup. It is a verified baseline, not the current head's APK.
- **Current CI #265:** running against `3f243a23cb50f6dbdf88d86f81ada003d3ac2b75`; no pass/fail or current-head APK is claimed yet.
- **Scope enforcement:** A concurrent commit reintroduced Cantonese into a language-choice test and auto-detection. Both were removed again to follow the user's latest explicit instruction. Active selectors, translation routes, model management, voice and language detection remain DE/EN/Mandarin only.


## 2026-12-23 20:43 CET – Final language-scope enforcement and tokenizer safety
- **AI:** ChatGPT – GPT-6. **Branch:** `work/phase1-inspection-and-audit`. **Current code head:** `8e6d180e4ee207d05d7ae2740670f4a397e4164c`.
- Reconfirmed the active language selector contains only German, English, Mandarin Simplified and Mandarin Traditional. A deprecated internal YUE enum remains only for legacy saved-history compatibility. Cantonese auto-detection was removed; ambiguous Traditional Chinese asks the learner to confirm Mandarin Traditional instead of guessing.
- Shared chunking now defaults to 240 characters, preserves paragraph breaks, punctuation and whitespace, and is used by ML Kit and NLLB. NLLB tokenizer now rejects an oversized segment rather than silently truncating source text at its 508-token limit.
- **Additional commits:** `b15c4d0bf06af960c818ac69a8e17bc6ae2a281d`, `dcd8008a344e5a9db180ae12875c1868dd82c6ac`, `5ceef67307b96f6768f3fb87bc5e8aac6e1a1055`, `e191ee260c34e222299485e7078db911d9a74689`, `6fcf61dbff15392678ae3b4654dc909c6c92931d`, `2b2d0d9086fe98cfd34e8464bc0057b79fb4e56f`, `6900eac7c465f26735052444532ebf71c8504e93`, `3f243a23cb50f6dbdf88d86f81ada003d3ac2b75`, `0b62ec77b964d445d987b901e3b5cf69bcea2b85`, `8e6d180e4ee207d05d7ae2740670f4a397e4164c`.
- **CI:** #245 is a successful earlier baseline (unit tests + APK + release v0.245). CI #265 was still running when checked; CI #267 is queued against the current head. No current-head APK or test pass is claimed yet.
- **Outstanding:** run #267 to completion, inspect test results and APK, then validate actual DE↔EN, DE↔Mandarin and EN↔Mandarin output with downloaded models in airplane mode on a real Android device. Keep Phase 3 orange until that validation is done.


## 2026-12-23 20:46 CET – Scope reconciliation and verified CI #267
- **AI:** ChatGPT – GPT-6. **Branch:** `work/phase1-inspection-and-audit`. **Source commit built:** `8e6d180e4ee207d05d7ae2740670f4a397e4164c`.
- **Current language scope:** German, English, Mandarin Simplified and Mandarin Traditional. Cantonese, Yue, Jyutping and Cantonese voice/ASR are excluded. Historical DoneList entries describing those earlier experiments are retained as an audit trail only; they do not represent current features or requirements. Current implementation cleanup removed the Cantonese translation/voice/Jyutping paths. Legacy enum/history data may remain for backwards-compatible reading only.
- **CI #267:** successful. Unit tests passed; debug APK assembled; release uploaded. Verified release v0.267 APK size 91,825,293 bytes; SHA-256 `74fdc40d5d7b2d16eda721de43944029f191e683e82160921ee98db0a0505cd5`. Download: https://github.com/airobotx888x-png/myMandarin/releases/download/v0.267/myMANDARIN-v0.267.apk
- **Limits:** CI does not prove translation quality, model download/inference on physical hardware, offline airplane-mode operation, ASR or TTS playback. Those remain open; Phase 3 and Phase 4 tasks are not marked complete.
- **Next task:** Phase 1 Task 3 Navigation remains first unfinished task in the authoritative backlog; continue its remaining review/device validation before Task 4 Settings.


## 2026-12-23 – Phase 1, Task 3: Navigation test coverage extension

- **AI / contributor:** ChatGPT – GPT-6.
- **Timestamp:** 2026-12-23 21:01 CET (UTC+01:00).
- **Branch:** `work/phase1-inspection-and-audit`.
- **Action:** Added independent transient-layer BackHandler resolver tests, a final-layer dismissal assertion, and a Translate-tab selection test with all transient layers active.
- **Changed file:** `app/src/test/java/com/example/mymandarin/NavigationBackTest.kt`.
- **Commit:** `1e7a7458c3bda228460452928ad77d8fd210cf00`.
- **CI evidence:** GitHub Actions run #268 (ID `51425626588`) was triggered by this commit and was IN PROGRESS at 2026-12-23 21:01:50 CET; unit tests had not yet started. Earlier CI #267 predates this test addition and is not evidence for it.
- **Remaining:** CI for this commit; Compose UI/navigation regression validation; real-device Back gesture/button validation. Task 3 remains IN PROGRESS.


## 2026-12-23 – Task 3 CI #268 verified

- **AI identity:** ChatGPT – GPT-6.
- **Timestamp:** 2026-12-23 21:05 CET (UTC+01:00).
- **Branch:** `work/phase1-inspection-and-audit`.
- **Source commit:** `1e7a7458c3bda228460452928ad77d8fd210cf00`.
- **Workflow:** [Build APK #268](https://github.com/airobotx888x-png/myMandarin/actions/runs/51425626588).
- **Result:** SUCCESS. Unit tests, APK build, checksum, artifact upload and release creation all completed successfully.
- **Release:** [myMANDARIN v0.268](https://github.com/airobotx888x-png/myMandarin/releases/tag/v0.268).
- **APK:** [myMANDARIN-v0.268.apk](https://github.com/airobotx888x-png/myMandarin/releases/download/v0.268/myMANDARIN-v0.268.apk), 91,825,297 bytes.
- **SHA-256:** `8af881ab4c235c3a4b7b067a1a4eef45f12a7fbca2d896bb7cbf68d73d0c3196`.
- **Scope limitation:** CI does not verify Compose UI navigation on a physical device. Task 3 remains open for manual/device validation and regression review.


## 2026-12-23 – APK archive folder integration (in progress)

- **AI:** ChatGPT – GPT-6. **Timestamp:** 2026-12-23 21:27 CET (UTC+01:00). **Branch:** `work/phase1-inspection-and-audit`.
- **User requirement:** Keep APKs inside this same GitHub repository under `myAPKs/`; phone downloads should use Android's normal Downloads folder. Do not create another repository and do not change source repository visibility.
- **Implementation:** Updating the APK workflow to copy each successful build and its SHA-256 file into `myAPKs/`, then commit that versioned APK into the repository. The folder inherits the private visibility of `myMandarin`; signed-in repository access is required. The existing `myAPK/` build staging and GitHub Release process are retained.
- **Verification:** Pending workflow execution after this change. Do not treat the folder pipeline as complete until a new CI run proves that the APK and checksum appear in `myAPKs/`.


## 2026-12-23 – APK archive folder integration verified

- **AI identity:** ChatGPT – GPT-6.
- **Timestamp:** 2026-12-23 21:42 CET (UTC+01:00).
- **Branch:** `work/phase1-inspection-and-audit`.
- **Workflow fix commit:** `950574e666955211d13c9261797e77cec0fdf689`.
- **CI:** [Build APK #270](https://github.com/airobotx888x-png/myMandarin/actions/runs/51432575696) – SUCCESS. Unit tests, APK assembly, checksum generation, repository-folder commit and GitHub release publication all passed.
- **Verified files:** `myAPKs/myMANDARIN-v0.270.apk` (91,825,293 bytes) and `myAPKs/myMANDARIN-v0.270.apk.sha256`.
- **SHA-256:** `04d4c438c7492dfc5445eccc0d038e91745ef39a8a030a3db93053657cec36da`; matches the v0.270 release asset digest.
- **Release:** https://github.com/airobotx888x-png/myMandarin/releases/tag/v0.270 .
- **Limit:** This verifies CI publication and matching checksum metadata. It does not verify installation on the user's phone. The repository remains private, so GitHub downloads require an authenticated account with access.


## 2026-12-23 – Phase 1, Task 3: Compose navigation UI tests added (verification pending)

- **AI / contributor:** ChatGPT – GPT-6.
- **Timestamp:** 2026-12-23 21:44 CET (UTC+01:00).
- **Branch:** `work/phase1-inspection-and-audit`.
- **Work:** Added Android instrumentation tests for the five bottom tabs: all five labels are visible, Translate is initially selected, each tab click invokes the expected destination and selected semantics, and exactly five Tab roles are exposed to accessibility services.
- **Build pipeline:** Added Compose UI test/AndroidX instrumentation dependencies and configured the existing Build APK workflow to run `:app:connectedDebugAndroidTest` on an API 35 x86_64 Google APIs emulator before APK assembly.
- **Changed files:** `app/build.gradle.kts`, `app/src/androidTest/java/com/example/mymandarin/NavigationTabUiTest.kt`, `.github/workflows/build-apk.yml`.
- **Commits:** `845d6537718ea77d483d15f19c20c66bd9b41b3c`, `7636a3d4e57eb395ffca79edd395321b545b4cc0`, `c0bba86d80cada72f0b2cc3431f058c06687dfe2`, `92685d22fe8d6f3114c29121076af644c793fb4f`.
- **Verification:** No workflow run is associated with the latest commit at the time of this record. Therefore the instrumentation tests have not been proven to compile or pass, and no new APK is claimed. The GitHub Actions workflow definition is enabled. The physical-device Back gesture/button test remains outstanding.
- **Status:** Task 3 remains IN PROGRESS; this entry records implementation, not completion.


### Task 3 emulator CI status – run #275 queued
- **Timestamp:** 2026-12-23 21:45 CET (UTC+01:00). **AI:** ChatGPT – GPT-6.
- **Workflow:** [Build APK #275](https://github.com/airobotx888x-png/myMandarin/actions/runs/51433965772).
- **Head commit:** `92685d22fe8d6f3114c29121076af644c793fb4f`.
- **Observed state:** GitHub Actions run #275 is queued/pending. No job results are available yet. Do not claim Compose tests, APK build or emulator execution as passed until the run completes successfully.
- **Task 3:** remains IN PROGRESS; physical-device navigation test is still outstanding.


### Compose UI test state correction – 2026-12-23 21:46 CET
- **AI:** ChatGPT – GPT-6.
- **Commit:** `5a85a85a5a82f3c538553c3adaecc18d0c0bf527`.
- **Change:** The tab-selection test now mounts Compose content once and uses `mutableStateOf` so selection changes recompose correctly; it no longer calls `setContent` repeatedly within a single test.
- **Verification:** Code change committed; no successful instrumentation run yet. Older queued/in-progress workflow runs do not include this latest test correction. Task 3 remains IN PROGRESS.


## 2026-12-23 – Phase 1, Task 4: DataStore settings implementation started

- **AI / contributor:** ChatGPT – GPT-6.
- **Timestamp:** 2026-12-23 21:52 CET (UTC+01:00).
- **Branch:** `work/phase1-inspection-and-audit`.
- **Task 3 gate:** Compose tab UI emulator run #276 (ID `51434486601`) remained IN PROGRESS. Physical-device Back gesture/button validation cannot be performed from GitHub CI and remains open for the user's Android device. Task 4 is independent, so implementation proceeded without marking Task 3 complete.
- **Implementation:** Added a Preferences DataStore repository with migration limited to theme and speech-rate keys; wired app theme and voice-speed persistence to DataStore; removed synchronous legacy theme access and obsolete provider preference writes. The effective provider is always `Provider.MYMEMORY`; legacy/unknown paid-capable provider values are not restored. The €0 allowlist contains MyMemory only.
- **Tests added:** DataStore theme/speech-rate persistence; speech-rate bounds and non-finite handling; legacy paid-provider value cannot change the effective provider.
- **Changed files:** `app/src/main/java/com/example/mymandarin/SettingsRepository.kt`, `app/src/main/java/com/example/mymandarin/MainActivity.kt`, `app/src/main/java/com/example/mymandarin/AppTheme.kt`, `app/src/main/java/com/example/mymandarin/Storage.kt`, `app/src/test/java/com/example/mymandarin/SettingsRepositoryTest.kt`, `app/build.gradle.kts`.
- **Commits:** `e6dbac8d05fbcee2e6036ff3c230b62ea1a9ff99`, `c73752cdb2d3e35f52d156f9e22642d34abcf74a`, `f48a138af4e2ed029b89b4523c1b1aee64adba7f`, `7c1aa55b7ab35976bef6fd762672a0a04f6f6c45`, `28155aac433f1bd9295ce9a7855783bfbadb3c73`, `6b887d324ff85e9fd53e9454e81612e47d7407d4`, `2080187a92f1ecce1d0d33307608ad0526f800cc`, `64c3d1922b68e66bf9b39012658356c04fd28b39`.
- **CI:** The individual intermediate runs were cancelled by the branch concurrency group while #276 was active. Latest source run #284 (ID `51435403256`) is PENDING. No DataStore build or test pass is claimed yet.
- **Status:** Task 4 remains IN PROGRESS. Task 3 remains IN PROGRESS. No task moved to VERIFIED.


### Follow-up implementation – Settings menu and defaults tests (23 Dec 2026)

- Added persistent voice-output speed controls to Menu (decrease, increase, reset to 1.0×); values are saved through DataStore and clamped to 0.6×–1.4×.
- Added explicit provider disclosure in Menu: key-free MyMemory limited free tier, with no paid provider or paid fallback configured.
- Grouped theme controls under an Appearance label.
- Added fresh-install defaults test: China Red theme, 1.0× speech speed, MyMemory-only provider.
- Commits: `0d07ddfaf55cfee3e1642738f49c7d992a3ccedc`, `7d642101a14caf71e9fe4f89c7e03f637b1ee639`.
- Verification remains pending: emulator run #276 is still reported in progress; latest source workflow run must complete before these changes can be marked verified.


### Settings consent migration and CI queue recovery (23 Dec 2026)

- Added DataStore persistence for the NLLB non-commercial licence-consent flag and migrated the existing `nllb_noncommercial_accepted` SharedPreferences key. The consent remains opt-in and defaults to false on a fresh install.
- The licence checkbox now updates the in-memory state and DataStore; it no longer writes directly to SharedPreferences.
- Extended settings tests to verify licence-consent persistence and false default.
- Commits: `cf9474d207d176b06c42aebee2412726a0ebe323`, `702579ba55351030b361a0e73e18d653d9806824`, `d9c17daf20cded33b7e68a5b35dc18602199c9e5`.
- CI queue recovery: old run #276 (ID `51434486601`) remained stuck on the Android emulator UI-test step with no status refresh. Changed concurrency group to a new queue generation and added a 30-minute job timeout for new runs. Run #287 (ID `51435970433`) started on the new queue generation; latest source run #290 (ID `51436118221`) is pending. No new settings build/test success is claimed yet.


### Optional Pixabay API key settings migration (23 Dec 2026)

- Migrated the existing optional `pixabay_key` SharedPreferences value into Preferences DataStore, alongside theme, speech speed and NLLB licence consent.
- Image search now reads and writes the key through SettingsRepository; users can change or remove a saved key. The key remains optional and Wikimedia search still works without it.
- Removed the old Pixabay key read/write helpers from `Storage`; history, favorites and photo selections remain in that storage for their own tasks.
- Added tests for trimmed key persistence and empty fresh-install default.
- Commits: `25074a61832b66339b38fe14aa704720b07808ff`, `2ac1ba5c98a419b5abe406769ab9905417f10bb5`, `2757ed220aab70aca087f9adb7c5bf039e58865a`, `fb37f59976cc3c9e9ec8856489704e4e23428729`.
- Verification remains pending in queued CI; no build/test pass is claimed.


### Settings validation hardening (23 Dec 2026)

- Added a unit test that writes an unknown theme and an infinite speech-rate value directly into DataStore, then verifies safe defaults are emitted (China Red theme, 1.0× speed, MyMemory-only provider).
- Commit: `fd2d60b572848de5e83cfc774b79632693878368`.
- This is test coverage only; latest test execution is still pending. No new build/test pass is claimed.


### CI pipeline reliability improvement (23 Dec 2026)

- Split the Compose navigation emulator test into a separate GitHub Actions job. The unit-test + APK build/release job no longer waits for emulator boot, so a stuck emulator cannot block a new APK from being produced.
- Added a 25-minute timeout for the emulator job, 10-minute emulator boot timeout, disabled animations, and Gradle stack traces for diagnosis.
- Bumped the concurrency group to queue-v3 to avoid the stale queue-v2 runs.
- Workflow commit: `3cfecf0cc014fb2b318cbeb4ee3eb5e7a32810a8`.
- Verification pending: the newly triggered workflow run has not yet been checked to completion. The previous navigation emulator runs #276 and #287 remain IN PROGRESS in the older queue generation; no emulator UI-test pass is claimed.


- **Release-note wording correction:** updated the workflow to accurately state that only unit tests and APK assembly are prerequisites of the build job; Compose navigation UI tests run in a separate job and are not claimed as passed by an APK release. Workflow commit: `421b5284484e6e689d213161c3d8a1c83712d5e2`.


- Added a restart-style DataStore test: close the first repository scope, reopen the same preferences file, verify theme/voice speed/Pixabay key persistence, then verify the optional key can be removed. Commit: `b5aeec739f9cfb0430e512737ef05ca27953e799`. CI verification pending.


### Live CI evidence update – 2026-12-23 22:02 CET
- Actions #296 build job (run ID `51436725850`, source `3cfecf0cc014fb2b318cbeb4ee3eb5e7a32810a8`) passed unit tests, assembled the debug APK, generated checksum, committed APK into `myAPKs/` and published release v0.296. APK size: 92,268,532 bytes. SHA-256: `7e17cc70c69c33784db9da3340ea8b57eab7229eebe9e325413c2d895b29cd0d`. [CI #296](https://github.com/airobotx888x-png/myMandarin/actions/runs/51436725850) · [Release v0.296](https://github.com/airobotx888x-png/myMandarin/releases/tag/v0.296).
- The separate `navigation-ui-tests` job in #296 remains IN PROGRESS; no emulator test success is claimed.
- The newer restart/reopen DataStore test and Pixabay-key removal test are committed as `b5aeec739f9cfb0430e512737ef05ca27953e799`; Actions #298 (ID `51437082896`) is PENDING. Thus v0.296 is not asserted to contain that newest test commit.
- Task 3 Navigation and Task 4 Settings/DataStore remain IN PROGRESS. No unfinished item was marked complete.


**Pixabay settings editor race fix (2026-12-23 22:03 CET):** The DataStore collector now observes the latest editing state via `rememberUpdatedState`, preventing a settings-flow emission from overwriting text while the user is changing the optional Pixabay key. Commit: `ab8ee6146918d0ef4c5b9b6be2a961561d77dade`. CI verification pending; Task 4 remains IN PROGRESS.


**CI queue architecture correction (2026-12-23 22:05 CET; GPT-6):** Removed workflow-wide concurrency, which serialized the emulator UI-test job with APK builds and allowed a stuck emulator to block newer source revisions. Added a concurrency group only to the APK build/publish job, retaining serialized release commits while allowing emulator tests to run independently. Commit: `98e0bd57749fee4ddb5936175c157c07d82811a7`. CI verification pending. Emulator test job retains its 25-minute timeout. Task 3 and Task 4 remain IN PROGRESS.


**Settings restart-test coverage extension (2026-12-23 22:07 CET; ChatGPT – GPT-6):** Extended `SettingsRepositoryTest.settingsSurviveRepositoryRecreationAndPixabayKeyCanBeRemoved` to assert that the NLLB non-commercial consent flag also survives repository recreation, in addition to theme, speech rate and Pixabay key. Commit: `b7537c92dfbff849453f6b620b8770aa49f85633`. Automated verification pending. Task 4 remains IN PROGRESS.


**CI failure diagnosis and DataStore test correction (2026-12-23 22:12 CET; ChatGPT – GPT-6):** CI #300 build job failed in `SettingsRepositoryTest.settingsSurviveRepositoryRecreationAndPixabayKeyCanBeRemoved`: DataStore rejects creating a second active instance for the same file (`IllegalStateException`, `OkioStorage.kt:65`). Corrected the test to copy the flushed persisted preferences snapshot to a fresh temporary file before creating the reopened test repository; this avoids violating DataStore's single-instance-per-file rule while checking restored values. Source commit: `e89a5f2f9984ff56a8ff55b8f8e08f4d4d6ede30`. Re-test pending. CI #296 build/unit job passed, but emulator UI job remains stuck at emulator step; CI #300 unit job failed on this test; #301 includes the same failing test and is running. Navigation/settings remain IN PROGRESS; no failure is marked complete.


**Emulator boot timeout investigation and workflow mitigation (2026-12-23 22:18 CET; ChatGPT – GPT-6):** Inspected CI #300/#301/#302 navigation job logs. All three emulator jobs failed before Gradle instrumentation started: repeated `adb: device 'emulator-5554' not found`, then `Timeout waiting for emulator to boot`; this is infrastructure/emulator startup, not a Compose test assertion failure. Updated `.github/workflows/build-apk.yml` to use explicit headless SwiftShader/no-audio/no-camera/no-boot-animation emulator options, increased boot timeout to 900 seconds, and added pre-test ADB boot diagnostics. Commit: `0feed850ea16d58af7636a74f0d0a6961afe129a`. New CI verification pending. Navigation UI tests remain unverified; task remains IN PROGRESS.


**Build artifact evidence (2026-12-23 22:20 CET; ChatGPT – GPT-6):** Although CI #302's emulator job failed before tests could start, its independent build job passed unit tests and APK assembly and published v0.302. Verified `myAPKs/myMANDARIN-v0.302.apk` (92,268,532 bytes), checksum `5da2f437e2eb9bc6a6790adb36b4fd9d5f5d6469c514f9573bfec1700068be62`, matching the GitHub Release asset digest. Release: `https://github.com/airobotx888x-png/myMandarin/releases/tag/v0.302`. This artifact contains source commit `e89a5f2f9984ff56a8ff55b8f8e08f4d4d6ede30`; it does not contain the later emulator workflow mitigation. CI #303 is queued for that workflow change. Navigation UI test status remains unverified.
