# LAN Protocol Spec (Planned for Phases 2–4)

## Discovery & Transport
- **Server:** Embedded **Ktor** server hosted on the Android phone (REST + WebSocket).
- **mDNS Service Type:** `_belladesk._tcp.local.` (manual `ip:port` fallback supported).
- **Security:** TLS with certificate pinning for the paired PC agent; bearer/session token auth issued during QR + 6-digit PIN pairing.

## Streams & Endpoints (Planned)
- `POST /api/pair/start` & `POST /api/pair/confirm` — QR + PIN key/token exchange
- `WS /ws/agent` — bidirectional typed PC tool calls, PC tool results, typing state (`active`, `wpm`), fullscreen game state, and ~30 fps WASAPI FFT spectrum frames
- `GET /` — embedded Web Dashboard (Phase 4)
