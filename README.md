# MyPrivateBrowser

Минимальный браузер на GeckoView: приватная сессия, защита от трекеров, адресная строка, кнопка «назад».

## Сборка
1. Откройте папку в Android Studio (Ladybug или новее), дождитесь Gradle Sync.
2. Запустите на устройстве arm64 (для эмулятора x86_64 добавьте "x86_64" в `abiFilters` в `app/build.gradle.kts`).
3. Если версия GeckoView не находится, возьмите свежую здесь:
   https://maven.mozilla.org/maven2/org/mozilla/geckoview/geckoview-omni/
