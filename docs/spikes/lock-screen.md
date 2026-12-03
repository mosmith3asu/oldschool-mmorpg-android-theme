# Spike: lock-screen live wallpaper (Phase 0, manual)

Answers the open questions in [ADR 0003](../adr/0003-lock-screen-via-wallpaper.md).
This spike **needs real phones** (emulators have no in-display fingerprint sensor and
OEM pickers differ), so it is a manual step for Mason. Expect about 30 minutes per phone.

## What's in the build

The `:wallpaper` module has the Phase 4 `LoginGateWallpaperService`: the full login-gate
scene with animated braziers (12 fps, paused when not visible) and the Play Now panel at
the calibrated position (default 87.5% of screen height). In debug builds the top-left
corner prints which surface the engine thinks it is on (`home`, `lock`, `home+lock`, `preview`), read from
`Engine#getWallpaperFlags()` on API 34+. The same value is logged:

```
adb logcat -s LoginGate
```

## Setup

1. Download the `satchel-debug-apk` artifact from the latest green CI run on `main`
   (GitHub → Actions → CI → run → Artifacts), unzip, and install:
   `adb install -r app-debug.apk` (or open the APK on the phone).
2. Open **Project Satchel** → Options → **Set login gate wallpaper** → **Use the animated
   gate**. If the direct picker isn't available the generic live-wallpaper list opens;
   choose **Login Gate**. Use the same screen to line the Play Now box up with the
   fingerprint icon, and **Use a still image instead** to try the fallback.

## Test matrix

Minimum: one Pixel (Android 14+) and one Samsung with an in-display fingerprint sensor.

| # | Check | How |
| --- | --- | --- |
| 1 | Can the wallpaper be applied to **lock screen only**? Home only? Both? | Note every option the system picker offers. |
| 2 | Does the corner label say `lock` on the lock screen and `home` on the home screen? | Apply to both, lock the phone, look; unlock, look. Capture `logcat`. |
| 3 | Is it animated on the lock screen, and does it stop when the screen is off? | Watch the torches; turn the screen off and on. |
| 4 | Where is the fingerprint icon relative to the plaque? | Screenshot the lock screen; note the icon centre as % of screen height. |
| 5 | What overlaps the scene: clock, notifications, shortcuts, AOD? | Screenshot with a few notifications present, and with AOD on. |
| 6 | Battery cost | Settings → Battery after ~1 hour of normal lock-screen use; note % for the app. |

## Record results

Fill this in, then copy the conclusions into ADR 0003 ("Open questions" → "Spike
results") and set its status to plain *Accepted*.

| Device | Android / OEM UI | Lock-only? | Flags seen | Animates on lock? | FP icon at (% height) | Overlaps | Battery / h |
| --- | --- | --- | --- | --- | --- | --- | --- |
| | | | | | | | |
| | | | | | | | |

## What it decides

- If no tested device can put a live wallpaper on the lock screen: Phase 4 leads with the
  static `setBitmap(FLAG_LOCK)` fallback and the listing says so.
- The fingerprint positions become the first calibration presets.
- If `getWallpaperFlags()` is reliable, home can show a calmer scene than lock.
