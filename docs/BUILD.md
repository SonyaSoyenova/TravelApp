# TravelApp. Сборка APK из командной строки

Для демонстрации соберите вариант **debug**. Gradle подпишет APK отладочным ключом. Результат сборки появится в `app/build/outputs/apk/debug/app-debug.apk`. Файл `apk/TravelApp-debug.apk` уже лежит в репозитории и при сборке не обновляется.

## 1. Получить проект

Скачайте и распакуйте [архив проекта](https://github.com/SonyaSoyenova/TravelApp/archive/refs/heads/main.zip), затем откройте терминал в каталоге `TravelApp-main`. Если установлен Git, можно получить те же файлы командами ниже.

```sh
git clone https://github.com/SonyaSoyenova/TravelApp.git
cd TravelApp
```

Все дальнейшие команды выполняйте в каталоге, где находятся `gradlew`, `gradlew.bat`, `settings.gradle.kts` и папка `app`. Android Studio для сборки не нужна.

## 2. Подготовить окружение

1. Установите **JDK 25**. Укажите её корневую папку в `JAVA_HOME` и добавьте подкаталог `bin` в начало `PATH`. Версия 25 задана для [процесса Gradle](../gradle/gradle-daemon-jvm.properties). Значение `VERSION_11` в [модуле app](../app/build.gradle.kts) определяет совместимость Java-кода.
2. Установите [Android SDK Command-line Tools](https://developer.android.com/studio#command-tools). Укажите корневой каталог SDK в `ANDROID_HOME`. В нём должны находиться `cmdline-tools/latest/bin` и `cmdline-tools/latest/lib`. Добавьте в `PATH` каталоги `cmdline-tools/latest/bin` и `platform-tools` из SDK.
3. Откройте новый терминал в корне проекта. Выполните `java -version` и `javac -version`. Обе команды должны показать версию 25.
4. Прочитайте лицензии SDK и подтвердите принятие в терминале. Установите платформу API 37, инструменты сборки и ADB. В Windows используйте `sdkmanager.bat` вместо `sdkmanager`.

```sh
sdkmanager --licenses
sdkmanager "platforms;android-37.0" "build-tools;36.0.0" "platform-tools"
```

При первом запуске [Gradle Wrapper](../gradle/wrapper/gradle-wrapper.properties) загрузит Gradle 9.6.0. Потребуется доступ к сети для скачивания Gradle, плагинов и библиотек из Google Maven, Maven Central и Gradle Plugin Portal. Ключи карты и погоды для этой версии не нужны.

## 3. Собрать APK

Выберите один блок команд для своей оболочки. Первая команда Gradle выводит версию, вторая очищает предыдущие результаты сборки и создаёт APK.

**Windows PowerShell**

```powershell
.\gradlew.bat --version
.\gradlew.bat clean :app:assembleDebug
```

**Windows cmd**

```bat
gradlew.bat --version
gradlew.bat clean :app:assembleDebug
```

**Linux и macOS**

```sh
chmod +x gradlew
./gradlew --version
./gradlew clean :app:assembleDebug
```

Дождитесь сообщения **BUILD SUCCESSFUL** и проверьте наличие файла `app/build/outputs/apk/debug/app-debug.apk`. Для дополнительной проверки запустите `./gradlew :app:testDebugUnitTest` (в PowerShell — `.\gradlew.bat :app:testDebugUnitTest`). В проекте есть [тесты разметки маршрута](../app/src/test/java/com/example/travelapp/RouteLayoutTest.kt) для двух размеров экрана.

## 4. Установить и проверить

Запустите эмулятор или подключите телефон с Android 7.0 (API 24) либо новее. Для телефона включите отладку по USB и подтвердите подключение к компьютеру. Команда `adb devices` должна показать одно устройство со статусом `device`.

```sh
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

После сообщения `Success` откройте TravelApp. Зарегистрируйте тестовый аккаунт, откройте Пхукет и обновите погоду. Откройте маршрут недели, нажмите на метку, сохраните маршрут и найдите его во вкладке «Маршруты». См. [руководство пользователя](USER_GUIDE.md).

| Проблема | Что проверить |
| --- | --- |
| `SDK location not found` | Проверьте путь к корню SDK в `ANDROID_HOME` и откройте терминал заново. |
| Не найдена платформа API 37 | Обновите Command-line Tools и проверьте имя пакета через `sdkmanager --list`. Установите платформу 37.0. |
| `License ... not accepted` | Выполните `sdkmanager --licenses` для того же SDK и повторите сборку. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Другая сборка с тем же идентификатором могла быть подписана другим ключом. Используйте чистый эмулятор, чтобы сохранить данные установленной версии. |

## 5. Подготовить выпуск

В текущем [файле сборки](../app/build.gradle.kts) нет конфигурации подписи release. Для выпуска настройте ключ разработчика вне репозитория и подключите его к варианту release. Затем выполните `./gradlew :app:assembleRelease` для APK или `./gradlew :app:bundleRelease` для Android App Bundle. В PowerShell используйте `.\gradlew.bat` вместо `./gradlew`. Результаты находятся в `app/build/outputs/apk/release/` и `app/build/outputs/bundle/release/` соответственно. До загрузки в магазин проверьте подпись и пройдите [этапы подготовки к публикации](PUBLISHING_PLAN.md).

Справка Android Developers — [sdkmanager](https://developer.android.com/tools/sdkmanager), [сборка из командной строки](https://developer.android.com/build/building-cmdline), [подпись приложения](https://developer.android.com/studio/publish/app-signing).
