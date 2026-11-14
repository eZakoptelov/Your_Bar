package com.example.yourbar.budget.domain.calculator.usecase

import com.example.yourbar.budget.domain.calculator.models.CalculationInputParams
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType
import com.example.yourbar.budget.domain.calculator.models.StationPart
import com.example.yourbar.budget.domain.calculator.models.StationPartsBuilder
import com.example.yourbar.budget.domain.calculator.models.SteelType

class GetStationDetailsUseCase(
    private val calculateBudgetUseCase: CalculateBudgetUseCase
) {
    fun execute(
        widthMm: Int,
        depthMm: Int,
        steelType: SteelType,
        thicknessMm: Double,
        pocketCount: Int = 0,
        pocketHeightMm: Int = 260,
        isShelfAdded: Boolean = false,
        blenderShelfWidthMm: Int = 0,
        faucetHoleCount: Int = 0,
        backBoardCount: Int = 0,
        adjustableLegCount: Int = 0,
        solidSinkType: SolidSinkType = SolidSinkType.NONE,
        isAdmin: Boolean = true,
        isCustomIceBath: Boolean = false,
        customIceBathWidthMm: Int = 0,
        customIceBathDepthMm: Int = 0,
        customIceBathHeightMm: Int = 0,
        isWeldedSinkAdded: Boolean = false,
        weldedSinkWidthMm: Int = 0,
        weldedSinkDepthMm: Int = 0,
        weldedSinkHeightMm: Int = 0,
        isDripTrayAdded: Boolean = false,
        dripTrayWidthMm: Int = 0,
        dripTrayDepthMm: Int = 0,
        rinserCount: Int = 0,
        pipeMeters: Double = 0.0
    ): List<StationPart> {
        val params = CalculationInputParams(
            widthMm = widthMm,
            depthMm = depthMm,
            steelType = steelType,
            thicknessMm = thicknessMm,
            pocketCount = pocketCount,
            pocketHeightMm = pocketHeightMm,
            isShelfAdded = isShelfAdded,
            blenderShelfWidthMm = blenderShelfWidthMm,
            faucetHoleCount = faucetHoleCount,
            backBoardCount = backBoardCount,
            adjustableLegCount = adjustableLegCount,
            solidSinkType = solidSinkType,
            isAdmin = isAdmin,
            isCustomIceBath = isCustomIceBath,
            customIceBathWidthMm = customIceBathWidthMm,
            customIceBathDepthMm = customIceBathDepthMm,
            customIceBathHeightMm = customIceBathHeightMm,
            isWeldedSinkAdded = isWeldedSinkAdded,
            weldedSinkWidthMm = weldedSinkWidthMm,
            weldedSinkDepthMm = weldedSinkDepthMm,
            weldedSinkHeightMm = weldedSinkHeightMm,
            isDripTrayAdded = isDripTrayAdded,
            dripTrayWidthMm = dripTrayWidthMm,
            dripTrayDepthMm = dripTrayDepthMm,
            rinserCount = rinserCount
        )
        val result = calculateBudgetUseCase.execute(params)

        return StationPartsBuilder.build(
            params = params,
            result = result,
            isAdmin = isAdmin,
            pipeMeters = pipeMeters
        )
    }
}
