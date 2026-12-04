# Процесс релиза

Короткий чек-лист для выпуска новой версии Days in Love.

## 1. Подготовка версии

1. Обновите версию в `app/build.gradle.kts`:

   ```kotlin
   versionCode = 3          // всегда +1 к предыдущему
   versionName = "2.0.1"    // Semantic Versioning
   ```

2. Перенесите изменения из `[Unreleased]` в `CHANGELOG.md` в новый раздел
   `## [X.Y.Z] - ДД.ММ.ГГГГ`.
3. Обновите блок «Что нового» и скриншоты в `README.md`.
4. Проверьте, что `keystore.properties` и `*.jks` не попадают в git.

## 2. Проверки

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:compileDebugAndroidTestKotlin
./gradlew :app:connectedDebugAndroidTest   # при подключённом устройстве
```

Требования: 0 ошибок lint, все unit- и instrumentation-тесты зелёные.

## 3. Сборка

```bash
./gradlew clean :app:assembleRelease :app:bundleRelease
```

Артефакты:

- `app/build/outputs/apk/release/app-release.apk`
- `app/build/outputs/bundle/release/app-release.aab`

## 4. Проверка артефактов

```bash
SDK="$HOME/Library/Android/sdk"          # или путь из local.properties
BT="$SDK/build-tools/36.1.0"

"$BT/aapt2" dump badging app/build/outputs/apk/release/app-release.apk | head -1
"$BT/apksigner" verify --print-certs app/build/outputs/apk/release/app-release.apk

shasum -a 256 app/build/outputs/apk/release/app-release.apk \
             app/build/outputs/bundle/release/app-release.aab
```

Убедитесь, что `versionName` и `versionCode` совпадают с ожидаемыми, а APK
подписан release-ключом.

## 5. Проверка на устройстве

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

Пройдите основные сценарии: Главная, Календарь (месяц/день/скоро),
добавление и удаление события, Настройки (тема/палитра), настройка виджета.

## 6. Публикация

1. Скопируйте APK/AAB и контрольные суммы в локальную папку `release/`
   (она в `.gitignore` и не попадает в репозиторий).
2. Создайте тег и запушьте его:

   ```bash
   git tag -a v2.0.1 -m "Days in Love 2.0.1"
   git push origin v2.0.1
   ```

3. Создайте GitHub Release для тега `v2.0.1`, вставьте текст из
   `docs/release-notes/v2.0.1.md` и прикрепите APK/AAB.
4. Для Google Play загрузите `app-release.aab`.

## Важно

- `versionCode` должен строго возрастать.
- Никогда не коммитьте keystore и пароли.
- Тег релиза ставится только после успешной проверки на устройстве.
