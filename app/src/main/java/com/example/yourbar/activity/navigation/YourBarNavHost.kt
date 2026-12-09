package com.example.yourbar.activity.navigation

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.yourbar.R
import com.example.yourbar.activity.MainActivity
import com.example.yourbar.budget.presentation.compose.BudgetCalculatorController
import com.example.yourbar.budget.presentation.compose.StationDetailsScreen
import com.example.yourbar.budget.presentation.viewmodel.BudgetCalculatorViewModel
import com.example.yourbar.budget.presentation.viewmodel.StationDetailsViewModel
import com.example.yourbar.cart.domain.CartItem
import com.example.yourbar.cart.domain.model.StationPhotoLimits
import com.example.yourbar.cart.presentation.compose.AssemblyScreen
import com.example.yourbar.cart.presentation.compose.CalculatorUnderDevelopmentScreen
import com.example.yourbar.cart.presentation.compose.CartItemList
import com.example.yourbar.cart.presentation.compose.CartScreen
import com.example.yourbar.cart.presentation.compose.StationCategoryScreen
import com.example.yourbar.cart.presentation.compose.UserStationDetailsController
import com.example.yourbar.cart.presentation.navigation.CartItemParcel
import com.example.yourbar.cart.presentation.navigation.toDomain
import com.example.yourbar.cart.presentation.navigation.toParcel
import com.example.yourbar.cart.presentation.viewmodel.CartViewModel
import com.example.yourbar.cart.presentation.viewmodel.UserStationDetailsViewModel
import com.example.yourbar.core.theme.ThemeManager
import com.example.yourbar.price.presentation.compose.PriceScreen
import com.example.yourbar.price.presentation.viewmodel.PriceViewModel
import com.example.yourbar.profile.presentation.ProfileScreen
import com.example.yourbar.profile.presentation.viewmodel.ProfileViewModel
import com.example.yourbar.utils.Constants
import com.example.yourbar.workprice.presentation.compose.WorkPriceScreen
import com.example.yourbar.workprice.presentation.viewmodel.WorkPriceViewModel

@Composable
internal fun YourBarNavHost(activity: AppCompatActivity, isAdmin: Boolean) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val screen = AppRoute.fromPattern(backStack?.destination?.route)
    var lastTab by rememberSaveable { mutableStateOf(BottomTab.Assembly.name) }
    val selected = selectedBottomTab(screen?.key, BottomTab.valueOf(lastTab), isAdmin)
    LaunchedEffect(selected) { lastTab = selected.name }
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val showBar = !hideBottomBarFor(screen?.key)

    Scaffold(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(
            WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
        ),
        containerColor = colorResource(R.color.surface_background),
        contentWindowInsets = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom),
        bottomBar = {
            // IME changes hide the bar immediately; navigation retains the original 250 ms slide.
            if (!keyboardVisible) {
                AnimatedVisibility(
                    visible = showBar,
                    enter = slideInVertically(tween(250)) { it },
                    exit = slideOutVertically(tween(250)) { it }
                ) {
                    OriginalBottomBar(isAdmin, selected, { navController.openBottomTab(it, isAdmin) },
                        Modifier.background(colorResource(R.color.surface)).navigationBarsPadding())
                }
            }
        },
        content = { padding ->
            NavHost(
                navController = navController,
                startDestination = AppRoute.Assembly.path,
                route = "yourbar-main",
                modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
                enterTransition = { fadeIn(tween(250)) },
                exitTransition = { fadeOut(tween(250)) },
                popEnterTransition = { fadeIn(tween(250)) },
                popExitTransition = { fadeOut(tween(250)) }
            ) {
                composable(AppRoute.Assembly.path) {
                    AssemblyScreen { key -> navController.navigate(AppRoute.fromKey(key).destination()) }
                }
                composable(AppRoute.Cart.path) { entry -> CartRoute(entry, isAdmin, navController) }
                composable(AppRoute.Profile.path) { entry -> ProfileRoute(entry, isAdmin, activity) }
                if (isAdmin) {
                    composable(AppRoute.Price.path) { entry ->
                        val model = routeViewModel<PriceViewModel>(entry)
                        val prices by model.prices.collectAsStateWithLifecycle()
                        PriceScreen(prices, model::save)
                    }
                    composable(AppRoute.WorkPrice.path) { entry ->
                        val model = routeViewModel<WorkPriceViewModel>(entry)
                        val welding by model.weldingPrices.collectAsStateWithLifecycle(initialValue = emptyList())
                        val locksmith by model.locksmithPrices.collectAsStateWithLifecycle(initialValue = emptyList())
                        WorkPriceScreen(welding, locksmith, model::updatePrice)
                    }
                    stationDestination(AppRoute.AdminDetails) { entry -> AdminDetailsRoute(entry, navController) }
                }
                categoryDestination(AppRoute.Budget, R.string.budget, R.drawable.budget_station, AppRoute.CalculateBudget, navController)
                categoryDestination(AppRoute.Premium, R.string.premium, R.drawable.img_premium, AppRoute.CalculatePremium, navController)
                categoryDestination(AppRoute.Perfectum, R.string.perfectum, R.drawable.img_perfectum, AppRoute.CalculatePerfectum, navController)
                categoryDestination(AppRoute.Exclusive, R.string.exclusive, R.drawable.img_exclusive, AppRoute.CalculateExclusive, navController)
                stationDestination(AppRoute.CalculateBudget) { entry -> BudgetRoute(entry, activity, isAdmin, navController) }
                composable(AppRoute.CalculatePremium.path) { CalculatorUnderDevelopmentScreen() }
                composable(AppRoute.CalculatePerfectum.path) { CalculatorUnderDevelopmentScreen() }
                composable(AppRoute.CalculateExclusive.path) { CalculatorUnderDevelopmentScreen() }
                stationDestination(AppRoute.UserDetails) { entry -> UserDetailsRoute(entry, activity, navController) }
            }
        }
    )
}

