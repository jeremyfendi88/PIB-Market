package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SessionPreferences
import com.example.data.repository.AiRepository
import com.example.data.repository.MarketplaceRepository
import com.example.model.AccountType
import com.example.model.CartEntry
import com.example.model.DiscoverFilter
import com.example.model.ListingType
import com.example.model.MarketplaceItem
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.ProductCategory
import com.example.model.ReviewItem
import com.example.model.ShippingAddress
import com.example.model.SortOption
import com.example.model.StoreInfo
import com.example.model.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthSessionState {
    data object Splash : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class Authenticated(val user: UserProfile) : AuthSessionState
}

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Success(val answer: String) : AiResponseState
    data class Error(val message: String) : AiResponseState
}

class PibMarketViewModel(
    private val repository: MarketplaceRepository,
    private val prefs: SessionPreferences,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthSessionState>(AuthSessionState.Splash)
    val authState: StateFlow<AuthSessionState> = _authState.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authNotice = MutableStateFlow<String?>(null)
    val authNotice: StateFlow<String?> = _authNotice.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _discoverFilter = MutableStateFlow(DiscoverFilter.FOR_YOU)
    val discoverFilter: StateFlow<DiscoverFilter> = _discoverFilter.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ProductCategory.ALL)
    val selectedCategory: StateFlow<ProductCategory> = _selectedCategory.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.POPULAR)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _buyNowItems = MutableStateFlow<List<CartEntry>?>(null)
    val buyNowItems: StateFlow<List<CartEntry>?> = _buyNowItems.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _aiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val aiState: StateFlow<AiResponseState> = _aiState.asStateFlow()

    val aiRequiresFirebase: Boolean get() = aiRepository.requiresFirebaseSetup

    val products: StateFlow<List<MarketplaceItem>> = repository.observeProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stores: StateFlow<List<StoreInfo>> = repository.observeStores()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<Set<String>> = repository.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val cartEntries: StateFlow<List<CartEntry>> = repository.observeCartEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderRecord>> = repository.observeOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shippingAddress: StateFlow<ShippingAddress> = prefs.shippingAddress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShippingAddress())

    val rememberedEmail: StateFlow<String> = prefs.rememberedEmail
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "student@pib.ac.id")

    val rememberMe: StateFlow<Boolean> = prefs.rememberMe
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val darkMode: StateFlow<Boolean> = prefs.darkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val filteredProducts: StateFlow<List<MarketplaceItem>> = combine(
        products,
        searchQuery,
        discoverFilter,
        selectedCategory,
        sortOption
    ) { items, query, filter, category, sort ->
        val q = query.trim().lowercase()
        val base = items.filter { item ->
            val matchesQuery = q.isBlank() ||
                item.title.lowercase().contains(q) ||
                item.sellerName.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.category.label.lowercase().contains(q)

            val matchesFilter = when (filter) {
                DiscoverFilter.FOR_YOU -> true
                DiscoverFilter.PRODUCTS -> item.listingType == ListingType.PRODUCT
                DiscoverFilter.SERVICES -> item.listingType == ListingType.SERVICE
                DiscoverFilter.DEALS -> item.isDeal || item.discountPercent > 0
                DiscoverFilter.STORES -> true
            }

            val matchesCategory = category == ProductCategory.ALL || item.category == category
            matchesQuery && matchesFilter && matchesCategory
        }

        when (sort) {
            SortOption.POPULAR -> base.sortedByDescending { it.rating * 100 + it.reviewCount }
            SortOption.NEW_ARRIVALS -> base.sortedByDescending { (if (it.isNewArrival) 1_000_000_000_000L else 0L) + it.createdAtMillis }
            SortOption.BEST_SELLERS -> base.sortedByDescending { it.soldCount }
            SortOption.PRICE_LOW_HIGH -> base.sortedBy { it.price }
            SortOption.PRICE_HIGH_LOW -> base.sortedByDescending { it.price }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myStore: StateFlow<StoreInfo?> = combine(authState, stores) { session, allStores ->
        val uid = (session as? AuthSessionState.Authenticated)?.user?.id ?: return@combine null
        allStores.firstOrNull { it.ownerId == uid }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            repository.initialize()
            delay(1100L)
            val isGuest = prefs.isGuest.first()
            val savedUid = prefs.loggedInUserId.first()
            if (isGuest) {
                _authState.value = AuthSessionState.Authenticated(guestProfile())
            } else if (!savedUid.isNullOrBlank()) {
                val user = repository.getUserById(savedUid)
                if (user != null) {
                    _authState.value = AuthSessionState.Authenticated(user)
                } else {
                    _authState.value = AuthSessionState.Unauthenticated
                }
            } else {
                _authState.value = AuthSessionState.Unauthenticated
            }
        }
    }

    private fun guestProfile() = UserProfile(
        id = "guest_pib",
        fullName = "Campus Guest",
        username = "@pibguest",
        studentId = "GUEST-PIB",
        email = "guest@pib.ac.id",
        phone = "+62 812-0000-0000",
        accountType = AccountType.GUEST,
        isGuest = true,
        memberBadge = "Guest Visitor"
    )

    fun currentUser(): UserProfile? = (_authState.value as? AuthSessionState.Authenticated)?.user

    fun clearAuthMessages() {
        _authError.value = null
        _authNotice.value = null
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun login(email: String, password: String, remember: Boolean) {
        clearAuthMessages()
        if (email.isBlank() || !email.contains("@")) {
            _authError.value = "Please enter a valid campus or personal email address."
            return
        }
        if (password.length < 6) {
            _authError.value = "Password must be at least 6 characters."
            return
        }
        viewModelScope.launch {
            val result = repository.login(email, password)
            result.onSuccess { user ->
                prefs.setRememberMe(remember, email.trim())
                prefs.saveSession(user.id, isGuest = false, rememberEmail = if (remember) email.trim() else null)
                _authState.value = AuthSessionState.Authenticated(user)
            }.onFailure { err ->
                _authError.value = err.message ?: "Unable to sign in."
            }
        }
    }

    fun register(
        fullName: String,
        studentId: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String,
        accountType: AccountType
    ) {
        clearAuthMessages()
        when {
            fullName.trim().length < 3 -> {
                _authError.value = "Full name must be at least 3 characters."
                return
            }
            studentId.trim().length < 4 -> {
                _authError.value = "Please enter your Student ID / NIM or Staff ID."
                return
            }
            !email.contains("@") || !email.contains(".") -> {
                _authError.value = "Please enter a valid email address."
                return
            }
            phone.trim().length < 8 -> {
                _authError.value = "Please enter a valid phone number."
                return
            }
            password.length < 6 -> {
                _authError.value = "Password must be at least 6 characters."
                return
            }
            password != confirmPassword -> {
                _authError.value = "Passwords do not match."
                return
            }
        }
        viewModelScope.launch {
            val result = repository.register(fullName, studentId, email, phone, password, accountType)
            result.onSuccess { user ->
                prefs.saveSession(user.id, isGuest = false, rememberEmail = email.trim())
                prefs.saveShippingAddress(
                    ShippingAddress(
                        recipientName = user.fullName,
                        phone = user.phone,
                        fullAddress = "Gedung B, Ruang Student Lounge Lt. 2, PIB College, Tabanan"
                    )
                )
                _authState.value = AuthSessionState.Authenticated(user)
            }.onFailure { err ->
                _authError.value = err.message ?: "Registration failed."
            }
        }
    }

    fun continueAsGuest() {
        clearAuthMessages()
        viewModelScope.launch {
            prefs.saveSession(null, isGuest = true, rememberEmail = null)
            _authState.value = AuthSessionState.Authenticated(guestProfile())
        }
    }

    fun requestPasswordReset(email: String) {
        clearAuthMessages()
        if (email.isBlank() || !email.contains("@")) {
            _authError.value = "Enter your registered email first to receive reset instructions."
            return
        }
        _authNotice.value = "Password reset link sent to ${email.trim()} (Demo tip: student@pib.ac.id / pib12345)."
    }

    fun logout() {
        viewModelScope.launch {
            prefs.clearSession()
            _buyNowItems.value = null
            _authState.value = AuthSessionState.Unauthenticated
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setDiscoverFilter(filter: DiscoverFilter) {
        _discoverFilter.value = filter
    }

    fun setSelectedCategory(category: ProductCategory) {
        _selectedCategory.value = category
    }

    fun setSortOption(sort: SortOption) {
        _sortOption.value = sort
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            val wasFav = favorites.value.contains(productId)
            repository.toggleFavorite(productId)
            _toastMessage.value = if (wasFav) "Removed from Saved Items" else "Saved to Wishlist"
        }
    }

    fun addToCart(product: MarketplaceItem, qty: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(product.id, qty)
            _toastMessage.value = "${product.title} added to cart"
        }
    }

    fun prepareBuyNow(product: MarketplaceItem, qty: Int = 1) {
        _buyNowItems.value = listOf(
            CartEntry(
                productId = product.id,
                item = product,
                quantity = qty,
                isSelected = true
            )
        )
    }

    fun clearBuyNow() {
        _buyNowItems.value = null
    }

    fun updateCartQuantity(productId: String, qty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(productId, qty)
        }
    }

    fun toggleCartSelection(productId: String) {
        viewModelScope.launch {
            repository.toggleCartItemSelection(productId)
        }
    }

    fun setAllCartSelected(selected: Boolean) {
        viewModelScope.launch {
            repository.setAllCartSelected(selected)
        }
    }

    fun removeCartItem(productId: String) {
        viewModelScope.launch {
            repository.removeCartItem(productId)
            _toastMessage.value = "Item removed from cart"
        }
    }

    fun updateShippingAddress(address: ShippingAddress) {
        viewModelScope.launch {
            prefs.saveShippingAddress(address)
            _toastMessage.value = "Shipping address updated"
        }
    }

    fun placeOrder(paymentMethod: PaymentMethod, onSuccess: (OrderRecord) -> Unit) {
        val checkoutItems = _buyNowItems.value ?: cartEntries.value.filter { it.isSelected }
        if (checkoutItems.isEmpty()) {
            _toastMessage.value = "Select at least one item to checkout"
            return
        }
        val uid = currentUser()?.id ?: "guest_pib"
        val address = shippingAddress.value
        val clearCart = _buyNowItems.value == null
        viewModelScope.launch {
            val order = repository.placeOrder(
                userId = uid,
                items = checkoutItems,
                paymentMethod = paymentMethod,
                recipientName = address.recipientName,
                recipientPhone = address.phone,
                shippingAddress = address.fullAddress,
                clearCartAfter = clearCart
            )
            _buyNowItems.value = null
            _toastMessage.value = "Order ${order.orderCode} placed!"
            onSuccess(order)
        }
    }

    fun advanceOrderStatus(order: OrderRecord) {
        viewModelScope.launch {
            repository.advanceOrderStatus(order.id, order.status)
            if (order.status != OrderStatus.DELIVERED) {
                _toastMessage.value = "Order status updated"
            }
        }
    }

    fun createOrUpdateMyStore(
        name: String,
        description: String,
        categoryTag: String,
        location: String,
        contactPhone: String,
        logoUri: String?
    ) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            val existing = myStore.value
            repository.createOrUpdateStore(
                existingId = existing?.id,
                ownerId = user.id,
                name = name,
                description = description,
                categoryTag = categoryTag,
                location = location,
                contactPhone = contactPhone,
                logoUri = logoUri ?: existing?.logoUri
            )
            _toastMessage.value = if (existing == null) "Store created successfully!" else "Store updated!"
        }
    }

    fun upsertStoreListing(
        existingId: String?,
        title: String,
        listingType: ListingType,
        category: ProductCategory,
        price: Long,
        originalPrice: Long?,
        description: String,
        stock: Int,
        imageKey: String,
        customImageUri: String?
    ) {
        val user = currentUser() ?: return
        viewModelScope.launch {
            val activeStore = myStore.value ?: repository.createOrUpdateStore(
                existingId = null,
                ownerId = user.id,
                name = "${user.fullName}'s Venture",
                description = "Student-owned venture at PIB College.",
                categoryTag = category.label,
                location = "PIB Campus Hub",
                contactPhone = user.phone,
                logoUri = null
            )
            repository.upsertListing(
                existingId = existingId,
                title = title,
                listingType = listingType,
                category = category,
                price = price,
                originalPrice = originalPrice,
                storeId = activeStore.id,
                sellerName = activeStore.name,
                description = description,
                stock = stock,
                imageKey = imageKey,
                customImageUri = customImageUri
            )
            _toastMessage.value = if (existingId == null) "$title published to PIBMarket!" else "$title updated!"
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
            _toastMessage.value = "Listing removed"
        }
    }

    fun updateProductStock(productId: String, newStock: Int) {
        viewModelScope.launch {
            repository.updateProductStock(productId, newStock)
        }
    }

    fun observeReviews(productId: String): Flow<List<ReviewItem>> =
        repository.observeReviews(productId)

    fun submitReview(productId: String, rating: Int, comment: String) {
        val user = currentUser()
        viewModelScope.launch {
            repository.addReview(
                productId = productId,
                authorName = user?.fullName ?: "PIB Member",
                authorRole = user?.accountType?.label ?: "Student",
                rating = rating,
                comment = comment
            )
            _toastMessage.value = "Thank you for your review!"
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setDarkMode(enabled)
        }
    }

    fun askAiAssistant(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _aiState.value = AiResponseState.Loading
            try {
                val contextSummary = products.value.take(8).joinToString("; ") {
                    "${it.title} (${it.sellerName}, Rp${it.price})"
                }
                val answer = aiRepository.askCampusAssistant(query, contextSummary)
                _aiState.value = AiResponseState.Success(answer)
            } catch (e: Exception) {
                _aiState.value = AiResponseState.Error(e.localizedMessage ?: "Assistant failed.")
            }
        }
    }
}
