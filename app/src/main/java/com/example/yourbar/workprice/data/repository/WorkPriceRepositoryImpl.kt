
package com.example.yourbar.workprice.data.repository

import com.example.yourbar.workprice.data.WorkPriceEntity
import com.example.yourbar.workprice.data.WorkPriceDao
import com.example.yourbar.workprice.domain.WorkPriceItem
import com.example.yourbar.workprice.domain.repository.WorkPriceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class WorkPriceRepositoryImpl(
    private val dao: WorkPriceDao
) : WorkPriceRepository {

    private val seedMutex = Mutex()

    override fun observeWelding(): Flow<List<WorkPriceItem>> =
        dao.observeByCategory("welding").map { items -> items.map { it.toDomain() } }

    override fun observeLocksmith(): Flow<List<WorkPriceItem>> =
        dao.observeByCategory("locksmith").map { items -> items.map { it.toDomain() } }

    override suspend fun seedIfEmpty() = seedMutex.withLock {

        // Переименование старой позиции с сохранением цены
        renamePrice(
            category = "locksmith",
            oldTitle = "Перфорация изделия",
            newTitle = "Изготовление каплесборника",
            unit = "шт"
        )

        // Сварочные работы
        val welding = listOf(
            "Сварка столешницы" to "шт",
            "Сварка кармана для бутылок" to "шт",
            "Сварка корпуса мойки" to "шт",
            "Сварка полки для блендера" to "шт",
            "Сварка цельнотянутой мойки" to "шт",
            "Сварка каркаса из 25 трубы" to "шт",
            "Сварка каплесборника" to "шт"
        )

        welding.forEach { (title, unit) ->
            ensurePrice("welding", title, unit)
        }

        // Слесарные работы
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
            "Изготовление каплесборника" to "шт",
            "Установка ринзера" to "шт"
        )

        locksmith.forEach { (title, unit) ->
            ensurePrice("locksmith", title, unit)
        }
    }

    /**
     * Переименовывает старую позицию,
     * сохраняя ранее установленную стоимость.
     */
    private suspend fun renamePrice(
        category: String,
        oldTitle: String,
        newTitle: String,
        unit: String
    ) {
        val oldEntity = dao.findByCategoryAndTitle(
            category,
            oldTitle
        ) ?: return

        val newEntity = dao.findByCategoryAndTitle(
            category,
            newTitle
        )

        if (newEntity == null) {

            // Переименовываем существующую запись
            dao.update(
                oldEntity.copy(
                    title = newTitle,
                    unit = unit
                )
            )

        } else {

            // Если новая запись уже есть,
            // сохраняем её цену, а если она нулевая —
            // переносим старую цену.
            val priceToKeep = if (newEntity.price > 0) {
                newEntity.price
            } else {
                oldEntity.price
            }

            dao.update(
                newEntity.copy(
                    price = priceToKeep,
                    unit = unit
                )
            )

            dao.deleteById(oldEntity.id)
        }
    }

    private suspend fun ensurePrice(
        category: String,
        title: String,
        unit: String
    ) {
        if (!dao.exists(category, title)) {
            dao.insert(
                category = category,
                title = title,
                unit = unit,
                price = 0
            )
        }
    }

    override suspend fun updatePrice(item: WorkPriceItem) {
        dao.update(item.toEntity())
    }

    private fun WorkPriceEntity.toDomain() = WorkPriceItem(
        id = id,
        category = category,
        title = title,
        unit = unit,
        price = price
    )

    private fun WorkPriceItem.toEntity() = WorkPriceEntity(
        id = id,
        category = category,
        title = title,
        unit = unit,
        price = price
    )
}
