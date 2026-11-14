package com.example.yourbar.cart.data.mapper

import com.example.yourbar.cart.data.entity.CartEntity
import com.example.yourbar.cart.domain.CartItem
import org.json.JSONArray

fun CartEntity.toDomain(): CartItem = CartItem(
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
    isDripTrayAdded = isDripTrayAdded,
    dripTrayWidthMm = dripTrayWidthMm,
    dripTrayDepthMm = dripTrayDepthMm,
    rinserCount = rinserCount,
    photoPaths = photoPathsJson.toPhotoPaths()
)

fun CartItem.toEntity(): CartEntity = CartEntity(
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
    isDripTrayAdded = isDripTrayAdded,
    dripTrayWidthMm = dripTrayWidthMm,
    dripTrayDepthMm = dripTrayDepthMm,
    rinserCount = rinserCount,
    photoPathsJson = photoPaths.toPhotoPathsJson()
)



private fun String.toPhotoPaths(): List<String> = runCatching {
    val jsonArray = JSONArray(this)
    List(jsonArray.length()) { index -> jsonArray.optString(index) }
        .filter { it.isNotBlank() && it != "null" }
}.getOrDefault(emptyList())

private fun List<String>.toPhotoPathsJson(): String {
    val jsonArray = JSONArray()
    this.forEach { path -> jsonArray.put(path) }
    return jsonArray.toString()
}
