package com.example.yourbar.budget.domain.calculator.models

import java.util.UUID

data class DripTraySpec(
    val id: String = UUID.randomUUID().toString(),
    val widthMm: Int,
    val depthMm: Int,
    val rinserCount: Int = 0
)
