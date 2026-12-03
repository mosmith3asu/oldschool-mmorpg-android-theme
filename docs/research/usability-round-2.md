# Usability test round 2: script (real app)

50 minutes · task-based, think-aloud · on a real phone running the Phase 5 build. Same
tasks and targets as round 1 ([usability-test-script.md](usability-test-script.md),
[VALIDATION.md §4](../VALIDATION.md#4-usability-validation)) so the two rounds compare,
plus two tasks for what only the real app can show. Findings go in the results sheet at
the end of this file, with severity and the change made.

## Participants

5 people: 2 launcher customizers, 2 fans of retro fantasy games, and 1 TalkBack or Switch
Access user if we can recruit one (run their session with the accessibility notes below).
At least 2 should be new (not in round 1). Ask round-1 people whether anything changed
that they noticed.

Recruiting tip: Phase 6 needs 12+ closed testers for 14 days; invite participants to join.

## Before the session (moderator, 10 min)

1. Install the build on the test phone (or the participant's own phone if they agree).
   Use the CI debug APK or `./gradlew :app:installBenchmarkRelease` for release speed.
2. Clear app data so the starter inventory and default tabs are fresh. Do **not** set it
   as the Home app yet (T0 covers that).
3. In Options, turn **Sound effects on** and leave Haptics on, so T5 has something to turn
   off. Apply the login-gate wallpaper with flames **On**.
4. Make sure Camera, Contacts (or Phone), a music app and the Clock app are installed and
   Camera is **not** on page 1 of the inventory.
5. Start a screen recording (with the participant's consent) and open the timer sheet.
6. Phone on silent? Turn the ringer to normal, otherwise sounds stay quiet by design.

## Introduction (3 min)

> Today you'll try a home screen and lock screen for Android phones. It's a real app now,
> so things you tap really happen on this phone; we'll put everything back afterwards.
>
> I'll ask you to do a few small tasks. Please think aloud: tell me what you're looking at,
> what you expect, and anything that surprises you. If you get stuck, that's useful for
> us. I may not answer questions right away because I want to see what you'd do on your
> own.

## First impressions (4 min)

- Lock the phone and wake it. "What do you think this is? What would you do here?"
  Let them unlock.
- Open the app from the app list. "Look around without tapping yet. What do you see?
  What do you think the rows of buttons at the top and bottom do?"

## Tasks (30 min)

Read each task exactly as written; don't use the words on the buttons (for example, don't
say "long-press" or "Options"). Start the timer when you finish reading, stop it on
success or when they give up or pass 2× the target. Then ask the Single Ease Question
(1 = very difficult, 7 = very easy).

| # | Read aloud | Success | Target |
| --- | --- | --- | --- |
| T0 | "You'd like this to be what you see whenever you press the Home button. Set that up." | System Home role granted, Home press shows the inventory | < 60 s |
| T1 | "You use your camera a lot. Put the Camera app somewhere on this home screen so it's easy to reach." | Camera is in a slot | < 30 s |
| T2 | "Contacts has its normal icon. Change it to the banner picture that matches the theme." | Contacts uses the Companions banner | < 45 s |
| T3 | "You'd like quick access to music controls. Change one of the bottom buttons so it opens the Music panel." | A bottom tab is the Music panel | < 60 s |
| T4 | "Add a clock to your home screen that's four spaces wide and two spaces tall." | 4x2 clock widget placed | < 60 s |
| T5 | "You're about to go into a quiet meeting and want to save battery. Turn off the sound effects and the flames on the lock screen." | Sound effects off and flames off | 5/5, < 30 s |
| T6 | "The Play Now sign on the lock screen should sit under your fingerprint icon. Line them up." | Plaque within 4 dp of the sensor (check on the lock screen) | < 90 s |
| T7 | "You've moved an app by accident. Put Camera back where it was a minute ago." | Camera back in its T1 slot | < 30 s |

After each task, optionally ask one follow-up: "What did you expect to happen when you
did X?" or "Where did you look first?"

Watch for and note:

- Did they discover long-press on their own (T1, T2, T7)? How long before they tried it?
- Did sounds or haptics help, annoy, or go unnoticed? (Ask after T1.)
- Any frame drops or delays they comment on ("it lagged", "it stuck").
- For T6: did they understand the preview matched the lock screen?

### Accessibility session notes (TalkBack or Switch Access participant)

- Let them use their own settings (speech rate, switch setup). Don't explain gestures.
- Same tasks; drop T6 if they don't use the fingerprint sensor. Targets are 2× for this
  session; record them separately so they don't skew the medians.
- Afterwards ask: "Was anything announced in a confusing way? Was anything missing?"
  Note exact phrases, then check them against
  [a11y-audit.md](a11y-audit.md#manual-passes-run-on-a-phone).

## Wrap-up questions (8 min)

1. **Three words:** "In three words, how does this feel?" *(Write them down exactly.)*
2. What did you like most? What annoyed you most?
3. Would you keep this as your real home screen for a week? Why or why not?
4. If this cost a dollar, would you buy it? What would make it a clear yes?
5. Did the sounds and vibrations add anything? Would you leave them on?
6. Anything look like it was copied from a game you know? *(Originality check: note the
   game and what reminded them. Matching layout and wording is expected since ADR 0002's
   amendment; a sprite or logo match is a redraw.)*
7. **SUS:** hand over the System Usability Scale (same 10 items as round 1).

## After the session (10 min)

1. Restore the phone: reset the Home app, wallpaper and sound settings if it's theirs.
2. Add a row per task to `docs/research/notes/round-2-results.csv`
   (`participant,task,success,seconds,seq`).
3. Write the top 3 observations into `docs/research/notes/round-2-P<n>.md`.
4. Note the SUS score and the three words.

## Results sheet (fill in after all 5)

| Task | Success (of 5) | Median time | Median SEQ | Round 1 | Meets target? |
| --- | --- | --- | --- | --- | --- |
| T0 | | | | n/a | ≥ 4/5, < 60 s |
| T1 | | | | | ≥ 4/5, < 30 s |
| T2 | | | | | ≥ 4/5, < 45 s |
| T3 | | | | | ≥ 4/5, < 60 s |
| T4 | | | | | ≥ 4/5, < 60 s |
| T5 | | | | | 5/5, < 30 s |
| T6 | | | | | ≥ 4/5, < 90 s |
| T7 | | | | n/a | ≥ 4/5, < 30 s |

SUS mean: ___ (target ≥ 75) · SEQ mean: ___ (target ≥ 5.5) · Three-word cloud: ___

### Findings

| # | Observation (who, task) | Severity (0–4) | Change made / issue |
| --- | --- | --- | --- |
| | | | |
