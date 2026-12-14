## About the project: [in English](https://github.com/tsukifumineko/TV-Cleaner/blob/main/README.md) / [in Russian](https://github.com/tsukifumineko/TV-Cleaner/blob/main/README-ru.md)

TV Cleaner is a personal Android TV launcher project focused on a customizable home screen and a Windows companion app for ADB setup. It is currently in beta testing. Configuring the launcher from an Android phone is planned for a future release.

## What is included

- **TV Cleaner for Windows** — a companion app for discovering and pairing with Android TV over ADB, managing apps, running maintenance tools, and configuring the launcher.
- **TV Cleaner Launcher for Android TV** — an alternative home screen with app and favorites rows, HDMI/TV sources, themes, and appearance settings. Features such as the screensaver, clock, and photo frame depend on the TV model and firmware.
- **Source code and build tools** — the Windows app is built with Flutter; the Android TV launcher is built from Java sources in `launcher/`.

The project is still in beta. It is being tested across different TVs, with particular attention to interface bugs, remote-control focus, and firmware compatibility. Please report issues with your TV model, Android/firmware version, and steps to reproduce via [GitHub Issues](https://github.com/tsukifumineko/TV-Cleaner/issues).

## Download and install

Releases are published on [GitHub Releases](https://github.com/tsukifumineko/TV-Cleaner/releases). The first stable release is [`v0.0.1`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1). Older release numbers and their new tags are listed under [Version history](#version-history).

### Windows

The `v0.0.1` archive still uses its historical filename: `TVCleanzer-1.3.232-windows-x64.zip`.

1. Download the ZIP from the release Assets and extract the entire archive.
2. Run `TVCleanzer.exe` from the extracted folder. Keep the executable, DLL files, and `data` folder together.
3. To connect to a TV, enable Developer options and ADB debugging on the TV. Put the PC and TV on the same local network, pair them, and approve the prompt on the TV.

### Android TV

1. Download `TVCleanzer-Launcher.apk` from the Assets of release `v0.0.1` and install it on a TV running Android 5.0 (API 21) or newer.
2. Press **Home** and choose the launcher as the TV's home screen.
3. To configure the launcher, connect the TV through the Windows companion app and open its Launcher section.

Android may reject an update if the installed launcher was signed with a different key. Do not uninstall an existing launcher unless you are prepared to lose its local settings. The Android package ID `com.tvcleanzer.launcher` is retained for compatibility with existing installations.

## Version history

Stable releases use a plain SemVer version, such as `v0.0.1`. Beta releases use the `-beta.N` suffix, for example `v0.1.0-beta.1`. TV Cleaner's version sequence is independent of the upstream fork's numbering.

| Previous tag | Current release page |
| --- | --- |
| `v1.3.221` | [`v0.0.1-beta.1`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.1) |
| `v1.3.222` | [`v0.0.1-beta.2`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.2) |
| `v1.3.223` | [`v0.0.1-beta.3`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.3) |
| `v1.3.224` | [`v0.0.1-beta.4`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.4) |
| `v1.3.225` | [`v0.0.1-beta.5`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.5) |
| `v1.3.226` | [`v0.0.1-beta.6`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.6) |
| `v1.3.227` | [`v0.0.1-beta.7`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.7) |
| `v1.3.228` | [`v0.0.1-beta.8`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.8) |
| `v1.3.229` | [`v0.0.1-beta.9`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.9) |
| `v1.3.230` | [`v0.0.1-beta.10`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.10) |
| `v1.3.231` | [`v0.0.1-beta.11`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.11) |
| `v1.3.232` | [`v0.0.1`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1) |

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

The launcher-only script writes the rebuilt APK to `assets\launcher\tvcleanzer-launcher.apk`.

Run tests and static analysis with Flutter:

```powershell
flutter pub get
flutter test
flutter analyze
```

Some internal package IDs and legacy asset names still contain `tvcleanzer`; they are kept where needed for compatibility.
