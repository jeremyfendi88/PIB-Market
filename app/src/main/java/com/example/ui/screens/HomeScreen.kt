package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DesignServices
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DiscoverFilter
import com.example.model.ListingType
import com.example.model.MarketplaceItem
import com.example.model.StoreInfo
import com.example.model.UserProfile
import com.example.model.formatRupiah
import com.example.ui.components.CartHeaderIcon
import com.example.ui.components.PibMarketLogo
import com.example.ui.components.ProductCard
import com.example.ui.components.ProductImageArtwork
import com.example.ui.theme.Charcoal
import com.example.ui.theme.DarkPurple
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.Lavender
import com.example.ui.theme.PibGold
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftLavenderBorder

@Composable
fun HomeScreen(
    user: UserProfile,
    products: List<MarketplaceItem>,
    stores: List<StoreInfo>,
    favorites: Set<String>,
    cartCount: Int,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onOpenFilterDiscover: (DiscoverFilter) -> Unit,
    onProductClick: (String) -> Unit,
    onStoreClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (MarketplaceItem) -> Unit,
    onOpenCart: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAiAssistant: () -> Unit
) {
    var showNotifications by remember { mutableStateOf(false) }

    val featuredProducts = remember(products) {
        products.filter { it.listingType == ListingType.PRODUCT }
    }
    val featuredServices = remember(products) {
        products.filter { it.listingType == ListingType.SERVICE }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 110.dp)
    ) {
        // Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PibMarketLogo(showTagline = false)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showNotifications = true },
                            modifier = Modifier.size(48.dp).testTag("home_notifications_button")
                        ) {
                            BadgedBox(badge = {
                                Badge(containerColor = PibGold, contentColor = Charcoal) {
                                    Text("2")
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "Notifications",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        CartHeaderIcon(cartCount = cartCount, onClick = onOpenCart)
                        Spacer(modifier = Modifier.width(4.dp))
                        Surface(
                            color = Lavender,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenProfile)
                                .testTag("home_avatar_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = user.fullName.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = PrimaryPurple,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search bar + Filter button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                "Search brownies, coffee, design, tote bag...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
                            )
                        },
                        leadingIcon = {
                            IconButton(onClick = onSearchSubmit) {
                                Icon(Icons.Filled.Search, contentDescription = "Search", tint = PrimaryPurple)
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background,
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = SoftLavenderBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_search_input")
                    )

                    Surface(
                        color = PrimaryPurple,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenFilterDiscover(DiscoverFilter.FOR_YOU) }
                            .testTag("home_filter_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = "Filter Marketplace",
                                tint = PureWhite
                            )
                        }
                    }
                }
            }
        }

        // 4 Main Categories
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryQuickTile(
                    title = "Products",
                    icon = Icons.Filled.ShoppingBag,
                    bg = Lavender,
                    tint = PrimaryPurple,
                    modifier = Modifier.weight(1f).testTag("cat_products"),
                    onClick = { onOpenFilterDiscover(DiscoverFilter.PRODUCTS) }
                )
                CategoryQuickTile(
                    title = "Services",
                    icon = Icons.Filled.DesignServices,
                    bg = GoldContainer,
                    tint = Charcoal,
                    modifier = Modifier.weight(1f).testTag("cat_services"),
                    onClick = { onOpenFilterDiscover(DiscoverFilter.SERVICES) }
                )
                CategoryQuickTile(
                    title = "Deals",
                    icon = Icons.Filled.LocalOffer,
                    bg = Color(0xFFFFE4EC),
                    tint = Color(0xFFBE185D),
                    modifier = Modifier.weight(1f).testTag("cat_deals"),
                    onClick = { onOpenFilterDiscover(DiscoverFilter.DEALS) }
                )
                CategoryQuickTile(
                    title = "Stores",
                    icon = Icons.Filled.Storefront,
                    bg = Color(0xFFE0F2FE),
                    tint = Color(0xFF0369A1),
                    modifier = Modifier.weight(1f).testTag("cat_stores"),
                    onClick = { onOpenFilterDiscover(DiscoverFilter.STORES) }
                )
            }
        }

        // Hero Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onOpenFilterDiscover(DiscoverFilter.FOR_YOU) },
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_campus),
                        contentDescription = "Your Campus Marketplace Hero Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        DarkPurple.copy(alpha = 0.92f),
                                        PrimaryPurple.copy(alpha = 0.72f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Surface(
                                color = PibGold,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "PIB COLLEGE OFFICIAL",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Charcoal,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.hero_title),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = stringResource(R.string.tagline),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = PibGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                        Button(
                            onClick = { onOpenFilterDiscover(DiscoverFilter.FOR_YOU) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PureWhite,
                                contentColor = PrimaryPurple
                            ),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("hero_explore_button")
                        ) {
                            Text(
                                text = stringResource(R.string.hero_cta),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Featured Products
        item {
            Spacer(modifier = Modifier.height(22.dp))
            SectionHeader(
                title = "Featured Products",
                actionLabel = "See All",
                onAction = { onOpenFilterDiscover(DiscoverFilter.PRODUCTS) }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featuredProducts, key = { it.id }) { item ->
                    ProductCard(
                        item = item,
                        isFavorite = favorites.contains(item.id),
                        onClick = { onProductClick(item.id) },
                        onToggleFavorite = { onToggleFavorite(item.id) },
                        onAddToCart = { onAddToCart(item) },
                        modifier = Modifier.width(172.dp)
                    )
                }
            }
        }

        // Special Deals Banner
        item {
            Spacer(modifier = Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(PrimaryPurple, Color(0xFF7B4DFF))))
                    .clickable { onOpenFilterDiscover(DiscoverFilter.DEALS) }
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = PibGold,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "SPECIAL DEALS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Charcoal,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.special_deals_title),
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = stringResource(R.string.special_deals_subtitle),
                            style = MaterialTheme.typography.bodySmall.copy(color = Lavender)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = { onOpenFilterDiscover(DiscoverFilter.DEALS) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PibGold,
                            contentColor = Charcoal
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("check_deals_button")
                    ) {
                        Text(
                            text = stringResource(R.string.special_deals_cta),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }
        }

        // Featured Services
        item {
            Spacer(modifier = Modifier.height(22.dp))
            SectionHeader(
                title = "Featured Services",
                actionLabel = "Explore",
                onAction = { onOpenFilterDiscover(DiscoverFilter.SERVICES) }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featuredServices, key = { it.id }) { service ->
                    Card(
                        modifier = Modifier
                            .width(230.dp)
                            .clickable { onProductClick(service.id) }
                            .testTag("service_card_${service.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductImageArtwork(
                                imageKey = service.imageKey,
                                customImageUri = service.customImageUri,
                                contentDescription = service.title,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = service.sellerName,
                                    style = MaterialTheme.typography.labelSmall.copy(color = PrimaryPurple, fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = service.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatRupiah(service.price),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = PrimaryPurple,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Stores
        item {
            Spacer(modifier = Modifier.height(22.dp))
            SectionHeader(
                title = "Featured Stores",
                actionLabel = "All Stores",
                onAction = { onOpenFilterDiscover(DiscoverFilter.STORES) }
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(stores, key = { it.id }) { store ->
                    Card(
                        modifier = Modifier
                            .width(210.dp)
                            .clickable { onStoreClick(store.id) }
                            .testTag("featured_store_${store.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = Lavender,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Storefront,
                                            contentDescription = null,
                                            tint = PrimaryPurple
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = store.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (store.isVerified) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Filled.Verified,
                                                contentDescription = "Verified",
                                                tint = PrimaryPurple,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = store.categoryTag,
                                        style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = PibGold, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${store.rating}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                Text(
                                    text = "${store.totalSalesCount} sales",
                                    style = MaterialTheme.typography.labelSmall.copy(color = PrimaryPurple, fontWeight = FontWeight.SemiBold)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Smart Campus AI Concierge Entry Card
        item {
            Spacer(modifier = Modifier.height(22.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onOpenAiAssistant)
                    .testTag("home_ai_assistant_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Lavender),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = PrimaryPurple,
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = PibGold)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PIB Campus Smart Concierge",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = DarkPurple,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Ask for gift bundles under Rp100k or seller pricing tips",
                            style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Smart Concierge",
                        tint = PrimaryPurple
                    )
                }
            }
        }
    }

    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            title = { Text("Campus Notifications", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(color = Lavender, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Flash Deal: 22% OFF Homemade Brownies", fontWeight = FontWeight.Bold, color = DarkPurple)
                            Text("Sweet Bites freshly baked batch ready at Gedung C!", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Surface(color = GoldContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Free Campus Delivery", fontWeight = FontWeight.Bold, color = Charcoal)
                            Text("Orders Rp50.000+ ship free anywhere on PIB campus.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotifications = false }) {
                    Text("Got it", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun CategoryQuickTile(
    title: String,
    icon: ImageVector,
    bg: Color,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = bg,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.size(56.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = title, tint = tint, modifier = Modifier.size(26.dp))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )
        TextButton(onClick = onAction) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = PrimaryPurple,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
