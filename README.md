# Bella Desk Buddy

An AI desk companion running on a spare Android phone (**Redmi Note 10 Pro · MIUI 13.0.10 · Android 12**) that sits in true-black AMOLED desk mode and controls your **Windows 11 PC** over your local Wi-Fi network.

- **Phone is only her face, ears, and voice** — never controls phone apps, phone media, or phone lock.
- **PC-only control** — apps, windows, volume, YouTube/Spotify playback, screenshots, brightness, dictation, routines, and system awareness (typing speed, WASAPI music spectrum, fullscreen game detection).
- **No app store, no AAB** — sideloaded universal APK built by GitHub Actions.

## Current Status

**Phase 0 (Foundation)** — see [PROGRESS.md](PROGRESS.md) and [docs/ROADMAP.md](docs/ROADMAP.md).

## Documentation

- [AGENTS.md](AGENTS.md) — Engineering rules, architecture invariants, and workflow
- [PROGRESS.md](PROGRESS.md) — Phase status, latency benchmarks, and device verification log
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — MVI + Clean Architecture package layout
- [docs/ROADMAP.md](docs/ROADMAP.md) — Phases 0–6 plan
- [docs/TOOLS.md](docs/TOOLS.md) — Typed PC & internal tool contracts and confirmation policy
- [docs/ANIMATION_STATES.md](docs/ANIMATION_STATES.md) — Character expressions, AMOLED & punch-hole rules
- [docs/SETUP.md](docs/SETUP.md) — Local development, release keystore generation/backup, and CI secrets
- [docs/INSTALL.md](docs/INSTALL.md) — Sideloading, Play Protect, `adb install -r`, and MIUI 13.0.10 survival guide
- [docs/PROTOCOL.md](docs/PROTOCOL.md) — Ktor LAN server, mDNS (`_belladesk._tcp`), pairing, TLS pinning, and streaming frames
