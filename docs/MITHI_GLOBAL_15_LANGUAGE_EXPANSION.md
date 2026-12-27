# Mithi Global: 15-language expansion implementation plan

## Scope

Keep the existing 11 Mithi languages and add these 15 candidates: Spanish (es), French (fr), German (de), Portuguese (pt), Arabic (ar), Japanese (ja), Korean (ko), Mandarin Chinese (zh), Indonesian (id), Russian (ru), Italian (it), Dutch (nl), Turkish (tr), Thai (th), and Vietnamese (vi).

Keep the existing ten stable voice IDs:
- Male: satvik, anirban, nakul, vasant, siddhant
- Female: charvi, ahana, vaidehi, malini, jahnavi

No additional voice choices should appear in the UI.

## Current repository audit

The current implementation is Mithi v1 Edge:
- `MithiVoicePreferences.languages` contains only the existing 11 language codes.
- `MithiEdgePhonemizer` rejects language codes outside that list and invokes eSpeak-NG for phonemization.
- `MithiEdgeSpeechEngine` independently checks the language against the model's `writer_langs` metadata and checks the speaker ID against the model's `voices` metadata.
- `MithiEdgeCatalog` pins the current Mithi v1 Edge ONNX assets and SHA-256 hashes.
- `MithiEdgeOnnxRuntime` loads the current five ONNX graph sessions.

Therefore, changing only the app language list or phonemizer allow-list is unsafe: the acoustic model may reject the language index or produce invalid pronunciation. The current model pack must remain intact until a replacement/extension passes validation.

## Implementation status

A staged candidate catalogue has been added at:
`app/src/main/java/com/remindo/app/platform/speech/mithi/MithiGlobalLanguageCatalog.kt`

It records all 15 language codes, native-script preview sentences, locale identifiers, the ten required voice IDs, and an explicit MODEL_REQUIRED readiness state. It is deliberately not wired into the user-facing selectable language list yet.

## Required implementation sequence

### 1. Model and license qualification
For each candidate multilingual TTS model:
- Verify explicit support for all 15 language codes and the required scripts.
- Verify commercial redistribution and offline-device inference rights from the exact model and dependency licenses.
- Confirm Android ARM64 and ARMv7 feasibility, ONNX export availability, and required native runtime components.
- Measure compressed download size, expanded storage, peak RAM, initialization time, and synthesis latency on representative low-memory Android devices.
- Reject any model that cannot provide all ten Mithi voice identities without silently substituting a different voice.

### 2. Voice identity mapping
- Preserve the ten current stable IDs and display names.
- Create a per-engine speaker mapping for every language.
- Verify that all ten mappings exist for every language marked supported.
- If a model cannot represent a requested identity consistently, do not mark that language/voice combination ready.
- Do not use voice cloning or user recordings as a substitute without an explicit product and consent decision.

### 3. Language frontend
Implement language-specific text normalization and phonemization:
- Spanish, French, German, Portuguese, Italian, Dutch: language-specific orthography, stress, punctuation, abbreviations and number/date reading.
- Arabic: script normalization, diacritics policy, dialect/Modern Standard Arabic policy, and right-to-left text handling.
- Japanese: tokenizer and reading conversion for kanji, kana handling, long vowels and mora timing.
- Korean: Hangul normalization and pronunciation rules.
- Mandarin Chinese: character-to-reading conversion, polyphone disambiguation and tone preservation.
- Russian: Cyrillic normalization, stress and inflection handling.
- Indonesian: affixes and number/date reading.
- Turkish: agglutinative morphology and dotted/dotless I handling.
- Thai: word segmentation and tone-aware pronunciation.
- Vietnamese: tone marks and syllable-level pronunciation.

Never pass raw text to an acoustic model as if it were phonemes. Fail clearly when a language frontend is missing.

### 4. Engine abstraction
Introduce a stable Mithi speech API and engine adapter boundary. Keep existing Mithi v1 Edge available for its verified language set. Add the global engine as a separate adapter or model revision. Route a request only when the selected language and voice pair are supported by that adapter.

### 5. Pack manifest and installer
- Version the global pack independently from v1 Edge.
- Include model files, tokenizer/phonemizer data, language configuration, speaker mappings and checksums in a manifest.
- Verify byte lengths and SHA-256 hashes before atomic installation.
- Support interrupted-download recovery and disk-space checks.
- Keep installation and synthesis offline after assets are installed.
- Do not overwrite or delete the working v1 pack during migration.
- Report the real download and expanded sizes only after the final assets are selected.

### 6. Settings integration
After model qualification and integration:
- Add all 15 languages to the existing Settings > Voice language selector.
- Preserve the user's selected voice ID when changing language.
- Keep the existing ten voice cards and gender grouping.
- Show a language/voice combination only when the model manifest declares it compatible.
- Provide preview phrases in the selected language.
- Prepare previews in the background and cache by model revision + language + voice ID.
- Invalidate cache when the model revision changes.
- Preserve the existing background preload and AudioTrack playback path where compatible.

### 7. App-wide integration
All Remindo features must call the same Mithi API rather than initializing separate TTS engines. Resolve the saved language and voice centrally. No feature may call Android TextToSpeech as a fallback.

### 8. Verification gates
For each of the 15 languages, test:
- Native-script preview and common conversational sentences.
- Dates, times, numbers, abbreviations and punctuation.
- Long text, chunk boundaries and pause behavior.
- All five male and five female voice IDs.
- Voice and language switching without app restart.
- Offline synthesis after pack installation.
- Cold initialization, warm synthesis, memory and thermal behavior.
- Playback interruption and repeated preview.
- Device compatibility on ARM64 and ARMv7 where supported.

A language is production-ready only when every required voice mapping and its quality tests pass. Do not claim 26-language support until all 15 new languages pass.

## Non-negotiable constraints

- No Android system TextToSpeech fallback.
- Preserve the existing 11-language Mithi v1 Edge functionality.
- Preserve the ten Mithi voice identities.
- Offline speech generation after installation.
- No unsupported language may be shown as working.
- Model and phonemizer licenses must allow the intended commercial distribution.
