# 0001. Record architecture decisions

- Status: Accepted
- Date: 2026-12-03

## Context

This project doubles as a portfolio piece and will be built over months, partly by
different Claude sessions. Decisions need to be findable later, with their reasoning.

## Decision

Keep lightweight Architecture Decision Records (Michael Nygard format) in `docs/adr/`,
numbered `NNNN-title.md`. A new ADR is required when we choose between real
alternatives in architecture, tooling, legal/IP, platform constraints or product scope.
Superseded ADRs stay in place with status "Superseded by NNNN".

## Consequences

- Reviewers and future contributors can see *why*, not just *what*.
- Small overhead per decision (one short file).
