package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.ListingType
import com.example.model.MarketplaceItem
import com.example.model.OrderRecord
import com.example.model.ProductCategory
import com.example.model.StoreInfo
import com.example.model.formatRupiah
import com.example.ui.components.ProductCard
import com.example.ui.components.ProductImageArtwork
import com.example.ui.components.VerifiedMemberPill
import com.example.ui.theme.Charcoal
import com.example.ui.theme.DarkPurple
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.Lavender
import com.example.ui.theme.PibGold
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftLavenderBorder
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun StoreDetailScreen(
    store: StoreInfo,
    storeProducts: List<MarketplaceItem>,
    favorites: Set<String>,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (MarketplaceItem) -> Unit
) {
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
                    Text(store.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(PrimaryPurple, DarkPurple)))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = PureWhite, shape = RoundedCornerShape(16.dp), modifier = Modifier.size(60.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (!store.logoUri.isNullOrBlank()) {
                                        AsyncImage(
                                            model = Uri.parse(store.logoUri),
                                            contentDescription = store.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(Icons.Filled.Storefront, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(30.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(store.name, style = MaterialTheme.typography.headlineSmall.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(4.dp))
                                VerifiedMemberPill(label = store.categoryTag)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(store.description, style = MaterialTheme.typography.bodyMedium.copy(color = Lavender))
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = PibGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${store.rating} Rating", style = MaterialTheme.typography.labelMedium.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = PibGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(store.location, style = MaterialTheme.typography.labelSmall.copy(color = Lavender))
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Store Catalog (${storeProducts.size})",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            val rows = storeProducts.chunked(2)
            items(rows) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { item ->
                        ProductCard(
                            item = item,
                            isFavorite = favorites.contains(item.id),
                            onClick = { onProductClick(item.id) },
                            onToggleFavorite = { onToggleFavorite(item.id) },
                            onAddToCart = { onAddToCart(item) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun MyStoreScreen(
    myStore: StoreInfo?,
    myProducts: List<MarketplaceItem>,
    orders: List<OrderRecord>,
    onCreateOrUpdateStore: (name: String, desc: String, tag: String, loc: String, phone: String, logoUri: String?) -> Unit,
    onUpsertListing: (
        existingId: String?,
        title: String,
        type: ListingType,
        cat: ProductCategory,
        price: Long,
        origPrice: Long?,
        desc: String,
        stock: Int,
        imageKey: String,
        customUri: String?
    ) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateStock: (String, Int) -> Unit,
    onOpenSellerDashboard: () -> Unit,
    onOpenOrderTracking: (String) -> Unit
) {
    var showStoreDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<MarketplaceItem?>(null) }
    var showAddListingDialog by remember { mutableStateOf(false) }
    var defaultAddType by remember { mutableStateOf(ListingType.PRODUCT) }
    var selectedSection by remember { mutableIntStateOf(0) } // 0 = Products & Inventory, 1 = Store Orders

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 110.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("My Store", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
                        Text("Manage your campus venture & inventory", style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText))
                    }
                    OutlinedButton(
                        onClick = onOpenSellerDashboard,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryPurple),
                        modifier = Modifier.testTag("open_seller_dashboard_button")
                    ) {
                        Icon(Icons.Filled.Analytics, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Analytics", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (myStore == null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(color = Lavender, shape = CircleShape, modifier = Modifier.size(72.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Storefront, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(36.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text("Launch Your Campus Store", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Sell snacks, handmade crafts, campus merch, or creative student services directly to the PIB College community.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = { showStoreDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("create_store_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Create Store", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Active Store Banner Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(PrimaryPurple, DarkPurple)))
                        .padding(18.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = PureWhite, shape = RoundedCornerShape(14.dp), modifier = Modifier.size(54.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (!myStore.logoUri.isNullOrBlank()) {
                                        AsyncImage(
                                            model = Uri.parse(myStore.logoUri),
                                            contentDescription = myStore.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(Icons.Filled.Storefront, contentDescription = null, tint = PrimaryPurple)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(myStore.name, style = MaterialTheme.typography.titleLarge.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                                Text("${myStore.categoryTag} • ${myStore.location}", style = MaterialTheme.typography.labelSmall.copy(color = Lavender))
                            }
                            IconButton(onClick = { showStoreDialog = true }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit Store", tint = PibGold)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(myStore.description, style = MaterialTheme.typography.bodySmall.copy(color = Lavender))
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Phone, contentDescription = null, tint = PibGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(myStore.contactPhone, style = MaterialTheme.typography.labelSmall.copy(color = PureWhite))
                        }
                    }
                }
            }

            // Quick Actions + Section Tabs
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            defaultAddType = ListingType.PRODUCT
                            editingProduct = null
                            showAddListingDialog = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                        modifier = Modifier.weight(1f).testTag("mystore_add_product_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Product", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            defaultAddType = ListingType.SERVICE
                            editingProduct = null
                            showAddListingDialog = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryPurple),
                        modifier = Modifier.weight(1f).testTag("mystore_add_service_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Service", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0 to "Products (${myProducts.size})", 1 to "Orders (${orders.size})").forEach { (idx, label) ->
                        val active = selectedSection == idx
                        Surface(
                            color = if (active) PrimaryPurple else Lavender,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedSection = idx }
                        ) {
                            Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (active) PureWhite else DarkPurple,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (selectedSection == 0) {
                if (myProducts.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Filled.Inventory2, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No listings yet", fontWeight = FontWeight.Bold)
                                Text("Tap Add Product or Add Service above to start selling.", style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText))
                            }
                        }
                    }
                } else {
                    items(myProducts, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductImageArtwork(
                                    imageKey = item.imageKey,
                                    customImageUri = item.customImageUri,
                                    contentDescription = item.title,
                                    modifier = Modifier.size(66.dp).clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(formatRupiah(item.price), style = MaterialTheme.typography.labelLarge.copy(color = PrimaryPurple, fontWeight = FontWeight.ExtraBold))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Stock: ", style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText))
                                        TextButton(
                                            onClick = { onUpdateStock(item.id, item.stock - 1) },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                        ) { Text("-", fontWeight = FontWeight.Bold) }
                                        Text("${item.stock}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                        TextButton(
                                            onClick = { onUpdateStock(item.id, item.stock + 1) },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                        ) { Text("+", fontWeight = FontWeight.Bold) }
                                    }
                                }
                                IconButton(onClick = {
                                    editingProduct = item
                                    showAddListingDialog = true
                                }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit listing", tint = PrimaryPurple)
                                }
                                IconButton(onClick = { onDeleteProduct(item.id) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete listing", tint = ErrorRed)
                                }
                            }
                        }
                    }
                }
            } else {
                items(orders, key = { it.id }) { order ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clickable { onOpenOrderTracking(order.id) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(order.orderCode, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                                Surface(color = Lavender, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        order.status.label,
                                        style = MaterialTheme.typography.labelSmall.copy(color = DarkPurple, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Buyer: ${order.recipientName} • ${formatRupiah(order.totalAmount)}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                        }
                    }
                }
            }
        }
    }

    if (showStoreDialog) {
        StoreEditorDialog(
            existing = myStore,
            onDismiss = { showStoreDialog = false },
            onSave = { name, desc, tag, loc, phone, logoUri ->
                onCreateOrUpdateStore(name, desc, tag, loc, phone, logoUri)
                showStoreDialog = false
            }
        )
    }

    if (showAddListingDialog) {
        ListingEditorDialog(
            existing = editingProduct,
            defaultType = defaultAddType,
            onDismiss = { showAddListingDialog = false },
            onSave = { title, type, cat, price, origPrice, desc, stock, key, customUri ->
                onUpsertListing(editingProduct?.id, title, type, cat, price, origPrice, desc, stock, key, customUri)
                showAddListingDialog = false
            }
        )
    }
}

@Composable
fun StoreEditorDialog(
    existing: StoreInfo?,
    onDismiss: () -> Unit,
    onSave: (name: String, desc: String, tag: String, loc: String, phone: String, logoUri: String?) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var desc by remember { mutableStateOf(existing?.description ?: "") }
    var tag by remember { mutableStateOf(existing?.categoryTag ?: "Student Venture") }
    var loc by remember { mutableStateOf(existing?.location ?: "PIB Entrepreneurship Hub") }
    var phone by remember { mutableStateOf(existing?.contactPhone ?: "+62 812-3456-7890") }
    var logoUri by remember { mutableStateOf(existing?.logoUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) logoUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Create PIB Store" else "Edit Store", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, tint = PrimaryPurple)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (logoUri != null) "Logo Selected (Change)" else "Pick Store Logo Photo", color = PrimaryPurple)
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Store Name") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Store Description") }, minLines = 2)
                OutlinedTextField(value = tag, onValueChange = { tag = it }, label = { Text("Category Tag") }, singleLine = true)
                OutlinedTextField(value = loc, onValueChange = { loc = it }, label = { Text("Campus Location") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Phone") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name, desc.ifBlank { "Student venture at PIB College." }, tag, loc, phone, logoUri)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Text(if (existing == null) "Create Store" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ListingEditorDialog(
    existing: MarketplaceItem?,
    defaultType: ListingType,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        type: ListingType,
        cat: ProductCategory,
        price: Long,
        origPrice: Long?,
        desc: String,
        stock: Int,
        imageKey: String,
        customUri: String?
    ) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var type by remember { mutableStateOf(existing?.listingType ?: defaultType) }
    var category by remember {
        mutableStateOf(
            existing?.category
                ?: if (defaultType == ListingType.SERVICE) ProductCategory.CREATIVE_DESIGN else ProductCategory.FOOD_BEVERAGE
        )
    }
    var priceText by remember { mutableStateOf(existing?.price?.toString() ?: "") }
    var origPriceText by remember { mutableStateOf(existing?.originalPrice?.toString() ?: "") }
    var stockText by remember { mutableStateOf(existing?.stock?.toString() ?: "20") }
    var desc by remember { mutableStateOf(existing?.description ?: "") }
    var customUri by remember { mutableStateOf(existing?.customImageUri) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) customUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when {
                    existing != null -> "Edit Listing"
                    type == ListingType.SERVICE -> "Add Campus Service"
                    else -> "Add Campus Product"
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ListingType.entries.forEach { t ->
                        val selected = type == t
                        Surface(
                            color = if (selected) PrimaryPurple else Lavender,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable { type = t }
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(t.label, color = if (selected) PureWhite else DarkPurple, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, tint = PrimaryPurple)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (customUri != null) "Photo Attached (Change)" else "Attach Product Photo", color = PrimaryPurple)
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter(Char::isDigit) },
                    label = { Text("Price (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = origPriceText,
                    onValueChange = { origPriceText = it.filter(Char::isDigit) },
                    label = { Text("Original Price (Optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it.filter(Char::isDigit) },
                    label = { Text("Inventory Stock") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Text("Category", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ProductCategory.entries.filter { it != ProductCategory.ALL }) { cat ->
                        val selected = category == cat
                        Surface(
                            color = if (selected) PrimaryPurple else Lavender,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable { category = cat }
                        ) {
                            Text(
                                cat.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (selected) PureWhite else DarkPurple,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: 25000L
                    val orig = origPriceText.toLongOrNull()
                    val stock = stockText.toIntOrNull() ?: 10
                    val defaultKey = when (category) {
                        ProductCategory.FOOD_BEVERAGE -> "brownies"
                        ProductCategory.MERCHANDISE -> "tote_bag"
                        ProductCategory.STATIONERY -> "stationery"
                        ProductCategory.CREATIVE_DESIGN -> "graphic_design"
                        ProductCategory.MEDIA_PHOTO -> "photography"
                        else -> "tutoring"
                    }
                    if (title.isNotBlank()) {
                        onSave(
                            title,
                            type,
                            category,
                            price,
                            orig,
                            desc.ifBlank { "Crafted for the PIB College community." },
                            stock,
                            existing?.imageKey ?: defaultKey,
                            customUri
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
            ) {
                Text("Publish")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun SellerDashboardScreen(
    products: List<MarketplaceItem>,
    orders: List<OrderRecord>,
    onBack: () -> Unit
) {
    val totalRevenue = remember(orders, products) {
        val ordersSum = orders.sumOf { it.totalAmount }
        ordersSum + products.take(3).sumOf { it.price * (it.soldCount.coerceAtMost(25)) }
    }
    val totalSalesUnits = remember(products) { products.sumOf { it.soldCount } }
    val weeklyBars = remember { listOf(420_000f, 680_000f, 540_000f, 890_000f, 760_000f, 1_120_000f, 980_000f) }
    val dayLabels = remember { listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun") }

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
                    Text("Seller Dashboard", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Revenue Summary
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(PrimaryPurple, DarkPurple)))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = PibGold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Campus Revenue Overview", style = MaterialTheme.typography.labelLarge.copy(color = Lavender))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = formatRupiah(totalRevenue),
                            style = MaterialTheme.typography.displaySmall.copy(color = PureWhite, fontWeight = FontWeight.ExtraBold)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(color = SuccessContainer, shape = RoundedCornerShape(999.dp)) {
                            Text(
                                "+18.4% vs last week",
                                style = MaterialTheme.typography.labelSmall.copy(color = SuccessGreen, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // KPI Grid Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardKpiCard("Total Sales", "$totalSalesUnits", Icons.Filled.TrendingUp, Modifier.weight(1f))
                    DashboardKpiCard("Orders", "${orders.size + 14}", Icons.Filled.ReceiptLong, Modifier.weight(1f))
                    DashboardKpiCard("Products", "${products.size}", Icons.Filled.Inventory2, Modifier.weight(1f))
                }
            }

            // Revenue Bar Chart Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Weekly Revenue Statistics", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("Daily campus transactions (IDR)", style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText))
                        Spacer(modifier = Modifier.height(16.dp))
                        val maxVal = weeklyBars.maxOrNull() ?: 1f
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        ) {
                            val barCount = weeklyBars.size
                            val slotW = size.width / barCount
                            val barW = slotW * 0.52f
                            weeklyBars.forEachIndexed { idx, value ->
                                val ratio = (value / maxVal).coerceIn(0.1f, 1f)
                                val barH = size.height * ratio
                                val left = idx * slotW + (slotW - barW) / 2f
                                val top = size.height - barH
                                drawRoundRect(
                                    color = if (idx == 5) PibGold else PrimaryPurple,
                                    topLeft = Offset(left, top),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            dayLabels.forEach { day ->
                                Text(day, style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText))
                            }
                        }
                    }
                }
            }

            // Top Product Performance
            item {
                Text("Product Performance", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }

            items(products.sortedByDescending { it.soldCount }.take(5), key = { it.id }) { prod ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductImageArtwork(
                            imageKey = prod.imageKey,
                            customImageUri = prod.customImageUri,
                            contentDescription = prod.title,
                            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text("${prod.soldDisplay} sold • ★ ${prod.rating}", style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText))
                        }
                        Text(
                            formatRupiah(prod.price * prod.soldCount.coerceAtMost(40)),
                            style = MaterialTheme.typography.labelLarge.copy(color = PrimaryPurple, fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }

            // Recent Transactions
            item {
                Text("Recent Transactions", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
            items(orders.take(5), key = { it.id }) { order ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(order.orderCode, fontWeight = FontWeight.Bold, color = PrimaryPurple)
                            Text(order.itemsSummary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatRupiah(order.totalAmount), fontWeight = FontWeight.ExtraBold)
                            Text(order.paymentMethod.name, style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardKpiCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Surface(color = Lavender, shape = RoundedCornerShape(10.dp), modifier = Modifier.size(34.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = Charcoal))
            Text(title, style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText))
        }
    }
}
