| Компонент | Версия | Файл |
| --- | --- | --- |
| Приложение для Windows x64 | `1.3.232` (сборка `254`) | `TVCleanzer-1.3.232-windows-x64.zip` |
| Лаунчер для Android TV | `2.09-win` (`versionCode 209`) | `TVCleanzer-Launcher.apk` |

## Скачать и установить

Файлы для скачивания находятся в [релизе v1.3.232](https://github.com/tsukifumineko/tvcleanzer/releases/tag/v1.3.232). Сборки из ветки `main` доступны в [GitHub Actions](https://github.com/tsukifumineko/tvcleanzer/actions/workflows/windows.yml). Откройте успешный запуск и скачайте артефакт **TVCleanzer-Windows-x64**. Для скачивания артефакта войдите в GitHub.

- **Windows x64.** Распакуйте весь архив и запустите `TVCleanzer.exe` из папки `TVCleanzer`. Оставьте DLL и папку `data` рядом с EXE.
- **Android TV.** Установите `TVCleanzer-Launcher.apk` на ТВ с Android 5.0 (API 21) или новее. Нажмите «Домой» и, если система предложит выбор, назначьте **TVCleanzer Launcher** домашним экраном.
- **Управление с ПК.** Включите отладку ADB на ТВ, подключите ПК и телевизор к одной сети и подтвердите подключение на телевизоре. Windows-приложение может установить встроенный APK и менять настройки лаунчера.

Android проверяет подпись при обновлении пакета `com.tvcleanzer.launcher`. Если уже установлен лаунчер с другой подписью, при ручной установке сначала удалите его. Удаление сбрасывает локальные настройки. Сборка GitHub Actions сверяет сертификат нового APK с сертификатом APK из репозитория.

Ряд «Избранное» расположен внизу первой страницы. При нижнем расположении источников кнопки HDMI находятся сразу под избранным. Заголовки «Избранное» и «Приложения» выделены полужирным шрифтом размером 20 sp. Название выбранного приложения появляется под его баннером (14, 17 или 20 sp).

## Сборка из исходников

Исходники версии зафиксированы [тегом `v1.3.232`](https://github.com/tsukifumineko/tvcleanzer/tree/v1.3.232). Разработка ведётся в `main`. Выполняйте команды из корня репозитория.

Для Windows-сборки нужны Flutter stable, Visual Studio 2022 с компонентом «Разработка классических приложений на C++», JDK 17+ и Android SDK. Параметр `-Bootstrap` устанавливает компоненты Android SDK, если их ещё нет.

```powershell
powershell -ExecutionPolicy Bypass -File .\build-windows.ps1 -Bootstrap
```

Скрипт собирает APK, встраивает его в Windows-приложение и сохраняет оба файла в `dist\`. С флагом `-SkipLauncher` он использует APK из `assets\launcher\`. Чтобы собрать только APK:

```powershell
powershell -ExecutionPolicy Bypass -File .\tools\build_launcher.ps1 -Bootstrap
```

[Windows build (fork)](https://github.com/tsukifumineko/tvcleanzer/actions/workflows/windows.yml) собирает оба файла при пуше в `main` или при ручном запуске. Для публикации запустите workflow из `main` с флагом `publish` или отправьте тег `v<версия>` на релизном коммите.
