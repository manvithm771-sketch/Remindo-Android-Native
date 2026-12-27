# Mithi Global model feasibility review

Review date: 2026-12-27

## Product requirements

- Add Spanish, French, German, Portuguese, Arabic, Japanese, Korean, Mandarin Chinese, Indonesian, Russian, Italian, Dutch, Turkish, Thai and Vietnamese.
- Preserve the ten existing Mithi voice IDs and the current 11-language v1 engine.
- Offline synthesis after installation.
- No Android TextToSpeech fallback.
- Android-native distribution, including practical operation on ordinary Android phones.
- Commercial distribution must be permitted by every model and voice asset licence.

## Candidate review

### VoxCPM2

Official project: https://github.com/OpenBMB/VoxCPM
Model card: https://huggingface.co/openbmb/VoxCPM2

Positive:
- The official model card lists all 15 requested new languages.
- Model card declares Apache-2.0.
- It supports reference-audio voice cloning, which may offer a path to preserving the ten Mithi voice identities through carefully prepared reference samples.
- The project documents a C++ on-device route through llama.cpp-omni, including CPU/Vulkan backends.

Blocking risks:
- It is a 2-billion-parameter model.
- The model card reports approximately 8 GB VRAM for its standard configuration.
- The official repository's documented on-device route requires a separate llama.cpp-omni C++ build and GGUF model files; it is not an Android ONNX model that can be dropped into the existing ONNX Runtime pipeline.
- The repository reports an RTF around 1.76 for Q8_0 on an Apple M4 Pro. That is not a real-time result and is not an Android low-end-device benchmark.
- No benchmark was found for the target Android device class, memory pressure, thermal behavior, APK integration, or Android ABI packaging.
- The ten existing Mithi speaker embeddings are not automatically compatible with VoxCPM2. Reference samples would have to be prepared and evaluated, and identity consistency across all 15 languages would need listening tests.

Decision: best current single-model language-coverage research candidate, but NOT approved for production Android integration until a real Android CPU/RAM/latency test passes. Do not bundle its weights in the APK or claim mobile readiness based only on desktop results.

### Piper voice models

Official voice catalogue: https://github.com/hawkhai/piper-tts/blob/main/docs/VOICES.md

Positive:
- VITS voice models are distributed as ONNX plus JSON configuration, which is much closer to the existing Android ONNX Runtime architecture.
- The catalogue includes many requested languages, including Arabic, German, Spanish, French, Indonesian, Italian, Dutch, Portuguese, Russian, Turkish, Vietnamese and Chinese.

Blocking risks:
- The reviewed catalogue does not list Japanese, Korean or Thai.
- Piper voices are separate speaker models. It does not provide one shared multilingual model with the ten Mithi identities.
- Every individual voice model's MODEL_CARD licence must be checked; the catalogue explicitly warns that voice licences vary.
- Ten speaker choices across each language would require a substantial curated voice inventory and model storage.

Decision: possible fallback for a subset of languages, not a complete 15-language solution under the current same-ten-voices requirement.

### Meta MMS TTS

Official model: https://huggingface.co/facebook/mms-tts

Positive:
- Very broad language coverage.

Blocking risk:
- The official repository declares CC-BY-NC-4.0, which is non-commercial and therefore conflicts with Remindo's intended commercial product use.

Decision: rejected for production use unless the rights holder provides a separate commercial licence.

## Engineering conclusion

No reviewed candidate is currently verified to satisfy all requirements simultaneously:
1. all 15 languages;
2. ten stable Mithi voice identities;
3. offline Android inference on ordinary devices;
4. practical memory, storage, speed and thermal behavior;
5. commercial-use-compatible licensing.

Do not fake completion by adding language codes to the v1 model's allow-list. The current Mithi v1 Edge engine checks both its own language metadata and speaker metadata; it must remain unchanged until a real compatible backend is installed.

## Next implementation gate

1. Prototype VoxCPM2 Q8_0 through llama.cpp-omni as a separate experimental backend, not in the production APK.
2. Obtain an actual Android build and benchmark on representative low-memory Android hardware.
3. Measure model download size, expanded storage, peak resident memory, first-token latency, real-time factor, battery/thermal behavior and audio quality for all 15 languages.
4. Generate or curate ten legally usable reference samples from the current Mithi identities, subject to the source model's terms; evaluate cross-lingual identity similarity and gender presentation.
5. If it fails device constraints, evaluate a modular per-language ONNX pack strategy and explicitly report any language/voice combinations that cannot meet the ten-voice requirement.
6. Only after the above gates pass should the backend be integrated into the app, the installer manifest populated, and the 15 languages enabled in Settings > Voice.

## Current implementation status

- Candidate catalogue: added in MithiGlobalLanguageCatalog.kt.
- Existing v1 language and voice implementation: preserved.
- Global synthesis backend: not yet implemented.
- Fifteen new languages in user-facing selector: not enabled.
- Android build/device validation: not completed.
