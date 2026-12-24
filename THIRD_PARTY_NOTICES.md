# Third-party notices

## NLLB-200 distilled 600M mobile ONNX model

- Model: `ADPer/nllb-200-distilled-600M-mobile`, pinned revision `c998583de40ac4331dce8e8d7254d4456696133a`.
- License: **CC-BY-NC-4.0**. Non-commercial use only. This model must not be used in a commercial product or monetized distribution.
- Required attribution: Meta AI / NLLB Team, *No Language Left Behind: Scaling Human-Centered Machine Translation* (2022); Xenova (INT8 ONNX export); boat1603 (mobile graph rewrite); ADPer (pinned mirror).
- Model weights are downloaded only after the user chooses to install the offline model. Inference runs locally on the device; no text is sent to a translation API.
- If myMandarin is ever commercialized or monetized, this model must be removed and replaced with a commercially licensed alternative before distribution.

## NLLB tokenizer and ONNX engine implementation

- Adapted from the open-source **Gloss** Android application by dearanayji.
- Source: https://github.com/ADPer0705/gloss
- License: MIT. Copyright (c) 2026 dearanayji.
- The MIT permission notice and warranty disclaimer apply to the copied/adapted source files in `app/src/main/java/com/example/mymandarin/nllb/`.

## ggtts Android runtime

- Version: 1.1.2, arm64-v8a AAR.
- Source: https://github.com/dandelion-love/ggtts
- License: MIT. The AAR is downloaded by Gradle and SHA-256 verified before compilation.

## Qwen3-TTS models

- General 0.6B CustomVoice model and codec are fetched from a pinned Hugging Face revision and SHA-256 verified.
- The Cantonese voice model is downloaded through ggtts's pinned model manifest and built-in checksum verification.
- Model license notices are retained with the downloaded model sources; do not use any model outside its published license.

## ONNX Runtime

- Artifact: `com.microsoft.onnxruntime:onnxruntime-android:1.32.0`.
- License: MIT. Source: https://github.com/microsoft/onnxruntime


## Cantonese Jyutping dictionary

- Source: `rime/rime-cantonese`, pinned commit `ac277184f161f297c2031b497588975234019f9d`.
- Data files: `jyut6ping3.words.dict.yaml` and `jyut6ping3.chars.dict.yaml`.
- License: **CC-BY-4.0**. Attribution: Rime Cantonese contributors and CanCLID / rime-cantonese-upstream. The corresponding license text is bundled at `app/src/main/assets/jyut6ping3/LICENSE-CC-BY`.
- The app uses longest-phrase matching before character fallback; unresolved characters remain visible rather than receiving an invented reading.
