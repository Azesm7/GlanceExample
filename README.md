# GlanceExample — лабораторная работа №7 «Виджеты Glance»

Учебное приложение с виджетом для главного экрана Android, который показывает цену акций GOOGL, обновляется по таймеру и по нажатию и меняет макет при изменении размера.

## Задание

- Создать проект **GlanceExample** (минимальный API 27).
- Подключить `glance-appwidget` и `glance-material3`.
- Реализовать `PriceDataRepo` — хранилище смоделированных данных о цене акций.
- Создать виджет `StockAppWidget` и приёмник `StockAppWidgetReceiver`.
- Добавить метаданные `stock_app_widget_info.xml` и зарегистрировать приёмник в `AndroidManifest.xml`.
- Настроить автоматическое обновление цены каждые 20 секунд, реакцию на нажатие и адаптивный макет для размеров small и medium.

## Что реализовано

### `glance/PriceDataRepo.kt`
- `object`-синглтон с `ticker = "GOOGL"`, `change`, `currentPrice: StateFlow<Float>`.
- `update()` запоминает предыдущую цену, генерирует новую случайную цену `Random.nextInt(20, 35) + Random.nextFloat()` и считает процент изменения.
- При первой установке цены (`previousPrice == 0f`) изменение равно 0 — защита от деления на ноль.

### `glance/StockAppWidget.kt`
- Наследуется от `GlanceAppWidget`.
- `sizeMode = SizeMode.Responsive(setOf(smallMode, mediumMode))`, где `smallMode = DpSize(100.dp, 80.dp)`, `mediumMode = DpSize(120.dp, 120.dp)`.
- `provideGlance` запускает корутину `startUpdateJob`: каждые 20 секунд вызывает `PriceDataRepo.update()` и `StockAppWidget().updateAll(context)`.
- `GlanceContent` собирает цену через `collectAsState()` и по `LocalSize.current` выбирает `Small` или `Medium`.
- `StockDisplay` выводит тикер, цену с двумя знаками после запятой и процент изменения. Цвет: `GlanceTheme.colors.primary` при росте, `GlanceTheme.colors.error` при падении или нуле.
- `Small` — компактный столбец с `clickable { refreshPrice() }`.
- `Medium` — скруглённые углы `cornerRadius(15.dp)`, выравнивание по центру, стрелка `up_arrow` / `down_arrow` в зависимости от знака изменения.
- Нажатие на виджет вызывает `refreshPrice()` → `PriceDataRepo.update()`.

### `glance/StockAppWidgetReceiver.kt`
- Наследуется от `GlanceAppWidgetReceiver`, возвращает `StockAppWidget()`.
- В `onEnabled` запускает первое обновление цены в `Dispatchers.IO`.

### Ресурсы и манифест
- `res/xml/stock_app_widget_info.xml` — `appwidget-provider`: `initialLayout="@layout/glance_default_loading_layout"`, `previewImage`, `minWidth/minHeight`, `targetCellWidth=2`, `targetCellHeight=1`, `resizeMode="horizontal|vertical"`.
- `res/drawable/up_arrow.xml`, `down_arrow.xml` — векторные треугольные стрелки.
- `res/drawable-nodpi/glance_example_preview.png` — изображение предпросмотра виджета (создано локально, т. к. исходные изображения из платного архива недоступны).
- В `AndroidManifest.xml` добавлен `<receiver android:name=".glance.StockAppWidgetReceiver" android:exported="true">` с intent-filter `APPWIDGET_UPDATE` и meta-data `android.appwidget.provider`.

### `MainActivity.kt`
- Экран с текущей ценой, изменением, кнопкой «Обновить цену» и инструкцией по добавлению виджета на главный экран.

## Как проверить

```bash
./gradlew assembleDebug
```

Установить APK на эмулятор/устройство, запустить приложение, свернуть, зажать свободное место на главном экране → «Виджеты» → GlanceExample → перетащить на экран. Убедиться, что цена обновляется каждые 20 секунд, по нажатию меняется сразу, а при растягивании до среднего размера появляется стрелка.

## Технологии

Kotlin 2.2.10, Jetpack Compose (BOM 2026.02.01), Glance 1.1.1 (`glance-appwidget`, `glance-material3`), Kotlin Coroutines / StateFlow, Gradle 9.6.0, AGP 9.4.1, `compileSdk = 37`, `minSdk = 27`.

## История коммитов

- `Start project` — стартовый шаблон Empty Activity.
- `Добавлены зависимости Glance AppWidget и Glance Material3`.
- `Создан PriceDataRepo с состоянием текущей цены акций`.
- `Создан приёмник виджета StockAppWidgetReceiver`.
- `Создан виджет StockAppWidget с адаптивными размерами и обновлением`.
- `Добавлены метаданные виджета, стрелки, изображение предпросмотра и приёмник в манифесте`.
- `Создан экран приложения с информацией о виджете`.
- `Обновлён README`.
