# Оптимизация YourBar

Основа: YourBar_CleanArchitecture(2).zip. Версии библиотек, applicationId, SDK и схема Room не изменены.

Ресурсы: 11,154,371 → 4,806,966 байт (56.9% меньше).

## Изображения и удалённые файлы

| Файл | Действие | Было, байт | Стало, байт |
|---|---|---:|---:|
| img_budget.png | unused image removed | 328743 | 0 |
| ic_station.jpg | unused image removed | 179482 | 0 |
| bg_login17.jpg | unused image removed | 210823 | 0 |
| bg_login10.png | WebP quality 90 | 1940280 | 344040 |
| bg_login12.jpg | WebP quality 90 | 1414645 | 515884 |
| bg_login13.png | WebP quality 90 | 1244089 | 191164 |
| bg_login6.jpg | WebP quality 90 | 181500 | 159394 |
| bg_login9.png | WebP quality 90 | 1144285 | 143410 |
| budget_station.png | lossless WebP | 960731 | 630382 |
| finist.png | lossless WebP | 461045 | 304298 |
| img_premium.png | lossless WebP | 1009564 | 440192 |
| budget/presentation/views/NeonButton.kt | unused Kotlin removed | 12390 | 0 |
| budget/presentation/views/NeonMetalButton.kt | unused Kotlin removed | 9319 | 0 |
| budget/presentation/navigation/DripTrayParcel.kt | unused Kotlin removed | 615 | 0 |
| values/attrs.xml | unused styleables removed | 982 | 0 |

Фотографии приветствия: WebP quality 90, SSIM ≥ 0.97 на разрешении кодирования. bg_login12 уменьшен до 2048×2048. Изображения станций и логотип: проверено полное совпадение декодированных RGBA-пикселей. Имена Android-ресурсов сохранены у используемых изображений.

Удалены Google Maps, Retrofit, converter-gson, ConstraintLayout, Preference KTX и annotationProcessor Glide (нет GlideModule/GlideApp). Glide, Gson, AppCompat и Material Components оставлены: используются напрямую или в теме. Room, Koin, Compose и Navigation Compose сохранены.

Для release включены isMinifyEnabled и isShrinkResources, добавлены узкие keep-правила для Gson-моделей и Room. Debug не минифицируется. Ресурсы station_base/detail_* для динамической печати отсутствовали в загруженном проекте; код печати не изменён. При добавлении таких ресурсов проверить сохранение их в release.

Проверки: 8/8 тестов расчётного ядра на Kotlin/JVM (автономный раннер); контрольные суммы восьми файлов ядра совпали с CALCULATION_CORE_SHA256.txt; XML и соответствие алиасов Gradle проверены. Android SDK и Gradle отсутствуют в среде, APK не собран, фактическое уменьшение APK и работа R8 не проверены.

Открыть в отдельной папке Android Studio, выполнить Gradle Sync, собрать debug и проверить функциональность. Для малого APK собрать подписанный release через Build > Generate Signed Bundle / APK. Проверить корзину, сохранение цен, восстановление навигации, фото и PDF в release. Gradle Wrapper jar и скрипты отсутствовали в оригинале; использовать установленный Gradle 8.13 или восстановить wrapper через Android Studio/Gradle.
