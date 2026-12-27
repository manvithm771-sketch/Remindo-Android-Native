# Third-party notices for Mithi voice preview

## Mithi v1 Edge
The Mithi v1 Edge model and its model assets are distributed by Oomni under Apache License 2.0. The pinned model/export manifest is maintained in `MithiEdgeCatalog.kt`.

## NekoSpeak-derived Android inference helpers
The Mithi Edge ONNX inference implementation and Indic piece/depth helpers were adapted from the NekoSpeak project. The original project is licensed under the MIT License; its notice is reproduced in `LICENSE-NekoSpeak.txt`.

## eSpeak-NG
The bundled eSpeak-NG native phonemizer library and selected language data are distributed under GNU GPL version 3. The license text is reproduced in `COPYING-eSpeak-NG.txt`. Corresponding upstream source is available at https://github.com/espeak-ng/espeak-ng. The native binary was obtained from the NekoSpeak repository's bundled `libttsespeak.so`; its exact eSpeak-NG source revision must be matched to the upstream binary before making a public release. Do not ship a release until the corresponding-source and GPL distribution obligations for that exact binary are satisfied.

## ONNX Runtime
Microsoft ONNX Runtime Android is included as the Maven dependency `com.microsoft.onnxruntime:onnxruntime-android`; see its upstream license and notices at https://github.com/microsoft/onnxruntime.
