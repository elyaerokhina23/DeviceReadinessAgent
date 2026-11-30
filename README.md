# Device Readiness Agent

An Android agent that checks whether a device is ready for end-to-end (E2E) tests
and reports the result as JSON over adb.

## Why

E2E test runs on physical devices often fail not because of a bug in the app,
but because of the device itself: no network access to required services,
an outdated app version, not enough free storage, or a wrong system clock.
Such failures look like flaky tests and take a long time to investigate.

This agent runs readiness checks on the device before a test run,
so problems are found early and reported with a clear reason.

## How it works

- `core` — pure Kotlin: the `Check` interface, the `CheckResult` model
  (Passed / Failed / Skipped / Error) and `CheckRunner`, which runs all checks
  and isolates failures, so one broken check does not hide the others.
- `app` — Android application (in progress): will receive a command over adb
  and return the results as JSON.

## Status

Early development.

- [x] Core model and check runner, covered by unit tests (TDD)
- [ ] Per-check timeouts
- [ ] Free storage check
- [ ] App version check
- [ ] Device clock check
- [ ] Run via adb command and return results as JSON

## How to run tests

```
./gradlew :core:test
```