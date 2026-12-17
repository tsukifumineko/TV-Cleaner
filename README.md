<h1 align="center">TV-Cleaner</h1>

<p align="center"><strong>A Windows companion app and a customizable launcher for Android TV.</strong></p>

<p align="center"><a href="https://github.com/tsukifumineko/TV-Cleaner/releases">Download</a> · <a href="#build-from-source">Build from source</a> · <a href="https://github.com/tsukifumineko/TV-Cleaner/issues">Report a bug</a></p>

<p align="center"><a href="README.md">English</a> · <a href="README-ru.md">Русский</a></p>

> **Beta software.** The interface is being tested across different TVs, with particular attention to interface bugs, remote-control focus, and firmware compatibility. Please report issues with your TV model, Android/firmware version, and steps to reproduce via [GitHub Issues](https://github.com/tsukifumineko/TV-Cleaner/issues).

TV-Cleaner is a personal Android TV launcher project focused on a customizable home screen and a Windows companion app for ADB setup. Configuring the launcher from an Android phone is planned for a future release.

## What is included

- **TV-Cleaner for Windows** — a companion app for discovering and pairing with Android TV over ADB, managing apps, running maintenance tools, and configuring the launcher.
- **TV-Cleaner Launcher for Android TV** — a home screen with a glass favorites shelf, a scrolling app grid, and a background that follows the selected banner. The top bar groups TV inputs, connection status, time, date, and local weather. Features such as the screensaver, clock, and photo frame depend on the TV model and firmware. On Android 13 and later, the dark-glass refraction effect uses the MIT shader from [AndroidLiquidGlassView by QmDeve](https://github.com/QmDeve/AndroidLiquidGlassView).
- **Source code and build tools** — the Windows app is built with Flutter; the Android TV launcher is built from Java sources in `launcher/`.

## Android TV launcher

| Dark theme | Light theme |
| :---: | :---: |
| [![Home screen with Okko selected — Dark theme](docs/launcher/home.png)](docs/launcher/home.png) | [![Home screen with Okko selected — Light theme](docs/launcher/home-light.png)](docs/launcher/home-light.png) |
| [![First app row with PREMIER selected — Dark theme](docs/launcher/first-row.png)](docs/launcher/first-row.png) | [![First app row with PREMIER selected — Light theme](docs/launcher/first-row-light.png)](docs/launcher/first-row-light.png) |
| [![App grid with Prime Video selected — Dark theme](docs/launcher/app-grid.png)](docs/launcher/app-grid.png) | [![App grid with Prime Video selected — Light theme](docs/launcher/app-grid-light.png)](docs/launcher/app-grid-light.png) |
| [![Input menu with HDMI 1 selected — Dark theme](docs/launcher/sources.png)](docs/launcher/sources.png) | [![Input menu with HDMI 1 selected — Light theme](docs/launcher/sources-light.png)](docs/launcher/sources-light.png) |
| [![Settings — Dark theme](docs/launcher/settings.png)](docs/launcher/settings.png) | [![Settings — Light theme](docs/launcher/settings-light.png)](docs/launcher/settings-light.png) |
| [![Appearance — Dark theme](docs/launcher/appearance.png)](docs/launcher/appearance.png) | [![Appearance — Light theme](docs/launcher/appearance-light.png)](docs/launcher/appearance-light.png) |

## Download and install

Stable releases use `vX.Y.Z`. Test builds use `vX.Y.Z-beta.N` and carry the Pre-release label. Download TV-Cleaner from the [GitHub Releases page](https://github.com/tsukifumineko/TV-Cleaner/releases).

### Windows

1. Download the ZIP from the release Assets and extract the entire archive.
2. Run `TV-Cleaner.exe` from the extracted folder. Keep the executable, DLL files, and `data` folder together.
3. To connect to a TV, enable Developer options and ADB debugging on the TV. Put the PC and TV on the same local network, pair them, and approve the prompt on the TV.

### Android TV

1. Download `TV-Cleaner-Launcher.apk` from the Assets of the selected release and install it on a TV running Android 5.0 (API 21) or newer.
2. Press **Home** and choose the launcher as the TV's home screen.
3. To configure the launcher, connect the TV through the Windows companion app and open its Launcher section.

Android may reject an update if the installed launcher was signed with a different key. Do not uninstall an existing launcher unless you are prepared to lose its local settings. The Android package ID is retained for compatibility with existing installations.

## Build from source

Build the full Windows app and Android TV APK on Windows. Requirements: Flutter stable with Windows desktop support, Visual Studio 2022 with **Desktop development with C++**, JDK 17+, and the Android SDK. The `-Bootstrap` option installs the required Android SDK components if they are missing.

Run PowerShell from the repository root:

```powershell
powershell -ExecutionPolicy Bypass -File .\build-windows.ps1 -Bootstrap
```

The Windows ZIP and standalone TV APK are written to `dist\`. New build artifacts use the `TV-Cleaner-<version>-windows-x64.zip` and `TV-Cleaner-Launcher.apk` names. To build only the launcher APK:

```powershell
powershell -ExecutionPolicy Bypass -File .\tools\build_launcher.ps1 -Bootstrap
```

The launcher-only script writes the rebuilt APK to `assets\launcher\TV-Cleaner-Launcher.apk`.

Run tests and static analysis with Flutter:

```powershell
flutter pub get
flutter test
flutter analyze
```
