<h1 align="center">TV-Cleaner</h1>

<p align="center"><strong>Приложение-компаньон для Windows и настраиваемый лаунчер для Android TV.</strong></p>

<p align="center"><a href="https://github.com/tsukifumineko/TV-Cleaner/releases">Скачать</a> · <a href="#сборка-из-исходников">Сборка из исходников</a> · <a href="https://github.com/tsukifumineko/TV-Cleaner/issues">Сообщить об ошибке</a></p>

<p align="center"><a href="README.md">English</a> · <a href="README-ru.md">Русский</a></p>

> **Бета-версия.** Интерфейс проверяется на разных телевизорах; особое внимание уделяется ошибкам, фокусу при управлении с пульта и совместимости с прошивками. Сообщайте о проблемах через [GitHub Issues](https://github.com/tsukifumineko/TV-Cleaner/issues), указывая модель телевизора, версию Android/прошивки и шаги для воспроизведения.

TV-Cleaner — личный проект лаунчера для Android TV с настраиваемым домашним экраном и приложением-компаньоном для Windows, которое подключается к телевизору через ADB. Настройка лаунчера с телефона Android запланирована для будущей версии.

## Что входит в проект

- **TV-Cleaner для Windows** — приложение-компаньон для поиска и сопряжения с Android TV по ADB, управления приложениями, запуска инструментов обслуживания и настройки лаунчера.
- **TV-Cleaner Launcher для Android TV** — домашний экран с полупрозрачной полкой избранного и сеткой приложений. Фон меняется при выборе баннера. В верхней панели собраны источники сигнала, индикаторы подключения, часы, дата и погода. Возможности вроде заставки, часов и фоторамки зависят от модели телевизора и прошивки. На Android 13 и новее эффект преломления тёмного стекла использует MIT-шейдер из проекта [AndroidLiquidGlassView от QmDeve](https://github.com/QmDeve/AndroidLiquidGlassView).
- **Исходный код и инструменты сборки** — приложение для Windows написано на Flutter, лаунчер для Android TV собирается из Java-исходников в `launcher/`.

## Лаунчер для Android TV

| Тёмная тема | Светлая тема |
| :---: | :---: |
| [![Главный экран с выбранным Okko — Тёмная тема](docs/launcher/home.png)](docs/launcher/home.png) | [![Главный экран с выбранным Okko — Светлая тема](docs/launcher/home-light.png)](docs/launcher/home-light.png) |
| [![Первый ряд приложений с выбранным PREMIER — Тёмная тема](docs/launcher/first-row.png)](docs/launcher/first-row.png) | [![Первый ряд приложений с выбранным PREMIER — Светлая тема](docs/launcher/first-row-light.png)](docs/launcher/first-row-light.png) |
| [![Сетка приложений с выбранным Prime Video — Тёмная тема](docs/launcher/app-grid.png)](docs/launcher/app-grid.png) | [![Сетка приложений с выбранным Prime Video — Светлая тема](docs/launcher/app-grid-light.png)](docs/launcher/app-grid-light.png) |
| [![Меню источников с выбранным HDMI 1 — Тёмная тема](docs/launcher/sources.png)](docs/launcher/sources.png) | [![Меню источников с выбранным HDMI 1 — Светлая тема](docs/launcher/sources-light.png)](docs/launcher/sources-light.png) |
| [![Настройки — Тёмная тема](docs/launcher/settings.png)](docs/launcher/settings.png) | [![Настройки — Светлая тема](docs/launcher/settings-light.png)](docs/launcher/settings-light.png) |
| [![Внешний вид — Тёмная тема](docs/launcher/appearance.png)](docs/launcher/appearance.png) | [![Внешний вид — Светлая тема](docs/launcher/appearance-light.png)](docs/launcher/appearance-light.png) |

## Скачать и установить

Стабильные выпуски имеют формат `vX.Y.Z`, а тестовые — `vX.Y.Z-beta.N` с пометкой Pre-release. Скачать TV-Cleaner можно на странице [GitHub Releases](https://github.com/tsukifumineko/TV-Cleaner/releases).

### Windows

1. Скачайте ZIP из раздела Assets релиза и распакуйте его целиком.
2. Запустите `TV-Cleaner.exe` из распакованной папки. Не отделяйте EXE от DLL и папки `data`.
3. Для подключения к телевизору включите параметры разработчика и ADB-отладку на ТВ. Подключите компьютер и телевизор к одной локальной сети, выполните сопряжение и подтвердите запрос на экране ТВ.

### Android TV

1. Скачайте `TV-Cleaner-Launcher.apk` из Assets выбранного релиза и установите его на телевизор с Android 5.0 (API 21) или новее.
2. Нажмите кнопку **Домой** и выберите лаунчер в качестве домашнего экрана телевизора.
3. Чтобы настроить лаунчер, подключите ТВ через приложение-компаньон для Windows и откройте раздел «Лаунчер».

Android может отказать в обновлении, если установленный лаунчер подписан другим ключом. Не удаляйте уже установленный лаунчер, если не готовы потерять его локальные настройки. Идентификатор Android-пакета сохранён для совместимости с существующими установками.

## Сборка из исходников

Полная сборка приложения для Windows и APK для Android TV выполняется на Windows. Понадобятся Flutter stable с поддержкой Windows desktop, Visual Studio 2022 с компонентом **Desktop development with C++**, JDK 17+ и Android SDK. Параметр `-Bootstrap` установит недостающие компоненты Android SDK.

Выполняйте команды в PowerShell из корня репозитория:

```powershell
powershell -ExecutionPolicy Bypass -File .\build-windows.ps1 -Bootstrap
```

ZIP для Windows и отдельный APK для ТВ появятся в `dist\`. Новые сборки получают имена `TV-Cleaner-<версия>-windows-x64.zip` и `TV-Cleaner-Launcher.apk`. Чтобы собрать только APK лаунчера:

```powershell
powershell -ExecutionPolicy Bypass -File .\tools\build_launcher.ps1 -Bootstrap
```

Скрипт сборки только лаунчера сохраняет обновлённый APK по пути `assets\launcher\TV-Cleaner-Launcher.apk`.

Запуск тестов и статического анализа:

```powershell
flutter pub get
flutter test
flutter analyze
```
