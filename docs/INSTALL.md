# Installing Bella on Redmi Note 10 Pro (MIUI 13.0.10 / Android 12)

Bella is distributed as a **sideloaded universal APK only** (no Play Store, no AAB).

## 1. Install the APK

### Option A — Via USB (`adb install -r`) — Recommended
Installing over USB avoids browser-sideload Play Protect blocks and preserves your data on updates:

1. On the phone: **Settings → About phone → MIUI version** (tap 7 times to enable Developer options).
2. **Settings → Additional settings → Developer options →** enable **USB debugging** *(and on MIUI, **Install via USB** if prompted)*.
3. Connect to your Windows 11 PC and run:
   ```powershell
   adb install -r bella-0.1.0-universal.apk
   ```

### Option B — Directly on the phone
1. Download the `.apk` from the GitHub Releases or Actions artifact.
2. When prompted, allow **Install unknown apps** for your browser or File Manager (**Settings → Privacy protection → Special permissions → Install unknown apps**).
3. If **Google Play Protect** shows *"App blocked to protect your device"* (Enhanced Fraud Protection on sideloaded APKs):
   - Prefer **Option A (`adb install -r`)**, **or**
   - Temporarily open **Google Play Store → Profile icon → Play Protect → Gear icon → turn off "Scan apps with Play Protect"**, install the APK, then **turn Play Protect right back ON**.

## 2. Mandatory MIUI 13.0.10 Survival Settings

MIUI 13 aggressively kills background apps and voice services. Configure **all five** inside the phone (also guided by Bella's in-app Onboarding Wizard):

1. **Autostart:**
   - **Settings → Apps → Manage apps → Bella → Autostart** → turn **ON** *(or **Security app → Permissions → Autostart**)*.
2. **Battery Saver:**
   - **Settings → Apps → Manage apps → Bella → Battery saver** → select **No restrictions**.
3. **Other Permissions (Lock screen & background pop-ups):**
   - **Settings → Apps → Manage apps → Bella → Other permissions** → enable:
     - **Show on Lock screen** → **Always allow**
     - **Display pop-up windows while running in the background** → **Always allow**
     - **Display pop-up windows** → **Always allow**
4. **Lock in Recents:**
   - Open the **Recents** switcher, long-press the **Bella** card, and tap the **Padlock** icon so "Clear all" does not kill her.
5. **Microphone Permission:**
   - Grant **While using the app** (and keep Bella open in landscape desk mode while plugged in).

## 3. Overnight Stability Check

Leave Bella plugged in, in landscape desk mode with screen-on enabled, and verify in the morning that the app is still in foreground and responsive.
