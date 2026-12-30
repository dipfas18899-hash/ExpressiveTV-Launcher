# Changelog

All notable changes to ExpressiveTV Launcher are documented in this file.

## [1.0.0] - 2026-12-30

### Added
- **Pure Material 3 Expressive UI**: Opaque tonal surfaces (`#1B1822`, `#2A2535`, `#FFB4A2`, `#D0BCFF`), bundled Plus Jakarta Sans typography, zero blur/glass/shaders, zero GMS dependencies.
- **Home Screen**: Pill top navigation tabs (`Home`, `All Apps`, `Sideloaded`, `Settings`), live clock, date, Wi-Fi/Ethernet connectivity indicator, profile avatar, 6-tile `FAVORITES` row with coral focus ring and spring scaling, and horizontal `APPS & TOOLS` row.
- **All Apps Drawer & Floating Context Menu**: Real-time count badge, working pill search bar, filter chips (`All`, `TV Apps`, `Sideloaded`, `Hidden`), 6-column responsive grid, and solid floating context menu (`Pin/Unpin`, `Move`, `Hide/Unhide`, `App Info`, `Uninstall`).
- **Move / Reorder Mode**: Reorder apps and favorites via D-pad directional keys or touch tap-to-swap, persisted in Jetpack DataStore.
- **Settings — Appearance & Themes**: Real `Palette` API dynamic color extraction from local wallpapers, 6 circular preset palettes (`Coral Sunset`, `Lavender Mist`, `Teal Ocean`, `Amber Gold`, `Mint Leaf`, `Rose Berry`), global Corner Shape selector (`Circle`, `Squircle`, `Rounded`), and Typography Scale discrete slider (`Compact`, `Standard`, `Expressive Bold`).
- **Settings — System & Tweaks**: Real default HOME launcher detection & chooser (`RoleManager`), Animation Speed (`0.5x Fast`, `1x Normal`, `Off`) for Compose & `Settings.Global`, Private DNS Ad-Blocker (`dns.adguard-dns.com` default) with hostname validation and ADB `WRITE_SECURE_SETTINGS` guidance, App Cache Cleaner using `StorageStatsManager` + launcher cache clearing + background RAM cleanup, SAF JSON Backup & Restore, and Local Storage Wallpaper Picker with 1080p `RGB_565` downscaling.
- **Additional Functional Settings Tabs**: `Wallpaper`, `Home & Dock`, `Icon Style`, and `Motion & Speed`.
- **Universal Input Support**: IR/BT/CEC remotes, keyboards, air mice, touchscreens, and game controllers (`DPAD`, `A/B/X/Y`, `L1/R1`, analog stick axes with deadzone hysteresis and repeat throttling).
- **CI/CD & Open-Source Tooling**: GitHub Actions build workflow (`android-build.yml`), Apache 2.0 license, contributing guide, and issue templates.
