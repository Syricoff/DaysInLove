# Days in Love 💕

Android-приложение для отслеживания важных дат в отношениях с виджетом на главный экран.

## Особенности

- 📅 Отслеживание дней с важной даты
- 🎨 Красивый виджет для главного экрана
- 🌙 Поддержка темной темы
- 🎯 Различные иконки для персонализации
- ⚡ Построено на Jetpack Compose и Glance

## Требования

- Android 14 (API 34) или выше
- Android Studio Ladybug или новее
- JDK 21

## Сборка проекта

### Debug версия

```bash
./gradlew assembleDebug
```

APK будет находиться в `app/build/outputs/apk/debug/`

### Release версия

1. Создайте keystore для подписи приложения:

```bash
keytool -genkey -v -keystore my-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias my-key-alias
```

2. Создайте файл `keystore.properties` в корне проекта (НЕ добавляйте в git!):

```properties
storePassword=ваш_пароль_хранилища
keyPassword=ваш_пароль_ключа
keyAlias=my-key-alias
storeFile=путь/к/my-release-key.jks
```

3. Соберите release версию:

```bash
./gradlew assembleRelease
```

APK будет находиться в `app/build/outputs/apk/release/`

### Android App Bundle (для Google Play)

```bash
./gradlew bundleRelease
```

AAB файл будет находиться в `app/build/outputs/bundle/release/`

## Установка

```bash
./gradlew installDebug
```

или

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Технологии

- Kotlin
- Jetpack Compose
- Glance (App Widgets)
- Material 3
- DataStore
- Coroutines

## Лицензия

[Укажите вашу лицензию]

## Автор

[Ваше имя]
