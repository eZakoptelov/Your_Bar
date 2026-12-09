package com.example.yourbar.cart.data.mapper

import com.example.yourbar.budget.domain.calculator.models.DripTraySpec
import com.example.yourbar.cart.data.entity.CartEntity
import com.example.yourbar.cart.domain.CartItem
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

fun CartEntity.toDomain(): CartItem {
    val traysFromJson = dripTraysJson.toDripTrays()
    val effectiveTrays = if (traysFromJson.isNotEmpty()) {
        traysFromJson
    } else if (isDripTrayAdded && dripTrayWidthMm > 0 && dripTrayDepthMm > 0) {
        listOf(
            DripTraySpec(
                widthMm = dripTrayWidthMm,
                depthMm = dripTrayDepthMm,
                rinserCount = rinserCount.coerceIn(0, 3)
            )
        )
    } else {
        emptyList()
    }

    return CartItem(
        id = id,
        name = name,
        widthMm = widthMm,
        depthMm = depthMm,
        heightMm = heightMm,
        steelType = steelType,
        thicknessMm = thicknessMm,
        pocketsCount = pocketsCount,
        totalWeightKg = totalWeightKg,
        weightAisi304Kg = weightAisi304Kg,
        weightAisi430Kg = weightAisi430Kg,
        pipeMeters = pipeMeters,
        isBlenderShelfAdded = isBlenderShelfAdded,
        blenderShelfWidthMm = blenderShelfWidthMm,
        insulationAreaSqM = insulationAreaSqM,
        faucetHoleCount = faucetHoleCount,
        faucetHolePricePerUnit = faucetHolePricePerUnit,
        backBoardCount = backBoardCount,
        backBoardPricePerUnit = backBoardPricePerUnit,
        adjustableLegCount = adjustableLegCount,
        adjustableLegPricePerUnit = adjustableLegPricePerUnit,
        pocketHeightMm = pocketHeightMm,
        solidSinkType = solidSinkType,
        solidSinkPrice = solidSinkPrice,
        isCustomIceBath = isCustomIceBath,
        customIceBathWidthMm = customIceBathWidthMm,
        customIceBathDepthMm = customIceBathDepthMm,
        customIceBathHeightMm = customIceBathHeightMm,
        iceBathWidthMm = iceBathWidthMm,
        iceBathDepthMm = iceBathDepthMm,
        iceBathHeightMm = iceBathHeightMm,
        isWeldedSinkAdded = isWeldedSinkAdded,
        weldedSinkWidthMm = weldedSinkWidthMm,
        weldedSinkDepthMm = weldedSinkDepthMm,
        weldedSinkHeightMm = weldedSinkHeightMm,
        isDripTrayAdded = effectiveTrays.isNotEmpty(),
        dripTrayWidthMm = effectiveTrays.firstOrNull()?.widthMm ?: dripTrayWidthMm,
        dripTrayDepthMm = effectiveTrays.firstOrNull()?.depthMm ?: dripTrayDepthMm,
        rinserCount = effectiveTrays.firstOrNull()?.rinserCount ?: rinserCount,
        dripTrays = effectiveTrays,
        photoPaths = photoPathsJson.toPhotoPaths()
    )
}

fun CartItem.toEntity(): CartEntity {
    val effectiveTrays = if (dripTrays.isNotEmpty()) {
        dripTrays
    } else if (isDripTrayAdded && dripTrayWidthMm > 0 && dripTrayDepthMm > 0) {
        listOf(
            DripTraySpec(
                widthMm = dripTrayWidthMm,
                depthMm = dripTrayDepthMm,
                rinserCount = rinserCount.coerceIn(0, 3)
            )
        )
    } else {
        emptyList()
    }
    val firstTray = effectiveTrays.firstOrNull()

    return CartEntity(
        id = id,
        name = name,
        widthMm = widthMm,
        depthMm = depthMm,
        heightMm = heightMm,
        steelType = steelType,
        thicknessMm = thicknessMm,
        pocketsCount = pocketsCount,
        totalWeightKg = totalWeightKg,
        weightAisi304Kg = weightAisi304Kg,
        weightAisi430Kg = weightAisi430Kg,
        pipeMeters = pipeMeters,
        isBlenderShelfAdded = isBlenderShelfAdded,
        blenderShelfWidthMm = blenderShelfWidthMm,
        insulationAreaSqM = insulationAreaSqM,
        faucetHoleCount = faucetHoleCount,
        faucetHolePricePerUnit = faucetHolePricePerUnit,
        backBoardCount = backBoardCount,
        backBoardPricePerUnit = backBoardPricePerUnit,
        adjustableLegCount = adjustableLegCount,
        adjustableLegPricePerUnit = adjustableLegPricePerUnit,
        pocketHeightMm = pocketHeightMm,
        solidSinkType = solidSinkType,
        solidSinkPrice = solidSinkPrice,
        isCustomIceBath = isCustomIceBath,
        customIceBathWidthMm = customIceBathWidthMm,
        customIceBathDepthMm = customIceBathDepthMm,
        customIceBathHeightMm = customIceBathHeightMm,
        iceBathWidthMm = iceBathWidthMm,
        iceBathDepthMm = iceBathDepthMm,
        iceBathHeightMm = iceBathHeightMm,
        isWeldedSinkAdded = isWeldedSinkAdded,
        weldedSinkWidthMm = weldedSinkWidthMm,
        weldedSinkDepthMm = weldedSinkDepthMm,
        weldedSinkHeightMm = weldedSinkHeightMm,
        isDripTrayAdded = firstTray != null,
        dripTrayWidthMm = firstTray?.widthMm ?: 0,
        dripTrayDepthMm = firstTray?.depthMm ?: 0,
        rinserCount = firstTray?.rinserCount ?: 0,
        dripTraysJson = effectiveTrays.toDripTraysJson(),
        photoPathsJson = photoPaths.toPhotoPathsJson()
    )
}

private fun String.toDripTrays(): List<DripTraySpec> = runCatching {
    val array = JSONArray(this)
    buildList {
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val width = item.optInt("widthMm")
            val depth = item.optInt("depthMm")
            if (width <= 0 || depth <= 0) continue
            val savedId = item.optString("id")
            add(
                DripTraySpec(
                    id = savedId.takeIf { it.isNotBlank() && it != "null" }
                        ?: UUID.randomUUID().toString(),
                    widthMm = width,
                    depthMm = depth,
                    rinserCount = item.optInt("rinserCount").coerceIn(0, 3)
                )
            )
        }
    }
}.getOrDefault(emptyList())

private fun List<DripTraySpec>.toDripTraysJson(): String {
    val array = JSONArray()
    forEach { tray ->
        array.put(
            JSONObject()
                .put("id", tray.id)
                .put("widthMm", tray.widthMm)
                .put("depthMm", tray.depthMm)
                .put("rinserCount", tray.rinserCount)
        )
    }
    return array.toString()
}

private fun String.toPhotoPaths(): List<String> = runCatching {
    val array = JSONArray(this)
    List(array.length()) { index -> array.optString(index) }
        .filter { it.isNotBlank() && it != "null" }
}.getOrDefault(emptyList())

private fun List<String>.toPhotoPathsJson(): String {
    val array = JSONArray()
    forEach { path -> array.put(path) }
    return array.toString()
}
