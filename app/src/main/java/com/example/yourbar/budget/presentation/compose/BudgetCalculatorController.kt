package com.example.yourbar.budget.presentation.compose

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import androidx.navigation.NavBackStackEntry
import kotlinx.coroutines.CoroutineScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.yourbar.budget.presentation.calculator.dialog.BudgetModalHost
import com.example.yourbar.budget.presentation.calculator.dialog.DialogLabel
import com.example.yourbar.budget.presentation.calculator.dialog.DripTrayFields
import com.example.yourbar.budget.presentation.calculator.dialog.BudgetDialogActions
import com.example.yourbar.budget.presentation.calculator.dialog.revealOnKeyboard
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import com.example.yourbar.R
import com.example.yourbar.budget.domain.calculator.models.CalculationResult
import com.example.yourbar.budget.domain.calculator.models.DripTraySpec
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType
import com.example.yourbar.budget.domain.calculator.models.SteelType
import com.example.yourbar.budget.presentation.calculator.CalculationFormatter
import com.example.yourbar.budget.presentation.calculator.dialog.BlenderShelfBottomSheet
import com.example.yourbar.budget.presentation.calculator.dialog.CountertopBottomSheet
import com.example.yourbar.budget.presentation.calculator.dialog.IceBathBottomSheet
import com.example.yourbar.budget.presentation.calculator.dialog.PocketBottomSheet
import com.example.yourbar.budget.presentation.calculator.dialog.SinkBottomSheet
import com.example.yourbar.budget.presentation.viewmodel.BudgetCalculatorViewModel
import com.example.yourbar.budget.domain.calculator.SinkWeightCalculator
import com.example.yourbar.budget.presentation.viewmodel.BudgetUiState
import com.example.yourbar.cart.domain.CartItem
import java.text.DecimalFormat
import kotlinx.coroutines.launch
import com.example.yourbar.budget.presentation.calculator.dialog.WeldedSinkBottomSheet
import com.example.yourbar.budget.presentation.calculator.dialog.DripTrayBottomSheet
import com.example.yourbar.budget.domain.calculator.models.CalculationInputParams
internal class BudgetCalculatorController(
    private val activity: AppCompatActivity,
    private val entry: NavBackStackEntry,
    private val viewModel: BudgetCalculatorViewModel,
    private val isAdmin: Boolean,
    private val scope: CoroutineScope,
    private val onSaved: () -> Unit
) {
    private fun requireContext(): Context = activity

    private var editingItemId: String? = null
    private var editingItemName: String? = null
    private var editingItemPhotoPaths: List<String> = emptyList()

    private var screenState = BudgetScreenState()
    private var modalHost = BudgetModalHost()
    private var activeDripTrayEditor: DripTrayBottomSheet? = null
    private val actions = mutableMapOf<BudgetAction, () -> Unit>()
    // Получаем состояние из ViewModel
    private val config get() = viewModel.config

    private var stationWidthMm: Int
        get() = viewModel.stationWidthMm
        set(value) {
            viewModel.stationWidthMm = value
        }

    private var stationDepthMm: Int
        get() = viewModel.stationDepthMm
        set(value) {
            viewModel.stationDepthMm = value
        }

    private var stationHeightMm: Int
        get() = viewModel.stationHeightMm
        set(value) {
            viewModel.stationHeightMm = value
        }

    private var stationSteelType: SteelType?
        get() = viewModel.stationSteelType
        set(value) {
            viewModel.stationSteelType = value
        }

    private var stationThicknessMm: Double?
        get() = viewModel.stationThicknessMm
        set(value) {
            viewModel.stationThicknessMm = value
        }

    private var isStationParametersApplied: Boolean
        get() = viewModel.isStationParametersApplied
        set(value) {
            viewModel.isStationParametersApplied = value
        }

    fun start(editingItem: CartItem?) {
        screenState.faucetHoles = viewModel.faucetHoleCount.coerceIn(0, 5)
        screenState.backBoards = viewModel.backBoardCount.coerceIn(0, 3)
        setupButtons()
        updateButtonStates()
        editingItem?.let { item ->
            editingItemId = item.id
            editingItemName = item.name
            editingItemPhotoPaths = item.photoPaths
            if (!viewModel.isStationParametersApplied) prefillFromCartItem(item)
            else screenState.save.text = "Сохранить изменения"
        }
        observeViewModel()
        entry.savedStateHandle.get<Bundle>("compose_drip_draft")?.let { draft ->
            val id = draft.getString("id")
            val tray = config.dripTrays.firstOrNull { it.id == id }
            if (draft.getBoolean("active") && (id == null || tray != null) && areFieldsFilled()) {
                showDripTrayEditor(tray, DripTrayFields(draft.getString("width").orEmpty(),
                    draft.getString("depth").orEmpty(), draft.getBoolean("rinser"), draft.getInt("count")))
            }
        }
        entry.savedStateHandle.setSavedStateProvider("compose_drip_draft") { saveDraft() }
    }

    @Composable
    fun Render() {
        BudgetCalculatorScreen(
            state = screenState,
            onAction = { actions[it]?.invoke() },
            onFaucetHoles = { count ->
                screenState.faucetHoles = count
                viewModel.faucetHoleCount = count
                if (areFieldsFilled()) calculate()
            },
            onBackBoards = { count ->
                screenState.backBoards = count
                viewModel.backBoardCount = count
                if (areFieldsFilled()) calculate()
            }
        )
        modalHost.Render()
    }

    private fun setupButtons() {
        // Параметры станции редактируются в BottomSheet.
        actions[BudgetAction.StationParameters] = action@ {
            CountertopBottomSheet(
                currentSteelType = stationSteelType ?: SteelType.AISI_430,
                currentThickness = stationThicknessMm ?: 1.0,
                currentWidthMm = stationWidthMm,
                currentDepthMm = stationDepthMm,
                currentHeightMm = stationHeightMm,
                onApply = { steelType, thickness, width, depth, height ->
                    val placementError = validateCountertopPlacement(
                        stationWidth = width,
                        stationDepth = depth
                    )
                    if (placementError != null) {
                        showError(placementError)
                    } else {
                        stationSteelType = steelType
                        stationThicknessMm = thickness
                        stationWidthMm = width
                        stationDepthMm = depth
                        stationHeightMm = height

                        isStationParametersApplied = true
                        updateStationParametersButton()
                        calculate()
                    }
                }
            ).show(modalHost)
        }

        actions[BudgetAction.AddToCart] = action@ {
            addToCart()
        }

        actions[BudgetAction.AddAdditionalPocket] = action@ {
            if (!requireStationParameters()) return@action
            PocketBottomSheet(
                currentCount = config.pocketCount,
                currentHeightChoice = config.pocketHeightChoice
            ) { count, heightChoice ->
                config.pocketCount = count
                config.pocketHeightChoice = heightChoice

                updateButtonStates()

                if (areFieldsFilled()) {
                    hideKeyboard()
                    calculate()
                }
            }.show(modalHost)
        }

        actions[BudgetAction.AddSolidSink] = action@ {
            if (!requireStationParameters()) return@action
            SinkBottomSheet(
                currentType = config.solidSinkType,
                stationWidthMm = stationWidthMm,
                stationDepthMm = stationDepthMm
            ) { type ->
                val placementError = validateCountertopPlacement(
                    solidSinkType = type
                )
                if (placementError != null) {
                    showError(placementError)
                } else {
                    config.solidSinkType = type
                    updateButtonStates()
                    if (areFieldsFilled()) {
                        hideKeyboard()
                        calculate()
                    }
                }
            }.show(modalHost)
        }

        actions[BudgetAction.AddShelfForBlender] = action@ {
            if (!requireStationParameters()) return@action
            BlenderShelfBottomSheet(
                currentWidthMm = config.blenderShelfWidthMm
            ) { widthMm ->
                config.blenderShelfWidthMm = widthMm

                updateButtonStates()

                if (areFieldsFilled()) {
                    hideKeyboard()
                    calculate()
                }
            }.show(modalHost)
        }

        actions[BudgetAction.CustomIceBath] = action@ {
            if (!requireStationParameters()) return@action
            val width = stationWidthMm
            val depth = stationDepthMm
            val height = stationHeightMm

            IceBathBottomSheet(
                currentWidth = width,
                currentDepth = depth,
                currentHeight = height,
                solidSinkType = config.solidSinkType,
                isAdmin = isAdmin,
                onApply = { w, d, h ->
                    val placementError = validateCountertopPlacement(
                        isCustomIceBath = true,
                        customIceBathWidthMm = w,
                        customIceBathDepthMm = d
                    )
                    if (placementError != null) {
                        showError(placementError)
                    } else {
                        config.isCustomIceBath = true
                        config.customIceBathWidthMm = w
                        config.customIceBathDepthMm = d
                        config.customIceBathHeightMm = h
                        setIceBathButtonActive(true)
                        calculate()
                    }
                },
                onReset = {
                    val placementError = validateCountertopPlacement(
                        isCustomIceBath = false,
                        customIceBathWidthMm = 0,
                        customIceBathDepthMm = 0
                    )
                    if (placementError != null) {
                        showError(placementError)
                    } else {
                        config.isCustomIceBath = false
                        config.customIceBathWidthMm = 0
                        config.customIceBathDepthMm = 0
                        config.customIceBathHeightMm = 0
                        setIceBathButtonActive(false)
                        calculate()
                    }
                }
            ).show(modalHost, ::showError)
        }
        actions[BudgetAction.WeldedSink] = action@ {
            if (!requireStationParameters()) return@action

            WeldedSinkBottomSheet(
                currentWidth = stationWidthMm,
                currentDepth = stationDepthMm,
                solidSinkType = config.solidSinkType,
                isCustomIceBath = config.isCustomIceBath,
                customIceBathWidthMm = config.customIceBathWidthMm,
                onApply = { w, d, h ->
                    val placementError = validateCountertopPlacement(
                        isWeldedSinkAdded = true,
                        weldedSinkWidthMm = w,
                        weldedSinkDepthMm = d
                    )
                    if (placementError != null) {
                        showError(placementError)
                    } else {
                        config.isWeldedSinkAdded = true
                        config.weldedSinkWidthMm = w
                        config.weldedSinkDepthMm = d
                        config.weldedSinkHeightMm = h
                        screenState.button(BudgetAction.WeldedSink).setButtonState(
                            "Сварная мойка: ${w}×${d}×${h} мм",
                            true
                        )
                        calculate()
                    }
                },
                onReset = {
                    val placementError = validateCountertopPlacement(
                        isWeldedSinkAdded = false,
                        weldedSinkWidthMm = 0,
                        weldedSinkDepthMm = 0
                    )
                    if (placementError != null) {
                        showError(placementError)
                    } else {
                        config.isWeldedSinkAdded = false
                        config.weldedSinkWidthMm = 0
                        config.weldedSinkDepthMm = 0
                        config.weldedSinkHeightMm = 0
                        screenState.button(BudgetAction.WeldedSink).setButtonState("Сварная мойка", false)
                        calculate()
                    }
                }
            ).show(modalHost, ::showError)
        }

        actions[BudgetAction.AddDripTray] = action@ {
            if (!requireStationParameters()) return@action
            showDripTrayManager()
        }

        // Новые варианты моек пока являются UI-заглушками и не меняют расчёты.
        actions[BudgetAction.AddSinkWithRecess] = action@ {
            showFeatureComingSoon("мойка с обнижением")
        }
        actions[BudgetAction.AddSlopedSinkWithRinser] = action@ {
            showFeatureComingSoon("мойка со скосом + ринзер")
        }
        actions[BudgetAction.AddSlopedRecessedSinkWithRinser] = action@ {
            showFeatureComingSoon("мойка со скосом и обнижением + ринзер")
        }
        actions[BudgetAction.AddWasteHole] = action@ {
            showFeatureComingSoon("отверстие для мусора")
        }

        // Кнопки будущих элементов. Пока не меняют конфигурацию и не участвуют
        // в расчётах — показывают понятное сообщение о том, что функция готовится.
        actions[BudgetAction.AddDrawer] = action@ {
            showFeatureComingSoon("ящик")
        }
        actions[BudgetAction.AddDoor] = action@ {
            showFeatureComingSoon("двери")
        }
        actions[BudgetAction.AddWasteHopper] = action@ {
            showFeatureComingSoon("бункер для мусора")
        }
        actions[BudgetAction.AddSwingDoor] = action@ {
            showFeatureComingSoon("маятниковая створка")
        }
        actions[BudgetAction.AddKnockBox] = action@ {
            showFeatureComingSoon("встроенный нок-бокс")
        }
        actions[BudgetAction.AddCountertopHole] = action@ {
            showFeatureComingSoon("отверстие в столешнице")
        }
        actions[BudgetAction.AddGlassDispenser] = action@ {
            showFeatureComingSoon("диспенсер для стаканов")
        }
        actions[BudgetAction.AddCustomElements] = action@ {
            showFeatureComingSoon("нестандартные элементы")
        }
        actions[BudgetAction.AddPlinth] = action@ {
            showFeatureComingSoon("цоколь")
        }

    }

    private fun showFeatureComingSoon(feature: String) {
        Toast.makeText(
            requireContext(),
            "Настройка элемента «$feature» и расчёт будут добавлены позже",
            Toast.LENGTH_SHORT
        ).show()
    }

    // ── Состояния кнопок ──────────────────────────────────

    private fun updatePocketButton() {
        val pocketWidthMm = if (config.blenderShelfWidthMm > 0) {
            maxOf(stationWidthMm - config.blenderShelfWidthMm, 0)
        } else {
            stationWidthMm
        }

        val title = if (config.pocketCount == 0) {
            "Добавить навесной карман"
        } else {
            "Карман: ${config.pocketCount} шт, ${pocketWidthMm} мм"
        }

        screenState.button(BudgetAction.AddAdditionalPocket).setButtonState(
            title,
            config.pocketCount > 0
        )
    }

    private fun updateSinkButton() {
        val isActive = config.solidSinkType != SolidSinkType.NONE

        val title = if (isActive) {
            "Мойка: ${config.solidSinkType.label}"
        } else {
            "Добавить цельнотянутую мойку"
        }

        screenState.button(BudgetAction.AddSolidSink).setButtonState(
            title,
            isActive
        )
    }

    private fun updateShelfButton() {
        val isActive = config.blenderShelfWidthMm > 0

        val title = if (isActive) {
            "Полка для блендера: ${config.blenderShelfWidthMm} мм"
        } else {
            "Добавить полку для блендера"
        }

        screenState.button(BudgetAction.AddShelfForBlender).setButtonState(
            title,
            isActive
        )
    }

    private fun setIceBathButtonActive(isActive: Boolean) {
        // На кнопке всегда показываем готовые размеры, которые ввёл пользователь.
        // Припуски +30 мм относятся только к раскладке заготовок для администратора.
        val title = if (isActive) {
            "Ванна для льда: ${config.customIceBathWidthMm}×" +
                    "${config.customIceBathDepthMm}×" +
                    "${config.customIceBathHeightMm} мм"
        } else {
            "Ванна для льда: по умолчанию"
        }

        screenState.button(BudgetAction.CustomIceBath).setButtonState(
            title,
            isActive
        )
    }


    // ── ViewModel ─────────────────────────────────────────



    private fun observeViewModel() {
        viewModel.uiState.observe(entry) { state ->

            when (state) {

                BudgetUiState.Idle -> {
                    screenState.result(BudgetResult.PipeResult).visible = false
                }

                is BudgetUiState.Result -> {

                    // Отображаем результаты расчёта
                    renderResults(
                        result = state.calculationResult,
                        width = stationWidthMm,
                        depth = stationDepthMm
                    )

                    screenState.result(BudgetResult.PipeResult).text =
                        "Труба 25×25: ${DecimalFormat("0.##").format(state.pipeMeters)} мп"

                    screenState.result(BudgetResult.PipeResult).visible =
                        isAdmin
                }

                is BudgetUiState.Error -> {

                    hideAllResults()

                    Toast.makeText(
                        requireContext(),
                        state.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            if (!isAdmin) {
                screenState.result(BudgetResult.PipeResult).visible = false
            }
        }
    }


    // ── Расчёт ────────────────────────────────────────────

    private fun getFaucetHoleCount(): Int =
        viewModel.faucetHoleCount

    private fun getBackBoardCount(): Int =
        viewModel.backBoardCount

    private fun calculate() {

        val width = stationWidthMm.takeIf { it > 0 }
        val depth = stationDepthMm.takeIf { it > 0 }
        val height = stationHeightMm.takeIf { it > 0 }

        hideAllResults()
        viewModel.clearResult()

        if (width == null) {
            return showError("Введите корректную ширину")
        }

        if (depth == null) {
            return showError("Введите корректную глубину")
        }

        if (height == null) {
            return showError("Введите корректную высоту")
        }

        if (width <= 60 || depth <= 60 || height <= 60) {
            return showError(
                "Размеры должны быть больше 60 мм для расчёта трубы"
            )
        }

        val steelType = getSelectedSteelType() ?: return
        val thickness = getSelectedThickness() ?: return

        val placementError = validateCountertopPlacement()
        if (placementError != null) return showError(placementError)

        val params = CalculationInputParams(

            widthMm = width,
            depthMm = depth,

            steelType = steelType,
            thicknessMm = thickness,

            pocketCount = config.pocketCount,
            pocketHeightMm = config.pocketHeightMm,

            isShelfAdded = config.isShelfAdded,
            blenderShelfWidthMm = config.blenderShelfWidthMm,

            faucetHoleCount = getFaucetHoleCount(),
            backBoardCount = getBackBoardCount(),

            adjustableLegCount = 4,

            solidSinkType = config.solidSinkType,

            isAdmin = isAdmin,

            isCustomIceBath = config.isCustomIceBath,
            customIceBathWidthMm = config.customIceBathWidthMm,
            customIceBathDepthMm = config.customIceBathDepthMm,
            customIceBathHeightMm = config.customIceBathHeightMm,

            isWeldedSinkAdded = config.isWeldedSinkAdded,
            weldedSinkWidthMm = config.weldedSinkWidthMm,
            weldedSinkDepthMm = config.weldedSinkDepthMm,
            weldedSinkHeightMm = config.weldedSinkHeightMm,
            dripTrays = config.dripTrays.toList()
        )

        viewModel.calculate(
            params = params,
            heightMm = height
        )
    }

    // ── Корзина ───────────────────────────────────────────

    private fun navigateToCart() {
        onSaved()
    }

    private fun addToCart() {
        val width = stationWidthMm.takeIf { it > 0 } ?: return
        val depth = stationDepthMm.takeIf { it > 0 } ?: return
        val height = stationHeightMm.takeIf { it > 0 } ?: return

        val steelType = getSelectedSteelType() ?: return
        val thickness = getSelectedThickness() ?: return

        val calculationState =
            viewModel.uiState.value as? BudgetUiState.Result ?: run {
                showError("Сначала выполните расчёт")
                return
            }

        val result = calculationState.calculationResult
        val pipeMeters = calculationState.pipeMeters
        val placementError = validateCountertopPlacement()
        if (placementError != null) {
            showError(placementError)
            return
        }
        if (editingItemId != null) {
            val name = editingItemName
                ?: "Станция ${width}×${depth}×${height} мм"

            scope.launch {
                val updatedItem = CartItem(
                    id = editingItemId!!,
                    name = name,
                    widthMm = width,
                    depthMm = depth,
                    heightMm = height,
                    steelType = steelType.name,
                    thicknessMm = thickness,
                    pocketsCount = config.pocketCount,
                    totalWeightKg = result.totalWeightKg,
                    weightAisi304Kg = result.weightAisi304Kg,
                    weightAisi430Kg = result.weightAisi430Kg,
                    pipeMeters = pipeMeters,
                    isBlenderShelfAdded = config.isShelfAdded,
                    blenderShelfWidthMm = config.blenderShelfWidthMm,
                    insulationAreaSqM = result.insulationAreaSqM,
                    faucetHoleCount = getFaucetHoleCount(),
                    faucetHolePricePerUnit = 0.0,
                    backBoardCount = getBackBoardCount(),
                    backBoardPricePerUnit = 0.0,
                    adjustableLegCount = 4,
                    adjustableLegPricePerUnit = 0.0,
                    pocketHeightMm = config.pocketHeightMm,
                    solidSinkType = config.solidSinkType.name,
                    solidSinkPrice = 0.0,
                    isCustomIceBath = config.isCustomIceBath,
                    customIceBathWidthMm = config.customIceBathWidthMm,
                    customIceBathDepthMm = config.customIceBathDepthMm,
                    customIceBathHeightMm = config.customIceBathHeightMm,
                    isWeldedSinkAdded = config.isWeldedSinkAdded,
                    weldedSinkWidthMm = config.weldedSinkWidthMm,
                    weldedSinkDepthMm = config.weldedSinkDepthMm,
                    weldedSinkHeightMm = config.weldedSinkHeightMm,
                    isDripTrayAdded = config.dripTrays.isNotEmpty(),
                    dripTrayWidthMm = config.dripTrays.firstOrNull()?.widthMm ?: 0,
                    dripTrayDepthMm = config.dripTrays.firstOrNull()?.depthMm ?: 0,
                    rinserCount = config.dripTrays.firstOrNull()?.rinserCount ?: 0,
                    dripTrays = config.dripTrays.toList(),
                    photoPaths = editingItemPhotoPaths

                )

                viewModel.updateStation(updatedItem)

                editingItemId = null
                editingItemName = null
                editingItemPhotoPaths = emptyList()

                Toast.makeText(
                    requireContext(),
                    "«$name» обновлено",
                    Toast.LENGTH_SHORT
                ).show()

                navigateToCart()
            }

            return
        }

        showNameDialog { enteredName ->
            scope.launch {
                viewModel.addStation(
                    name = enteredName,
                    widthMm = width,
                    depthMm = depth,
                    heightMm = height,
                    steelType = steelType,
                    thicknessMm = thickness,
                    stationConfig = config,
                    calculationResult = result,
                    pipeMeters = pipeMeters
                )

                Toast.makeText(
                    requireContext(),
                    "«$enteredName» добавлено в корзину",
                    Toast.LENGTH_SHORT
                ).show()

                navigateToCart()
            }
        }
    }

    // ── Диалог названия ───────────────────────────────────

    private fun showNameDialog(onConfirm: (String) -> Unit) {
        val width = stationWidthMm
        val depth = stationDepthMm
        val height = stationHeightMm

        var name by mutableStateOf(editingItemName.orEmpty())
        val editing = editingItemId != null
        modalHost.show {
            AlertDialog(onDismissRequest = modalHost::dismiss,
                modifier = Modifier.safeDrawingPadding(),
                properties = DialogProperties(decorFitsSystemWindows = false),
                title = { DialogLabel(if (editing) "Изменить название" else "Название станции", 20) },
                text = { Column(Modifier.verticalScroll(rememberScrollState())) {
                    DialogLabel("Введите название для сохранения в корзину", 16)
                    OutlinedTextField(value = name, onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp).revealOnKeyboard(), singleLine = true,
                        placeholder = { Text("Например: Барная станция №1") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
                } },
                confirmButton = { BudgetDialogActions(applyLabel = if (editing) "Сохранить" else "Добавить",
                    onCancel = modalHost::dismiss, onApply = {
                    val normalized = name.trim().replaceFirstChar { it.uppercase() }
                    modalHost.dismiss()
                    onConfirm(normalized.ifEmpty { "Станция ${width}×${depth}×${height} мм" })
                }) },
                containerColor = colorResource(R.color.surface))
        }
    }

    // ── Вспомогательные методы ────────────────────────────

    private fun getSelectedSteelType(): SteelType? {
        return stationSteelType ?: run {
            showError("Выберите марку стали")
            null
        }
    }

    private fun getSelectedThickness(): Double? {
        return stationThicknessMm ?: run {
            showError("Выберите толщину")
            null
        }
    }

    private fun areFieldsFilled(): Boolean {
        return stationWidthMm > 0 &&
                stationDepthMm > 0 &&
                stationHeightMm > 0
    }

    private fun hideKeyboard() {
        val imm = requireContext()
            .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

        activity.currentFocus?.windowToken?.let { imm.hideSoftInputFromWindow(it, 0) }
    }

    private fun renderResults(
        result: CalculationResult,
        width: Int,
        depth: Int
    ) {
        val formatted = CalculationFormatter.format(
            result,
            config.pocketCount
        )

        val faucetHoleCount = getFaucetHoleCount()
        val backBoardCount = getBackBoardCount()

        screenState.result(BudgetResult.Result).text = formatted.totalWeight
        screenState.result(BudgetResult.WeightAisi304).text = formatted.aisi304
        screenState.result(BudgetResult.WeightAisi430).text = formatted.aisi430

        val plywoodAreaSqM = (width * depth) / 1_000_000.0

        screenState.result(BudgetResult.CountertopWeight).text =
            "${formatted.countertop}\nФанера: ${"%.2f".format(plywoodAreaSqM)} м²"

        screenState.result(BudgetResult.SinkWeight).text = if (isAdmin) {
            formatted.sink + "\n" + SinkWeightCalculator.formatAdminDimensions(
                widthMm = result.iceBathWidthMm,
                depthMm = result.iceBathDepthMm,
                heightMm = result.iceBathHeightMm
            )
        } else {
            formatted.sink
        }
        screenState.result(BudgetResult.InsertWeight).text = formatted.insert
        screenState.result(BudgetResult.PartitionsWeight).text = formatted.partitions

        screenState.result(BudgetResult.PocketWeightAddition).visible =
            config.pocketCount > 0

        if (config.pocketCount > 0) {
            screenState.result(BudgetResult.PocketWeightAddition).text = formatted.pocket
        }

        screenState.result(BudgetResult.SolidSinkResult).visible =
            if (config.solidSinkType != SolidSinkType.NONE) {
                true
            } else {
                false
            }

        if (config.solidSinkType != SolidSinkType.NONE) {
            screenState.result(BudgetResult.SolidSinkResult).text =
                "Цельнотянутая мойка: ${config.solidSinkType.label} мм — 1 шт"
        }
// Сварная мойка — отдельный результат
        screenState.result(BudgetResult.WeldedSinkResult).visible =
            config.isWeldedSinkAdded

        if (config.isWeldedSinkAdded) {
            val dimensions =
                "${result.weldedSinkWidthMm}×" +
                        "${result.weldedSinkDepthMm}×" +
                        "${result.weldedSinkHeightMm} мм"

            screenState.result(BudgetResult.WeldedSinkResult).text = if (isAdmin) {
                "Сварная мойка\n" +
                        SinkWeightCalculator.formatAdminDimensions(
                            widthMm = result.weldedSinkWidthMm,
                            depthMm = result.weldedSinkDepthMm,
                            heightMm = result.weldedSinkHeightMm
                        ) + "\nВес: " +
                        "${DecimalFormat("0.##").format(result.weldedSinkWeightKg)} кг"
            } else {
                "Сварная мойка: $dimensions"
            }
        }
        screenState.result(BudgetResult.FaucetHolesResult).visible =
            faucetHoleCount > 0

        if (faucetHoleCount > 0) {
            screenState.result(BudgetResult.FaucetHolesResult).text = formatted.faucetHoles
        }

        screenState.result(BudgetResult.BackBoardResult).visible =
            backBoardCount > 0

        if (backBoardCount > 0) {
            screenState.result(BudgetResult.BackBoardResult).text = "Задний борт: $backBoardCount шт"
        }

        screenState.result(BudgetResult.AdjustableLegResult).text = "Регулируемая опора: 4 шт"
        screenState.result(BudgetResult.AdjustableLegResult).visible =
            isAdmin

        screenState.result(BudgetResult.BlenderShelfWeight).visible =
            config.blenderShelfWidthMm > 0

        if (config.blenderShelfWidthMm > 0) {
            screenState.result(BudgetResult.BlenderShelfWeight).text =
                "Полка для блендера:Ширина ${config.blenderShelfWidthMm} мм- " +
                        "${DecimalFormat("0.##").format(result.blenderShelfWeightKg)} кг"
        }

        showAllResults()
    }


    private fun hideAllResults() {
        BudgetResult.entries.forEach { screenState.result(it).visible = false }
        screenState.save.visible = false
    }


    private fun showAllResults() {
        if (isAdmin) {
            // Полное описание для администратора
            listOf(
                screenState.result(BudgetResult.Result),
                screenState.result(BudgetResult.WeightAisi304),
                screenState.result(BudgetResult.WeightAisi430),
                screenState.result(BudgetResult.CountertopWeight),
                screenState.result(BudgetResult.PocketWeightAddition),
                screenState.result(BudgetResult.SinkWeight),
                screenState.result(BudgetResult.InsertWeight),
                screenState.result(BudgetResult.PartitionsWeight),
                screenState.result(BudgetResult.FaucetHolesResult),
                screenState.result(BudgetResult.BackBoardResult),
                screenState.result(BudgetResult.AdjustableLegResult),
                screenState.result(BudgetResult.BlenderShelfWeight),
                screenState.result(BudgetResult.SolidSinkResult),
                screenState.result(BudgetResult.PipeResult),
                screenState.save
            ).forEach { it.visible = true }
        } else {
            // Только общий вес и веса по маркам стали для пользователя
            listOf(
                screenState.result(BudgetResult.Result),
                screenState.result(BudgetResult.WeightAisi304),
                screenState.result(BudgetResult.WeightAisi430),
                screenState.save
            ).forEach { it.visible = true }

            // Скрываем подробное описание
            listOf(
                screenState.result(BudgetResult.CountertopWeight),
                screenState.result(BudgetResult.PocketWeightAddition),
                screenState.result(BudgetResult.SinkWeight),
                screenState.result(BudgetResult.InsertWeight),
                screenState.result(BudgetResult.PartitionsWeight),
                screenState.result(BudgetResult.FaucetHolesResult),
                screenState.result(BudgetResult.BackBoardResult),
                screenState.result(BudgetResult.AdjustableLegResult),
                screenState.result(BudgetResult.BlenderShelfWeight),
                screenState.result(BudgetResult.SolidSinkResult),
                screenState.result(BudgetResult.PipeResult)
            ).forEach { it.visible = false }
        }
        // Сварная мойка отображается только администратору
        screenState.result(BudgetResult.WeldedSinkResult).visible =
            if (isAdmin && config.isWeldedSinkAdded) {
                true
            } else {
                false
            }
    }


    private fun showError(message: String) {
        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    fun close() {
        if (entry.lifecycle.currentState != androidx.lifecycle.Lifecycle.State.DESTROYED) {
            entry.savedStateHandle["compose_drip_draft"] = saveDraft()
            entry.savedStateHandle.clearSavedStateProvider("compose_drip_draft")
        }
        viewModel.uiState.removeObservers(entry)
        modalHost.dismiss()
        activeDripTrayEditor = null
        actions.clear()
    }

    private fun requireStationParameters(): Boolean {
        if (!isStationParametersApplied || !areFieldsFilled()) {
            val toast = Toast.makeText(
                requireContext(),
                "Сначала введите параметры барной станции",
                Toast.LENGTH_LONG
            )
            toast.show()

            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                toast.cancel()
            }, 1000)

            return false
        }

        return true
    }

    // ── Предзаполнение из корзины ─────────────────────────

    private fun prefillFromCartItem(item: CartItem) {
        // Размеры станции
        stationWidthMm = item.widthMm
        stationDepthMm = item.depthMm
        stationHeightMm = item.heightMm
        isStationParametersApplied = areFieldsFilled()

        // Марка и толщина стали
        stationSteelType = when (item.steelType) {
            "AISI_304" -> SteelType.AISI_304
            "AISI_430" -> SteelType.AISI_430
            else -> null
        }
        stationThicknessMm = item.thicknessMm

        // Спиннеры
        viewModel.faucetHoleCount = item.faucetHoleCount.coerceIn(0, 5)
        viewModel.backBoardCount = item.backBoardCount.coerceIn(0, 3)
        screenState.faucetHoles = viewModel.faucetHoleCount
        screenState.backBoards = viewModel.backBoardCount

        // Карманы и полка
        config.pocketCount = item.pocketsCount
        config.pocketHeightChoice = if (item.pocketHeightMm == 260) 0 else 1
        config.blenderShelfWidthMm = item.blenderShelfWidthMm

        // Цельнотянутая мойка
        config.solidSinkType = when (item.solidSinkType) {
            "SINK_400x400" -> SolidSinkType.SINK_400x400
            "SINK_400x500" -> SolidSinkType.SINK_400x500
            "SINK_500x500" -> SolidSinkType.SINK_500x500
            "SINK_500x400" -> SolidSinkType.SINK_500x400
            else -> SolidSinkType.NONE
        }

        // Ванна для льда
        config.isCustomIceBath = item.isCustomIceBath
        config.customIceBathWidthMm = item.customIceBathWidthMm
        config.customIceBathDepthMm = item.customIceBathDepthMm
        config.customIceBathHeightMm = item.customIceBathHeightMm

        // Сварная мойка — восстановить до обновления кнопок и расчёта
        config.isWeldedSinkAdded = item.isWeldedSinkAdded
        config.weldedSinkWidthMm = item.weldedSinkWidthMm
        config.weldedSinkDepthMm = item.weldedSinkDepthMm
        config.weldedSinkHeightMm = item.weldedSinkHeightMm

        // Все каплесборники; старые записи поддерживаются через legacy-поля.
        config.dripTrays.clear()
        if (item.dripTrays.isNotEmpty()) {
            config.dripTrays.addAll(item.dripTrays)
        } else if (item.isDripTrayAdded && item.dripTrayWidthMm > 0 && item.dripTrayDepthMm > 0) {
            config.dripTrays.add(
                DripTraySpec(
                    widthMm = item.dripTrayWidthMm,
                    depthMm = item.dripTrayDepthMm,
                    rinserCount = item.rinserCount.coerceIn(0, 3)
                )
            )
        }

        updateButtonStates()
        screenState.save.text = "Сохранить изменения"

        if (areFieldsFilled()) {
            calculate()
        }
    }

    private fun updateButtonStates() {
        updateStationParametersButton()
        updatePocketButton()
        updateSinkButton()
        updateShelfButton()
        setIceBathButtonActive(config.isCustomIceBath)

        screenState.button(BudgetAction.WeldedSink).setButtonState(
            if (config.isWeldedSinkAdded) {
                "Сварная мойка: ${config.weldedSinkWidthMm}×" +
                        "${config.weldedSinkDepthMm}×" +
                        "${config.weldedSinkHeightMm} мм"
            } else {
                "Сварная мойка"
            },
            config.isWeldedSinkAdded
        )

        updateDripTrayButton()
    }

    private fun updateDripTrayButton() {
        val count = config.dripTrays.size
        val totalRinsers = config.dripTrays.sumOf { it.rinserCount }

        val title = if (count > 0) {
            buildString {
                if (count == 1) {
                    val tray = config.dripTrays.first()

                    append("Каплесборник: ")
                    append("${tray.widthMm}×${tray.depthMm} мм")
                } else {
                    append("Каплесборники: $count шт.")
                }

                if (totalRinsers > 0) {
                    append("\nРинзеры: $totalRinsers шт.")
                }
            }
        } else {
            "Добавить каплесборник"
        }

        screenState.button(BudgetAction.AddDripTray).setButtonState(title, count > 0)
    }
    private fun showDripTrayManager() {

        val trays = config.dripTrays.toList()

        val options = trays.mapIndexed { index, tray ->
            buildString {
                append("Каплесборник №${index + 1}: ")
                append("${tray.widthMm}×${tray.depthMm} мм")

                if (tray.rinserCount > 0) {
                    append(" | Ринзеров: ${tray.rinserCount} шт.")
                }
            }
        }.toMutableList()

        options.add("＋ Добавить каплесборник")

        modalHost.choices("Управление каплесборниками", options, "Закрыть") { position ->
            if (position == trays.size) showDripTrayEditor(null)
            else trays.getOrNull(position)?.let(::showDripTrayActions)
        }
    }

    private fun showDripTrayActions(tray: DripTraySpec) {
        modalHost.choices("Каплесборник ${tray.widthMm}×${tray.depthMm} мм", listOf("Изменить", "Удалить")) { selected ->
            when (selected) {
                0 -> showDripTrayEditor(tray)
                1 -> modalHost.confirm("Удалить каплесборник?",
                    "Каплесборник ${tray.widthMm}×${tray.depthMm} мм будет удалён.", "Удалить") {
                    config.dripTrays.removeAll { it.id == tray.id }
                    updateButtonStates()
                    if (areFieldsFilled()) calculate()
                }
            }
        }
    }

    private fun showDripTrayEditor(tray: DripTraySpec?, restored: DripTrayFields? = null) {
        val fields = restored ?: DripTrayFields(tray?.widthMm?.toString().orEmpty(),
            tray?.depthMm?.toString().orEmpty(), (tray?.rinserCount ?: 0) > 0,
            ((tray?.rinserCount ?: 0) - 1).coerceIn(0, 2))
        val editor = DripTrayBottomSheet(stationWidthMm, stationDepthMm, config.dripTrays.toList(), tray,
            config.solidSinkType, config.isCustomIceBath, config.customIceBathWidthMm,
            config.customIceBathDepthMm, config.isWeldedSinkAdded, config.weldedSinkWidthMm,
            config.weldedSinkDepthMm, fields)
        activeDripTrayEditor = editor
        editor.show(modalHost, ::showError, onResult = { trays ->
            config.dripTrays.clear()
            config.dripTrays.addAll(trays)
            updateButtonStates()
            hideKeyboard()
            if (areFieldsFilled()) calculate()
        }, onDismiss = { activeDripTrayEditor = null })
    }

    private fun saveDraft(): Bundle = Bundle().apply {
        activeDripTrayEditor?.let { editor ->
            putBoolean("active", true)
            putString("id", editor.editingId)
            putString("width", editor.fields.width)
            putString("depth", editor.fields.depth)
            putBoolean("rinser", editor.fields.addRinser)
            putInt("count", editor.fields.count)
        }
    }
    private fun validateCountertopPlacement(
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
        return viewModel.validateCountertopPlacement(
            stationWidth = stationWidth,
            stationDepth = stationDepth,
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


    private fun updateStationParametersButton() {
        if (isStationParametersApplied) {
            screenState.button(BudgetAction.StationParameters).setStationParameters(
                stationWidthMm,
                stationDepthMm,
                stationHeightMm
            )
        } else {
            screenState.button(BudgetAction.StationParameters).resetStationParameters()
        }
    }
}
