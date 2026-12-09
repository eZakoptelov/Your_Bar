# YourBar — Clean Architecture + MVVM

## Слои

Каждая функциональная область организована по одному правилу:

- `domain/` — бизнес-модели, интерфейсы репозиториев и Use Cases. Не зависит от Android, Room или UI.
- `data/` — Room DAO/Entity, SharedPreferences, реализации репозиториев и преобразование данных.
- `presentation/` — Fragments, adapters, ViewModels и UI state. Presentation обращается к domain через Use Cases и domain-интерфейсы.
- `di/` — composition root: Koin связывает интерфейсы domain с реализациями data и создаёт ViewModels.

## Основные области

- `budget/` — расчёт барной станции, конфигурация, детали и сохранение станции.
- `cart/` — корзина, расчёт стоимости корзины, фото станций.
- `price/` — цены материалов и оборудования.
- `workprice/` — сварочные и слесарные расценки.
- `profile/` — профиль пользователя.
- `core/data/local/` — Room database.
- `activity/` — Android entry points.

## Направление зависимостей

`presentation -> domain <- data`

`di` — единственное место, где соединяются слои. Presentation не импортирует DAO, Entity, Room или реализации data-репозиториев. Domain не импортирует Android, data или presentation.

## Что было вынесено в MVVM

- Корзина: загрузка элементов, обновление суммы, надбавка/скидка, удаление и очистка выполняются через `CartViewModel`.
- Прайс материалов: экран использует `PriceViewModel`; сохранение делегировано Use Case.
- Прайс работ: `WorkPriceViewModel` использует domain Use Cases и модели вместо Room Entity.
- Профиль и вход: чтение/сохранение профиля вынесено за интерфейс репозитория и ViewModels.
- Детали станции и фотографии: Fragments передают пользовательские действия ViewModels; операции обновления и хранения фото скрыты за domain-интерфейсом.
- `CartItem` и `DripTraySpec` оставлены чистыми domain-моделями без `Parcelable`; для передачи через `Bundle` используются отдельные parcel DTO в `presentation/navigation`.
- Калькулятор: вычисления выполняются через существующие domain Use Cases; сохранение/обновление станции также делегировано ViewModel.

## Расчёты

Для ванны для льда и сварной мойки используется общий `SinkWeightCalculator`:
формула веса единая, а входные размеры остаются готовыми размерами изделия,
которые ввёл пользователь. Технологические припуски учитываются в раскладке
заготовок. Кнопки обеих опций показывают исходные пользовательские размеры;
администратор видит раскладку деталей с припусками, обычный пользователь —
введённые габариты без припусков.

Не изменялись исходники:

- `CalculateBudgetUseCase`
- `CalculateParamsUseCase`
- `CalculatePipeMetersUseCase`
- `CountertopPlacementValidator`
- `StationPartsBuilder`
- `CartPriceCalculator`
- `AddToCartUseCase`

Их SHA-256 совпадает с файлами из исходного архива. Формулы, коэффициенты и условия этих алгоритмов оставлены как были. Изменялись только границы слоёв, внедрение зависимостей и вызовы из UI.


## Оформление

- Семантические цвета вынесены в `res/values/colors.xml` и `res/values-night/colors.xml`.
- `Theme.YourBar` использует Material 3 DayNight и корректные цвета текста, поверхностей, полей, разделителей и системных панелей.
- `core/theme/ThemeManager` хранит выбор пользователя (`SYSTEM`, `LIGHT`, `DARK`) и применяет его при запуске приложения.
- Переключатель темы находится в разделе «Профиль».
- Цвета элементов интерфейса привязаны к семантическим ресурсам, поэтому надписи и поля ввода остаются контрастными в обеих темах.

## Открытие проекта

1. Распаковать архив.
2. Открыть папку `YourBar_CleanArchitecture` в Android Studio.
3. Указать Android SDK через `local.properties` или настройки Android Studio.
4. Выполнить Gradle Sync и запустить конфигурацию `app`.

В исходных загруженных файлах присутствовал `gradle-wrapper.properties`, но не было `gradlew`, `gradlew.bat` и `gradle-wrapper.jar`. Они не были выдуманы или подменены. Если Android Studio попросит Gradle Wrapper, сгенерируйте его командой `gradle wrapper` при установленном Gradle 8.13.
