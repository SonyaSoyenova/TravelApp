# Сборка APK из командной строки

Результат — отладочный APK, который можно установить на телефон или эмулятор с Android 7.0 (API 24) или новее.

## Подготовка

1. Распакуйте архив и откройте терминал в каталоге `TravelApp`, где лежат `gradlew`, `gradlew.bat` и папка `app`.
2. Установите **JDK 25** и задайте `JAVA_HOME` — путь к корню JDK. Добавьте каталог `bin` этой JDK в `PATH`. Команды `java -version` и `javac -version` должны показать версию 25.
3. Установите Android SDK Command-line Tools. Задайте `ANDROID_HOME` — путь к корню SDK. Добавьте в `PATH` каталоги `cmdline-tools/latest/bin` и `platform-tools` из этого SDK.
4. Примите лицензии и установите пакеты SDK. В Windows используйте `sdkmanager.bat` вместо `sdkmanager`.

```sh
sdkmanager --licenses
sdkmanager "platforms;android-37.0" "build-tools;36.0.0" "platform-tools"
```

Для первой сборки нужен доступ к репозиториям Gradle, Google и Maven. Gradle Wrapper входит в архив и загрузит нужную версию автоматически.

## Сборка

**Windows PowerShell**

```powershell
.\gradlew.bat :app:assembleDebug
```

**Windows cmd**

```bat
gradlew.bat :app:assembleDebug
```

**Linux / macOS**

```sh
chmod +x gradlew
./gradlew :app:assembleDebug
```

После сообщения **BUILD SUCCESSFUL** готовый APK находится в `app/build/outputs/apk/debug/app-debug.apk`. Gradle подписывает его отладочным ключом автоматически.

## Установка и проверка

Включите отладку по USB, подключите телефон и подтвердите запрос доступа на экране устройства. Также можно запустить Android-эмулятор. Выполните из корня проекта:

```sh
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Откройте TravelApp. Проверьте погоду на странице Пхукета и нажмите одну из четырёх меток маршрута. Подробные шаги приведены в [руководстве пользователя](USER_GUIDE.md).

Если Gradle сообщает `SDK location not found`, проверьте значение `ANDROID_HOME` в этом терминале. При ошибке `License ... not accepted` выполните `sdkmanager --licenses` для того же SDK и повторите сборку.
