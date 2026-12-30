# ExpressiveTV Launcher

A fast, completely ad-free, open-source **Android TV & AOSP Set-Top Box launcher** built with **Kotlin** and **Jetpack Compose**, designed around **pure opaque Material 3 Expressive** surfaces.

No liquid glass. No frosted blur. No RenderEffect shaders. No sponsored rows. No Google Mobile Services (GMS).

---

## Screenshots

| Home Screen | All Apps Drawer & Context Menu |
| :---: | :---: |
| ![Home Screen](docs/screenshots/home-screen.png) | ![All Apps Drawer & Context Menu](docs/screenshots/all-apps-context-menu.png) |

| Settings — Appearance & Themes | Settings — System & Tweaks |
| :---: | :---: |
| ![Appearance & Themes](docs/screenshots/settings-appearance.png) | ![System & Tweaks](docs/screenshots/settings-system-tweaks.png) |

---

## Features

- **Pure Material 3 Expressive Design System**
  - Solid opaque tonal surfaces (`#1B1822` plum-charcoal background, `#2A2535` warm slate tiles, `#FFB4A2` coral-peach primary focus ring, `#D0BCFF` lavender section headers).
  - Bundled **Plus Jakarta Sans** geometric typography (SIL OFL 1.1) — zero dependency on GMS downloadable fonts.
  - **6 Preset Expressive Palettes**: Coral Sunset, Lavender Mist, Teal Ocean, Amber Gold, Mint Leaf, and Rose Berry.
  - **Dynamic Color from Wallpaper** via `androidx.palette:palette-ktx`, extracting dark harmonized opaque tones directly from your local image.
  - Global **Corner Shape** (`Circle`, `Squircle`, `Rounded`) and **Typography Scale** (`Compact`, `Standard`, `Expressive Bold`).

- **Real Installed Apps — Zero Fake or Dummy Data**
  - Enumerates real Leanback TV (`CATEGORY_LEANBACK_LAUNCHER`) and sideloaded mobile (`CATEGORY_LAUNCHER`) apps via `PackageManager` and monitors live install/uninstall broadcasts.
  - Auto-seeds up to 6 real installed apps into **Favorites** on first launch; freely pin, unpin, hide, unhide, or reorder apps with full **DataStore Preferences** persistence.
  - **All Apps Drawer** with live count badge, real-time pill search bar, and filter chips (`All`, `TV Apps`, `Sideloaded`, `Hidden`).
  - **Floating Context Menu** (`Pin/Unpin`, `Move`, `Hide/Unhide`, `App Info`, `Uninstall`).
  - **Move Mode** reorders tiles with D-pad arrows or touch tap-to-swap.

- **Real System & Tweaks**
  - **Default Launcher** detection using `PackageManager` + `RoleManager` (`ROLE_HOME`) / Home settings chooser.
  - **Animation Speed** (`0.5x Fast`, `1x Normal`, `Off`) controlling both Compose transitions and system `window_animation_scale` / `transition_animation_scale` / `animator_duration_scale`.
  - **Private DNS Ad-Blocker** writing `Settings.Global.private_dns_mode` and `private_dns_specifier` (default `dns.adguard-dns.com`, validated DoT hostname).
  - **App Cache Cleaner** inspecting real cache sizes via `StorageStatsManager` (with Usage Access), clearing launcher cache, freeing background RAM via `ActivityManager.killBackgroundProcesses`, and displaying live available/total RAM.
  - **Backup & Restore Settings** exporting/importing real JSON backups via Android Storage Access Framework (SAF).
  - **Wallpaper Source** local storage picker copying and downscaling images safely into internal storage (capped at 1080p `RGB_565` for 2GB RAM stability).
  - **First-Time Quick Setup ("Allow All Permissions")** onboarding screen sequentially guiding through runtime permissions, Install Unknown Apps, Usage Access, Modify System Settings, and Default Launcher, plus live status and copyable ADB command for `WRITE_SECURE_SETTINGS`. Reopen anytime from **Settings → System & Tweaks → Permissions Status**.
  - **In-App Update Pop-Up** powered by the public GitHub Releases API (`releases/latest`) with HTTPS APK streaming, live progress bar, SHA-256 verification, one-tap `FileProvider` install (`REQUEST_INSTALL_PACKAGES`), and **Maybe Later** snooze timer (`10 min` / `30 min`) persisted in DataStore.
  - **Home & Dock**, **Icon Style** (Contain/Fill, Padding, Monochrome), and **Motion & Speed** customization panes.

