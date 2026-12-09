package com.example.yourbar.cart.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val widthMm: Int,
    val depthMm: Int,
    val heightMm: Int,
    val steelType: String,
    val thicknessMm: Double,
    val pocketsCount: Int,
    val totalWeightKg: Double,
    val weightAisi304Kg: Double,
    val weightAisi430Kg: Double,
    val pipeMeters: Double,
    val isBlenderShelfAdded: Boolean,
    val blenderShelfWidthMm: Int,
    val insulationAreaSqM: Double,
    val faucetHoleCount: Int,
    val faucetHolePricePerUnit: Double,
    val backBoardCount: Int,
    val backBoardPricePerUnit: Double,
    val adjustableLegCount: Int,
    val adjustableLegPricePerUnit: Double,
    val pocketHeightMm: Int,
    val solidSinkType: String?,
    val solidSinkPrice: Double,
    val isCustomIceBath: Boolean = false,
    //Ванна для льда с кастомными размерами
    val customIceBathWidthMm: Int = 0,
    val customIceBathDepthMm: Int = 0,
    val customIceBathHeightMm: Int = 0,
    //Ванна для льда
    val iceBathWidthMm: Int = 0,
    val iceBathDepthMm: Int = 0,
    val iceBathHeightMm: Int = 0,

// Сварная мойка
    val isWeldedSinkAdded: Boolean = false,
    val weldedSinkWidthMm: Int = 0,
    val weldedSinkDepthMm: Int = 0,
    val weldedSinkHeightMm: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val isDripTrayAdded: Boolean = false,
    @ColumnInfo(defaultValue = "0")
    val dripTrayWidthMm: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val dripTrayDepthMm: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val rinserCount: Int = 0,
    @ColumnInfo(defaultValue = "'[]'")
    val dripTraysJson: String = "[]",
    @ColumnInfo(defaultValue = "'[]'")
    val photoPathsJson: String = "[]"
)
