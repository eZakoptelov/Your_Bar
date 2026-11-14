
package com.example.yourbar.budget.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.yourbar.budget.domain.calculator.models.CalculationInputParams
import com.example.yourbar.budget.domain.calculator.models.CalculationResult
import com.example.yourbar.budget.domain.calculator.models.SteelType
import com.example.yourbar.budget.domain.calculator.usecase.CalculateParamsUseCase
import com.example.yourbar.budget.domain.calculator.usecase.CalculatePipeMetersUseCase
import com.example.yourbar.budget.domain.calculator.usecase.PipeInput
import com.example.yourbar.budget.presentation.calculator.model.StationConfig

class BudgetCalculatorViewModel(
    private val calculateParamsUseCase: CalculateParamsUseCase,
    private val calculatePipeMetersUseCase: CalculatePipeMetersUseCase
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
