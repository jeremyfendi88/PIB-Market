package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.DesignServices
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.PibMarketDatabase
import com.example.data.local.SessionPreferences
import com.example.data.repository.MarketplaceRepository
import com.example.data.repository.PlaceholderAiRepository
import com.example.model.ListingType
import com.example.model.UserProfile
import com.example.ui.components.BottomTab
import com.example.ui.components.PibBottomNavigationBar
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ListingEditorDialog
import com.example.ui.screens.MyOrdersScreen
import com.example.ui.screens.MyStoreScreen
import com.example.ui.screens.OrderConfirmationScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedItemsScreen
import com.example.ui.screens.SellerDashboardScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StoreDetailScreen
import com.example.ui.screens.StoreEditorDialog
import com.example.ui.theme.Lavender
import com.example.ui.theme.PIBMarketTheme
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftLavenderBorder
import com.example.viewmodel.AuthSessionState
import com.example.viewmodel.PibMarketViewModel

object Routes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val MY_STORE = "my_store"
    const val PROFILE = "profile"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val STORE_DETAIL = "store/{storeId}"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val ORDER_CONFIRMATION = "order_confirmation/{orderId}"
    const val ORDER_TRACKING = "order_tracking/{orderId}"
    const val MY_ORDERS = "my_orders"
    const val SAVED_ITEMS = "saved_items"
    const val SELLER_DASHBOARD = "seller_dashboard"
    const val AI_ASSISTANT = "ai_assistant"

    fun productDetail(id: String) = "product/$id"
    fun storeDetail(id: String) = "store/$id"
    fun orderConfirmation(id: String) = "order_confirmation/$id"
    fun orderTracking(id: String) = "order_tracking/$id"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = PibMarketDatabase.getInstance(applicationContext)
        val repository = MarketplaceRepository(db)
        val prefs = SessionPreferences(applicationContext)
        val aiRepository = PlaceholderAiRepository()

        setContent {
            val viewModel: PibMarketViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return PibMarketViewModel(repository, prefs, aiRepository) as T
                    }
                }
            )

            val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()
            val authState by viewModel.authState.collectAsStateWithLifecycle()
            val authError by viewModel.authError.collectAsStateWithLifecycle()
            val authNotice by viewModel.authNotice.collectAsStateWithLifecycle()
            val rememberedEmail by viewModel.rememberedEmail.collectAsStateWithLifecycle()
            val rememberMe by viewModel.rememberMe.collectAsStateWithLifecycle()

            PIBMarketTheme(darkTheme = darkMode) {
                when (val session = authState) {
                    AuthSessionState.Splash -> SplashScreen()
                    AuthSessionState.Unauthenticated -> {
                        AuthScreen(
                            rememberedEmail = rememberedEmail,
                            initialRememberMe = rememberMe,
                            errorMessage = authError,
                            noticeMessage = authNotice,
                            onLogin = viewModel::login,
                            onRegister = viewModel::register,
                            onForgotPassword = viewModel::requestPasswordReset,
                            onContinueAsGuest = viewModel::continueAsGuest,
                            onClearMessages = viewModel::clearAuthMessages
                        )
                    }
                    is AuthSessionState.Authenticated -> {
                        PibMarketMainShell(
                            user = session.user,
                            darkMode = darkMode,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PibMarketMainShell(
    user: UserProfile,
    darkMode: Boolean,
    viewModel: PibMarketViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val products by viewModel.products.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val stores by viewModel.stores.collectAsStateWithLifecycle()
    val myStore by viewModel.myStore.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val cartEntries by viewModel.cartEntries.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val shippingAddress by viewModel.shippingAddress.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val discoverFilter by viewModel.discoverFilter.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val buyNowItems by viewModel.buyNowItems.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    var showCenterAddMenu by remember { mutableStateOf(false) }
    var quickAddListingType by remember { mutableStateOf<ListingType?>(null) }
    var showQuickCreateStore by remember { mutableStateOf(false) }

    val topLevelRoutes = remember {
        setOf(BottomTab.HOME.route, BottomTab.DISCOVER.route, BottomTab.MY_STORE.route, BottomTab.PROFILE.route)
    }
    val showBottomBar = currentRoute in topLevelRoutes
    val totalCartCount = remember(cartEntries) { cartEntries.sumOf { it.quantity } }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                PibBottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigateTab = ::navigateTopLevel,
                    onCenterAddClick = { showCenterAddMenu = true }
                )
            }
        }
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    user = user,
                    products = products,
                    stores = stores,
                    favorites = favorites,
                    cartCount = totalCartCount,
                    searchQuery = searchQuery,
                    onSearchChange = viewModel::setSearchQuery,
                    onSearchSubmit = { navigateTopLevel(Routes.DISCOVER) },
                    onOpenFilterDiscover = { filter ->
                        viewModel.setDiscoverFilter(filter)
                        navigateTopLevel(Routes.DISCOVER)
                    },
                    onProductClick = { id -> navController.navigate(Routes.productDetail(id)) },
                    onStoreClick = { id -> navController.navigate(Routes.storeDetail(id)) },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onAddToCart = { viewModel.addToCart(it, 1) },
                    onOpenCart = { navController.navigate(Routes.CART) },
                    onOpenProfile = { navigateTopLevel(Routes.PROFILE) },
                    onOpenAiAssistant = { navController.navigate(Routes.AI_ASSISTANT) }
                )
            }

            composable(Routes.DISCOVER) {
                DiscoverScreen(
                    searchQuery = searchQuery,
                    activeFilter = discoverFilter,
                    activeCategory = selectedCategory,
                    sortOption = sortOption,
                    filteredProducts = filteredProducts,
                    stores = stores,
                    favorites = favorites,
                    cartCount = totalCartCount,
                    onSearchChange = viewModel::setSearchQuery,
                    onFilterChange = viewModel::setDiscoverFilter,
                    onCategoryChange = viewModel::setSelectedCategory,
                    onSortChange = viewModel::setSortOption,
                    onProductClick = { id -> navController.navigate(Routes.productDetail(id)) },
                    onStoreClick = { id -> navController.navigate(Routes.storeDetail(id)) },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onAddToCart = { viewModel.addToCart(it, 1) },
                    onOpenCart = { navController.navigate(Routes.CART) }
                )
            }

            composable(
                route = Routes.PRODUCT_DETAIL,
                arguments = listOf(navArgument("productId") { type = NavType.StringType })
            ) { entry ->
                val productId = entry.arguments?.getString("productId") ?: ""
                val product = products.firstOrNull { it.id == productId }
                if (product != null) {
                    val reviews by viewModel.observeReviews(product.id).collectAsStateWithLifecycle(emptyList())
                    ProductDetailScreen(
                        product = product,
                        reviews = reviews,
                        isFavorite = favorites.contains(product.id),
                        cartCount = totalCartCount,
                        onBack = { navController.popBackStack() },
                        onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                        onVisitStore = { storeId -> navController.navigate(Routes.storeDetail(storeId)) },
                        onAddToCart = { qty -> viewModel.addToCart(product, qty) },
                        onBuyNow = { qty ->
                            viewModel.prepareBuyNow(product, qty)
                            navController.navigate(Routes.CHECKOUT)
                        },
                        onOpenCart = { navController.navigate(Routes.CART) },
                        onSubmitReview = { rating, comment -> viewModel.submitReview(product.id, rating, comment) }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Product not found")
                    }
                }
            }

            composable(
                route = Routes.STORE_DETAIL,
                arguments = listOf(navArgument("storeId") { type = NavType.StringType })
            ) { entry ->
                val storeId = entry.arguments?.getString("storeId") ?: ""
                val store = stores.firstOrNull { it.id == storeId }
                if (store != null) {
                    val storeProducts = remember(products, storeId) {
                        products.filter { it.storeId == storeId }
                    }
                    StoreDetailScreen(
                        store = store,
                        storeProducts = storeProducts,
                        favorites = favorites,
                        onBack = { navController.popBackStack() },
                        onProductClick = { id -> navController.navigate(Routes.productDetail(id)) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onAddToCart = { viewModel.addToCart(it, 1) }
                    )
                }
            }

            composable(Routes.CART) {
                CartScreen(
                    cartEntries = cartEntries,
                    onBack = { navController.popBackStack() },
                    onToggleSelect = viewModel::toggleCartSelection,
                    onToggleSelectAll = viewModel::setAllCartSelected,
                    onUpdateQuantity = viewModel::updateCartQuantity,
                    onRemoveItem = viewModel::removeCartItem,
                    onCheckout = {
                        viewModel.clearBuyNow()
                        navController.navigate(Routes.CHECKOUT)
                    },
                    onExploreClick = {
                        navController.popBackStack()
                        navigateTopLevel(Routes.DISCOVER)
                    }
                )
            }

            composable(Routes.CHECKOUT) {
                val checkoutItems = buyNowItems ?: cartEntries.filter { it.isSelected }
                CheckoutScreen(
                    items = checkoutItems,
                    shippingAddress = shippingAddress,
                    onBack = {
                        viewModel.clearBuyNow()
                        navController.popBackStack()
                    },
                    onUpdateAddress = viewModel::updateShippingAddress,
                    onPlaceOrder = { method ->
                        viewModel.placeOrder(method) { order ->
                            navController.navigate(Routes.orderConfirmation(order.id)) {
                                popUpTo(Routes.HOME)
                            }
                        }
                    }
                )
            }

            composable(
                route = Routes.ORDER_CONFIRMATION,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId") ?: ""
                val order = orders.firstOrNull { it.id == orderId }
                if (order != null) {
                    OrderConfirmationScreen(
                        order = order,
                        onTrackOrder = { id ->
                            navController.navigate(Routes.orderTracking(id)) {
                                popUpTo(Routes.HOME)
                            }
                        },
                        onBackHome = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) { inclusive = true }
                            }
                        }
                    )
                }
            }

            composable(
                route = Routes.ORDER_TRACKING,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId") ?: ""
                val order = orders.firstOrNull { it.id == orderId } ?: orders.firstOrNull()
                if (order != null) {
                    OrderTrackingScreen(
                        order = order,
                        onBack = { navController.popBackStack() },
                        onAdvanceStatus = { viewModel.advanceOrderStatus(order) }
                    )
                }
            }

            composable(Routes.MY_STORE) {
                val myProducts = remember(products, myStore) {
                    val sid = myStore?.id ?: return@remember emptyList()
                    products.filter { it.storeId == sid }
                }
                MyStoreScreen(
                    myStore = myStore,
                    myProducts = myProducts,
                    orders = orders,
                    onCreateOrUpdateStore = viewModel::createOrUpdateMyStore,
                    onUpsertListing = viewModel::upsertStoreListing,
                    onDeleteProduct = viewModel::deleteProduct,
                    onUpdateStock = viewModel::updateProductStock,
                    onOpenSellerDashboard = { navController.navigate(Routes.SELLER_DASHBOARD) },
                    onOpenOrderTracking = { id -> navController.navigate(Routes.orderTracking(id)) }
                )
            }

            composable(Routes.SELLER_DASHBOARD) {
                SellerDashboardScreen(
                    products = products,
                    orders = orders,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    user = user,
                    darkMode = darkMode,
                    ordersCount = orders.size,
                    savedCount = favorites.size,
                    onToggleDarkMode = viewModel::setDarkMode,
                    onOpenMyOrders = { navController.navigate(Routes.MY_ORDERS) },
                    onOpenMyStore = { navigateTopLevel(Routes.MY_STORE) },
                    onOpenSellerDashboard = { navController.navigate(Routes.SELLER_DASHBOARD) },
                    onOpenSavedItems = { navController.navigate(Routes.SAVED_ITEMS) },
                    onLogout = viewModel::logout
                )
            }

            composable(Routes.MY_ORDERS) {
                MyOrdersScreen(
                    orders = orders,
                    onBack = { navController.popBackStack() },
                    onTrackOrder = { id -> navController.navigate(Routes.orderTracking(id)) }
                )
            }

            composable(Routes.SAVED_ITEMS) {
                val savedProducts = remember(products, favorites) {
                    products.filter { favorites.contains(it.id) }
                }
                SavedItemsScreen(
                    savedProducts = savedProducts,
                    favorites = favorites,
                    onBack = { navController.popBackStack() },
                    onProductClick = { id -> navController.navigate(Routes.productDetail(id)) },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onAddToCart = { viewModel.addToCart(it, 1) }
                )
            }

            composable(Routes.AI_ASSISTANT) {
                AiAssistantScreen(
                    aiState = aiState,
                    requiresFirebase = viewModel.aiRequiresFirebase,
                    onBack = { navController.popBackStack() },
                    onAsk = viewModel::askAiAssistant
                )
            }
        }
    }

    if (showCenterAddMenu) {
        ModalBottomSheet(
            onDismissRequest = { showCenterAddMenu = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Quick Create on PIBMarket",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Launch a product, offer a campus service, or open your student venture.",
                    style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                )
                Spacer(modifier = Modifier.height(4.dp))

                AddMenuOptionRow(
                    icon = Icons.Filled.Inventory2,
                    title = "Add Product",
                    subtitle = "List snacks, merch, stationery, or crafts",
                    testTag = "add_menu_product",
                    onClick = {
                        showCenterAddMenu = false
                        quickAddListingType = ListingType.PRODUCT
                    }
                )
                AddMenuOptionRow(
                    icon = Icons.Filled.DesignServices,
                    title = "Add Service",
                    subtitle = "Offer design, photography, editing, or tutoring",
                    testTag = "add_menu_service",
                    onClick = {
                        showCenterAddMenu = false
                        quickAddListingType = ListingType.SERVICE
                    }
                )
                AddMenuOptionRow(
                    icon = Icons.Filled.AddBusiness,
                    title = if (myStore == null) "Create Store" else "Manage My Store",
                    subtitle = "Set up your storefront name, logo & campus location",
                    testTag = "add_menu_create_store",
                    onClick = {
                        showCenterAddMenu = false
                        showQuickCreateStore = true
                    }
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    quickAddListingType?.let { listingType ->
        ListingEditorDialog(
            existing = null,
            defaultType = listingType,
            onDismiss = { quickAddListingType = null },
            onSave = { title, type, cat, price, origPrice, desc, stock, key, customUri ->
                viewModel.upsertStoreListing(null, title, type, cat, price, origPrice, desc, stock, key, customUri)
                quickAddListingType = null
                navigateTopLevel(Routes.MY_STORE)
            }
        )
    }

    if (showQuickCreateStore) {
        StoreEditorDialog(
            existing = myStore,
            onDismiss = { showQuickCreateStore = false },
            onSave = { name, desc, tag, loc, phone, logoUri ->
                viewModel.createOrUpdateMyStore(name, desc, tag, loc, phone, logoUri)
                showQuickCreateStore = false
                navigateTopLevel(Routes.MY_STORE)
            }
        )
    }
}

@Composable
private fun AddMenuOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = Lavender, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = PrimaryPurple)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText))
            }
        }
    }
}
