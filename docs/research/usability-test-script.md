# Usability test round 1: script

45 minutes · task-based, think-aloud · uses the clickable prototype in
`design/wireframes/prototype/`. Targets come from [VALIDATION.md §4](../VALIDATION.md).

## Before the session (moderator)

1. Open the prototype. Press **Reset everything** in the Prototype panel.
2. Pick the participant ID (P1–P5) in **Usability test**.
3. Have this script and the SUS sheet (below) ready.
4. On a phone, the moderator panel opens from the **Prototype** button at the top of the
   screen. Start each task yourself, then hand the phone back.

## Introduction (3 min)

> Today you'll try an early design of a home screen and lock screen for Android phones.
> It's a mock-up running in a browser, so some things are pretend: apps don't really
> open, and nothing you do changes your phone.
>
> I'll ask you to do a few small tasks. Please think aloud as you go: tell me what you're
> looking at, what you expect, and anything that surprises you. If you get stuck, that's
> useful for us. I may not answer questions right away because I want to see what you'd
> do on your own.

## First impressions (4 min)

Start on the **Lock screen** (Jump to → Lock screen).

- Take a look at this screen. What do you think it is? What would you do here?
- Unlock it however you think you should. *(Prototype: the fingerprint icon.)*
- On the home screen: Look around without tapping yet. What do you see? What do you think
  the row of buttons at the top and bottom do?

## Tasks (25 min)

For each task: press **Start** next to the task in the moderator panel, read the task
aloud, and let the participant work. The timer stops when the prototype detects success.
Press **Participant gave up** if they stop or pass 2× the target time. Then ask the Single
Ease Question and tap their answer (1 = very difficult, 7 = very easy).

Read the tasks exactly as written. Don't use the words on the buttons (for example, don't
say "long-press").

| # | Read aloud | Success | Target |
| --- | --- | --- | --- |
| T1 | "You use your camera a lot. Put the Camera app somewhere on this home screen so it's easy to reach." | Camera is in a slot | < 30 s |
| T2 | "Contacts has its normal icon. Change it to the banner picture that matches the theme." | Contacts uses the Companions banner | < 45 s |
| T3 | "You'd like quick access to music controls. Change one of the bottom buttons so it opens the Music panel." | A bottom tab is the Music panel | < 60 s |
| T4 | "Add a clock to your home screen that's four spaces wide and two spaces tall." | 4x2 clock widget placed | < 60 s |
| T5 | "You're about to go into a quiet meeting and want to save battery. Turn off the sound effects and the flames on the lock screen." | Sounds off and flames off | < 30 s |
| T6 | "The Play Now sign on the lock screen should sit under your fingerprint icon. Line them up." | Saved within 4 dp of the sensor | < 90 s |

After each task, optionally ask one follow-up: "What did you expect to happen when you
did X?" or "Where did you look first?"

## Wrap-up questions (8 min)

1. **Three words:** "In three words, how does this feel?" *(Write them down exactly.)*
2. What did you like most? What annoyed you most?
3. Would you use this as your real home screen? Why or why not?
4. If this cost a dollar, would you buy it? What would make it a clear yes?
5. Anything look like it was copied from a game you know? *(Originality check. Note any
   specific game they name and what reminded them.)*
6. **SUS:** hand over the System Usability Scale (below).

## System Usability Scale (SUS)

Answer each from 1 (strongly disagree) to 5 (strongly agree).

1. I think that I would like to use this system frequently.
2. I found the system unnecessarily complex.
3. I thought the system was easy to use.
4. I think that I would need the support of a technical person to be able to use this system.
5. I found the various functions in this system were well integrated.
6. I thought there was too much inconsistency in this system.
7. I would imagine that most people would learn to use this system very quickly.
8. I found the system very cumbersome to use.
9. I felt very confident using the system.
10. I needed to learn a lot of things before I could get going with this system.

**Scoring:** for odd items subtract 1 from the answer; for even items subtract the answer
from 5. Add the 10 results and multiply by 2.5. Target: **≥ 75** (VALIDATION.md §4).

## After the session (10 min)

1. In the moderator panel, press **Copy results (CSV)** and paste into
   `docs/research/notes/round-1-results.csv` (append).
2. Write the top 3 observations into `docs/research/notes/P<n>.md`.
3. Note the SUS score and the three words.

## Results sheet (fill in after all 5)

| Task | Success (of 5) | Median time | Median SEQ | Meets target? |
| --- | --- | --- | --- | --- |
| T1 | | | | ≥ 4/5, < 30 s |
| T2 | | | | ≥ 4/5, < 45 s |
| T3 | | | | ≥ 4/5, < 60 s |
| T4 | | | | ≥ 4/5, < 60 s |
| T5 | | | | 5/5, < 30 s |
| T6 | | | | ≥ 4/5, < 90 s |

SUS mean: ___ (target ≥ 75) · SEQ mean: ___ (target ≥ 5.5) · Three-word cloud: ___
