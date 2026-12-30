# Contributing to ExpressiveTV Launcher

Thank you for helping make Android TV and AOSP set-top boxes cleaner, faster, and completely ad-free!

## Guiding Principles

1. **Pure Material 3 Expressive** — Keep surfaces solid and opaque. Do not add translucent glass, frosted blurs, or `RenderEffect` shaders.
2. **Zero GMS & Zero Telemetry** — Do not introduce Google Play Services, Firebase, ads, tracking, or unnecessary `INTERNET` permissions.
3. **Zero Fake Data** — Every UI readout, toggle, and button must reflect real Android system APIs and real installed packages.
4. **2GB RAM Budget** — Cache bitmaps tightly, avoid large heap usage, and test scrolling/focus performance on modest hardware.
5. **Universal Input** — Ensure every new interactive element works with D-pad remotes, game controllers (`A/B/X/Y/L1/R1` + analog sticks), keyboards, and touch/pointer input.

## Reporting Issues

Use the issue templates under `.github/ISSUE_TEMPLATE/` and include:
- Android version / AOSP ROM name and device model (plus RAM if relevant)
- Launcher version or commit SHA
- Input device used (IR remote, Bluetooth remote, Xbox/PS controller, touch)
- Reproduction steps and logcat snippets when applicable

## Pull Request Workflow

1. Fork the repository and create a feature branch from `main`.
2. Keep changes focused and follow Kotlin official code style (`kotlin.code.style=official`).
3. Add or update JVM unit tests in `app/src/test/` for data, filtering, input, or validation logic.
4. Verify everything locally:
   ```bash
   ./gradlew clean assembleDebug lintDebug testDebugUnitTest
   ```
5. Open a pull request describing what changed, why, and how you tested it.

## License

By submitting a contribution, you agree that your work will be licensed under the Apache License 2.0.
