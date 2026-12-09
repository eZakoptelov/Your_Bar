
package com.example.yourbar.cart.domain.calculator

import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.budget.domain.calculator.models.DripTraySpec
import com.example.yourbar.cart.domain.model.CartPricing

class CartPriceCalculator {

    fun calculateItemPrice(
        item: CartItem,
        pricing: CartPricing
    ): Double {
        val solidSinkPrice = when (item.solidSinkType) {
            "SINK_400x400" -> pricing.sink400x400
            "SINK_400x500" -> pricing.sink400x500
            "SINK_500x500" -> pricing.sink500x500
            "SINK_500x400" -> pricing.sink500x400
            else -> 0.0
        }

        val plywoodAreaSqM =
            item.widthMm * item.depthMm / 1_000_000.0
        val dripTrays = item.effectiveDripTrays()

        val materialPrice =
            item.weightAisi304Kg * pricing.aisi304 +
                    item.weightAisi430Kg * pricing.aisi430 +
                    item.pipeMeters * pricing.pipe25 +
                    item.insulationAreaSqM * pricing.insulation +
                    plywoodAreaSqM * pricing.plywood +
                    item.adjustableLegCount * pricing.adjustableLeg +
                    solidSinkPrice +
                    dripTrays.sumOf { it.rinserCount } * pricing.rinserPerPiece

        return materialPrice +
                calculateWeldingCost(item, pricing.weldingPrices) +
                calculateLocksmithCost(item, pricing.locksmithPrices)
    }


    fun calculateTotal(
        items: List<CartItem>,
        pricing: CartPricing,
        markupPercent: Double,
        discountPercent: Double = 0.0
    ): Double {
        val basePrice = items.sumOf { item ->
            calculateItemPrice(item, pricing)
        }

        val priceWithMarkup = basePrice * (1.0 + markupPercent / 100.0)

        return priceWithMarkup * (1.0 - discountPercent / 100.0)
    }



    private fun calculateWeldingCost(
        item: CartItem,
        prices: Map<String, Double>
    ): Double {
        val weldCountertop = prices["Сварка столешницы"] ?: 0.0
        val weldFrame = prices["Сварка каркаса из 25 трубы"] ?: 0.0
        val weldSinkBody = prices["Сварка корпуса мойки"] ?: 0.0
        val weldPocket = prices["Сварка кармана для бутылок"] ?: 0.0
        val weldSolidSink = prices["Сварка цельнотянутой мойки"] ?: 0.0
        val weldBlenderShelf = prices["Сварка полки для блендера"] ?: 0.0
        val weldDripTray = prices["Сварка каплесборника"] ?: 0.0
        val dripTrayCount = item.effectiveDripTrays().size

        return weldCountertop +
                weldFrame +
                weldSinkBody +
                (if (item.pocketsCount > 0) {
                    weldPocket * item.pocketsCount
                } else {
                    0.0
                }) +
                (if (item.solidSinkType != "NONE" &&
                    item.solidSinkType != null
                ) {
                    weldSolidSink
                } else {
                    0.0
                }) +
                (if (item.isBlenderShelfAdded) weldBlenderShelf else 0.0) +
                dripTrayCount * weldDripTray
    }


    private fun calculateLocksmithCost(
        item: CartItem,
        prices: Map<String, Double>
    ): Double {
        val lockCountertop = prices["Изготовление столешницы"] ?: 0.0
        val lockWeldedSink = prices["Изготовление сварной мойки"] ?: 0.0
        val lockPerforatedInsert = prices["Изготовление перфорированной вставки"] ?: 0.0
        val lockRemovablePartitions = prices["Изготовление съёмных перегородок"] ?: 0.0
        val lockGlueBase = prices["Проклейка основания столешницы(фанера)"] ?: 0.0
        val lockFaucetHole = prices["Отверстие под смеситель"] ?: 0.0
        val lockBackBoard = prices["Изготовление борта"] ?: 0.0
        val lockBlenderShelf = prices["Изготовление полки для блендера"] ?: 0.0
        val lockPocket = prices["Изготовление кармана для бутылок"] ?: 0.0
        val lockCleaning = prices["Зачистные работы"] ?: 0.0
        val lockDripTrayPerforation = prices["Изготовление каплесборника"] ?: 0.0
        val lockRinserInstallation = prices["Установка ринзера"] ?: 0.0
        val dripTrays = item.effectiveDripTrays()

        return lockCountertop +
                lockWeldedSink +
                lockPerforatedInsert +
                lockRemovablePartitions +
                lockGlueBase +
                lockCleaning +
                (if (item.faucetHoleCount > 0) {
                    lockFaucetHole * item.faucetHoleCount
                } else {
                    0.0
                }) +
                (if (item.backBoardCount > 0) {
                    lockBackBoard * item.backBoardCount
                } else {
                    0.0
                }) +
                (if (item.isBlenderShelfAdded) lockBlenderShelf else 0.0) +
                (if (item.pocketsCount > 0) {
                    lockPocket * item.pocketsCount
                } else {
                    0.0
                }) +
                dripTrays.size * lockDripTrayPerforation +
                dripTrays.sumOf { it.rinserCount } * lockRinserInstallation
    }

    private fun CartItem.effectiveDripTrays(): List<DripTraySpec> {
        if (dripTrays.isNotEmpty()) return dripTrays
        return if (isDripTrayAdded && dripTrayWidthMm > 0 && dripTrayDepthMm > 0) {
            listOf(
                DripTraySpec(
                    widthMm = dripTrayWidthMm,
                    depthMm = dripTrayDepthMm,
                    rinserCount = rinserCount.coerceIn(0, 3)
                )
            )
        } else {
            emptyList()
        }
    }
}
