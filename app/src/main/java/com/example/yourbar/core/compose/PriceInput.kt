package com.example.yourbar.core.compose

internal fun isPriceInput(value: String, decimal: Boolean): Boolean {
    if (value.any { it !in '0'..'9' && !(decimal && (it == '.' || it == ',')) }) return false
    if (!decimal) return value.isEmpty() || value.toIntOrNull() != null
    if (value.count { it == '.' || it == ',' } > 1) return false
    val number = value.replace(',', '.').toDoubleOrNull()
    return number == null || number.isFinite()
}
