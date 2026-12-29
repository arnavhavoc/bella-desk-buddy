# Tools & Safety Contract

Bella separates tools strictly into **PC-only tools** (executed by the Windows 11 agent over LAN) and **internal Bella tools** (executed locally inside the Android app).

## Golden Rule

- **PC tools never run on the phone.** If the Windows 11 PC agent is offline, Bella informs the user clearly.
- **No arbitrary shell execution.** Every PC capability is a strongly typed tool with validated arguments.
- **Confirmation required** before shutdown, restart, closing windows with potentially unsaved work, or any future messaging/call action. Never payments.
- **Action Log:** Every PC tool execution is recorded in Room (`ActionLogEntity`) with timestamp, tool name, summary, result, and latency.

## Planned PC Tools (Phase 2+)

- `pc_app_launch(app_name)`, `pc_window_focus(query)`, `pc_window_close(query, confirmed)`
- `pc_volume_set(level | delta)`, `pc_volume_mute(muted)`
- `pc_media_control(action: play | pause | next | previous)`
- `pc_play_media(platform: youtube | spotify, query)`
- `pc_open_url(url)` / `pc_web_open_search(query)`
- `pc_brightness_set(percent)`
- `pc_screenshot()` *(returns thumbnail to phone; requires explicit user ask)*
- `pc_type_text(text)` *(dictation)*
- `pc_power(action: lock | sleep | restart | shutdown, confirmed)` *(sleep/restart/shutdown require confirmation)*
- `pc_run_routine(name)` *(e.g. `study_mode`)*

## Internal Bella Tools (Phase 1 & 3+)

- `bell_weather(location)`
- `bella_timer(duration_seconds, label)` / `bella_alarm(time, label)` / `bella_reminder(at, text)`
- `bella_search(query)` *(via Gemini Google Search grounding)*
- `bella_memory_save(fact)` / `bella_memory_forget(query)`
