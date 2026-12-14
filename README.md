# TV Cleaner

## About

TV Cleaner is a personal Android TV launcher project focused on a customizable home screen and an ADB companion app for Windows. It is currently in beta testing; configuring the launcher from an Android phone is planned for a future release.

**TV Cleaner** — личный проект: я делаю домашний экран для Android TV таким, каким хочу видеть его сам. В центре проекта — внешний вид, удобство управления с пульта и настройка телевизора под свой вкус.

## Что в проекте

- **TV Cleaner для Windows** — приложение-компаньон для подключения к Android TV по ADB. Оно помогает найти и сопрячь телевизор, управлять приложениями, запускать инструменты обслуживания и настраивать лаунчер.
- **TV Cleaner Launcher для Android TV** — альтернативный домашний экран с приложениями, избранным, источниками HDMI/ТВ, темами и настройками внешнего вида. Дополнительные возможности, включая заставку, часы и фоторамку, зависят от ТВ и его прошивки.
- **Настройка с телефона Android** — запланирована для будущей версии. Пока настраивать лаунчер можно через Windows-приложение после подключения к ТВ.

Проект пока проходит бета-тестирование. Я проверяю совместимость с разными телевизорами и исправляю ошибки, в том числе в интерфейсе и управлении с пульта. Возможны баги и изменения настроек между версиями. Сообщения об ошибках можно отправлять через [GitHub Issues](https://github.com/tsukifumineko/TV-Cleaner/issues), указав модель телевизора, версию Android и шаги воспроизведения.

## Скачать и установить

Актуальные файлы публикуются на странице [GitHub Releases](https://github.com/tsukifumineko/TV-Cleaner/releases). Первый стабильный выпуск проекта — [`v0.0.1`](https://github.com/tsukifumineko/TV-Cleaner/releases/tag/v0.0.1). Архивные бета-версии и соответствие их старых номеров новым ссылкам приведены в разделе [История версий](#история-версий).

### Windows

В стабильном выпуске `v0.0.1` архив ещё имеет историческое имя `TVCleanzer-1.3.232-windows-x64.zip`.

1. Скачайте ZIP из раздела Assets релиза и распакуйте его целиком.
2. Запустите `TVCleanzer.exe` из распакованной папки. Не отделяйте EXE от DLL и папки `data`.
3. Чтобы подключиться к телевизору, включите на нём параметры разработчика и ADB-отладку, подключите компьютер и ТВ к одной сети и выполните сопряжение. Подтвердите запрос на экране телевизора.

### Android TV

1. Скачайте `TVCleanzer-Launcher.apk` из Assets релиза `v0.0.1` и установите его на телевизор с Android 5.0 (API 21) или новее.
2. Нажмите кнопку **Домой** и выберите лаунчер домашним экраном.
3. Для изменения настроек подключите телевизор через Windows-приложение и откройте раздел лаунчера.

Внутреннее имя Android-пакета `com.tvcleanzer.launcher` сохранено, чтобы не нарушать совместимость с установленными версиями. В сборках с обновлённым брендингом название приложения отображается как **TV Cleaner Launcher**.

## Версии и история релизов

Стабильные версии используют обычную нумерацию SemVer без суффикса: например, `v0.0.1`. Тестовые версии получают суффикс `-beta.N`, например `v0.1.0-beta.1`. Нумерация TV Cleaner независима от нумерации исходного форка.

| Старый номер | Новый тег и страница релиза |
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

## Сборка из исходников

Полная сборка выполняется на Windows. Нужны Flutter stable с поддержкой Windows desktop, Visual Studio 2022 с компонентом **Desktop development with C++**, JDK 17+ и Android SDK. Параметр `-Bootstrap` устанавливает недостающие компоненты Android SDK.

В PowerShell из корня репозитория:

```powershell
powershell -ExecutionPolicy Bypass -File .\build-windows.ps1 -Bootstrap
```

ZIP для Windows и APK для Android TV появятся в `dist\`. Собрать только APK можно так:

```powershell
powershell -ExecutionPolicy Bypass -File .\tools\build_launcher.ps1 -Bootstrap
```

Запустить тесты и анализ:

```powershell
flutter pub get
flutter test
flutter analyze
```

В исходниках ещё остаются технические идентификаторы `tvcleanzer` и имена старых ресурсов. Они не являются отображаемым названием продукта и сохранены ради совместимости.
