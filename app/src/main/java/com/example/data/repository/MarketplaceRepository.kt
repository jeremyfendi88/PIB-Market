package com.example.data.repository

import com.example.data.local.CartItemEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.OrderEntity
import com.example.data.local.PibMarketDatabase
import com.example.data.local.ProductEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SeedData
import com.example.data.local.StoreEntity
import com.example.data.local.UserEntity
import com.example.model.AccountType
import com.example.model.CartEntry
import com.example.model.ListingType
import com.example.model.MarketplaceItem
import com.example.model.OrderRecord
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.ProductCategory
import com.example.model.ReviewItem
import com.example.model.StoreInfo
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class MarketplaceRepository(private val db: PibMarketDatabase) {

    suspend fun initialize() {
        SeedData.seedIfEmpty(db)
    }

    fun observeProducts(): Flow<List<MarketplaceItem>> =
        db.productDao().observeAllProducts().map { list -> list.map { it.toDomain() } }

    fun observeStores(): Flow<List<StoreInfo>> =
        db.storeDao().observeAllStores().map { list -> list.map { it.toDomain() } }

    fun observeMyStore(ownerId: String): Flow<StoreInfo?> =
        db.storeDao().observeStoreByOwner(ownerId).map { it?.toDomain() }

    fun observeFavorites(): Flow<Set<String>> =
        db.favoriteDao().observeFavorites().map { list -> list.map { it.productId }.toSet() }

    fun observeCartEntries(): Flow<List<CartEntry>> =
        combine(
            db.cartDao().observeCartItems(),
            db.productDao().observeAllProducts()
        ) { cartItems, products ->
            val productMap = products.associateBy { it.id }
            cartItems.mapNotNull { cart ->
                val prod = productMap[cart.productId]?.toDomain() ?: return@mapNotNull null
                CartEntry(
                    productId = cart.productId,
                    item = prod,
                    quantity = cart.quantity,
                    isSelected = cart.isSelected
                )
            }
        }

    fun observeOrders(): Flow<List<OrderRecord>> =
        db.orderDao().observeAllOrders().map { list -> list.map { it.toDomain() } }

    fun observeReviews(productId: String): Flow<List<ReviewItem>> =
        db.reviewDao().observeReviewsForProduct(productId).map { list ->
            list.map {
                ReviewItem(
                    id = it.id,
                    productId = it.productId,
                    authorName = it.authorName,
                    authorRole = it.authorRole,
                    rating = it.rating,
                    comment = it.comment,
                    dateLabel = it.dateLabel
                )
            }
        }

    suspend fun login(email: String, password: String): Result<UserProfile> {
        val normalized = email.trim().lowercase()
        val user = db.userDao().getUserByEmail(normalized)
            ?: return Result.failure(IllegalArgumentException("No PIBMarket account found for $normalized"))
        if (user.passwordHash != password) {
            return Result.failure(IllegalArgumentException("Incorrect password. Demo account: student@pib.ac.id / pib12345"))
        }
        return Result.success(user.toDomain())
    }

    suspend fun register(
        fullName: String,
        studentId: String,
        email: String,
        phone: String,
        password: String,
        accountType: AccountType
    ): Result<UserProfile> {
        val normalizedEmail = email.trim().lowercase()
        if (db.userDao().getUserByEmail(normalizedEmail) != null) {
            return Result.failure(IllegalArgumentException("An account with this email already exists."))
        }
        val uid = "user_${UUID.randomUUID().toString().take(8)}"
        val username = "@" + fullName.trim().lowercase().replace(Regex("[^a-z0-9]"), "").take(14).ifBlank { "pibmember" }
        val entity = UserEntity(
            id = uid,
            fullName = fullName.trim(),
            username = username,
            studentId = studentId.trim(),
            email = normalizedEmail,
            phone = phone.trim(),
            passwordHash = password,
            accountType = accountType.name,
            memberBadge = "Verified ${accountType.label} Member"
        )
        db.userDao().upsertUser(entity)
        return Result.success(entity.toDomain())
    }

    suspend fun getUserById(userId: String): UserProfile? =
        db.userDao().getUserById(userId)?.toDomain()

    suspend fun toggleFavorite(productId: String) {
        if (db.favoriteDao().isFavorite(productId)) {
            db.favoriteDao().removeFavorite(productId)
        } else {
            db.favoriteDao().addFavorite(FavoriteEntity(productId, System.currentTimeMillis()))
        }
    }

    suspend fun addToCart(productId: String, qty: Int = 1) {
        val existing = db.cartDao().getCartItem(productId)
        val nextQty = (existing?.quantity ?: 0) + qty
        db.cartDao().upsertCartItem(
            CartItemEntity(
                productId = productId,
                quantity = nextQty.coerceAtLeast(1),
                isSelected = true
            )
        )
    }

    suspend fun updateCartQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            db.cartDao().removeCartItem(productId)
        } else {
            val existing = db.cartDao().getCartItem(productId)
            db.cartDao().upsertCartItem(
                CartItemEntity(
                    productId = productId,
                    quantity = quantity,
                    isSelected = existing?.isSelected ?: true
                )
            )
        }
    }

    suspend fun toggleCartItemSelection(productId: String) {
        val existing = db.cartDao().getCartItem(productId) ?: return
        db.cartDao().upsertCartItem(existing.copy(isSelected = !existing.isSelected))
    }

    suspend fun setAllCartSelected(selected: Boolean) {
        db.cartDao().setAllSelected(selected)
    }

    suspend fun removeCartItem(productId: String) {
        db.cartDao().removeCartItem(productId)
    }

    suspend fun placeOrder(
        userId: String,
        items: List<CartEntry>,
        paymentMethod: PaymentMethod,
        recipientName: String,
        recipientPhone: String,
        shippingAddress: String,
        clearCartAfter: Boolean
    ): OrderRecord {
        val subtotal = items.sumOf { it.lineTotal }
        val shippingFee = if (subtotal >= 50_000L || items.all { it.item.listingType == ListingType.SERVICE }) 0L else 5_000L
        val total = subtotal + shippingFee
        val orderId = "ord_${UUID.randomUUID().toString().take(8)}"
        val codeSuffix = (1000..9999).random()
        val orderCode = "PIB-2026-$codeSuffix"
        val summary = items.joinToString(", ") { "${it.item.title} (${it.quantity}x)" }
        val entity = OrderEntity(
            id = orderId,
            orderCode = orderCode,
            userId = userId,
            itemsSummary = summary,
            primaryImageKey = items.firstOrNull()?.item?.imageKey ?: "brownies",
            itemCount = items.sumOf { it.quantity },
            subtotal = subtotal,
            shippingFee = shippingFee,
            totalAmount = total,
            paymentMethod = paymentMethod.name,
            recipientName = recipientName,
            recipientPhone = recipientPhone,
            shippingAddress = shippingAddress,
            status = OrderStatus.ORDER_PLACED.name,
            estimatedArrival = "Today, within 45-60 mins (Campus Delivery)",
            createdAtMillis = System.currentTimeMillis()
        )
        db.orderDao().upsertOrder(entity)
        items.forEach { entry ->
            db.productDao().recordPurchase(entry.productId, entry.quantity)
        }
        if (clearCartAfter) {
            db.cartDao().clearSelectedCartItems()
        }
        return entity.toDomain()
    }

    suspend fun advanceOrderStatus(orderId: String, currentStatus: OrderStatus) {
        val next = when (currentStatus) {
            OrderStatus.ORDER_PLACED -> OrderStatus.BEING_PROCESSED
            OrderStatus.BEING_PROCESSED -> OrderStatus.SHIPPED
            OrderStatus.SHIPPED -> OrderStatus.ON_DELIVERY
            OrderStatus.ON_DELIVERY -> OrderStatus.DELIVERED
            OrderStatus.DELIVERED -> OrderStatus.DELIVERED
        }
        db.orderDao().updateOrderStatus(orderId, next.name)
    }

    suspend fun createOrUpdateStore(
        existingId: String?,
        ownerId: String,
        name: String,
        description: String,
        categoryTag: String,
        location: String,
        contactPhone: String,
        logoUri: String?
    ): StoreInfo {
        val id = existingId ?: "store_${UUID.randomUUID().toString().take(8)}"
        val entity = StoreEntity(
            id = id,
            name = name.trim(),
            ownerId = ownerId,
            description = description.trim(),
            categoryTag = categoryTag.trim().ifBlank { "Student Venture" },
            location = location.trim().ifBlank { "PIB Campus Hub" },
            contactPhone = contactPhone.trim(),
            rating = 5.0,
            totalSalesCount = 0,
            isVerified = true,
            bannerStyle = "purple_gold",
            logoUri = logoUri
        )
        db.storeDao().upsertStore(entity)
        return entity.toDomain()
    }

    suspend fun upsertListing(
        existingId: String?,
        title: String,
        listingType: ListingType,
        category: ProductCategory,
        price: Long,
        originalPrice: Long?,
        storeId: String,
        sellerName: String,
        description: String,
        stock: Int,
        imageKey: String,
        customImageUri: String?
    ) {
        val id = existingId ?: "item_${UUID.randomUUID().toString().take(8)}"
        val specs = if (listingType == ListingType.SERVICE) {
            "Tipe|Campus Service;Penyedia|$sellerName;Garansi|Verified PIB Member"
        } else {
            "Kondisi|Baru & Fresh;Stok|$stock tersedia;Lokasi|PIB College Campus"
        }
        val entity = ProductEntity(
            id = id,
            title = title.trim(),
            listingType = listingType.name,
            category = category.name,
            price = price,
            originalPrice = originalPrice?.takeIf { it > price },
            rating = 5.0,
            reviewCount = 1,
            soldCount = 0,
            storeId = storeId,
            sellerName = sellerName,
            sellerVerified = true,
            description = description.trim(),
            specsSerialized = specs,
            stock = stock.coerceAtLeast(1),
            imageKey = imageKey,
            galleryKeysSerialized = imageKey,
            customImageUri = customImageUri,
            isFeatured = true,
            isDeal = originalPrice != null && originalPrice > price,
            isNewArrival = true,
            createdAtMillis = System.currentTimeMillis()
        )
        db.productDao().upsertProduct(entity)
    }

    suspend fun deleteProduct(productId: String) {
        db.productDao().deleteProduct(productId)
    }

    suspend fun updateProductStock(productId: String, newStock: Int) {
        db.productDao().updateStock(productId, newStock.coerceAtLeast(0))
    }

    suspend fun addReview(productId: String, authorName: String, authorRole: String, rating: Int, comment: String) {
        db.reviewDao().addReview(
            ReviewEntity(
                id = "rev_${UUID.randomUUID().toString().take(8)}",
                productId = productId,
                authorName = authorName,
                authorRole = authorRole,
                rating = rating.coerceIn(1, 5),
                comment = comment.trim(),
                dateLabel = "Just now"
            )
        )
    }
}