private fun NavGraphBuilder.stationDestination(route: AppRoute, content: @Composable (NavBackStackEntry) -> Unit) {
    composable(route.pattern, arguments = listOf(navArgument(STATION_ARG) {
        type = NavType.StringType
        nullable = true
        defaultValue = null
    })) { entry -> content(entry) }
}

private fun NavGraphBuilder.categoryDestination(route: AppRoute, title: Int, image: Int,
    calculator: AppRoute, navController: NavHostController) {
    composable(route.path) {
        StationCategoryScreen(title, image, { navController.navigate(calculator.destination()) }, 16.dp)
    }
}

/** Navigation decodes the query argument; the JSON is the original CartItemParcel format. */
private fun NavBackStackEntry.station(): CartItem? = runCatching {
    (savedStateHandle.get<String>(STATION_ARG) ?: arguments?.getString(STATION_ARG))
        ?.let { CartItemParcel(it).toDomain() }
}.getOrNull()

@Composable
private fun CartRoute(entry: NavBackStackEntry, isAdmin: Boolean, navController: NavHostController) {
    val model = routeViewModel<CartViewModel>(entry)
    val state by model.uiState.collectAsStateWithLifecycle()
    CartScreen(state, model::setMarkupPercent, model::setDiscountPercent, model::clearCart) { modifier ->
        CartItemList(state.items, isAdmin,
            onOpen = { item ->
                val route = if (isAdmin) AppRoute.AdminDetails else AppRoute.UserDetails
                navController.navigate(route.destination(item))
            },
            onEdit = { item -> navController.navigate(AppRoute.CalculateBudget.destination(item)) },
            onRemove = model::removeItem, modifier = modifier)
    }
}

@Composable
private fun ProfileRoute(entry: NavBackStackEntry, isAdmin: Boolean, activity: AppCompatActivity) {
    val model = routeViewModel<ProfileViewModel>(entry)
    val state by model.uiState.collectAsStateWithLifecycle()
    var resumeCount by remember { mutableIntStateOf(0) }
    DisposableEffect(entry, model) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) { model.refresh(); resumeCount++ }
        }
        entry.lifecycle.addObserver(observer)
        onDispose { entry.lifecycle.removeObserver(observer) }
    }
    fun toast(message: String) = Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
    fun openMain(admin: Boolean) {
        activity.startActivity(Intent(activity, MainActivity::class.java).apply {
            putExtra(Constants.EXTRA_IS_ADMIN, admin)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            if (!admin) flags = flags or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        activity.finish()
    }
    ProfileScreen(state, isAdmin, ThemeManager.getSelectedTheme(activity),
        { ThemeManager.setTheme(activity, it) },
        { name, password -> model.save(name, password); toast("Профиль сохранён") },
        { model.logout(); toast("Профиль сброшен") },
        { password -> if (model.isAdminPasswordValid(password)) openMain(true) else toast("Неверный пароль") },
        { openMain(false) }, ::toast, resumeCount)
}

@Composable
private fun BudgetRoute(entry: NavBackStackEntry, activity: AppCompatActivity, isAdmin: Boolean, navController: NavHostController) {
    val model = routeViewModel<BudgetCalculatorViewModel>(entry)
    val scope = rememberCoroutineScope()
    val controller = remember(entry, model, activity) {
        BudgetCalculatorController(activity, entry, model, isAdmin, scope) { navController.openCartFromBottomBar() }
    }
    DisposableEffect(controller) {
        controller.start(entry.station())
        onDispose { controller.close() }
    }
    controller.Render()
}

@Composable
private fun AdminDetailsRoute(entry: NavBackStackEntry, navController: NavHostController) {
    val item = remember(entry) { entry.station() }
    val model = routeViewModel<StationDetailsViewModel>(entry)
    if (item == null) {
        LaunchedEffect(entry) { navController.popBackStack() }
        return
    }
    LaunchedEffect(model, item) { model.load(item, true) }
    val parts by model.parts.collectAsStateWithLifecycle()
    StationDetailsScreen(item, true, parts)
}

@Composable
private fun UserDetailsRoute(entry: NavBackStackEntry, activity: AppCompatActivity, navController: NavHostController) {
    val item = remember(entry) { entry.station() }
    if (item == null) {
        LaunchedEffect(entry) { navController.popBackStack() }
        return
    }
    val model = routeViewModel<UserStationDetailsViewModel>(entry)
    val scope = rememberCoroutineScope()
    val controller = remember(entry, model, activity) {
        UserStationDetailsController(activity, model, item, scope) { updated ->
            if (entry.lifecycle.currentState != Lifecycle.State.DESTROYED) {
                entry.savedStateHandle[STATION_ARG] = updated.toParcel().json
            }
        }
    }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(StationPhotoLimits.MAX_PHOTOS_PER_STATION),
        controller::handleSelectedPhotos
    )
    DisposableEffect(controller, entry) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) controller.onResume()
        }
        entry.lifecycle.addObserver(observer)
        onDispose {
            entry.lifecycle.removeObserver(observer)
            controller.close()
        }
    }
    controller.Render { request -> picker.launch(request) }
}
