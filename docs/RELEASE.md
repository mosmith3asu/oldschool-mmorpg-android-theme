# Google Play Release Guide

Status: draft v1 · Last updated: 2026-12-03 · Re-check Google's pages before each release;
requirements change yearly.

## 1. One-time account setup

1. Create a Google Play Console developer account (one-time USD $25 fee) and complete
   identity verification.
2. Set up a **payments profile / merchant account** — required to sell a paid app.
   Add tax info for the countries you sell in.
3. **New personal accounts** (created after 2023-11-13) must run a **closed test with at
   least 12 testers opted in continuously for 14 days** before applying for production
   access. Testers who opt out and back in restart their 14 days. Plan for this in
   Phase 5–6. ([source](https://support.google.com/googleplay/android-developer/answer/14151465))

## 2. App setup in Play Console

1. Create app → name (final store name, see ADR 0002), default language, **Paid**.
   ⚠ A paid app can later become free, but a free app **can never** become paid.
2. App category: **Personalization**. Tags: launcher, home screen, retro, pixel art.
3. Content rating questionnaire (IARC). Expected: Everyone.
4. Target audience: 13+ (avoid "designed for children" obligations).
5. **Data safety:** no data collected or shared (no INTERNET permission, no SDKs that
   collect data). Privacy policy URL is still required: host a one-page policy
   (GitHub Pages from this repo is fine).
6. Ads: "No ads".
7. App access: no login needed.
8. Declarations as prompted (e.g., foreground services: none; permissions that need
   declarations: none planned).

## 3. Build requirements

- `targetSdk` at or above Play's current requirement: **API 36** for new apps and
  updates since 2026-08-31 ([source](https://developer.android.com/google/play/requirements/target-sdk)).
  Expect API 37 to be required around Aug 2027.
- Android App Bundle (`.aab`), signed with an upload key; enroll in **Play App Signing**.
  Back up the upload keystore + passwords outside the repo (password manager).
- R8 minification + resource shrinking on; keep rules for Room/Hilt verified by a
  release-build smoke test.
- `versionCode` increments every upload; `versionName` = SemVer.
- Package name chosen in Phase 0 — **cannot change after first upload**.

## 4. Store listing assets

| Asset | Spec |
| --- | --- |
| App icon | 512 x 512 PNG, original art (our own emblem, not a game logo) |
| Feature graphic | 1024 x 500 |
| Phone screenshots | 4–8, show: inventory home, icon swap, tab customization, lock-screen gate, settings |
| Optional | 7"/10" tablet screenshots, 30-s preview video (YouTube) of the unlock → inventory moment |
| Short description | ≤ 80 chars, e.g. "A retro pixel-art MMO inventory for your home screen." |
| Full description | ≤ 4000 chars. Features, what the lock screen can and can't do, privacy ("works offline, collects nothing"). |

Listing rules (Play metadata + IP policies): **no third-party game names, logos or
screenshots, no "inspired by <game>" keyword stuffing**, no misleading claims (don't
say it "replaces your lock screen"). Run the forbidden-words check on listing text.

## 5. Pricing

- Base price **USD $0.99**; use Play's local-price conversion, then round per market.
- Google's service fee is 15% on the first $1M/year of earnings if you enrol in the
  15% tier in Play Console (do this at setup), and taxes vary by country.
- Play's standard refund window applies; no custom refund handling needed.
- Consider promo codes for reviewers/testers (paid apps support them).

## 6. Release tracks

1. **Internal testing** (CI uploads on `v*` tags): Mason + close friends, instant.
2. **Closed testing**: 12+ testers via Google Group or email list, **14 days minimum**.
   Collect feedback through a short form; summarise it for the production-access
   application.
3. Apply for **production access** (review usually ≤ 7 days).
4. **Production**: staged rollout 20% → 50% → 100% over ~1 week, watching Android
   vitals (crash rate < 1.09%, ANR rate < 0.47% are Play's "bad behaviour" thresholds —
   aim far lower).

## 7. After launch

- Reply to reviews within 48 h; tag issues `from-review`.
- Monthly: dependency updates, Android vitals review.
- Yearly (before Aug 31): bump `targetSdk` to the new Play requirement.