private fun UserEntity.toDomain() = UserProfile(
    id = id,
    fullName = fullName,
    username = username,
    studentId = studentId,
    email = email,
    phone = phone,
    accountType = AccountType.entries.firstOrNull { it.name == accountType } ?: AccountType.STUDENT,
    isGuest = false,
    memberBadge = memberBadge
)

private fun StoreEntity.toDomain() = StoreInfo(
    id = id,
    name = name,
    ownerId = ownerId,
    description = description,
    categoryTag = categoryTag,
    location = location,
    contactPhone = contactPhone,
    rating = rating,
    totalSalesCount = totalSalesCount,
    isVerified = isVerified,
    bannerStyle = bannerStyle,
    logoUri = logoUri
)

private fun ProductEntity.toDomain(): MarketplaceItem {
    val specs = specsSerialized.split(";")
        .mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size == 2) parts[0] to parts[1] else null
        }
    val gallery = galleryKeysSerialized.split(";").filter { it.isNotBlank() }
    return MarketplaceItem(
        id = id,
        title = title,
        listingType = ListingType.entries.firstOrNull { it.name == listingType } ?: ListingType.PRODUCT,
        category = ProductCategory.entries.firstOrNull { it.name == category } ?: ProductCategory.MERCHANDISE,
        price = price,
        originalPrice = originalPrice,
        rating = rating,
        reviewCount = reviewCount,
        soldCount = soldCount,
        storeId = storeId,
        sellerName = sellerName,
        sellerVerified = sellerVerified,
        description = description,
        specifications = specs,
        stock = stock,
        imageKey = imageKey,
        galleryKeys = gallery.ifEmpty { listOf(imageKey) },
        customImageUri = customImageUri,
        isFeatured = isFeatured,
        isDeal = isDeal,
        isNewArrival = isNewArrival,
        createdAtMillis = createdAtMillis
    )
}

private fun OrderEntity.toDomain() = OrderRecord(
    id = id,
    orderCode = orderCode,
    userId = userId,
    itemsSummary = itemsSummary,
    primaryImageKey = primaryImageKey,
    itemCount = itemCount,
    subtotal = subtotal,
    shippingFee = shippingFee,
    totalAmount = totalAmount,
    paymentMethod = PaymentMethod.entries.firstOrNull { it.name == paymentMethod } ?: PaymentMethod.COD,
    recipientName = recipientName,
    recipientPhone = recipientPhone,
    shippingAddress = shippingAddress,
    status = OrderStatus.entries.firstOrNull { it.name == status } ?: OrderStatus.ORDER_PLACED,
    estimatedArrival = estimatedArrival,
    createdAtMillis = createdAtMillis
)
