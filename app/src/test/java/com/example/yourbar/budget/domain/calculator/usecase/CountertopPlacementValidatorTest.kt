package com.example.yourbar.budget.domain.calculator.usecase

import com.example.yourbar.budget.domain.calculator.models.DripTraySpec
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CountertopPlacementValidatorTest {

    @Test
    fun customBath500x400AndTray350x400FitStation1000x500() {
        val error = CountertopPlacementValidator.validate(
            stationWidthMm = 1000,
            stationDepthMm = 500,
            solidSinkType = SolidSinkType.NONE,
            isCustomIceBath = true,
            customIceBathWidthMm = 500,
            customIceBathDepthMm = 400,
            isWeldedSinkAdded = false,
            weldedSinkWidthMm = 0,
            weldedSinkDepthMm = 0,
            dripTrays = listOf(DripTraySpec(widthMm = 350, depthMm = 400))
        )

        assertNull(error)
    }

    @Test
    fun trayCanRotateNinetyDegreesToFit() {
        val error = CountertopPlacementValidator.validate(
            stationWidthMm = 1000,
            stationDepthMm = 500,
            solidSinkType = SolidSinkType.NONE,
            isCustomIceBath = true,
            customIceBathWidthMm = 500,
            customIceBathDepthMm = 400,
            isWeldedSinkAdded = false,
            weldedSinkWidthMm = 0,
            weldedSinkDepthMm = 0,
            dripTrays = listOf(DripTraySpec(widthMm = 400, depthMm = 350))
        )

        assertNull(error)
    }

    @Test
    fun defaultBathOccupiesAllUsableAreaWhenThereIsNoSolidSink() {
        val error = CountertopPlacementValidator.validate(
            stationWidthMm = 1000,
            stationDepthMm = 500,
            solidSinkType = SolidSinkType.NONE,
            isCustomIceBath = false,
            customIceBathWidthMm = 0,
            customIceBathDepthMm = 0,
            isWeldedSinkAdded = false,
            weldedSinkWidthMm = 0,
            weldedSinkDepthMm = 0,
            dripTrays = listOf(DripTraySpec(widthMm = 200, depthMm = 200))
        )

        assertNotNull(error)
    }

    @Test
    fun fiftyMillimeterGapIsRequired() {
        val error = CountertopPlacementValidator.validate(
            stationWidthMm = 1000,
            stationDepthMm = 500,
            solidSinkType = SolidSinkType.NONE,
            isCustomIceBath = true,
            customIceBathWidthMm = 500,
            customIceBathDepthMm = 400,
            isWeldedSinkAdded = false,
            weldedSinkWidthMm = 0,
            weldedSinkDepthMm = 0,
            dripTrays = listOf(DripTraySpec(widthMm = 351, depthMm = 400))
        )

        assertNotNull(error)
    }
    @Test
    fun severalTraysWithDifferentSizesCanBePlaced() {
        val error = CountertopPlacementValidator.validate(
            stationWidthMm = 1500,
            stationDepthMm = 800,
            solidSinkType = SolidSinkType.NONE,
            isCustomIceBath = true,
            customIceBathWidthMm = 500,
            customIceBathDepthMm = 400,
            isWeldedSinkAdded = false,
            weldedSinkWidthMm = 0,
            weldedSinkDepthMm = 0,
            dripTrays = listOf(
                DripTraySpec(widthMm = 400, depthMm = 350),
                DripTraySpec(widthMm = 400, depthMm = 350)
            )
        )

        assertNull(error)
    }

}
