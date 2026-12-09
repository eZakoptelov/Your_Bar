
package com.example.yourbar.cart.presentation.fragment

import com.example.yourbar.cart.domain.CartItem

/**
 * Определяет комплект изображений для печати барной станции.
 *
 * Не выполняет расчётов и не изменяет CartItem.
 */
object StationImageSelector {

    /**
     * Возвращает ключи изображений в порядке наложения:
     * сначала базовая станция, затем выбранные детали.
     */
    fun selectImages(item: CartItem): List<String> {
        return buildList {
            // Базовая станция присутствует всегда.
            add("station_base")

            // Карманы для бутылок.
            if (item.pocketsCount > 0) {
                add("detail_pockets")
            }

            // Полка для блендера.
            if (item.isBlenderShelfAdded) {
                add("detail_blender_shelf")
            }

            // Борт.
            if (item.backBoardCount > 0) {
                add("detail_back_board")
            }

            // Цельнотянутая мойка.
            if (!item.solidSinkType.isNullOrBlank() &&
                item.solidSinkType != "NONE"
            ) {
                add("detail_solid_sink")
            }

            // Ванна для льда.
            val hasIceBath = if (item.isCustomIceBath) {
                item.customIceBathWidthMm > 0 &&
                        item.customIceBathDepthMm > 0
            } else {
                item.iceBathWidthMm > 0 &&
                        item.iceBathDepthMm > 0
            }

            // Регулируемые ножки.
            if (item.adjustableLegCount > 0) {
                add("detail_adjustable_legs")
            }

            // Теплоизоляция.
            if (item.insulationAreaSqM > 0.0) {
                add("detail_insulation")
            }


            if (hasIceBath) {
                add("detail_ice_bath")
            }

            // Каркас из трубы.
            if (item.pipeMeters > 0.0) {
                add("detail_pipe_frame")
            }

            // Отверстия для смесителя.
            if (item.faucetHoleCount > 0) {
                add("detail_faucet_holes")
            }

            // Сварная мойка.
            if (item.isWeldedSinkAdded) {
                add("detail_welded_sink")
            }
        }
    }
}
