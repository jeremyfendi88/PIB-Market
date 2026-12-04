package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val username: String,
    val studentId: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val accountType: String,
    val memberBadge: String
)

@Entity(tableName = "stores")
data class StoreEntity(
    @PrimaryKey val id: String,
    val name: String,
    val ownerId: String,
    val description: String,
    val categoryTag: String,
    val location: String,
    val contactPhone: String,
    val rating: Double,
    val totalSalesCount: Int,
    val isVerified: Boolean,
    val bannerStyle: String,
    val logoUri: String?
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val title: String,
    val listingType: String,
    val category: String,
    val price: Long,
    val originalPrice: Long?,
    val rating: Double,
    val reviewCount: Int,
    val soldCount: Int,
    val storeId: String,
    val sellerName: String,
    val sellerVerified: Boolean,
    val description: String,
    val specsSerialized: String,
    val stock: Int,
    val imageKey: String,
    val galleryKeysSerialized: String,
    val customImageUri: String?,
    val isFeatured: Boolean,
    val isDeal: Boolean,
    val isNewArrival: Boolean,
    val createdAtMillis: Long
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val quantity: Int,
    val isSelected: Boolean
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: String,
    val addedAtMillis: Long
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val orderCode: String,
    val userId: String,
    val itemsSummary: String,
    val primaryImageKey: String,
    val itemCount: Int,
    val subtotal: Long,
    val shippingFee: Long,
    val totalAmount: Long,
    val paymentMethod: String,
    val recipientName: String,
    val recipientPhone: String,
    val shippingAddress: String,
    val status: String,
    val estimatedArrival: String,
    val createdAtMillis: Long
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val authorName: String,
    val authorRole: String,
    val rating: Int,
    val comment: String,
    val dateLabel: String
)