---

## Compatibility & Performance

- **Minimum SDK**: Android 8.0 Oreo (API 26)
- **Target SDK**: Android 15 (API 35)
- **Hardware**: Optimized for low-end 2GB RAM AOSP TV boxes (`largeHeap="false"`, bounded LRU icon cache, zero blur/shader passes)
- **Dependencies**: Zero Google Mobile Services (GMS), zero analytics, zero ads; `INTERNET` is used strictly over HTTPS (`usesCleartextTraffic="false"`) for the GitHub Releases update checker & APK downloads
- **Form Factors**: Android TV, Google TV, AOSP Set-Top Boxes, Fire TV (sideload), tablets, and phones (touch supported natively)

---

## Installation

1. Download `ExpressiveTV-Launcher-v*.apk` from the [Releases](https://github.com/dipfas18899-hash/ExpressiveTV-Launcher/releases) page (or build from source below).
2. Sideload onto your device via USB/file manager or ADB:
   ```bash
   adb install -r ExpressiveTV-Launcher-v*.apk
   ```
3. *(Optional, recommended)* Grant `WRITE_SECURE_SETTINGS` once via ADB to enable **Private DNS Ad-Blocker** and **system-wide animation scale** directly inside the launcher:
   ```bash
   adb shell pm grant com.expressivetv.launcher android.permission.WRITE_SECURE_SETTINGS
   ```
4. *(Optional)* Grant **Usage Access** in Android Settings when prompted by **App Cache Cleaner** so real per-app cache totals can be queried via `StorageStatsManager`.
5. Open **Settings → System & Tweaks → Default Launcher → Set as Default** to use ExpressiveTV as your HOME launcher.

---

## Universal Input Support

Works with IR/Bluetooth/HDMI-CEC TV remotes, USB keyboards, air mice, touchscreens, and game controllers (Xbox, DualSense/DualShock, Nintendo Switch, generic HID/XInput/DirectInput):

| Input | TV Remote / Keyboard | Game Controller | Action |
| :--- | :--- | :--- | :--- |
| Navigate | `DPAD_UP / DOWN / LEFT / RIGHT` | D-pad / Left Analog Stick | Move focus or reorder in Move Mode |
| Select / Confirm | `DPAD_CENTER` / `ENTER` | `BUTTON_A` | Launch app / activate control |
| Context Menu | `MENU` / Long-press `OK` | `BUTTON_X` / Hold `A` | Open floating app context menu |
| Back / Close | `BACK` / `ESCAPE` | `BUTTON_B` | Close menu, exit Move Mode, return Home |
| Search | `SEARCH` | `BUTTON_Y` | Jump to All Apps & focus search bar |
| Switch Tabs | `PAGE_UP` / `PAGE_DOWN` | `BUTTON_L1` / `BUTTON_R1` | Cycle Home, All Apps, Sideloaded, Settings |
| Touch / Pointer | Tap / Tap-and-hold / Right-click | — | Native touch, ripples, scroll, & context menu |

---

## Architecture

```
com.expressivetv.launcher
├── data/        # Immutable models, DataStore PreferencesRepository, JSON BackupSerializer, PackageManager AppRepository
├── input/       # UniversalKeyMapper & AnalogAxisNavigator (deadzone hysteresis + repeat throttle)
├── system/      # SystemActions (HOME role, intents, wallpaper, network/battery), SystemTweaks (DNS, anim scale, cache/RAM), WallpaperPaletteExtractor
└── ui/
    ├── theme/   # 6 opaque Expressive palettes, bundled Plus Jakarta Sans typography, CornerShape tokens
    ├── components/  # TopBars, AppTile, AppContextMenu, Controls, StatusBanner
    ├── screens/ # HomeScreen, AllAppsScreen, SettingsScreen
    ├── LauncherRoot.kt
    └── LauncherViewModel.kt
```

---

## Build from Source

Prerequisites: **JDK 17+** and **Android SDK Platform 35**.

```bash
git clone https://github.com/dipfas18899-hash/ExpressiveTV-Launcher.git
cd ExpressiveTV-Launcher
./gradlew clean assembleDebug lintDebug testDebugUnitTest
```

The debug APK is generated at:
`app/build/outputs/apk/debug/ExpressiveTV-Launcher-v1.0.0.apk`

---

## Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

## License

Licensed under the [Apache License 2.0](LICENSE). Bundled font **Plus Jakarta Sans** is licensed under the [SIL Open Font License 1.1](docs/OFL-PlusJakartaSans.txt).
