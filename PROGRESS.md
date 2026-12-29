# PROGRESS.md

## Current Phase: Phase 0 — Complete (Ready for Review)

### Completed in Phase 0
- [x] Repository scaffolded with Clean Architecture + MVI packages (`core`, `data`, `character`, `voice`, `brain`, `tools`, `context`, `server`, `service`, `ui`)
- [x] Docs suite: `README.md`, `AGENTS.md`, `PROGRESS.md`, `docs/ARCHITECTURE.md`, `docs/ROADMAP.md`, `docs/TOOLS.md`, `docs/ANIMATION_STATES.md`, `docs/SETUP.md`, `docs/INSTALL.md`, `docs/PROTOCOL.md`
- [x] `.env.example`, `.gitignore`, and GitHub Actions CI (`.github/workflows/android.yml`) for unit tests, Lint, universal debug APK, tag-triggered signed release APK, and `gitleaks`
- [x] AMOLED true-black living idle face (`BellaFaceCanvas`) with spring physics, 60/120 fps option, subtle burn-in pixel shift, center punch-hole safe zone, blinking, touch gaze, tap reaction, pet-for-hearts, and repeated-poke anger reaction
- [x] Keystore-encrypted API key storage (`SecretBox` + DataStore), Room database schema (`ActionLogEntity`, `MemoryNoteEntity`, `ReminderEntity`), configurable model IDs, and Soft British voice default
- [x] Real provider connection testers (`OkHttpProviderTester`) for Gemini Interactions API (`/v1beta/interactions`) and Groq (`/openai/v1/chat/completions`) with **Test key** buttons in Settings + latency measurement (`LatencyTracker`)
- [x] In-app MIUI 13.0.10 onboarding & permissions wizard (`OnboardingWizardScreen`)
- [x] Unit tests (`BellaViewModelTest`, `ProviderTestClientTest`, `CharacterPhysicsTest`, `LatencyTrackerTest`)

### Latency Benchmarks (Redmi Note 10 Pro)
| Stage | Target | Measured | Notes |
|---|---|---|---|
| Provider key test (`gemini-4-hydrogen` / `gpt-oss-120b`) | — | Captured live in Settings & Debug screen | Measured in Phase 0 via `LatencyTracker` |
| Wake word → on-screen reaction | < 300 ms | Pending Phase 1 | `sherpa-onnx` KWS + Silero VAD |
| Simple command (end of speech → action) | < 800 ms | Pending Phase 2 | Local intent parser + LAN |
| Spoken reply start | 1.0–1.5 s | Pending Phase 1 | Gemini Live WebSocket |
| PC action over LAN | < 150 ms | Pending Phase 2 | Ktor WS ↔ Windows 11 tray agent |

### Next: Phase 1 (after user OK)
- `sherpa-onnx` open-vocabulary wake word (`Hey Bella`) + Silero VAD
- Gemini Live API WebSocket voice loop (`gemini-4-live` / `gemini-3.8-live`) with female Soft British persona, barge-in, 5 s follow-up, and 10 s silence close
- Foreground service (`microphone` type) and live lip-sync / `listening` / `thinking` / `speaking` animations
