# 0006. Ship offline, without the INTERNET permission

- Status: Accepted
- Date: 2026-12-03

## Context

A launcher sees every app the user has. Users are rightly wary of launchers that phone
home. We also want a simple Data safety form and no third-party SDK risk.

## Decision

The release manifest has no `INTERNET` permission. No analytics, ads or crash SDKs.
Crash and ANR data come from Play Console's Android vitals, which needs no SDK.
A CI check fails if `INTERNET` appears in the merged release manifest.

## Consequences

- Strong, checkable privacy claim for the listing: "works offline, collects nothing".
- No remote config or downloadable icon packs over the network in v1 (packs would ship
  as app updates or as separate apps).
- Less product telemetry; we rely on usability tests, reviews and closed-test feedback.
