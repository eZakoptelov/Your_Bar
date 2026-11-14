
package com.example.yourbar.budget.presentation.fragment

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.yourbar.R
import com.example.yourbar.budget.domain.calculator.models.CalculationResult
import com.example.yourbar.budget.domain.calculator.models.SolidSinkType
import com.example.yourbar.budget.domain.calculator.models.SteelType
import com.example.yourbar.budget.presentation.calculator.CalculationFormatter
import com.example.yourbar.budget.presentation.calculator.dialog.BlenderShelfBottomSheet
import com.example.yourbar.budget.presentation.calculator.dialog.CountertopBottomSheet
import com.example.yourbar.budget.presentation.calculator.dialog.IceBathBottomSheet
import com.example.yourbar.budget.presentation.calculator.dialog.PocketBottomSheet
import com.example.yourbar.budget.presentation.calculator.dialog.SinkBottomSheet
import com.example.yourbar.budget.presentation.calculator.helper.AddToCartHelper
import com.example.yourbar.budget.presentation.calculator.spinner.SpinnerSetup
import com.example.yourbar.budget.presentation.viewmodel.BudgetCalculatorViewModel
import com.example.yourbar.budget.presentation.viewmodel.BudgetUiState
import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.cart.domain.repository.CartRepository
import com.example.yourbar.databinding.FragmentBudgetCalculatorBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.DecimalFormat
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.android.ext.android.inject
import com.example.yourbar.budget.presentation.calculator.dialog.WeldedSinkBottomSheet
import com.example.yourbar.budget.presentation.calculator.dialog.DripTrayBottomSheet
import com.example.yourbar.budget.domain.calculator.models.CalculationInputParams
class BudgetCalculatorFragment : Fragment() {

    private var editingItemId: String? = null
    private var editingItemName: String? = null
    private var editingItemPhotoPaths: List<String> = emptyList()

    private var _binding: FragmentBudgetCalculatorBinding? = null
    private val binding get() = _binding!!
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

    private val isAdmin: Boolean by lazy {
        requireActivity().intent?.getBooleanExtra("is_admin", false) ?: false
    }

    private lateinit var sharedPreferences: SharedPreferences
    private val addToCartHelper: AddToCartHelper by inject()
    private val viewModel: BudgetCalculatorViewModel by viewModel()
    private val cartRepository: CartRepository by inject()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBudgetCalculatorBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferences = requireContext().getSharedPreferences(
            "prices_settings",
            Context.MODE_PRIVATE
        )

        setupSpinners()
        setupButtons()
        setupScrollEffect()
        observeViewModel()
        updateButtonStates()

