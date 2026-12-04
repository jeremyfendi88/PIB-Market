package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.AccountType
import com.example.model.ListingType
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.example.model.ProductCategory

@Database(
    entities = [
        UserEntity::class,
        StoreEntity::class,
        ProductEntity::class,
        CartItemEntity::class,
        FavoriteEntity::class,
        OrderEntity::class,
        ReviewEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PibMarketDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun storeDao(): StoreDao
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun orderDao(): OrderDao
    abstract fun reviewDao(): ReviewDao

    companion object {
        @Volatile
        private var INSTANCE: PibMarketDatabase? = null

        fun getInstance(context: Context): PibMarketDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PibMarketDatabase::class.java,
                    "pibmarket_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object SeedData {
    suspend fun seedIfEmpty(db: PibMarketDatabase) {
        val storeDao = db.storeDao()
        val productDao = db.productDao()
        val userDao = db.userDao()
        val orderDao = db.orderDao()
        val reviewDao = db.reviewDao()

        if (userDao.getUserByEmail("student@pib.ac.id") == null) {
            userDao.upsertUser(
                UserEntity(
                    id = "user_komang_01",
                    fullName = "Komang Edo",
                    username = "@komangedo",
                    studentId = "230101042",
                    email = "student@pib.ac.id",
                    phone = "+62 812-3456-7890",
                    passwordHash = "pib12345",
                    accountType = AccountType.STUDENT.name,
                    memberBadge = "Verified PIB Member"
                )
            )
        }

        if (storeDao.countStores() == 0) {
            val stores = listOf(
                StoreEntity(
                    id = "store_sweet_bites",
                    name = "Sweet Bites",
                    ownerId = "seller_ayu",
                    description = "Homemade artisan desserts & signature iced coffee crafted fresh daily by PIB Culinary & Hospitality students.",
                    categoryTag = "Culinary & Beverages",
                    location = "Gedung C Food Corner, PIB Campus",
                    contactPhone = "+62 813-4422-1190",
                    rating = 4.9,
                    totalSalesCount = 1840,
                    isVerified = true,
                    bannerStyle = "purple_gold",
                    logoUri = null
                ),
                StoreEntity(
                    id = "store_pixel_studio",
                    name = "Pixel Studio",
                    ownerId = "seller_raka",
                    description = "Student creative agency offering brand identity, pitch deck design, campus event photography, and social video editing.",
                    categoryTag = "Design & Media Services",
                    location = "Multimedia Creative Lab 2",
                    contactPhone = "+62 819-7788-3344",
                    rating = 4.9,
                    totalSalesCount = 462,
                    isVerified = true,
                    bannerStyle = "indigo_violet",
                    logoUri = null
                ),
                StoreEntity(
                    id = "store_bali_craft",
                    name = "Bali Craft",
                    ownerId = "seller_putri",
                    description = "Official PIB campus merchandise, eco canvas tote bags, varsity hoodies, and Balinese handmade gifts.",
                    categoryTag = "Campus Merch & Craft",
                    location = "Entrepreneurship Hub Booth #4",
                    contactPhone = "+62 857-9012-4455",
                    rating = 4.8,
                    totalSalesCount = 915,
                    isVerified = true,
                    bannerStyle = "gold_lavender",
                    logoUri = null
                ),
                StoreEntity(
                    id = "store_study_hub",
                    name = "The Study Hub",
                    ownerId = "seller_dharma",
                    description = "Curated stationery sets, lecture planners, and peer-to-peer tutoring led by PIB honor students and lecturers.",
                    categoryTag = "Stationery & Tutoring",
                    location = "Main Library Mezzanine",
                    contactPhone = "+62 811-2233-6677",
                    rating = 4.9,
                    totalSalesCount = 630,
                    isVerified = true,
                    bannerStyle = "royal_plum",
                    logoUri = null
                )
            )
            stores.forEach { storeDao.upsertStore(it) }
        }

        if (productDao.countProducts() == 0) {
            val now = System.currentTimeMillis()
            val products = listOf(
                ProductEntity(
                    id = "prod_brownies_box",
                    title = "Homemade Brownies Box",
                    listingType = ListingType.PRODUCT.name,
                    category = ProductCategory.FOOD_BEVERAGE.name,
                    price = 35000L,
                    originalPrice = 45000L,
                    rating = 4.9,
                    reviewCount = 124,
                    soldCount = 1200,
                    storeId = "store_sweet_bites",
                    sellerName = "Sweet Bites",
                    sellerVerified = true,
                    description = "Nikmati brownies homemade dengan tekstur lembut, rasa cokelat yang rich, dan topping melimpah. Cocok untuk camilan, oleh-oleh, atau hadiah spesial!",
                    specsSerialized = "Isi Box|9 potong fudgy squares;Berat Bersih|380g;Topping|Almond panggang & sea salt;Ketahanan|5 hari suhu ruang / 10 hari kulkas;Halal & Fresh|Made to order tiap pagi",
                    stock = 34,
                    imageKey = "brownies",
                    galleryKeysSerialized = "brownies;coffee;tote_bag",
                    customImageUri = null,
                    isFeatured = true,
                    isDeal = true,
                    isNewArrival = false,
                    createdAtMillis = now - 10000L
                ),
                ProductEntity(
                    id = "prod_iced_coffee",
                    title = "Iced Coffee Signature",
                    listingType = ListingType.PRODUCT.name,
                    category = ProductCategory.FOOD_BEVERAGE.name,
                    price = 20000L,
                    originalPrice = 25000L,
                    rating = 4.8,
                    reviewCount = 89,
                    soldCount = 980,
                    storeId = "store_sweet_bites",
                    sellerName = "Sweet Bites",
                    sellerVerified = true,
                    description = "Double-shot Kintamani Arabica espresso over creamy oat milk and house-made palm caramel drizzle. Cold-brewed to keep you energized through morning lectures.",
                    specsSerialized = "Ukuran|16 oz (470 ml);Biji Kopi|Bali Kintamani Arabica;Susu|Oat Milk / Fresh Milk;Gula|Aren Caramel (Less/Normal)",
                    stock = 50,
                    imageKey = "coffee",
                    galleryKeysSerialized = "coffee;brownies",
                    customImageUri = null,
                    isFeatured = true,
                    isDeal = true,
                    isNewArrival = true,
                    createdAtMillis = now - 20000L
                ),
                ProductEntity(
                    id = "prod_tote_bag",
                    title = "PIB Tote Bag",
                    listingType = ListingType.PRODUCT.name,
                    category = ProductCategory.MERCHANDISE.name,
                    price = 75000L,
                    originalPrice = 95000L,
                    rating = 4.9,
                    reviewCount = 67,
                    soldCount = 540,
                    storeId = "store_bali_craft",
                    sellerName = "Bali Craft",
                    sellerVerified = true,
                    description = "Heavyweight 12oz natural canvas tote featuring the official purple-and-gold PIB crest. Fits a 15-inch laptop, charger pouch, and lecture notebooks effortlessly.",
                    specsSerialized = "Material|12oz Premium Canvas;Dimensi|38 x 42 x 10 cm;Kompartemen|Inner laptop sleeve + zipper;Warna|Natural Cream & Royal Purple",
                    stock = 22,
                    imageKey = "tote_bag",
                    galleryKeysSerialized = "tote_bag;hoodie",
                    customImageUri = null,
                    isFeatured = true,
                    isDeal = true,
                    isNewArrival = true,
                    createdAtMillis = now - 30000L
                ),
                ProductEntity(
                    id = "prod_campus_hoodie",
                    title = "PIB Varsity Campus Hoodie",
                    listingType = ListingType.PRODUCT.name,
                    category = ProductCategory.MERCHANDISE.name,
                    price = 185000L,
                    originalPrice = 225000L,
                    rating = 4.8,
                    reviewCount = 42,
                    soldCount = 310,
                    storeId = "store_bali_craft",
                    sellerName = "Bali Craft",
                    sellerVerified = true,
                    description = "Ultra-soft cotton fleece hoodie with embroidered PIB gold crest on the chest. Breathable for Bali evenings and air-conditioned auditoriums.",
                    specsSerialized = "Bahan|Cotton Fleece 320gsm;Ukuran|S, M, L, XL;Sablon|High-density Gold Embroidery",
                    stock = 18,
                    imageKey = "hoodie",
                    galleryKeysSerialized = "hoodie;tote_bag",
                    customImageUri = null,
                    isFeatured = true,
                    isDeal = false,
                    isNewArrival = true,
                    createdAtMillis = now - 40000L
                ),
                ProductEntity(
                    id = "prod_stationery_kit",
                    title = "Lecture Stationery & Planner Kit",
                    listingType = ListingType.PRODUCT.name,
                    category = ProductCategory.STATIONERY.name,
                    price = 48000L,
                    originalPrice = 60000L,
                    rating = 4.9,
                    reviewCount = 53,
                    soldCount = 415,
                    storeId = "store_study_hub",
                    sellerName = "The Study Hub",
                    sellerVerified = true,
                    description = "Complete semester productivity bundle: B5 dotted grid notebook, 4 pastel highlighters, gel pen set, and weekly PIB schedule sticky tabs.",
                    specsSerialized = "Isi Paket|B5 Notebook + 6 Pens + Tabs;Kertas|100gsm Anti-bleed;Desain|Lavender Minimalist Edition",
                    stock = 40,
                    imageKey = "stationery",
                    galleryKeysSerialized = "stationery;tutoring",
                    customImageUri = null,
                    isFeatured = true,
                    isDeal = true,
                    isNewArrival = false,
                    createdAtMillis = now - 50000L
                ),
                ProductEntity(
                    id = "srv_graphic_design",
                    title = "Graphic Design & Poster Pack",
                    listingType = ListingType.SERVICE.name,
                    category = ProductCategory.CREATIVE_DESIGN.name,
                    price = 85000L,
                    originalPrice = 110000L,
                    rating = 5.0,
                    reviewCount = 38,
                    soldCount = 210,
                    storeId = "store_pixel_studio",
                    sellerName = "Pixel Studio",
                    sellerVerified = true,
                    description = "Custom event posters, Instagram carousel templates, or UKM promotional banners delivered in 48 hours with 2 free revisions.",
                    specsSerialized = "Waktu Pengerjaan|2 Hari Kerja;Format File|PNG, PDF Print-ready, Figma;Revisi|2x Free Revisions",
                    stock = 99,
                    imageKey = "graphic_design",
                    galleryKeysSerialized = "graphic_design;branding",
                    customImageUri = null,
                    isFeatured = true,
                    isDeal = true,
                    isNewArrival = true,
                    createdAtMillis = now - 60000L
                ),
                ProductEntity(
                    id = "srv_logo_branding",
                    title = "Logo & Branding Identity",
                    listingType = ListingType.SERVICE.name,
                    category = ProductCategory.CREATIVE_DESIGN.name,
                    price = 150000L,
                    originalPrice = null,
                    rating = 4.9,
                    reviewCount = 29,
                    soldCount = 145,
                    storeId = "store_pixel_studio",
                    sellerName = "Pixel Studio",
                    sellerVerified = true,
                    description = "Launch your student startup with a complete brand kit: 3 logo concepts, color palette, typography guide, and social profile kit.",
                    specsSerialized = "Konsep Awal|3 Pilihan Desain;Output|SVG, AI, PNG Transparan;Waktu|3-4 Hari Kerja",
                    stock = 99,
                    imageKey = "branding",
                    galleryKeysSerialized = "branding;graphic_design",
                    customImageUri = null,
                    isFeatured = true,
                    isDeal = false,
                    isNewArrival = false,
                    createdAtMillis = now - 70000L
                ),
                ProductEntity(
                    id = "srv_photography",
                    title = "Campus Portrait & Event Photography",
                    listingType = ListingType.SERVICE.name,
                    category = ProductCategory.MEDIA_PHOTO.name,
                    price = 220000L,
                    originalPrice = 275000L,
                    rating = 4.9,
                    reviewCount = 31,
                    soldCount = 118,
                    storeId = "store_pixel_studio",
                    sellerName = "Pixel Studio",
                    sellerVerified = true,
                    description = "Professional Sony Alpha mirrorless photography around PIB Bali campus for graduations, UKM events, or LinkedIn headshots.",
                    specsSerialized = "Durasi Sesi|90 Menit;Hasil Foto|35 Edited High-Res Photos;Lokasi|Area Kampus PIB Tabanan",
                    stock = 20,
                    imageKey = "photography",
                    galleryKeysSerialized = "photography;video_edit",
                    customImageUri = null,
                    isFeatured = true,
                    isDeal = true,
                    isNewArrival = false,
                    createdAtMillis = now - 80000L
                ),
                ProductEntity(
                    id = "srv_video_editing",
                    title = "Reels & Promo Video Editing",
                    listingType = ListingType.SERVICE.name,
                    category = ProductCategory.MEDIA_PHOTO.name,
                    price = 95000L,
                    originalPrice = null,
                    rating = 4.8,
                    reviewCount = 21,
                    soldCount = 96,
                    storeId = "store_pixel_studio",
                    sellerName = "Pixel Studio",
                    sellerVerified = true,
                    description = "Snappy 60-second TikTok/Reels or culinary promo video editing with color grading, motion captions, and licensed audio.",
                    specsSerialized = "Durasi Video|Hingga 90 Detik;Resolusi|4K / 1080p Vertical & Wide;Turnaround|48 Jam",
                    stock = 99,
                    imageKey = "video_edit",
                    galleryKeysSerialized = "video_edit;photography",
                    customImageUri = null,
                    isFeatured = false,
                    isDeal = false,
                    isNewArrival = true,
                    createdAtMillis = now - 90000L
                ),
                ProductEntity(
                    id = "srv_tutoring",
                    title = "Business & Tech Peer Tutoring",
                    listingType = ListingType.SERVICE.name,
                    category = ProductCategory.TUTORING.name,
                    price = 50000L,
                    originalPrice = 65000L,
                    rating = 5.0,
                    reviewCount = 47,
                    soldCount = 280,
                    storeId = "store_study_hub",
                    sellerName = "The Study Hub",
                    sellerVerified = true,
                    description = "90-minute interactive mentoring session covering Digital Business, Hospitality Accounting, UI/UX, or Exam Prep at PIB Library.",
                    specsSerialized = "Durasi|90 Menit / Sesi;Format|Offline Kampus / Zoom;Materi|Slide + Latihan Soal",
                    stock = 30,
                    imageKey = "tutoring",
                    galleryKeysSerialized = "tutoring;stationery",
                    customImageUri = null,
                    isFeatured = true,
                    isDeal = true,
                    isNewArrival = false,
                    createdAtMillis = now - 100000L
                )
            )
            productDao.upsertAll(products)
        }

        val sampleReviews = listOf(
            ReviewEntity(
                id = "rev_1",
                productId = "prod_brownies_box",
                authorName = "Nadia Putri",
                authorRole = "Hospitality '24",
                rating = 5,
                comment = "Browniesnya super fudgy dan tidak kemanisan! Langsung habis bareng teman sekelas di Student Lounge.",
                dateLabel = "2 days ago"
            ),
            ReviewEntity(
                id = "rev_2",
                productId = "prod_brownies_box",
                authorName = "Made Wijaya",
                authorRole = "Digital Business '23",
                rating = 5,
                comment = "Packaging rapi banget buat kado ulang tahun dosen pembimbing. Pengantaran cepat ke Gedung B!",
                dateLabel = "5 days ago"
            ),
            ReviewEntity(
                id = "rev_3",
                productId = "prod_iced_coffee",
                authorName = "Sinta Maharani",
                authorRole = "Event Management '24",
                rating = 5,
                comment = "Best iced coffee on campus! Caramel aren-nya kerasa dan kopinya tetap bold.",
                dateLabel = "1 day ago"
            ),
            ReviewEntity(
                id = "rev_4",
                productId = "prod_tote_bag",
                authorName = "Bagus Mahendra",
                authorRole = "PIB Staff",
                rating = 5,
                comment = "Kanvas tebal, jahitan kuat buat bawa laptop dan binder tiap hari.",
                dateLabel = "1 week ago"
            )
        )
        reviewDao.upsertReviews(sampleReviews)

        if (orderDao.countOrders() == 0) {
            orderDao.upsertOrder(
                OrderEntity(
                    id = "order_seed_01",
                    orderCode = "PIB-2026-4821",
                    userId = "user_komang_01",
                    itemsSummary = "Homemade Brownies Box (1x), Iced Coffee Signature (1x)",
                    primaryImageKey = "brownies",
                    itemCount = 2,
                    subtotal = 55000L,
                    shippingFee = 0L,
                    totalAmount = 55000L,
                    paymentMethod = PaymentMethod.QRIS.name,
                    recipientName = "Komang Edo",
                    recipientPhone = "+62 812-3456-7890",
                    shippingAddress = "Gedung B, Ruang Student Lounge Lt. 2, PIB College",
                    status = OrderStatus.ON_DELIVERY.name,
                    estimatedArrival = "Today, 14:30 WITA",
                    createdAtMillis = System.currentTimeMillis() - 3_600_000L
                )
            )
        }
    }
}
