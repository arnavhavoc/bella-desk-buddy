# AGENTS.md — Engineering Rules for Bella

At the start of every session, read **this file** and **[PROGRESS.md](PROGRESS.md)**.

## Core Product Invariants

1. **Single Name Constant:** Keep `"Bella"` in `BellaConfig.COMPANION_NAME` (`core/BellaConfig.kt`). Do not scatter hardcoded character names through UI or prompt builders.
2. **PC-Only Control:** Bella controls the **Windows 11 PC only** via typed tool calls. She must **never** control phone apps, phone volume, phone media, phone lock, or phone screenshots. If the PC is offline, report it plainly — never fall back to executing the action on the phone.
3. **Minimal Phone Permissions:** Never add `AccessibilityService`, `NotificationListenerService`, or `UsageStats`. Only request permissions needed for her face, voice, LAN communication, and desk-mode persistence (`RECORD_AUDIO`, `INTERNET`, `ACCESS_NETWORK_STATE`, `CHANGE_WIFI_MULTICAST_STATE`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MICROPHONE`, `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`).
4. **No Hardcoded Model IDs in Logic:** All AI model IDs (`gemini-4-live`, `gemini-3.8-live`, `gemini-4-hydrogen`, `whisper-large-v3-turbo`, `openai/gpt-oss-120b`) live in configurable Settings (`DataStore`), with defaults in `BellaConfig`.
5. **Security & Privacy:**
   - API keys are entered via in-app Settings and sealed with Android Keystore (`SecretBox` AES-256-GCM). Never commit keys, keystores, `.env`, certificates, or `local.properties`.
   - Typed tool functions only — never arbitrary shell execution.
   - Confirm before shutdown, restart, closing unsaved work, calls, or messages. Never payments. Keep a visible action log.
   - No audio leaves the phone before the wake word triggers. Camera features stay opt-in and on-device unless the user asks a vision question.
6. **Target Device First:** Tune for **Redmi Note 10 Pro (MIUI 13.0.10, Android 12)**: true-black AMOLED (`#000000`), burn-in pixel shift, center punch-hole safe area, 60 fps default (120 fps optional), and aggressive MIUI background survival guidance.

## Architecture & Workflow

- **Architecture:** Clean Architecture + MVI single-module layout under `com.arnavhavoc.bella`:
  `core`, `data`, `character`, `voice`, `brain`, `tools`, `context`, `server`, `service`, `ui`.
- **Interfaces & Tests:** Every external provider (Gemini Live, Gemini Interactions, Groq, TTS, KWS/VAD, PC link) sits behind an interface with a fake for unit tests.
- **Phase Discipline:** Do not invent APIs or implement features outside the current phase. Keep `main` always building (`testDebugUnitTest`, `assembleDebug`, `lintDebug`). Verify API formats against current official docs before coding.
- **Git & Commits:** Use conventional commits (`feat:`, `fix:`, `docs:`, `chore:`, `test:`). Each phase ends with a working app, tests, commit, push, and a short report, then waits for user confirmation.
