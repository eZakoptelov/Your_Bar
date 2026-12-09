package com.example.yourbar.budget.domain.calculator.usecase

import com.example.yourbar.budget.domain.calculator.models.DripTraySpec
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType

/**
 * Проверяет размещение изделий на фактических габаритах столешницы.
 * Припуск AUTO_ADD_MM и припуски заготовок здесь не используются.
 * Отступ от края и между соседними изделиями — 50 мм.
 */
object CountertopPlacementValidator {

    private const val EDGE_MM = 50
    private const val GAP_MM = 50

    private data class Item(
        val title: String,
        val width: Int,
        val depth: Int,
        val allowRotation: Boolean = true
    )

    private data class Placed(
        val x: Int,
        val y: Int,
        val width: Int,
        val depth: Int
    )

    fun validate(
        stationWidthMm: Int,
        stationDepthMm: Int,
        solidSinkType: SolidSinkType,
        isCustomIceBath: Boolean,
        customIceBathWidthMm: Int,
        customIceBathDepthMm: Int,
        isWeldedSinkAdded: Boolean,
        weldedSinkWidthMm: Int,
        weldedSinkDepthMm: Int,
        dripTrays: List<DripTraySpec>
    ): String? {
        if (stationWidthMm <= EDGE_MM * 2 || stationDepthMm <= EDGE_MM * 2) {
            return "Габариты станции слишком малы для отступов 50 мм"
        }

        dripTrays.forEachIndexed { index, tray ->
            if (tray.widthMm <= 0 || tray.depthMm <= 0) {
                return "Укажите корректные размеры каплесборника №${index + 1}"
            }
            if (tray.rinserCount !in 0..3) {
                return "В каплесборнике №${index + 1} допускается от 0 до 3 ринзеров"
            }
            val maxRinsers = (tray.widthMm / 120) * (tray.depthMm / 120)
            if (tray.rinserCount > maxRinsers) {
                return "В каплесборник №${index + 1} размером " +
                    "${tray.widthMm}×${tray.depthMm} мм помещается не более $maxRinsers ринзеров Ø120 мм"
            }
        }

        if (isWeldedSinkAdded && (weldedSinkWidthMm <= 0 || weldedSinkDepthMm <= 0)) {
            return "Укажите корректные размеры сварной мойки"
        }

        val usableWidth = stationWidthMm - EDGE_MM * 2
        val usableDepth = stationDepthMm - EDGE_MM * 2

        val additionalItems = mutableListOf<Item>()
        if (isWeldedSinkAdded) {
            additionalItems += Item(
                title = "Сварная мойка",
                width = weldedSinkWidthMm,
                depth = weldedSinkDepthMm
            )
        }
        dripTrays.forEachIndexed { index, tray ->
            additionalItems += Item(
                title = "Каплесборник №${index + 1}",
                width = tray.widthMm,
                depth = tray.depthMm
            )
        }

        fun allFit(items: List<Item>): Boolean {
            val tooLarge = items.firstOrNull { item ->
                orientations(item.width, item.depth, item.allowRotation).none { (w, d) ->
                    w <= usableWidth && d <= usableDepth
                }
            }
            return tooLarge == null && canPack(items, stationWidthMm, stationDepthMm)
        }

        if (isCustomIceBath) {
            if (customIceBathWidthMm <= 0 || customIceBathDepthMm <= 0) {
                return "Укажите корректные размеры индивидуальной ванны для льда"
            }

            val items = mutableListOf<Item>()
            if (solidSinkType != SolidSinkType.NONE) {
                items += Item(
                    title = "Цельнотянутая мойка",
                    width = solidSinkType.widthMm,
                    depth = solidSinkType.depthMm
                )
            }
            items += Item(
                title = "Ванна для льда",
                width = customIceBathWidthMm,
                depth = customIceBathDepthMm
            )
            items += additionalItems

            if (!allFit(items)) {
                return "Все изделия не помещаются на столешнице " +
                    "${stationWidthMm}×${stationDepthMm} мм с отступами 50 мм между изделиями и от краёв. " +
                    "Уменьшите размеры или измените конфигурацию."
            }
            return null
        }

        // Без индивидуальных размеров стандартная ванна занимает всю полезную
        // область. Если есть цельнотянутая мойка, ванна занимает оставшуюся
        // ширину после мойки и двух краевых отступов с промежутком между изделиями.
        if (solidSinkType == SolidSinkType.NONE) {
            val items = listOf(
                Item(
                    title = "Стандартная ванна для льда",
                    width = usableWidth,
                    depth = usableDepth,
                    allowRotation = false
                )
            ) + additionalItems

            if (!allFit(items)) {
                return "Стандартная ванна для льда занимает всю полезную площадь. " +
                    "Чтобы разместить другие изделия, задайте индивидуальные размеры ванны."
            }
            return null
        }

        // Проверяем оба положения цельнотянутой мойки. Размер стандартной ванны
        // рассчитывается от её фактической ориентации на столешнице.
        val sinkOrientations = orientations(
            solidSinkType.widthMm,
            solidSinkType.depthMm,
            allowRotation = true
        )

        val canPlaceWithStandardBath = sinkOrientations.any { (sinkWidth, sinkDepth) ->
            val defaultBathWidth = stationWidthMm - sinkWidth - EDGE_MM * 3
            if (defaultBathWidth <= 0 || sinkDepth > usableDepth) {
                false
            } else {
                val items = listOf(
                    Item(
                        title = "Цельнотянутая мойка",
                        width = sinkWidth,
                        depth = sinkDepth,
                        allowRotation = false
                    ),
                    Item(
                        title = "Стандартная ванна для льда",
                        width = defaultBathWidth,
                        depth = usableDepth,
                        allowRotation = false
                    )
                ) + additionalItems
                allFit(items)
            }
        }

        if (!canPlaceWithStandardBath) {
            return "Стандартная ванна для льда занимает оставшуюся полезную площадь. " +
                "Для размещения дополнительных изделий задайте индивидуальные размеры ванны."
        }

        return null
    }

