package com.example.yourbar.cart.domain

import com.example.yourbar.budget.domain.calculator.models.DripTraySpec
import java.util.UUID

data class CartItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val widthMm: Int,
    val depthMm: Int,
    val heightMm: Int,
    val steelType: String,
    val thicknessMm: Double,
    val pocketsCount: Int,
    val totalWeightKg: Double,
    val weightAisi304Kg: Double = 0.0,
    val weightAisi430Kg: Double = 0.0,
    val pipeMeters: Double,
    val isBlenderShelfAdded: Boolean = false,
    val blenderShelfWidthMm: Int = 0,
    val insulationAreaSqM: Double = 0.0,
    val faucetHoleCount: Int = 0,
    val faucetHolePricePerUnit: Double = 0.0,
    val backBoardCount: Int = 0,
    val backBoardPricePerUnit: Double = 0.0,
    val adjustableLegCount: Int = 4,
    val adjustableLegPricePerUnit: Double = 0.0,
    val pocketHeightMm: Int = 260,
    val solidSinkType: String? = "NONE",
    val solidSinkPrice: Double = 0.0,

    // Пользовательская ванна для льда
    val isCustomIceBath: Boolean = false,
    val customIceBathWidthMm: Int = 0,
    val customIceBathDepthMm: Int = 0,
    val customIceBathHeightMm: Int = 0,

    // Рассчитанные размеры ванны для льда
    val iceBathWidthMm: Int = 0,
    val iceBathDepthMm: Int = 0,
    val iceBathHeightMm: Int = 0,

// Сварная мойка
    val isWeldedSinkAdded: Boolean = false,
    val weldedSinkWidthMm: Int = 0,
    val weldedSinkDepthMm: Int = 0,
    val weldedSinkHeightMm: Int = 0,

    // Каплесборник и ринзеры
    val isDripTrayAdded: Boolean = false,
    val dripTrayWidthMm: Int = 0,
    val dripTrayDepthMm: Int = 0,
    val rinserCount: Int = 0,

    // Новый список каплесборников; старые поля выше оставлены для миграции.
    val dripTrays: List<DripTraySpec> = emptyList(),

    // Постоянно сохранённые фотографии этой барной станции.
    val photoPaths: List<String> = emptyList()

) {

    val displayName: String
        get() = if (name.isNotBlank()) {
            name
        } else {
            "Станция ${widthMm}×${depthMm}×${heightMm} мм"
        }

    val faucetHoleTotalPrice: Double
        get() = faucetHoleCount * faucetHolePricePerUnit

    val backBoardTotalPrice: Double
        get() = backBoardCount * backBoardPricePerUnit

    val adjustableLegTotalPrice: Double
        get() = adjustableLegCount * adjustableLegPricePerUnit
}