        arguments?.getParcelable<CartItem>("edit_cart_item")?.let { item ->
            editingItemId = item.id
            editingItemName = item.name
            editingItemPhotoPaths = item.photoPaths
            prefillFromCartItem(item)
        }
    }
    // ── Эффект «ухода вдаль» при прокрутке ────────────────

    private fun setupScrollEffect() {
        val minScale = 0.6f      // до какого размера сжимается кнопка у верха
        val minAlpha = 0.35f     // минимальная прозрачность у верха
        val density = resources.displayMetrics.density
        val fadeZonePx = 220f * density // длина зоны сжатия в px

        val shrinkViews = listOf(
            binding.btnStationParameters,
            binding.btnAddShelfForBlender,
            binding.btnAddAdditionalPocket,
            binding.btnAddSolidSink,
            binding.btnCustomIceBath,
            binding.btnWeldedSink,
            binding.btnAddDripTray
        )

        // Точка отсчёта — верхняя позиция первой кнопки в состоянии покоя.
        // Всё, что ниже этой точки, остаётся в полном размере.
        binding.root.post {
            val topOffsetPx = shrinkViews.first().top.toFloat()

            val applyShrink = {
                val scrollY = binding.scrollBudget.scrollY

                for (v in shrinkViews) {
                    if (v.width == 0) continue

                    // Позиция верхнего края кнопки относительно верха контента
                    val rel = v.top - scrollY

                    // 1.0 пока кнопка на месте или выше начальной точки не опустилась,
                    // 0.0 когда она проехала fadeZone вверх
                    val fraction = ((rel - topOffsetPx) / fadeZonePx + 1f)
                        .coerceIn(0f, 1f)

                    val scale = minScale + (1f - minScale) * fraction

                    v.pivotX = v.width / 2f
                    v.pivotY = 0f
                    v.scaleX = scale
                    v.scaleY = scale
                    v.alpha = minAlpha + (1f - minAlpha) * fraction
                }
            }

            binding.scrollBudget.setOnScrollChangeListener { _, _, _, _, _ ->
                applyShrink()
            }

            applyShrink()
        }
    }

    // ── Спиннеры ──────────────────────────────────────────

    private fun setupSpinners() {

        SpinnerSetup.setup(
            binding.spFaucetHoles,
            listOf("0 шт", "1 шт", "2 шт", "3 шт", "4 шт", "5 шт"),
            requireContext()
        ) {
            viewModel.faucetHoleCount =
                binding.spFaucetHoles.selectedItemPosition

            if (areFieldsFilled()) calculate()
        }

        // Восстанавливаем предыдущее значение
        binding.spFaucetHoles.setSelection(
            viewModel.faucetHoleCount.coerceIn(0, 5)
        )

        SpinnerSetup.setup(
            binding.spBackBoard,
            listOf("0 шт", "1 шт", "2 шт", "3 шт"),
            requireContext()
        ) {
            viewModel.backBoardCount =
                binding.spBackBoard.selectedItemPosition

            if (areFieldsFilled()) calculate()
        }

        // Восстанавливаем предыдущее значение
        binding.spBackBoard.setSelection(
            viewModel.backBoardCount.coerceIn(0, 3)
        )
    }

    // ── Кнопки ────────────────────────────────────────────

    private fun setupButtons() {


        // Параметры станции редактируются в BottomSheet.
        binding.btnStationParameters.apply {

            setOnClickListener {
                CountertopBottomSheet(
                    context = requireContext(),
                    currentSteelType = stationSteelType ?: SteelType.AISI_430,
                    currentThickness = stationThicknessMm ?: 1.0,
                    currentWidthMm = stationWidthMm,
                    currentDepthMm = stationDepthMm,
                    currentHeightMm = stationHeightMm,
                    onApply = { steelType, thickness, width, depth, height ->
                        stationSteelType = steelType
                        stationThicknessMm = thickness
                        stationWidthMm = width
                        stationDepthMm = depth
                        stationHeightMm = height

                        isStationParametersApplied = true

                        updateStationParametersButton()
                        calculate()
                    }
                ).show()
            }
        }

        binding.btnAddToCart.setOnClickListener {
            addToCart()
        }

        binding.btnAddAdditionalPocket.setOnClickListener {
            if (!requireStationParameters()) return@setOnClickListener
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
            }.show(requireContext())
        }

        binding.btnAddSolidSink.setOnClickListener {
            if (!requireStationParameters()) return@setOnClickListener
            SinkBottomSheet(
                currentType = config.solidSinkType,
                stationWidthMm = stationWidthMm,
                stationDepthMm = stationDepthMm
            ) { type ->
                config.solidSinkType = type

                updateButtonStates()

                if (areFieldsFilled()) {
                    hideKeyboard()
                    calculate()
                }
            }.show(requireContext())
        }

        binding.btnAddShelfForBlender.setOnClickListener {
            if (!requireStationParameters()) return@setOnClickListener
            BlenderShelfBottomSheet(
                currentWidthMm = config.blenderShelfWidthMm
            ) { widthMm ->
                config.blenderShelfWidthMm = widthMm

                updateButtonStates()

                if (areFieldsFilled()) {
                    hideKeyboard()
                    calculate()
                }
            }.show(requireContext())
        }

        binding.btnCustomIceBath.setOnClickListener {
            if (!requireStationParameters()) return@setOnClickListener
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
                    config.isCustomIceBath = true
                    config.customIceBathWidthMm = w
                    config.customIceBathDepthMm = d
                    config.customIceBathHeightMm = h

                    setIceBathButtonActive(true)
                    calculate()
                },
                onReset = {
                    config.isCustomIceBath = false
                    config.customIceBathWidthMm = 0
                    config.customIceBathDepthMm = 0
                    config.customIceBathHeightMm = 0

                    setIceBathButtonActive(false)
                    calculate()
                }
            ).show(parentFragmentManager, "iceBath")
        }
        binding.btnWeldedSink.setOnClickListener {
            if (!requireStationParameters()) return@setOnClickListener

            WeldedSinkBottomSheet(
                currentWidth = stationWidthMm,
                currentDepth = stationDepthMm,
                solidSinkType = config.solidSinkType,
                isCustomIceBath = config.isCustomIceBath,
                customIceBathWidthMm = config.customIceBathWidthMm,
                onApply = { w, d, h ->
                    config.isWeldedSinkAdded = true
                    config.weldedSinkWidthMm = w
                    config.weldedSinkDepthMm = d
                    config.weldedSinkHeightMm = h

                    binding.btnWeldedSink.setButtonState(
                        "Сварная мойка: ${w}×${d}×${h} мм",
                        true
                    )

                    calculate()
                },
                onReset = {
                    config.isWeldedSinkAdded = false
                    config.weldedSinkWidthMm = 0
                    config.weldedSinkDepthMm = 0
                    config.weldedSinkHeightMm = 0

                    binding.btnWeldedSink.setButtonState(
                        "Сварная мойка",
                        false
                    )
                    calculate()
                }
            ).show(parentFragmentManager, "weldedSink")
        }

        binding.btnAddDripTray.setOnClickListener {
            if (!requireStationParameters()) return@setOnClickListener

            DripTrayBottomSheet(
                currentWidthMm = config.dripTrayWidthMm,
                currentDepthMm = config.dripTrayDepthMm,
                currentRinserCount = config.rinserCount,
                maxStationWidthMm = stationWidthMm,
                maxStationDepthMm = stationDepthMm,
                onApply = { widthMm, depthMm, rinserCount ->
                    config.isDripTrayAdded = true
                    config.dripTrayWidthMm = widthMm
                    config.dripTrayDepthMm = depthMm
                    config.rinserCount = rinserCount

                    updateButtonStates()
                    hideKeyboard()
                    calculate()
                },
                onReset = {
                    config.isDripTrayAdded = false
                    config.dripTrayWidthMm = 0
                    config.dripTrayDepthMm = 0
                    config.rinserCount = 0

                    updateButtonStates()
                    calculate()
                }
            ).show(parentFragmentManager, "dripTray")
        }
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

        binding.btnAddAdditionalPocket.setButtonState(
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

        binding.btnAddSolidSink.setButtonState(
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

        binding.btnAddShelfForBlender.setButtonState(
            title,
            isActive
        )
    }

    private fun setIceBathButtonActive(isActive: Boolean) {
        val displayW = if (isAdmin) {
            config.customIceBathWidthMm - 30
        } else {
            config.customIceBathWidthMm
        }

        val displayD = if (isAdmin) {
            config.customIceBathDepthMm - 30
        } else {
            config.customIceBathDepthMm
        }

        val title = if (isActive) {
            "Ванна для льда: ${displayW}×${displayD}×" +
                    "${config.customIceBathHeightMm} мм"
        } else {
            "Ванна для льда: по умолчанию"
        }

        binding.btnCustomIceBath.setButtonState(
            title,
            isActive
        )
    }


    // ── ViewModel ─────────────────────────────────────────



    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->

            when (state) {

                BudgetUiState.Idle -> {
                    binding.tvPipeResult.visibility = View.GONE
                }

                is BudgetUiState.Result -> {

                    // Отображаем результаты расчёта
                    renderResults(
                        result = state.calculationResult,
                        width = stationWidthMm,
                        depth = stationDepthMm
                    )

                    binding.tvPipeResult.text =
                        "Труба 25×25: ${DecimalFormat("0.##").format(state.pipeMeters)} мп"

                    binding.tvPipeResult.visibility =
                        if (isAdmin) View.VISIBLE else View.GONE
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
                binding.tvPipeResult.visibility = View.GONE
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
            isDripTrayAdded = config.isDripTrayAdded,
            dripTrayWidthMm = config.dripTrayWidthMm,
            dripTrayDepthMm = config.dripTrayDepthMm,
            rinserCount = config.rinserCount
        )

        viewModel.calculate(
            params = params,
            heightMm = height
        )
    }

    // ── Корзина ───────────────────────────────────────────

    private fun navigateToCart() {
        findNavController().popBackStack(
            R.id.calc_budget_fragment,
            true
        )

        val bottomNav = requireActivity()
            .findViewById<BottomNavigationView>(R.id.bottom_nav)

        bottomNav.selectedItemId = R.id.dest_cart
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
        if (editingItemId != null) {
            val name = editingItemName
                ?: "Станция ${width}×${depth}×${height} мм"

            viewLifecycleOwner.lifecycleScope.launch {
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
                    isDripTrayAdded = config.isDripTrayAdded,
                    dripTrayWidthMm = config.dripTrayWidthMm,
                    dripTrayDepthMm = config.dripTrayDepthMm,
                    rinserCount = config.rinserCount,
                    photoPaths = editingItemPhotoPaths

                )

                cartRepository.update(updatedItem)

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
            viewLifecycleOwner.lifecycleScope.launch {
                addToCartHelper.execute(
                    name = enteredName,
                    widthMm = width,
                    depthMm = depth,
                    heightMm = height,
                    steelType = steelType,
                    thicknessMm = thickness,
                    config = config,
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

        val editText = EditText(requireContext()).apply {
            hint = "Например: Барная станция №1"

            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_CAP_SENTENCES

            setSingleLine(true)
            setPadding(48, 32, 48, 16)

            editingItemName?.let { setText(it) }
        }

        AlertDialog.Builder(requireContext())
            .setTitle(
                if (editingItemId != null) {
                    "Изменить название"
                } else {
                    "Название станции"
                }
            )
            .setMessage("Введите название для сохранения в корзину")
            .setView(editText)
            .setPositiveButton(
                if (editingItemId != null) "Сохранить" else "Добавить"
            ) { dialog, _ ->
                var name = editText.text.toString().trim()

                if (name.isNotEmpty()) {
                    name = name.replaceFirstChar { it.uppercase() }
                }

                if (name.isEmpty()) {
                    onConfirm("Станция ${width}×${depth}×${height} мм")
                } else {
                    onConfirm(name)
                }

                dialog.dismiss()
            }
            .setNegativeButton("Отмена") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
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

        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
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

        binding.tvResult.text = formatted.totalWeight
        binding.tvWeightAisi304.text = formatted.aisi304
        binding.tvWeightAisi430.text = formatted.aisi430

        val plywoodAreaSqM = (width * depth) / 1_000_000.0

        binding.tvCountertopWeight.text =
            "${formatted.countertop}\nФанера: ${"%.2f".format(plywoodAreaSqM)} м²"

        binding.tvSinkWeight.text = formatted.sink
        binding.tvInsertWeight.text = formatted.insert
        binding.tvPartitionsWeight.text = formatted.partitions

        binding.tvPocketWeightAddition.visibility =
            if (config.pocketCount > 0) View.VISIBLE else View.GONE

        if (config.pocketCount > 0) {
            binding.tvPocketWeightAddition.text = formatted.pocket
        }

        binding.tvSolidSinkResult.visibility =
            if (config.solidSinkType != SolidSinkType.NONE) {
                View.VISIBLE
            } else {
                View.GONE
            }

        if (config.solidSinkType != SolidSinkType.NONE) {
            binding.tvSolidSinkResult.text =
                "Цельнотянутая мойка: ${config.solidSinkType.label} мм — 1 шт"
        }
// Сварная мойка — отдельный результат
        binding.tvWeldedSinkResult.visibility =
            if (config.isWeldedSinkAdded) View.VISIBLE else View.GONE

        if (config.isWeldedSinkAdded) {
            val dimensions =
                "${result.weldedSinkWidthMm}×" +
                        "${result.weldedSinkDepthMm}×" +
                        "${result.weldedSinkHeightMm} мм"

            binding.tvWeldedSinkResult.text =
                if (isAdmin) {
                    "Сварная мойка: $dimensions — " +
                            "${DecimalFormat("0.##").format(result.weldedSinkWeightKg)} кг"
                } else {
                    "Сварная мойка: $dimensions"
                }
        }
        binding.tvFaucetHolesResult.visibility =
            if (faucetHoleCount > 0) View.VISIBLE else View.GONE

        if (faucetHoleCount > 0) {
            binding.tvFaucetHolesResult.text = formatted.faucetHoles
        }

        binding.tvBackBoardResult.visibility =
            if (backBoardCount > 0) View.VISIBLE else View.GONE

        if (backBoardCount > 0) {
            binding.tvBackBoardResult.text = "Задний борт: $backBoardCount шт"
        }

        binding.tvAdjustableLegResult.text = "Регулируемая опора: 4 шт"
        binding.tvAdjustableLegResult.visibility =
            if (isAdmin) View.VISIBLE else View.GONE

        binding.tvBlenderShelfWeight.visibility =
            if (config.blenderShelfWidthMm > 0) View.VISIBLE else View.GONE

        if (config.blenderShelfWidthMm > 0) {
            binding.tvBlenderShelfWeight.text =
                "Полка для блендера:Ширина ${config.blenderShelfWidthMm} мм- " +
                        "${DecimalFormat("0.##").format(result.blenderShelfWeightKg)} кг"
        }

        showAllResults()
    }


    private fun hideAllResults() {
        listOf(
            binding.tvResult,
            binding.tvWeightAisi304,
            binding.tvWeightAisi430,
            binding.tvCountertopWeight,
            binding.tvPocketWeightAddition,
            binding.tvSinkWeight,
            binding.tvInsertWeight,
            binding.tvPartitionsWeight,
            binding.tvFaucetHolesResult,
            binding.tvBackBoardResult,
            binding.tvBlenderShelfWeight,
            binding.tvSolidSinkResult,
            binding.tvPipeResult,
            binding.btnAddToCart,
            binding.tvWeldedSinkResult,
        ).forEach { it.visibility = View.GONE }
    }


    private fun showAllResults() {
        if (isAdmin) {
            // Полное описание для администратора
            listOf(
                binding.tvResult,
                binding.tvWeightAisi304,
                binding.tvWeightAisi430,
                binding.tvCountertopWeight,
                binding.tvPocketWeightAddition,
                binding.tvSinkWeight,
                binding.tvInsertWeight,
                binding.tvPartitionsWeight,
                binding.tvFaucetHolesResult,
                binding.tvBackBoardResult,
                binding.tvAdjustableLegResult,
                binding.tvBlenderShelfWeight,
                binding.tvSolidSinkResult,
                binding.tvPipeResult,
                binding.btnAddToCart
            ).forEach { it.visibility = View.VISIBLE }
        } else {
            // Только общий вес и веса по маркам стали для пользователя
            listOf(
                binding.tvResult,
                binding.tvWeightAisi304,
                binding.tvWeightAisi430,
                binding.btnAddToCart
            ).forEach { it.visibility = View.VISIBLE }

            // Скрываем подробное описание
            listOf(
                binding.tvCountertopWeight,
                binding.tvPocketWeightAddition,
                binding.tvSinkWeight,
                binding.tvInsertWeight,
                binding.tvPartitionsWeight,
                binding.tvFaucetHolesResult,
                binding.tvBackBoardResult,
                binding.tvAdjustableLegResult,
                binding.tvBlenderShelfWeight,
                binding.tvSolidSinkResult,
                binding.tvPipeResult
            ).forEach { it.visibility = View.GONE }
        }
        // Сварная мойка отображается только администратору
        binding.tvWeldedSinkResult.visibility =
            if (isAdmin && config.isWeldedSinkAdded) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }


    private fun showError(message: String) {
        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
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
        binding.spFaucetHoles.setSelection(viewModel.faucetHoleCount)
        binding.spBackBoard.setSelection(viewModel.backBoardCount)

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

        // Каплесборник и ринзеры
        config.isDripTrayAdded = item.isDripTrayAdded
        config.dripTrayWidthMm = item.dripTrayWidthMm
        config.dripTrayDepthMm = item.dripTrayDepthMm
        config.rinserCount = item.rinserCount

        updateButtonStates()
        binding.btnAddToCart.text = "Сохранить изменения"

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

        binding.btnWeldedSink.setButtonState(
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
        val isActive = config.isDripTrayAdded
        val title = if (isActive) {
            buildString {
                append("Каплесборник: ${config.dripTrayWidthMm}×${config.dripTrayDepthMm} мм")
                if (config.rinserCount > 0) append(" · ринзеров: ${config.rinserCount}")
            }
        } else {
            "Добавить каплесборник"
        }
        binding.btnAddDripTray.setButtonState(title, isActive)
    }

    private fun updateStationParametersButton() {
        if (isStationParametersApplied) {
            binding.btnStationParameters.setStationParameters(
                stationWidthMm,
                stationDepthMm,
                stationHeightMm
            )
        } else {
            binding.btnStationParameters.resetStationParameters()
        }
    }
}
