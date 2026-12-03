# Architecture Decision Records

| # | Decision | Status |
| --- | --- | --- |
| [0001](0001-record-architecture-decisions.md) | Record architecture decisions | Accepted |
| [0002](0002-original-art-no-third-party-ip.md) | Original art; no Jagex / RuneScape IP (amended: near-copy of layout and wording allowed) | Accepted |
| [0003](0003-lock-screen-via-wallpaper.md) | Lock screen as a wallpaper, not a lock-screen replacement | Accepted (spike pending, see [spike](../spikes/lock-screen.md)) |
| [0004](0004-compose-multimodule-udf.md) | Kotlin + Compose, multi-module, UDF | Accepted |
| [0005](0005-icons-as-independent-asset-files.md) | Icons as independent asset files with string ids | Accepted |
| [0006](0006-offline-no-internet-permission.md) | Offline, no INTERNET permission | Accepted |
| [0007](0007-build-toolchain-baseline.md) | Build toolchain baseline (AGP 8.13, Kotlin 2.2) | Accepted |
| [0008](0008-design-tokens-and-icon-sources.md) | Design tokens as DTCG JSON; icon sources as code, exported to art/icons | Proposed |
| [0009](0009-launcher-mvp-architecture.md) | Launcher MVP architecture: pure layout rules, Room by slot, one gesture detector, generated tokens | Proposed |
| [0010](0010-closer-to-reference-look.md) | Near-copy of the reference screens, drawn with our own art | Accepted |
| [0011](0011-login-gate-wallpaper-implementation.md) | Login gate: one pure scene renderer for the live wallpaper, the still image and calibration | Proposed |
| [0012](0012-icon-and-tab-customization.md) | Icon and tab customization: one icon rule, picks in Room, palette-driven retro filter, pure tab edits | Proposed |
| [0013](0013-performance-tooling.md) | Performance tooling: Baseline Profile and Macrobenchmarks on a managed emulator | Proposed |
| [0014](0014-sound-and-haptic-feedback.md) | Sound and haptic feedback: synthesized sounds, one feedback entry point, off by default | Proposed |

New ADR: copy the newest file, bump the number, keep it short (Context, Options,
Decision, Consequences).
