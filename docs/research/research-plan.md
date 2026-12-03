# Phase 1 research plan

Status: ready to run · Owner: Mason (moderator) · Written: 2026-12-03

This plan covers the research items in [PLAN.md](../PLAN.md) Phase 1: five short discovery
interviews and usability test round 1 on the clickable prototype. Claude prepared the
materials; the sessions themselves need a person to run them.

| Doc | Use it for |
| --- | --- |
| This plan | What we want to learn, who to talk to, logistics |
| [interview-guide.md](interview-guide.md) | 30-minute discovery interview script |
| [usability-test-script.md](usability-test-script.md) | 45-minute task-based test with the prototype (T1–T6) |
| [personas.md](personas.md) | Proto-personas and jobs-to-be-done to check against what we hear |
| [heuristics.md](heuristics.md) | Expert review of the prototype done before testing |

## 1. What we need to learn

Decisions this research feeds, and the question behind each:

| Decision | Research question |
| --- | --- |
| Is a fixed 4 x 7 grid acceptable as a daily home screen? | Do people run out of room, and do pages or pouches solve it? |
| Do 14 tabs help or overwhelm? | Which tabs do people actually use? Do they understand panel vs app vs action tabs? |
| Long-press menu as the main way to edit | Do people find Move, Change icon and Add without being told? |
| Item icons vs real app icons | Can people still find their apps when icons are swapped for items? |
| Play Now plaque calibration | Can people line it up in under 90 s? Do they understand why? |
| Pricing at $0.99 | What do launcher users pay for themes today, and what would make this worth it? |
| Tone | Does it feel *nostalgic, cozy, fun* or *confusing, cluttered, fake*? |

## 2. Participants

Five people per round (Nielsen's rule of thumb: five users find most usability problems
in a round). Aim for this mix:

| Slot | Profile | Why |
| --- | --- | --- |
| 2 | Android users who have installed a third-party launcher or icon pack in the last year | They know what a good launcher feels like and will spot friction |
| 2 | People who played a classic browser or PC MMO for a long stretch (any game) | The nostalgia audience; checks the theme lands without copying a specific game |
| 1 | Someone who uses TalkBack or large text daily (if you can find one) | Accessibility pillar; this person is the hardest to recruit, so start early |

Mix ages and at least two people who are not software developers.

### Screener (5 questions, send as a short form)

1. What phone do you use day to day? *(Android only; note make and model. Must have an
   in-display fingerprint sensor for at least 3 of the 5.)*
2. Have you ever changed your home screen app (launcher) or installed an icon pack?
   *(Never / Once / Several times / I do it all the time)*
3. Have you played an online role-playing game for more than a few months? Which ones?
   *(Free text. Do not mention ours or any specific game in the question.)*
4. Do you use any accessibility settings? *(Larger text / TalkBack / Switch Access / Other / None)*
5. Can you do a 30–45 minute video call or meet in person in the next two weeks?

### Recruiting channels

Friends of friends first (fastest, free), then Android and launcher communities
(r/androidthemes, r/Android, launcher Discords) and retro-gaming communities. When posting,
describe the project as "a retro fantasy-themed Android launcher" and don't use any game
company's name. Offer a free copy of the app at launch as thanks.

## 3. Logistics

- **Format:** remote video call with screen share, or in person. For the prototype, the
  participant opens the link on **their own phone** and shares their phone screen (or you
  watch over their shoulder). The prototype also works in a desktop browser if needed.
- **Prototype link:** the published preview (see the PR), or open
  `design/wireframes/prototype/index.html` locally.
- **Recording:** ask for consent to record audio and screen. Keep recordings private and
  delete them after synthesis.
- **Moderator panel:** on desktop it sits beside the phone; on a phone, tap "Prototype" at
  the top. Use the **Usability test** section to start each task. It resets the prototype,
  times the task, detects success and asks the Single Ease Question. Copy the CSV at the end.
- **Note-taker:** optional. If solo, rely on the recording and the CSV.

### Consent script (read at the start)

> Thanks for helping. We're testing a design, not you, so there are no wrong answers. If
> something is confusing, that's our problem to fix. I'd like to record the screen and
> audio so I don't have to take notes. Only I will watch it, and I'll delete it once I've
> written up the findings. You can stop at any time. Is that OK?

## 4. Schedule (suggested)

| When | What |
| --- | --- |
| Week 1 | Send screener, book 5 people. Run 1 pilot with a friend to time the script. |
| Week 1–2 | 5 discovery interviews (30 min). Can be the same people as the test if you combine sessions (then plan 60 min). |
| Week 2 | 5 usability sessions (45 min). |
| Week 2 | Synthesis (half a day): affinity map, top issues, changes. |

## 5. Synthesis and outputs

1. After each session, spend 10 minutes writing the top 3 observations into
   `docs/research/notes/P<n>.md` (keep names out; use P1–P5).
2. After all sessions, cluster notes into themes (affinity map). Write
   `docs/research/interviews.md` (themes, quotes, surprises) and
   `docs/research/usability-round-1.md` with this table:

| # | Issue | Seen in | Severity (0–4) | Change made |
| --- | --- | --- | --- | --- |

3. Compare task results to the targets in [VALIDATION.md §4](../VALIDATION.md). A task
   that misses its target gets a design change and is retested in round 2.
4. Update [personas.md](personas.md): mark each assumption as confirmed, changed or
   unknown.

Severity scale (Nielsen): 0 not a problem, 1 cosmetic, 2 minor, 3 major (fix before
release), 4 catastrophe (fix now).
