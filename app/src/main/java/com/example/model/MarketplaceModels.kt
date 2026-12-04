package com.example.model

import java.text.NumberFormat
import java.util.Locale

enum class AccountType(val label: String) {
    STUDENT("Student"),
    LECTURER("Lecturer"),
    STAFF("Staff"),
    GUEST("Guest")
}

enum class ListingType(val label: String) {
    PRODUCT("Product"),
    SERVICE("Service")
}

enum class ProductCategory(val label: String) {
    ALL("All"),
    FOOD_BEVERAGE("Food & Drinks"),
    MERCHANDISE("Merchandise"),
    STATIONERY("Stationery"),
    CREATIVE_DESIGN("Graphic Design"),
    MEDIA_PHOTO("Photo & Video"),
    TUTORING("Tutoring")
}

enum class DiscoverFilter(val label: String) {
    FOR_YOU("For You"),
    PRODUCTS("Products"),
    SERVICES("Services"),
    DEALS("Deals"),
    STORES("Stores")
}

enum class SortOption(val label: String) {
    POPULAR("Popular"),
    NEW_ARRIVALS("New Arrivals"),
    BEST_SELLERS("Best Sellers"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low")
}

enum class PaymentMethod(val title: String, val subtitle: String) {
    COD("Cash on Delivery (COD)", "Bayar saat pesanan tiba"),
    BANK_TRANSFER("Bank Transfer", "Transfer ke rekening PIBMarket"),
    QRIS("QRIS", "Scan & bayar instan dengan QRIS PIB")
}

enum class OrderStatus(val stepIndex: Int, val label: String, val description: String) {
    ORDER_PLACED(0, "Order Placed", "Pesanan diterima & menunggu konfirmasi penjual."),
    BEING_PROCESSED(1, "Being Processed", "Penjual sedang menyiapkan pesanan Anda di kampus."),
    SHIPPED(2, "Shipped", "Pesanan telah diserahkan ke kurir kampus PIB."),
    ON_DELIVERY(3, "On Delivery", "Kurir sedang menuju lokasi pengantaran Anda."),
    DELIVERED(4, "Delivered", "Pesanan telah tiba dengan aman. Selamat menikmati!")
}

data class UserProfile(
    val id: String,
    val fullName: String,
    val username: String,
    val studentId: String,
    val email: String,
    val phone: String,
    val accountType: AccountType,
    val isGuest: Boolean = false,
    val memberBadge: String = "Verified PIB Member"
)

data class StoreInfo(
    val id: String,
    val name: String,
    val ownerId: String,
    val description: String,
    val categoryTag: String,
    val location: String,
    val contactPhone: String,
    val rating: Double,
    val totalSalesCount: Int,
    val isVerified: Boolean = true,
    val bannerStyle: String = "purple_gold",
    val logoUri: String? = null
)

data class MarketplaceItem(
    val id: String,
    val title: String,
    val listingType: ListingType,
    val category: ProductCategory,
    val price: Long,
    val originalPrice: Long? = null,
    val rating: Double = 4.8,
    val reviewCount: Int = 24,
    val soldCount: Int = 120,
    val storeId: String,
    val sellerName: String,
    val sellerVerified: Boolean = true,
    val description: String,
    val specifications: List<Pair<String, String>> = emptyList(),
    val stock: Int = 25,
    val imageKey: String = "brownies",
    val galleryKeys: List<String> = listOf("brownies", "brownies_detail", "coffee"),
    val customImageUri: String? = null,
    val isFeatured: Boolean = false,
    val isDeal: Boolean = false,
    val isNewArrival: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val discountPercent: Int
        get() {
            val orig = originalPrice ?: return 0
            if (orig <= price || orig <= 0L) return 0
            return (((orig - price).toDouble() / orig.toDouble()) * 100.0).toInt()
        }

    val soldDisplay: String
        get() = if (soldCount >= 1000) {
            val k = soldCount / 1000.0
            String.format(Locale.US, "%.1fk", k).replace(".0k", "k")
        } else {
            soldCount.toString()
        }
}

data class ReviewItem(
    val id: String,
    val productId: String,
    val authorName: String,
    val authorRole: String,
    val rating: Int,
    val comment: String,
    val dateLabel: String
)

data class CartEntry(
    val productId: String,
    val item: MarketplaceItem,
    val quantity: Int,
    val isSelected: Boolean
) {
    val lineTotal: Long get() = item.price * quantity
}

data class OrderRecord(
    val id: String,
    val orderCode: String,
    val userId: String,
    val itemsSummary: String,
    val primaryImageKey: String,
    val itemCount: Int,
    val subtotal: Long,
    val shippingFee: Long,
    val totalAmount: Long,
    val paymentMethod: PaymentMethod,
    val recipientName: String,
    val recipientPhone: String,
    val shippingAddress: String,
    val status: OrderStatus,
    val estimatedArrival: String,
    val createdAtMillis: Long
)

data class ShippingAddress(
    val recipientName: String = "Komang Edo",
    val phone: String = "+62 812-3456-7890",
    val fullAddress: String = "Gedung B, Ruang Student Lounge Lt. 2, Politeknik Internasional Bali (PIB College), Tabanan"
)

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getInstance(Locale("in", "ID"))
    return "Rp${formatter.format(amount)}"
}