    private fun canPack(items: List<Item>, stationWidth: Int, stationDepth: Int): Boolean {
        val ordered = items.sortedByDescending { it.width.toLong() * it.depth.toLong() }
        val placed = mutableListOf<Placed>()

        fun search(index: Int): Boolean {
            if (index == ordered.size) return true
            val item = ordered[index]

            for ((w, d) in orientations(item.width, item.depth, item.allowRotation)) {
                if (w > stationWidth - EDGE_MM * 2 || d > stationDepth - EDGE_MM * 2) continue

                val xs = sortedSetOf(EDGE_MM, stationWidth - EDGE_MM - w)
                val ys = sortedSetOf(EDGE_MM, stationDepth - EDGE_MM - d)

                placed.forEach { other ->
                    xs += other.x + other.width + GAP_MM
                    xs += other.x - GAP_MM - w
                    xs += other.x
                    xs += other.x + other.width - w

                    ys += other.y + other.depth + GAP_MM
                    ys += other.y - GAP_MM - d
                    ys += other.y
                    ys += other.y + other.depth - d
                }

                val candidates = xs.flatMap { x -> ys.map { y -> x to y } }
                    .distinct()
                    .filter { (x, y) ->
                        x >= EDGE_MM && y >= EDGE_MM &&
                            x + w <= stationWidth - EDGE_MM &&
                            y + d <= stationDepth - EDGE_MM
                    }
                    .sortedWith(compareBy<Pair<Int, Int>> { it.second }.thenBy { it.first })

                for ((x, y) in candidates) {
                    val candidate = Placed(x, y, w, d)
                    if (placed.any { intersectsWithGap(candidate, it) }) continue
                    placed += candidate
                    if (search(index + 1)) return true
                    placed.removeAt(placed.lastIndex)
                }
            }
            return false
        }

        return search(0)
    }

    /** true means rectangles overlap or have less than the required 50 mm gap. */
    private fun intersectsWithGap(a: Placed, b: Placed): Boolean {
        val separatedHorizontally =
            a.x + a.width + GAP_MM <= b.x || b.x + b.width + GAP_MM <= a.x
        val separatedVertically =
            a.y + a.depth + GAP_MM <= b.y || b.y + b.depth + GAP_MM <= a.y
        return !(separatedHorizontally || separatedVertically)
    }

    private fun orientations(
        width: Int,
        depth: Int,
        allowRotation: Boolean
    ): List<Pair<Int, Int>> = if (!allowRotation || width == depth) {
        listOf(width to depth)
    } else {
        listOf(width to depth, depth to width)
    }
}
