# Days in Love 💕

Android-приложение для отслеживания важных дат в отношениях с настраиваемым виджетом на главный экран.

![Android](https://img.shields.io/badge/Android-14+-green?logo=android)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-purple?logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

## ✨ Особенности

- 📅 **Отслеживание дней** — считает дни с важной даты
- 🎨 **Красивый виджет** — настраиваемый виджет для главного экрана
- 🌈 **Material You** — поддержка динамических цветов и цветовых схем
- 🎯 **Персонализация** — различные иконки и темы для виджетов
- 📆 **Календарь** — просмотр предстоящих годовщин и вех
- 🎉 **Вехи** — отслеживание важных дат (недели, месяцы, годы)
- ⚡ **Современный стек** — Jetpack Compose, Glance, Material 3

## 📱 Скриншоты

<!-- Добавьте скриншоты приложения -->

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

3. Соберите release:

```bash
./gradlew assembleRelease
```

APK: `app/build/outputs/apk/release/app-release.apk`


## 📲 Установка

```bash
./gradlew installDebug
```

или

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 🏗 Архитектура

```
app/src/main/java/com/syricoff/daysinlove/
├── data/          # DataStore, репозитории
├── domain/        # Модели данных
├── settings/      # Конфигурация виджета
├── ui/
│   ├── components/    # UI-компоненты
│   ├── screens/       # Экраны приложения
│   ├── theme/         # Темы и стили
│   └── viewmodel/     # ViewModels
├── util/          # Утилиты
├── widget/        # Glance виджет
├── MainActivity.kt
└── DaysInLoveApp.kt
```

## 🧰 Технологии

| Технология | Описание |
|------------|----------|
| **Kotlin** | Основной язык разработки |
| **Jetpack Compose** | Декларативный UI |
| **Glance** | App Widgets с Compose-подобным API |
| **Material 3** | Современный дизайн с Material You |
| **DataStore** | Хранение настроек |
| **Navigation Compose** | Навигация между экранами |
| **Coroutines + Flow** | Асинхронное программирование |
| **WorkManager** | Фоновое обновление виджетов |

## 📄 Лицензия

Распространяется под лицензией MIT. См. [LICENSE](LICENSE) для подробностей.

## 👤 Автор

**Syricoff**

---

<p align="center">Made with ❤️ using Jetpack Compose</p>
