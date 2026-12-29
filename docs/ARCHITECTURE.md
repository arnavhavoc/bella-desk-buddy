# Architecture

Bella uses a single-module Clean Architecture with an MVI state machine under `com.arnavhavoc.bella`.

## Package Layout

| Package | Responsibility |
|---|---|
| `core` | App-wide constants (`BellaConfig`), Keystore AES-GCM encryption (`SecretBox`), `LatencyTracker`, Hilt DI module (`BellaModule`) |
| `data` | `BellaPreferences` (DataStore + Keystore-sealed secrets) and `BellaDatabase` (Room: action logs, memory notes, reminders) |
| `character` | Pure UI state models (`CharacterMood`, `CharacterExpression`, `CharacterUiState`) and Compose Canvas renderer (`BellaFaceCanvas`) with spring physics & burn-in pixel shift |
| `voice` | Microphone/speaker streaming, `sherpa-onnx` keyword spotting, Silero VAD, Kokoro/Android TTS (Phase 1 & 6) |
| `brain` | AI provider interfaces (`AiProviderTester`, future `VoiceBrain` & `ReasoningBrain`), HTTP/WS implementations, and local English/Hinglish intent parser (Phases 0–2, 5–6) |
| `tools` | Typed PC tool registry, internal tools (weather, timers, reminders, search), and confirmation gate (Phases 2–3) |
| `context` | Mood/affection state machine and PC awareness state (typing speed, WASAPI FFT bands, fullscreen gaming) (Phase 3) |
| `server` | Embedded Ktor TLS server (REST + WS), mDNS `_belladesk._tcp`, QR+PIN pairing, and static Web Dashboard (Phases 2 & 4) |
| `service` | `BellaBootReceiver`, `ThermalMonitor`, and foreground microphone service (Phase 1) |
| `ui` | `BellaViewModel` (MVI state + intents), `MainActivity`, `BellaFaceScreen`, `SettingsScreen`, `OnboardingWizardScreen` |

## Dependency Rule

`ui` → `character` / `brain` / `tools` / `context` / `data` / `core`
`brain`, `tools`, `server`, `voice` depend on interfaces in `core` / `data`, never on Compose UI.
Every external AI or OS provider is hidden behind an interface with a fake implementation for unit tests.
