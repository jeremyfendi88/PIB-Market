package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.model.MarketplaceItem
import com.example.model.ReviewItem
import com.example.model.formatRupiah
import com.example.ui.components.CartHeaderIcon
import com.example.ui.components.ProductImageArtwork
import com.example.ui.components.VerifiedMemberPill
import com.example.ui.theme.Charcoal
import com.example.ui.theme.DarkPurple
import com.example.ui.theme.Lavender
import com.example.ui.theme.PibGold
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftLavenderBorder

@Composable
fun ProductDetailScreen(
    product: MarketplaceItem,
    reviews: List<ReviewItem>,
    isFavorite: Boolean,
    cartCount: Int,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onVisitStore: (String) -> Unit,
    onAddToCart: (Int) -> Unit,
    onBuyNow: (Int) -> Unit,
    onOpenCart: () -> Unit,
    onSubmitReview: (Int, String) -> Unit
) {
    var selectedImageIndex by remember { mutableIntStateOf(0) }
    var quantity by remember { mutableIntStateOf(1) }
    var showChatDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }

    val gallery = remember(product) {
        if (product.galleryKeys.isNotEmpty()) product.galleryKeys else listOf(product.imageKey)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                shadowElevation = 12.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { showChatDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryPurple),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier.height(50.dp).testTag("detail_chat_seller")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "Chat Seller",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = { onAddToCart(quantity) },
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryPurple),
                        modifier = Modifier.weight(1f).height(50.dp).testTag("detail_add_to_cart")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddShoppingCart,
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { onBuyNow(quantity) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                        modifier = Modifier.weight(1.3f).height(50.dp).testTag("detail_buy_now")
                    ) {
                        Text(
                            text = "Buy Now",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Hero Image & Top Overlay Controls
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                ) {
                    ProductImageArtwork(
                        imageKey = gallery.getOrElse(selectedImageIndex) { product.imageKey },
                        customImageUri = if (selectedImageIndex == 0) product.customImageUri else null,
                        contentDescription = product.title,
                        modifier = Modifier.fillMaxSize()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = PureWhite.copy(alpha = 0.92f),
                            shape = CircleShape,
                            shadowElevation = 3.dp
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(48.dp).testTag("detail_back_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Charcoal)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = PureWhite.copy(alpha = 0.92f),
                                shape = CircleShape,
                                shadowElevation = 3.dp
                            ) {
                                IconButton(
                                    onClick = onToggleFavorite,
                                    modifier = Modifier.size(48.dp).testTag("detail_favorite_button")
                                ) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = "Wishlist",
                                        tint = if (isFavorite) Color(0xFFE11D48) else Charcoal
                                    )
                                }
                            }
                            Surface(
                                color = PureWhite.copy(alpha = 0.92f),
                                shape = CircleShape,
                                shadowElevation = 3.dp
                            ) {
                                CartHeaderIcon(cartCount = cartCount, onClick = onOpenCart)
                            }
                        }
                    }

                    if (product.discountPercent > 0) {
                        Surface(
                            color = PibGold,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "${product.discountPercent}% OFF",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Charcoal,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Thumbnail Gallery Strip
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(gallery) { idx, key ->
                        val selected = idx == selectedImageIndex
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) PrimaryPurple else SoftLavenderBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedImageIndex = idx }
                        ) {
                            ProductImageArtwork(
                                imageKey = key,
                                customImageUri = if (idx == 0) product.customImageUri else null,
                                contentDescription = "Thumbnail ${idx + 1}",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            // Main Title, Price & Stats
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = formatRupiah(product.price),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = PrimaryPurple,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        if (product.originalPrice != null && product.originalPrice > product.price) {
                            Text(
                                text = formatRupiah(product.originalPrice),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = SecondaryText,
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = product.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(color = Lavender, shape = RoundedCornerShape(10.dp)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = PibGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${product.rating}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = DarkPurple)
                                )
                                Text(
                                    text = " (${product.reviewCount + reviews.size} reviews)",
                                    style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText)
                                )
                            }
                        }
                        Text(
                            text = "${product.soldDisplay} sold",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = SecondaryText,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            text = "• Stock: ${product.stock}",
                            style = MaterialTheme.typography.labelMedium.copy(color = SecondaryText)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    // Quantity Picker row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Quantity",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = Lavender,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable { if (quantity > 1) quantity-- }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("-", fontWeight = FontWeight.Bold, color = PrimaryPurple)
                                }
                            }
                            Text(
                                text = "$quantity",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Surface(
                                color = PrimaryPurple,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable { if (quantity < product.stock) quantity++ }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("+", fontWeight = FontWeight.Bold, color = PureWhite)
                                }
                            }
                        }
                    }
                }
            }

            // Verified Seller Card
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Lavender,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Storefront, contentDescription = null, tint = PrimaryPurple)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = product.sellerName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                if (product.sellerVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = PrimaryPurple, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            VerifiedMemberPill(label = "Verified PIB Member")
                        }
                        OutlinedButton(
                            onClick = { onVisitStore(product.storeId) },
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryPurple),
                            modifier = Modifier.testTag("detail_visit_store")
                        ) {
                            Text("Visit Store", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Specifications & Description
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Description",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = product.description,
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface)
                        )

                        if (product.specifications.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = SoftLavenderBorder)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Specifications",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            product.specifications.forEach { (key, value) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText),
                                        modifier = Modifier.weight(0.42f)
                                    )
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.weight(0.58f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Customer Reviews
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Customer Reviews",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    TextButton(onClick = { showReviewDialog = true }) {
                        Text("Write Review", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(reviews, key = { it.id }) { rev ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(rev.authorName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text(rev.authorRole, style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                repeat(rev.rating) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = PibGold, modifier = Modifier.size(14.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(rev.dateLabel, style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(rev.comment, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }

    if (showChatDialog) {
        val messages = remember {
            mutableStateListOf(
                false to "Halo! Ada yang bisa ${product.sellerName} bantu tentang ${product.title}?"
            )
        }
        var draft by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showChatDialog = false },
            title = {
                Column {
                    Text("Chat ${product.sellerName}", fontWeight = FontWeight.Bold)
                    Text("Verified PIB Campus Seller", style = MaterialTheme.typography.labelSmall.copy(color = PrimaryPurple))
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    messages.forEach { (isMine, text) ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart
                        ) {
                            Surface(
                                color = if (isMine) PrimaryPurple else Lavender,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (isMine) PureWhite else Charcoal
                                    ),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text("Ask about pickup/stock...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            if (draft.isNotBlank()) {
                                messages.add(true to draft.trim())
                                messages.add(false to "Terima kasih! Stok ready dan bisa dikirim hari ini ke area kampus PIB.")
                                draft = ""
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = PrimaryPurple)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showChatDialog = false }) {
                    Text("Close", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showReviewDialog) {
        var rating by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("Rate ${product.title}", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "$star stars",
                                    tint = if (star <= rating) PibGold else SoftLavenderBorder
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Your campus review") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (comment.isNotBlank()) {
                            onSubmitReview(rating, comment)
                            showReviewDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text("Submit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
