# Aerium UI — Material 3 / AMOLED Black

Two build paths share one visual identity: **true black `#000000`** background and
surface, a warm egg-yolk amber accent (`#FFD54F`), and Material 3 shapes/type.

## 1. Gradle library (Compose)

| File | Purpose |
| --- | --- |
| `src/main/java/.../AmoledBlackTheme.kt` | Material 3 theme, pure black tokens, `ThemeTokens` for native chrome. |
| `src/main/java/.../AeriumUiProvider.kt` | `UiProvider` implementation; every surface is wrapped in `AmoledBlackTheme`. |
| `src/main/java/.../surfaces/Surfaces.kt` | Material 3 screens for all seven core slots. |
| `src/main/resources/META-INF/services/...UiProvider` | ServiceLoader registration. |

Built by `.github/workflows/ui-build.yml` (`gradle -p ui assembleDebug`). The
core API is compiled from `../api/java/src`.

## 2. Chromium build (`build.sh`)

The full browser build uses `AERIUM_UI_DIR=ui` and the `engine/` layer:

| File | Purpose |
| --- | --- |
| `engine/args.gn` | `aerium_ui_java = "//aerium/ui:ui_java"` — the hook added by core patch `0001`. |
| `engine/BUILD.gn` | `android_library("ui_java")` with the Java provider. |
| `engine/java/.../AeriumUiProvider.java` | `@ServiceImpl(UiProvider.class)` provider — Chromium's `compile_java.py` generates the `META-INF/services` entry, so the bridge finds it. |
| `engine/java/.../AmoledUi.java` | Material Components 3 surfaces in the same AMOLED palette. |
| `engine/apply.sh` | Stages the sources into `aerium/ui` and opens Material Components' GN visibility. |
| `engine/refresh.sh` | Refreshes the tree from core + UI patches. |
| `engine/google_known.txt`, `engine/patches/` | Hooks for the Google scanner and UI-only patches. |

The workflows `Build` and `Local build` no longer check out the old private
`aerium-browser-ui` repository — the UI now lives in this branch, so the UI is
always in sync with the core it was built against.
