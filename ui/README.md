# Aerium UI — Material 3 / AMOLED Black

A Jetpack Compose Material 3 UI layer for `aerium-browser-core`. It implements the
core's `UiProvider` and is discovered by the `AeriumUi` bridge via `ServiceLoader`.

## What is in here

| File | Purpose |
| --- | --- |
| `src/main/java/.../AmoledBlackTheme.kt` | The Material 3 theme. Background and surface are **pure `#000000`** (true AMOLED black); the accent is a warm egg-yolk amber. It also produces the `ThemeTokens` given to native chrome. |
| `src/main/java/.../AeriumUiProvider.kt` | `UiProvider` implementation: surfaces, branding, toolbar and theme tokens. Every surface is wrapped in `AmoledBlackTheme`. |
| `src/main/java/.../surfaces/Surfaces.kt` | Material 3 screens for all seven core slots (settings, onboarding, menu, site panel, new tab, tab switcher, clear data). |
| `src/main/resources/META-INF/services/...UiProvider` | ServiceLoader registration. |
| `src/main/res/values/themes.xml` | True-black Android window behind Compose (status/navigation bars too). |

The core API is compiled straight from `../api/java/src`, so this module always
matches the checked-out core.

## Build

No SDK or Gradle is needed locally — the `UI build` workflow in
`.github/workflows/ui-build.yml` builds the library on GitHub Actions and uploads
the AAR as the `aerium-ui-amoled-black` artifact. It runs on pushes to `jajuwa`
and can also be dispatched manually.

Locally, with an Android SDK installed, the equivalent is:

```sh
cd ui && gradle assembleDebug
```
