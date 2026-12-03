# 0004. Kotlin + Jetpack Compose, multi-module, unidirectional data flow

- Status: Accepted
- Date: 2026-12-03

## Context

We need a performant launcher with heavy custom drawing, and the codebase should show
current Android best practice to reviewers.

## Decision

- Kotlin, Jetpack Compose with a custom design system on `compose.foundation`
  (not Material-styled), View interop only for `AppWidgetHostView`.
- Multi-module layout (`:app`, `:wallpaper`, `:core:*`, `:feature:*`,
  `:baselineprofile`, `:benchmark`) with Gradle convention plugins and a version catalog.
- UDF: repositories expose `Flow`, ViewModels expose `StateFlow<UiState>`, screens are
  stateless composables. Hilt for DI. Room + Proto DataStore for persistence.

## Alternatives considered

- Views/XML: mature for launchers, but less aligned with the portfolio goal and slower
  to iterate on custom visuals.
- Single module: simpler at first; loses build speed and boundary enforcement and
  shows less architectural skill.
- Koin instead of Hilt: lighter, but Hilt is the documented Android default.

## Consequences

- Need to watch Compose performance in a long-lived Home activity (stability reports,
  Baseline Profiles, Macrobenchmark in CI).
- Widget hosting needs careful interop and lifecycle handling.
