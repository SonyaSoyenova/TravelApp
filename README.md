# TravelApp · Практическая работа 4

Android-приложение для планирования поездки на Пхукет. На экране маршрута можно выбрать одну из четырёх остановок на карте OpenStreetMap и прочитать её описание. На странице города приложение запрашивает текущую погоду в Open-Meteo и показывает результат на русском языке.

- [Готовый отладочный APK](apk/TravelApp-debug.apk)
- [Руководство пользователя](docs/USER_GUIDE.md)
- [Сборка и установка APK из командной строки](docs/BUILD.md)

## Как устроен проект

| Экран | Данные | Реализация |
| --- | --- | --- |
| Карта маршрута | Картографическая подложка OpenStreetMap, четыре заданные в приложении остановки и их описания | [ActivityRouteMap.kt](app/src/main/java/com/example/travelapp/ActivityRouteMap.kt) |
| Пхукет | Температура, ощущаемая температура, влажность, ветер, состояние погоды и местное время данных | [PhuketWeather.kt](app/src/main/java/com/example/travelapp/PhuketWeather.kt), [ActivityCityPhuket.kt](app/src/main/java/com/example/travelapp/ActivityCityPhuket.kt) |
| Профиль и избранное | Локальные аккаунты, сохранённые места и маршруты | [Модуль данных Room](app/src/main/java/com/example/travelapp/data) |

Исходная версия взята из приложенного архива TravelApp-main.zip и совпадает с [Vlada-art/TravelApp](https://github.com/Vlada-art/TravelApp), коммит `02193ec`. Для практической работы используйте исходники из этого архива.

Картография © OpenStreetMap contributors. [Условия использования данных](https://www.openstreetmap.org/copyright). Погодные данные предоставляет [Open-Meteo](https://open-meteo.com/), [описание Weather Forecast API](https://open-meteo.com/en/docs).
