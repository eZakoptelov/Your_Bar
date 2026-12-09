
package com.example.yourbar.budget.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.yourbar.budget.domain.calculator.models.CalculationInputParams
import com.example.yourbar.budget.domain.calculator.models.CalculationResult
import com.example.yourbar.budget.domain.calculator.models.SteelType
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType
import com.example.yourbar.budget.domain.calculator.models.DripTraySpec
import com.example.yourbar.budget.domain.calculator.usecase.CountertopPlacementValidator
import com.example.yourbar.budget.domain.calculator.usecase.CalculateParamsUseCase
import com.example.yourbar.budget.domain.calculator.usecase.CalculatePipeMetersUseCase
import com.example.yourbar.budget.domain.calculator.usecase.PipeInput
import com.example.yourbar.budget.presentation.calculator.model.StationConfig
import com.example.yourbar.budget.domain.calculator.repository.StationPricingSettingsRepository
import com.example.yourbar.cart.domain.usecase.AddToCartUseCase
import com.example.yourbar.cart.domain.usecase.UpdateCartItemUseCase
import com.example.yourbar.cart.domain.CartItem

class BudgetCalculatorViewModel(
    private val calculateParamsUseCase: CalculateParamsUseCase,
    private val calculatePipeMetersUseCase: CalculatePipeMetersUseCase,
    private val addToCartUseCase: AddToCartUseCase,
    private val updateCartItemUseCase: UpdateCartItemUseCase,
    private val stationPricingSettingsRepository: StationPricingSettingsRepository
) : ViewModel() {

    // Конфигурация барной станции
    val config = StationConfig()

    // Основные параметры станции
    var stationWidthMm = 0
    var stationDepthMm = 0
    var stationHeightMm = 0

    // Материалы
    var stationSteelType: SteelType? = null
    var stationThicknessMm: Double? = null

    // Состояние параметров
    var isStationParametersApplied = false

    // Значения спиннеров
    var faucetHoleCount = 0
    var backBoardCount = 0

    // Состояние расчёта
    private val _uiState = MutableLiveData<BudgetUiState>(
        BudgetUiState.Idle
    )

    val uiState: LiveData<BudgetUiState> = _uiState

    fun clearResult() {
        _uiState.value = BudgetUiState.Idle
    }



    fun validateCountertopPlacement(
        stationWidth: Int = stationWidthMm,
        stationDepth: Int = stationDepthMm,
        solidSinkType: SolidSinkType = config.solidSinkType,
        isCustomIceBath: Boolean = config.isCustomIceBath,
        customIceBathWidthMm: Int = config.customIceBathWidthMm,
        customIceBathDepthMm: Int = config.customIceBathDepthMm,
        isWeldedSinkAdded: Boolean = config.isWeldedSinkAdded,
        weldedSinkWidthMm: Int = config.weldedSinkWidthMm,
        weldedSinkDepthMm: Int = config.weldedSinkDepthMm,
        dripTrays: List<DripTraySpec> = config.dripTrays.toList()
    ): String? {
        return CountertopPlacementValidator.validate(
            stationWidthMm = stationWidth,
            stationDepthMm = stationDepth,
            solidSinkType = solidSinkType,
            isCustomIceBath = isCustomIceBath,
            customIceBathWidthMm = customIceBathWidthMm,
            customIceBathDepthMm = customIceBathDepthMm,
            isWeldedSinkAdded = isWeldedSinkAdded,
            weldedSinkWidthMm = weldedSinkWidthMm,
            weldedSinkDepthMm = weldedSinkDepthMm,
            dripTrays = dripTrays
        )
    }

    suspend fun addStation(
        name: String,
        widthMm: Int,
        depthMm: Int,
        heightMm: Int,
        steelType: SteelType,
        thicknessMm: Double,
        stationConfig: StationConfig,
        calculationResult: CalculationResult,
        pipeMeters: Double
    ) {
        val prices = stationPricingSettingsRepository.getSettings()
        addToCartUseCase.execute(
            name = name,
            widthMm = widthMm,
            depthMm = depthMm,
            heightMm = heightMm,
            steelType = steelType.name,
            thicknessMm = thicknessMm,
            pocketsCount = stationConfig.pocketCount,
            calculationResult = calculationResult,
            pipeMeters = pipeMeters,
            isBlenderShelfAdded = stationConfig.isShelfAdded,
            blenderShelfWidthMm = stationConfig.blenderShelfWidthMm,
            faucetHolePricePerUnit = 0.0,
            backBoardPricePerUnit = 0.0,
            adjustableLegPricePerUnit = prices.adjustableLegPricePerUnit,
            solidSinkType = stationConfig.solidSinkType,
            sink400x400Price = prices.sink400x400Price,
            sink400x500Price = prices.sink400x500Price,
            sink500x500Price = prices.sink500x500Price,
            sink500x400Price = prices.sink500x400Price,
            isCustomIceBath = stationConfig.isCustomIceBath,
            customIceBathWidthMm = stationConfig.customIceBathWidthMm,
            customIceBathDepthMm = stationConfig.customIceBathDepthMm,
            customIceBathHeightMm = stationConfig.customIceBathHeightMm,
            isWeldedSinkAdded = stationConfig.isWeldedSinkAdded,
            weldedSinkWidthMm = stationConfig.weldedSinkWidthMm,
            weldedSinkDepthMm = stationConfig.weldedSinkDepthMm,
            weldedSinkHeightMm = stationConfig.weldedSinkHeightMm,
            dripTrays = stationConfig.dripTrays.toList()
        )
    }

    suspend fun updateStation(item: CartItem) {
        updateCartItemUseCase(item)
    }

    // Выполнение расчётов
    fun calculate(
        params: CalculationInputParams,
        heightMm: Int
    ) {
        try {
            // Расчёт массы станции
            val calculationResult =
                calculateParamsUseCase.execute(params)

            // Расчёт погонных метров трубы
            val pipeMeters = calculatePipeMetersUseCase.execute(
                PipeInput(
                    widthMm = params.widthMm,
                    depthMm = params.depthMm,
                    heightMm = heightMm
                )
            )

            _uiState.value = BudgetUiState.Result(
                calculationResult = calculationResult,
                pipeMeters = pipeMeters
            )

        } catch (e: IllegalArgumentException) {
            _uiState.value = BudgetUiState.Error(
                e.message ?: "Ошибка расчёта"
            )

        } catch (e: Exception) {
            _uiState.value = BudgetUiState.Error(
                "Произошла непредвиденная ошибка"
            )
        }
    }
}

sealed class BudgetUiState {

    object Idle : BudgetUiState()

    data class Result(
        val calculationResult: CalculationResult,
        val pipeMeters: Double
    ) : BudgetUiState()

    data class Error(
        val message: String
    ) : BudgetUiState()
}
