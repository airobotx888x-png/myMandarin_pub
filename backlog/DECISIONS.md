# Decisions

Each entry: the decision, the date, and who made it. Open items are marked **OPEN**.

## D-1: Base for the port (23 Dec 2026)
Branch1 (`work/phase1-inspection-and-audit`) is the base, and its features are ported into `branchWork`. Main's features are added on top. Branch1 has the most features, and it has the offline translation work.

## D-2: API keys are optional and stored on the device (24 Dec 2026)
DeepL, OpenRouter and Google keys are optional. They are stored in the app's settings on the device and never committed. Branch1 had removed keys entirely; this decision reverses that for these three services.

## D-3: Google Cloud as the first online provider (24 Dec 2026) — **OPEN**
Google is tried first, with a monthly cap of 500,000 characters. It needs a billing account, so it conflicts with the README's €0 rule. Options: remove it from the chain, or keep it and amend the rule. Decide before release.

## D-4: Offline model set (open) — **OPEN**
Candidates: NLLB-200 600M (CC-BY-NC-4.0, non-commercial only), M2M100 418M (MIT), OPUS-MT pairs (CC-BY-4.0). Confirm the licence of each before shipping. Only NLLB is wired in today.

## D-5: Qwen (23 Dec 2026) — **OPEN**
Branch1's on-device Qwen engine (`QwenVoiceEngine.kt`) is kept. Branch2's hosted-endpoint version (`QwenFirstVoice.kt`) is not ported, because it needs a server with credentials. Branch2 itself is still on GitHub; its delete failed and needs to be done on GitHub.

## D-6: Workflow (24 Dec 2026)
`branchWork` uses main's build workflow, not branch1's (which added an emulator job that never ran successfully). Emulator tests can come back once CI is working.

## D-7: Public copy (24 Dec 2026)
`myMandarin_pub` is a single-commit public snapshot without the APK history. The private repository stays private.

## D-8: APKs kept in the repository (24 Dec 2026)
The repository keeps only the 3 newest APKs in `myAPK/`, with their checksums. CI prunes older ones in the same commit that adds the new build. Older APKs stay in the git history only.

## D-9: Cantonese is out of scope (24 Dec 2026)
The app supports German, English and Mandarin only. Cantonese is not planned.
