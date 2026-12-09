package com.example.yourbar.budget.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType
import com.example.yourbar.budget.domain.calculator.models.SteelType
import com.example.yourbar.budget.domain.calculator.models.StationPart
import com.example.yourbar.budget.domain.calculator.usecase.GetStationDetailsUseCase
import com.example.yourbar.cart.domain.CartItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StationDetailsViewModel(
    private val getStationDetails: GetStationDetailsUseCase
) : ViewModel() {

    private val _parts = MutableStateFlow<List<StationPart>>(emptyList())
    val parts: StateFlow<List<StationPart>> = _parts.asStateFlow()

    fun load(item: CartItem, isAdmin: Boolean) {
        val steelType = when (item.steelType) {
            "AISI 304", "AISI_304" -> SteelType.AISI_304
            else -> SteelType.AISI_430
        }

        _parts.value = getStationDetails.execute(
            widthMm = item.widthMm,
            depthMm = item.depthMm,
            steelType = steelType,
            thicknessMm = item.thicknessMm,
            pocketCount = item.pocketsCount,
            pocketHeightMm = item.pocketHeightMm,
            isShelfAdded = item.isBlenderShelfAdded,
            blenderShelfWidthMm = item.blenderShelfWidthMm,
            faucetHoleCount = item.faucetHoleCount,
            backBoardCount = item.backBoardCount,
            adjustableLegCount = item.adjustableLegCount,
            solidSinkType = SolidSinkType.valueOf(item.solidSinkType ?: "NONE"),
            isAdmin = isAdmin,
            isCustomIceBath = item.isCustomIceBath,
            customIceBathWidthMm = item.customIceBathWidthMm,
            customIceBathDepthMm = item.customIceBathDepthMm,
            customIceBathHeightMm = item.customIceBathHeightMm,
            isWeldedSinkAdded = item.isWeldedSinkAdded,
            weldedSinkWidthMm = item.weldedSinkWidthMm,
            weldedSinkDepthMm = item.weldedSinkDepthMm,
            weldedSinkHeightMm = item.weldedSinkHeightMm,
            dripTrays = item.dripTrays,
            pipeMeters = item.pipeMeters
        )
    }
}
