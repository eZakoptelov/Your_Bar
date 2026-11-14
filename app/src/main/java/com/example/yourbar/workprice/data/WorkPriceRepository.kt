package com.example.yourbar.workprice.data

import kotlinx.coroutines.flow.Flow

class WorkPriceRepository(private val dao: WorkPriceDao) {

    fun observeWelding(): Flow<List<WorkPriceEntity>> =
        dao.observeByCategory("welding")

    fun observeLocksmith(): Flow<List<WorkPriceEntity>> =
        dao.observeByCategory("locksmith")

    suspend fun seedIfEmpty() {
        // Добавляем только отсутствующие строки, не очищая существующий прайс.
        val welding = listOf(
            "Сварка столешницы" to "шт",
            "Сварка кармана для бутылок" to "шт",
            "Сварка корпуса мойки" to "шт",
            "Сварка полки для блендера" to "шт",
            "Сварка цельнотянутой мойки" to "шт",
            "Сварка каркаса из 25 трубы" to "шт"
        )
        welding.forEach { (title, unit) -> ensurePrice("welding", title, unit) }

        val locksmith = listOf(
            "Изготовление столешницы" to "шт",
            "Изготовление сварной мойки" to "шт",
            "Изготовление полки для блендера" to "шт",
            "Отверстие под смеситель" to "шт",
            "Изготовление кармана для бутылок" to "шт",
            "Изготовление перфорированной вставки" to "шт",
            "Изготовление борта" to "шт",
            "Изготовление съёмных перегородок" to "шт",
            "Проклейка основания столешницы(фанера)" to "шт",
            "Зачистные работы" to "шт",
            "Перфорация изделия" to "шт",
            "Установка ринзера" to "шт"
        )
        locksmith.forEach { (title, unit) -> ensurePrice("locksmith", title, unit) }
    }

    private suspend fun ensurePrice(category: String, title: String, unit: String) {
        if (!dao.exists(category, title)) {
            dao.insert(category, title, unit, 0)
        }
    }


    suspend fun updatePrice(entity: WorkPriceEntity) {
        dao.update(entity)
    }
}
