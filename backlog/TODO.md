# TODO

Last reviewed: 24 Dec 2026. Priority order: top first.

## Blocked

- [x] **Public debug APK CI build.** Run #74 passed unit tests, APK assembly and artifact upload on `work/installation-offline-models-public` (24 Dec 2026). The separate private `branchWork` release workflow still needs its own verification.
- [ ] **Decide the Google Cloud option (D-3).** It conflicts with the €0 rule. Either remove it from the chain, or get an explicit decision to keep it with its cap.

## Next (coding)

- [ ] **Qwen decision (D-5).** Branch2 (`feature/qwen-first-voice`) is not ported. Its remote delete failed, and the branch still exists at `4c7409f`. Delete it on GitHub, or keep it.
- [ ] **Check the new translation chain on a device.** The order is: offline model first when ready; otherwise Google, DeepL, OpenRouter, MyMemory, then offline. Test each step, including the fallback when a key is wrong or the network is off.
- [ ] **Check the Menu on a device.** The DeepL, OpenRouter and Google key fields, the Accept/Deny confirmation, and the saved-key display.
- [ ] **Branch1 emulator job.** Branch1 adds an emulator test job that never ran successfully. `branchWork` uses main's workflow instead. Decide whether to bring the job back once billing works.

## Offline translation
- [x] Add separate, confirmed cleanup for each installed APK’s private NLLB/Qwen working copy; preserve the shared master and other APK versions. Show shared-pack licence and SHA-256 prefixes in the model details. Code committed; new CI run pending; device verification open.

- [x] Shared NLLB and Qwen archives in the user-selected Downloads folder; per-APK private working caches and metadata (timestamp, creating app version, revision, licence and file hashes). (Code committed; device verification open.)
- [x] Verify shared files while restoring, verify local NLLB/Qwen caches before inference, and verify shared copies after publishing. Damaged copies are invalidated for re-download. Code and public CI verified; device verification open.
- [x] Qwen voice downloads resume interrupted `.part` files with HTTP Range requests, re-check final SHA-256, and require shared Downloads storage before starting. The Offline models screen disables download buttons until that folder is selected. Code and public CI verified; device verification open.
- [x] Verify Qwen private GGUF files by SHA-256 before first voice inference in each app process; damaged same-size files are discarded and restored from the shared master when available. Added JVM tests for valid, same-size-tampered, wrong-length and missing files. Code and public CI verified; device verification open.
- [x] Prevent new pushes from cancelling an in-progress Android build on this branch. Run #74 confirms the workflow completed; device verification is separate.
- [ ] Verify the NLLB-200 600M engine on a phone: load time, speed on short and long text, memory use. (Requires a physical Android device.)
- [ ] Decide the offline model set (D-4). Candidates: M2M100 418M (MIT), OPUS-MT pairs (CC-BY-4.0), NLLB (non-commercial licence).

## Product

- [x] Translate split-screen view, opened with the Split button (code done 24 Dec; device check open).
- [ ] Input colours: check the mint fields and black text on a device.
- [ ] Split view: check the layout on a device. Decide whether the English line should sit on the mint background (it is dark green now).
- [ ] Pronunciation lines: Turkish and German pronunciation only appear when the translation has curated data. Decide whether online and offline results should show them too.
- [ ] Working label: check the yellow-on-black label on a device.
- [ ] Port to `branchWork` (private repo): version names `1.<run number>`, the working label, and the split view changes are only on the public copy so far.

## Repository

- [ ] Public copy (`myMandarin_pub`): it holds a single snapshot. Decide when to update it, and whether to keep it in sync.
- [ ] Private repository: the APK history (60 files) stays in the git history. Decide whether to rewrite history.
- [x] Keep `FEATURE_SPEC.md` and `MY_FEATURE_LISTS.md` in line with this backlog, or mark them as the older plan. (Marked as older plan, 24 Dec.)
