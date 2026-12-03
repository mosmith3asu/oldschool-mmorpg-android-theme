# 0003. Deliver the "login gate" lock screen as a wallpaper, not a lock-screen replacement

- Status: Accepted (feasibility details pending Phase 0 spike)
- Date: 2026-12-03

## Context

The vision is a login-screen-style lock screen with animated flames and a "Play Now"
button under the in-display fingerprint sensor.

On modern Android (5.0+, and stricter each release):
- Third-party apps cannot replace the keyguard or handle biometric unlock themselves.
- The system draws the fingerprint icon and the lock-screen clock/notifications; apps
  can't move or hide them, and there's no public API for the sensor's position.
- Overlay "locker" apps are insecure, break notifications and biometrics, and are
  policy-risky on Google Play.

## Options

1. Live wallpaper (`WallpaperService`) applied to the lock screen, with a user-
   calibrated "Play Now" plaque under the system fingerprint icon.
2. Static rendered image set as the lock-screen wallpaper
   (`WallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)`, API 24+).
3. Activity over the keyguard (`setShowWhenLocked`).
4. Overlay / device-admin locker.

## Decision

Option 1 as primary, Option 2 as automatic fallback. Options 3 and 4 rejected.

The user unlocks with the real sensor, which sits on top of our painted "Play Now"
plaque, so the experience matches the vision while system security is untouched.
A short "gate opens" transition in the launcher after unlock is an optional flourish
(off when system animations are off).

## Open questions for the Phase 0 spike

Run the manual protocol in [docs/spikes/lock-screen.md](../spikes/lock-screen.md).

- Which devices let a third-party live wallpaper go on the **lock screen only**
  (Pixel's picker on Android 14+ offers home/lock/both; Samsung and others vary)?
  Our launcher draws its own opaque or semi-opaque inventory, so "both" is acceptable.
- Can the engine tell which surface it's on (`Engine#getWallpaperFlags()`, API 34+) to
  show the gate on lock and a calmer scene on home? Fallback: same scene, launcher covers it.
- Overlap with the clock, notifications and always-on display per OEM.
- Real frame cost and battery impact of the fire effect.

## Consequences

- The plaque is decorative; misalignment never blocks unlocking.
- Store listing must say plainly what the lock-screen feature is (a themed wallpaper).
- Calibration UI and device presets are needed.
