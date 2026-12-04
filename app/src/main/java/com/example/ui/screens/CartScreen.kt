package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CartEntry
import com.example.model.ListingType
import com.example.model.formatRupiah
import com.example.ui.components.ProductImageArtwork
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.Lavender
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftLavenderBorder
import com.example.ui.theme.SuccessGreen

@Composable
fun CartScreen(
    cartEntries: List<CartEntry>,
    onBack: () -> Unit,
    onToggleSelect: (String) -> Unit,
    onToggleSelectAll: (Boolean) -> Unit,
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onCheckout: () -> Unit,
    onExploreClick: () -> Unit
) {
    val selectedItems = cartEntries.filter { it.isSelected }
    val allSelected = cartEntries.isNotEmpty() && selectedItems.size == cartEntries.size
    val subtotal = selectedItems.sumOf { it.lineTotal }
    val shippingFee = if (selectedItems.isEmpty() || subtotal >= 50_000L || selectedItems.all { it.item.listingType == ListingType.SERVICE }) 0L else 5_000L
    val totalPayment = subtotal + shippingFee

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Shopping Cart",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${cartEntries.sumOf { it.quantity }} item(s) in bag",
                            style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText)
                        )
                    }
                }
            }
        },
        bottomBar = {
            if (cartEntries.isNotEmpty()) {
                Surface(shadowElevation = 12.dp, color = MaterialTheme.colorScheme.surface) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Subtotal (${selectedItems.sumOf { it.quantity }} items)", style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText))
                            Text(formatRupiah(subtotal), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Campus Shipping Fee", style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText))
                            Text(
                                text = if (shippingFee == 0L) "FREE" else formatRupiah(shippingFee),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (shippingFee == 0L) SuccessGreen else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = SoftLavenderBorder)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Total Payment", style = MaterialTheme.typography.labelMedium.copy(color = SecondaryText))
                                Text(
                                    text = formatRupiah(totalPayment),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = PrimaryPurple,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                            Button(
                                onClick = onCheckout,
                                enabled = selectedItems.isNotEmpty(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                modifier = Modifier.height(50.dp).testTag("cart_checkout_button")
                            ) {
                                Text("Checkout (${selectedItems.size})", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (cartEntries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(color = Lavender, shape = CircleShape, modifier = Modifier.size(80.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(38.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Your campus cart is empty", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Explore homemade snacks, PIB merchandise, and student services.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onExploreClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                    ) {
                        Text("Explore Marketplace", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggleSelectAll(!allSelected) }
                    ) {
                        Checkbox(
                            checked = allSelected,
                            onCheckedChange = { onToggleSelectAll(it) },
                            colors = CheckboxDefaults.colors(checkedColor = PrimaryPurple)
                        )
                        Text("Select All (${cartEntries.size} items)", fontWeight = FontWeight.SemiBold)
                    }
                }

                items(cartEntries, key = { it.productId }) { entry ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = entry.isSelected,
                                onCheckedChange = { onToggleSelect(entry.productId) },
                                colors = CheckboxDefaults.colors(checkedColor = PrimaryPurple)
                            )
                            ProductImageArtwork(
                                imageKey = entry.item.imageKey,
                                customImageUri = entry.item.customImageUri,
                                contentDescription = entry.item.title,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.item.sellerName,
                                    style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText)
                                )
                                Text(
                                    text = entry.item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatRupiah(entry.item.price),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = PrimaryPurple,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = Lavender,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .clickable { onUpdateQuantity(entry.productId, entry.quantity - 1) }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("-", fontWeight = FontWeight.Bold, color = PrimaryPurple)
                                            }
                                        }
                                        Text(
                                            text = "${entry.quantity}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        )
                                        Surface(
                                            color = PrimaryPurple,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .clickable { onUpdateQuantity(entry.productId, entry.quantity + 1) }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("+", fontWeight = FontWeight.Bold, color = PureWhite)
                                            }
                                        }
                                    }
                                    IconButton(
                                        onClick = { onRemoveItem(entry.productId) },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove item", tint = ErrorRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
