# Animation States & AMOLED Guidelines

## Target Hardware: Redmi Note 10 Pro (MIUI 13.0.10, Android 12)

- **True Black AMOLED (`#000000`):** Background is pure black so pixels stay off.
- **Burn-in Protection:** `BellaFaceCanvas` applies a slow periodic pixel shift (up to `±6 dp` horizontally and `±4 dp` vertically) while keeping motion smooth and imperceptible.
- **Center Punch-Hole Safe Area:** When held in landscape desk mode, the front punch-hole sits near the center of one short edge; UI and face bounds respect `WindowInsets.displayCutout` plus a top/side clearance margin so eyes and brows stay clear of the cutout.
- **Refresh Rate:** `60 fps` default for battery/thermal balance; `120 fps` optional in Settings (auto-drops back when `ThermalMonitor` reports warm/severe).

## Character States (`CharacterMood` & `CharacterExpression`)

| State | Visual Behaviour | Phase |
|---|---|---|
| `IDLE` | Soft breathing glow, natural blinking, slow gaze wander, touch gaze follow | Phase 0 |
| `HAPPY` / `PETTING` | Curved happy eyes, warm blush, floating pink hearts when stroked | Phase 0 |
| `ANGRY` | Furrowed brows, narrowed eyes, red anime anger vein when poked 4+ times | Phase 0 |
| `LISTENING` | Wide attentive eyes, cyan edge glow, slight forward scale | Phase 1 |
| `THINKING` / `SEARCHING` | Thoughtful upward gaze, animated thinking/search indicator | Phase 1 / 3 |
| `SPEAKING` | Mouth/eye bounce driven by streamed audio amplitude (lip-sync) | Phase 1 |
| `TYPING` | Quick glancing eyes + subtle keyboard rhythm indicator | Phase 3 |
| `MUSIC_VIBING` | Real-time WASAPI FFT spectrum bars + head tilt/bob + floating music notes | Phase 3 |
| `GAMING` | Focused neon visor tint + steady low-distraction eyes | Phase 3 |
| `SHY` / `SURPRISED` / `SAD` / `CONFUSED` | Expressive brow, pupil/ring scale, blush, or tear accents | Phase 0 / 3 |
| `SUCCESS` / `ERROR` | Emerald pulse or amber/crimson shake | Phase 0 / 2 |
| `SLEEPY` / `SLEEPING` | Half-lidded drowsy eyes → arched closed eyes + floating `Zzz` + night dim | Phase 1 |
| `CHARGING` / `REMINDER` | Subtle battery bolt / draining countdown ring & alert pulse | Phase 3 |
