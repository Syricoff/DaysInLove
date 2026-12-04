# Days in Love 💕

Android-приложение для отслеживания важных дат в отношениях с настраиваемым виджетом на главный экран.

![Android](https://img.shields.io/badge/Android-14+-green?logo=android)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-purple?logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203%20Expressive-blue)
![Version](https://img.shields.io/badge/version-2.0.1-e91e63)
![CI](https://github.com/syricoff/DaysInLove/actions/workflows/android-ci.yml/badge.svg)
![License](https://img.shields.io/badge/License-MIT-yellow)

## ✨ Что нового в 2.0.1

Полный редизайн приложения в стиле **Material 3 Expressive**: hero-открытка на главном экране, вертикальный таймлайн вех, календарь с режимами «День / Скоро», студия темы с живым предпросмотром и обновлённый экран настройки виджета. Подробности — в [CHANGELOG.md](CHANGELOG.md).

## 🎯 Особенности

- 📅 **Отслеживание дней** — считает дни с важной даты, крупное hero-число автоматически подбирает размер
- 🎨 **Красивый виджет** — настраиваемый виджет для главного экрана с тремя дизайнами и адаптивными размерами от 1×1 до 5×5
- 🌈 **Material You** — динамические цвета, светлая/тёмная/AMOLED-тема и статические палитры
- 🎯 **Персонализация** — иконки, заголовок и дизайн виджета
- 📆 **Календарь** — месячная сетка, повестка дня и список предстоящих событий
- 🎉 **Вехи** — недели, месяцы и годы с прогрессом и ближайшей вехой
- ✍️ **Свои события** — добавление, редактирование и удаление с подтверждением
- ⚡ **Современный стек** — Jetpack Compose, Glance, Material 3 Expressive

## 📱 Скриншоты

| Главная | Календарь |
|:---:|:---:|
| <img src="docs/screenshots/home.png" width="280" alt="Главный экран"> | <img src="docs/screenshots/calendar.png" width="280" alt="Календарь"> |
| **Настройки** | **Настройка виджета** |
| <img src="docs/screenshots/settings.png" width="280" alt="Студия темы"> | <img src="docs/screenshots/widget-config.png" width="280" alt="Настройка виджета"> |

## 📋 Требования

- Android 14 (API 34) или выше
- Android Studio Ladybug или новее
- JDK 21

## 🛠 Сборка проекта

### Debug версия

```bash
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

### Release версия

1. Создайте keystore для подписи:

```bash
keytool -genkey -v -keystore daysinlove-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias daysinlove-key
```

2. Создайте `keystore.properties` в корне проекта:

```properties
storePassword=ваш_пароль
keyPassword=ваш_пароль
keyAlias=daysinlove-key
storeFile=../daysinlove-release.jks
```

> ⚠️ **Важно**: Не добавляйте `keystore.properties` и `.jks` файлы в git!

3. Соберите подписанный APK и AAB:

```bash
./gradlew assembleRelease bundleRelease
```

Артефакты:

- APK: `app/build/outputs/apk/release/app-release.apk`
- AAB: `app/build/outputs/bundle/release/app-release.aab`

4. Проверьте подпись и версию:

```bash
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
aapt2 dump badging app/build/outputs/apk/release/app-release.apk | head -1
```

Пошаговый чек-лист релиза — в [docs/RELEASE.md](docs/RELEASE.md).

## 📲 Установка

```bash
./gradlew installDebug
```

или

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

## 🏗 Архитектура

```
app/src/main/java/com/syricoff/daysinlove/
├── data/          # DataStore, репозитории, AppContainer (DI)
├── domain/        # Модели данных
├── settings/      # Конфигурация виджета
├── ui/
│   ├── components/    # UI-компоненты (calendar, settings, toolbar, containers)
│   ├── navigation/    # Контракты навигации
│   ├── screens/       # Экраны приложения
│   ├── theme/         # Темы, типографика, формы
│   └── viewmodel/     # ViewModels
├── util/          # Утилиты
├── widget/        # Glance виджет
├── MainActivity.kt
└── DaysInLoveApp.kt
```

## 🧪 Тесты и проверки

```bash
# JVM unit-тесты (Kotest + JUnit5)
./gradlew :app:testDebugUnitTest

# Android lint (0 errors обязателен)
./gradlew :app:lintDebug

# Компиляция Compose instrumentation-тестов
./gradlew :app:compileDebugAndroidTestKotlin

# Запуск instrumentation-тестов на подключённом устройстве
./gradlew :app:connectedDebugAndroidTest
```

CI (`.github/workflows/android-ci.yml`) запускает lint, unit-тесты, компиляцию
instrumentation-тестов и сборку debug APK на каждый push и pull request.

## 🧰 Технологии

| Технология | Описание |
|------------|----------|
| **Kotlin** | Основной язык разработки |
| **Jetpack Compose** | Декларативный UI |
| **Material 3 Expressive** | Современный дизайн с Material You и выразительной типографикой |
| **Glance** | App Widgets с Compose-подобным API |
| **DataStore** | Хранение настроек |
| **Navigation Compose** | Навигация между экранами |
| **Coroutines + Flow** | Асинхронное программирование |
| **WorkManager** | Фоновое обновление виджетов |
| **Inter** | Шрифт интерфейса (Medium / SemiBold) |

## 📄 Лицензия

Распространяется под лицензией MIT. См. [LICENSE](LICENSE) для подробностей.

## 👤 Автор

**Syricoff**

---

<p align="center">Made with ❤️ using Jetpack Compose</p>
