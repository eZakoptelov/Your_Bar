package com.example.yourbar.budget.presentation.compose

import com.example.yourbar.budget.domain.calculator.models.StationPart

internal data class StationPartText(
    val title: String,
    val dimensions: String?,
    val material: String?,
    val quantity: String?,
    val weight: String?
)

/** Keeps all original StationPartsAdapter visibility rules. */
internal fun StationPart.presentationText(): StationPartText {
    val isPipe = title == "Профильная нержавеющая труба 25×25 мм"
    val isSimple = title == "Отверстие для смесителя" || title == "Задний борт" || title == "Регулируемая опора"
    return StationPartText(
        title = title,
        dimensions = when {
            isSimple -> null
            isPipe -> "Общая длина: $dimensions"
            else -> "Размеры: $dimensions"
        },
        material = if (steelType == "—") null else "Сталь: $steelType, толщина $thicknessMm мм",
        quantity = if (isPipe || title == "Каплесборник") null else "Количество: $quantity шт",
        weight = if (steelType != "—" && weightKg > 0.0) "Вес: ${"%.2f".format(weightKg)} кг" else null
    )
}
