package com.example.yourbar.cart.presentation.navigation

import android.os.Parcelable
import com.example.yourbar.cart.domain.CartItem
import com.google.gson.Gson
import kotlinx.parcelize.Parcelize

@Parcelize
data class CartItemParcel(
    val json: String
) : Parcelable

private val cartItemGson = Gson()

fun CartItem.toParcel(): CartItemParcel =
    CartItemParcel(cartItemGson.toJson(this))

fun CartItemParcel.toDomain(): CartItem =
    cartItemGson.fromJson(json, CartItem::class.java)
