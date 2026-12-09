package com.example.yourbar.workprice.domain

data class WorkPriceItem(
    val id: Long = 0,
    val category: String,
    val title: String,
    val unit: String,
    val price: Int
)
