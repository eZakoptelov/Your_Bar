package com.example.yourbar.budget.presentation.compose

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal enum class BudgetAction(val initialTitle: String) {
    StationParameters("Параметры барной станции"),
    AddShelfForBlender("Добавить полку для блендера"),
    AddAdditionalPocket("Добавить навесной карман"),
    AddSolidSink("Добавить цельнотянутую мойку"),
    CustomIceBath("Ванна для льда: по умолчанию"),
    WeldedSink("Сварная мойка"),
    AddSinkWithRecess("Добавить мойку с обнижением"),
    AddSlopedSinkWithRinser("Добавить мойку со скосом + ринзер"),
    AddSlopedRecessedSinkWithRinser("Добавить мойку со скосом и обнижением + ринзер"),
    AddWasteHole("Добавить отверстие для мусора"),
    AddDripTray("Добавить каплесборник"),
    AddDrawer("Добавить ящик"),
    AddDoor("Добавить дверь(и)"),
    AddWasteHopper("Добавить бункер для мусора"),
    AddSwingDoor("Добавить маятниковую створку"),
    AddKnockBox("Добавить встроенный нок-бокс"),
    AddCountertopHole("Добавить отверстие в столешнице"),
    AddGlassDispenser("Добавить диспенсер для стаканов"),
    AddCustomElements("Добавить нестандартные элементы"),
    AddPlinth("Добавить цоколь"),
    AddToCart("Добавить в корзину")
}

internal enum class BudgetResult(val initialText: String, val topMargin: Int, val bold: Boolean = false) {
    Result("Общий вес: — кг", 10, true),
    WeightAisi304("Aisi 304: — кг", 4, true),
    WeightAisi430("Aisi 430: — кг", 4, true),
    CountertopWeight("Столешница: — кг", 26, false),
    PocketWeightAddition("Карман для бутылок: — кг", 8, false),
    SinkWeight("Корпус мойки: — кг", 8, false),
    SolidSinkResult("Цельнотянутая мойка: —", 8, false),
    WeldedSinkResult("Сварная мойка: —", 8, false),
    InsertWeight("Перфорированная вставка: — кг", 8, false),
    PartitionsWeight("Съёмные перегородки: — кг", 8, false),
    FaucetHolesResult("Отверстия для смесителя: — шт", 8, false),
    BackBoardResult("Задний борт: — шт", 8, false),
    AdjustableLegResult("Регулируемая опора: — шт", 8, false),
    BlenderShelfWeight("Полка для блендера: — кг", 8, false),
    PipeResult("Труба 25×25: — мп", 8, false)
}

/** Observable presentation state; calculations and configuration remain in the existing ViewModel. */
internal class BudgetButtonState(initialTitle: String) {
    var title by mutableStateOf(initialTitle)
        private set
    // null = the untouched XML appearance; non-null = original setButtonState appearance.
    var active by mutableStateOf<Boolean?>(null)
        private set

    fun setButtonState(title: String, isActive: Boolean) {
        this.title = title
        active = isActive
    }

    fun setStationParameters(width: Int, depth: Int, height: Int) {
        setButtonState("Параметры барной станции\n$width × $depth × $height мм", true)
    }

    fun resetStationParameters() {
        setButtonState("Параметры барной станции", false)
    }
}

internal class BudgetResultState(initialText: String) {
    var text by mutableStateOf(initialText)
    var visible by mutableStateOf(false)
}

internal class BudgetScreenState {
    private val buttons = BudgetAction.entries.associateWith { BudgetButtonState(it.initialTitle) }
    private val results = BudgetResult.entries.associateWith { BudgetResultState(it.initialText) }
    val save = BudgetResultState(BudgetAction.AddToCart.initialTitle)
    var faucetHoles by mutableStateOf(0)
    var backBoards by mutableStateOf(0)

    fun button(action: BudgetAction): BudgetButtonState = buttons.getValue(action)
    fun result(result: BudgetResult): BudgetResultState = results.getValue(result)
}
