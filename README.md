## About the project: [in English](https://github.com/tsukifumineko/TV-Cleaner/blob/main/README.md) / [in Russian](https://github.com/tsukifumineko/TV-Cleaner/blob/main/README-ru.md)

TV-Cleaner is a personal Android TV launcher project focused on a customizable home screen and a Windows companion app for ADB setup. It is currently in beta testing. Configuring the launcher from an Android phone is planned for a future release.

## Launcher preview

![TV-Cleaner home screen with the clock, local weather and a dark glass favorites shelf](docs/launcher-home.svg)

The top of the next row is visible below Favorites. Press **Down** on the remote to bring it into view. The background follows the selected app.

<details>
<summary>Show the app grid with dark glass</summary>

![The first row of apps with Google Play selected below Favorites](docs/launcher-apps.svg)

</details>

*Illustrations based on a TV running the launcher. App banners, inputs and weather depend on your setup.*

Dark glass is the default for new installations. Android 13 and later use the [AndroidLiquidGlassView shader](https://github.com/QmDeve/AndroidLiquidGlassView) for refraction and subtle color separation. Older TVs use a lighter Canvas effect. You can switch to light glass in the appearance settings.

## What is included

- **TV-Cleaner for Windows** — a companion app for discovering and pairing with Android TV over ADB, managing apps, running maintenance tools, and configuring the launcher.
- **TV-Cleaner Launcher for Android TV** — a home screen with a glass favorites shelf, a scrolling app grid, and a background that follows the selected banner. The top bar groups TV inputs, connection status, time, date, and local weather. Features such as the screensaver, clock, and photo frame depend on the TV model and firmware.
- **Source code and build tools** — the Windows app is built with Flutter; the Android TV launcher is built from Java sources in `launcher/`.

The project is still in beta. It is being tested across different TVs, with particular attention to interface bugs, remote-control focus, and firmware compatibility. Please report issues with your TV model, Android/firmware version, and steps to reproduce via [GitHub Issues](https://github.com/tsukifumineko/TV-Cleaner/issues).

## Download and install

[Download TV-Cleaner](https://github.com/tsukifumineko/TV-Cleaner/releases). Stable releases use `vX.Y.Z`. Test builds use `vX.Y.Z-beta.N` and carry the Pre-release label.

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
