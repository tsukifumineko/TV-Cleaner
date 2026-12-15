## О проекте: [на английском](https://github.com/tsukifumineko/TV-Cleaner/blob/main/README.md) / [на русском](https://github.com/tsukifumineko/TV-Cleaner/blob/main/README-ru.md)

TV-Cleaner — личный проект лаунчера для Android TV с настраиваемым домашним экраном и приложением-компаньоном для Windows, которое подключается к телевизору через ADB. Проект пока проходит бета-тестирование. Настройка лаунчера с телефона Android запланирована для будущей версии.

## Что входит в проект

- **TV-Cleaner для Windows** — приложение-компаньон для поиска и сопряжения с Android TV по ADB, управления приложениями, запуска инструментов обслуживания и настройки лаунчера.
- **TV-Cleaner Launcher для Android TV** — альтернативный домашний экран с рядами приложений и избранного, источниками HDMI/ТВ, темами и настройками внешнего вида. Возможности вроде заставки, часов и фоторамки зависят от модели телевизора и прошивки.
- **Исходный код и инструменты сборки** — приложение для Windows написано на Flutter, лаунчер для Android TV собирается из Java-исходников в `launcher/`.

Проект ещё находится в бете. Он проверяется на разных телевизорах; особое внимание уделяется ошибкам интерфейса, фокусу при управлении с пульта и совместимости с прошивками. Сообщайте о проблемах через [GitHub Issues](https://github.com/tsukifumineko/TV-Cleaner/issues), указывая модель телевизора, версию Android/прошивки и шаги для воспроизведения.

## Скачать и установить

Релизы публикуются на странице [GitHub Releases](https://github.com/tsukifumineko/TV-Cleaner/releases). Первый стабильный выпуск — [`v0.0.1`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1). Соответствие старых номеров новым тегам приведено в разделе [История версий](#история-версий).

### Windows

В бете [v0.0.1-beta.12](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.12) короткая сетка приложений расположена по центру под панелью настроек, а подписи выровнены под выделенными баннерами.

1. Скачайте ZIP из раздела Assets релиза и распакуйте его целиком.
2. Запустите `TV-Cleaner.exe` из распакованной папки. Не отделяйте EXE от DLL и папки `data`.
3. Для подключения к телевизору включите параметры разработчика и ADB-отладку на ТВ. Подключите компьютер и телевизор к одной локальной сети, выполните сопряжение и подтвердите запрос на экране ТВ.

### Android TV

1. Скачайте `TV-Cleaner-Launcher.apk` из Assets релиза `v0.0.1-beta.12` и установите его на телевизор с Android 5.0 (API 21) или новее.
2. Нажмите кнопку **Домой** и выберите лаунчер в качестве домашнего экрана телевизора.
3. Чтобы настроить лаунчер, подключите ТВ через приложение-компаньон для Windows и откройте раздел «Лаунчер».

Android может отказать в обновлении, если установленный лаунчер подписан другим ключом. Не удаляйте уже установленный лаунчер, если не готовы потерять его локальные настройки. Идентификатор Android-пакета сохранён для совместимости с существующими установками.

## История версий

Стабильные релизы используют обычную версию без суффикса, например `v0.0.1`. У бета-релизов есть суффикс `-beta.N`, например `v0.0.1-beta.12`. В архивных бета-тегах однозначные номера дополнены нулём (`beta.01`–`beta.09`), чтобы GitHub сортировал их по числу. Для новых релизов используется обычный формат без нуля впереди. Нумерация TV-Cleaner независима от нумерации исходного форка.

| Старый тег | Страница релиза с новым тегом |
| --- | --- |
| `v1.3.221` | [`v0.0.1-beta.01`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.01) |
| `v1.3.222` | [`v0.0.1-beta.02`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.02) |
| `v1.3.223` | [`v0.0.1-beta.03`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.03) |
| `v1.3.224` | [`v0.0.1-beta.04`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.04) |
| `v1.3.225` | [`v0.0.1-beta.05`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.05) |
| `v1.3.226` | [`v0.0.1-beta.06`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.06) |
| `v1.3.227` | [`v0.0.1-beta.07`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.07) |
| `v1.3.228` | [`v0.0.1-beta.08`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.08) |
| `v1.3.229` | [`v0.0.1-beta.09`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.09) |
| `v1.3.230` | [`v0.0.1-beta.10`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.10) |
| `v1.3.231` | [`v0.0.1-beta.11`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1-beta.11) |
| `v1.3.232` | [`v0.0.1`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1) |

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
