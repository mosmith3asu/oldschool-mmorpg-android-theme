# 0013. Performance tooling: Baseline Profile and Macrobenchmarks on a managed emulator (Phase 5)

- Status: Proposed (accept at the Phase 5 review)
- Date: 2026-12-03

## Context

A launcher starts more often than any other app: every Home press after the system killed
it is a cold start, and dragging items has to feel instant. Phase 5 sets the targets
(warm start under 500 ms on a mid-range phone, no janky frames while dragging;
VALIDATION.md §6.2 has the full budget) and asks for a Baseline Profile. This cloud
container can't reach Google Maven, and nobody keeps a phone attached to CI, so the
tooling has to run on GitHub's runners by itself.

## Options

1. Hand-written profile rules, no benchmarks. Cheap, but guesses and never checked.
2. Separate `:baselineprofile` and `:benchmark` modules (as first sketched in PLAN.md §4).
3. One `:benchmarks` test module that holds both the generator and the benchmarks, run on
   a Gradle managed emulator from a dedicated workflow.

## Decision

Option 3.

- `:benchmarks` is a `com.android.test` module (convention plugin `satchel.android.test`)
  that targets `:app`. It applies the `androidx.baselineprofile` plugin as producer; `:app`
  applies it as consumer, depends on `profileinstaller`, and keeps
  `automaticGenerationDuringBuild = false`. The profile is committed in
  `app/src/release/generated/baselineProfiles/`.
- Journeys (`LauncherJourneys.kt`) find views by their TalkBack descriptions ("Inventory",
  "Phone, slot 1 of 28, page 1", "Empty slot 6, page 1"), so they need no test tags and
  double as a check that the spoken labels exist. The generator and the benchmarks use the
  same journeys: start, drag an item, open and scroll the Spellbook, open Options.
- Benchmarks: `StartupBenchmark` (cold without compilation, cold and warm with the
  profile) and `JankBenchmark` (inventory drag, Spellbook scroll, panel switch) with
  `FrameTimingMetric`.
- `.github/workflows/performance.yml` runs on a Pixel 6 API 33 managed emulator: weekly on
  main, on demand, and when the `run-benchmarks` label is added to a PR. On a PR it commits
  a changed profile back to the branch, like `record-screenshots`. Results are uploaded as
  an artifact for trends, and the medians are also printed to the job log and run summary.
- The same run includes `AccessibilitySmokeTest` (plain UiAutomator, no benchmark rule):
  every slot on page 1 has a spoken label on the release build. It skips itself while the
  profile is generated.

## Consequences

- The main CI stays fast; it only compiles the benchmark module (`assembleDebug`).
- Emulator numbers are for trends and regressions only. The budgets are checked by hand on
  a real mid-range phone before each closed-test build (VALIDATION.md §6.3), with
  `./gradlew :benchmarks:connectedBenchmarkReleaseAndroidTest`.
- The release build (R8) is now exercised by the benchmark build type, which catches
  missing keep rules before the first Play upload.
- First run (2026-12-03): the profile generated fine; the Spellbook scroll benchmark
  recorded no frames because the emulator has too few apps to scroll, so it now measures
  opening the Spellbook too. The managed device names its ABI (`x86_64`). Emulator
  medians on the PR #25 runs (software GPU, trends only): cold start 456 to 494 ms with
  the profile and 498 to 525 ms without, warm start 121 to 140 ms. Frame times of 50 ms
  and more are the software renderer, not the app.
- Versions: benchmark 1.4.1, profileinstaller 1.4.1, uiautomator 2.3.0 (newer lines
  exist; Dependabot proposes them once AGP moves on).
