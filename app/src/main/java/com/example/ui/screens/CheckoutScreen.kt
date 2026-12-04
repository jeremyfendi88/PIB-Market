package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CartEntry
import com.example.model.ListingType
import com.example.model.PaymentMethod
import com.example.model.ShippingAddress
import com.example.model.formatRupiah
import com.example.ui.components.ProductImageArtwork
import com.example.ui.theme.Charcoal
import com.example.ui.theme.DarkPurple
import com.example.ui.theme.Lavender
import com.example.ui.theme.PrimaryPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftLavenderBorder
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun CheckoutScreen(
    items: List<CartEntry>,
    shippingAddress: ShippingAddress,
    onBack: () -> Unit,
    onUpdateAddress: (ShippingAddress) -> Unit,
    onPlaceOrder: (PaymentMethod) -> Unit
) {
    var activeStep by remember { mutableIntStateOf(0) } // 0: Checkout, 1: Payment, 2: Confirmation, 3: Done
    var selectedPayment by remember { mutableStateOf(PaymentMethod.QRIS) }
    var paymentConfirmed by remember { mutableStateOf(false) }
    var showChangeAddressDialog by remember { mutableStateOf(false) }

    val subtotal = items.sumOf { it.lineTotal }
    val shippingFee = if (items.isEmpty() || subtotal >= 50_000L || items.all { it.item.listingType == ListingType.SERVICE }) 0L else 5_000L
    val totalPayment = subtotal + shippingFee

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Text(
                            text = "Checkout",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    // 4-step progress indicator: Checkout -> Payment -> Confirmation -> Done
                    CheckoutStepIndicator(
                        activeStep = activeStep,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        },
        bottomBar = {
            Surface(shadowElevation = 12.dp, color = MaterialTheme.colorScheme.surface) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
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
                            onClick = {
                                if (activeStep < 2) {
                                    activeStep = 2
                                } else {
                                    onPlaceOrder(selectedPayment)
                                }
                            },
                            enabled = items.isNotEmpty() && (selectedPayment != PaymentMethod.QRIS || activeStep < 1 || paymentConfirmed || activeStep >= 2),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                            modifier = Modifier.height(50.dp).testTag("checkout_place_order_button")
                        ) {
                            Text(
                                text = if (activeStep < 2) "Review & Confirm" else stringResource(R.string.place_order),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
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
            // Order Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Order Summary",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        items.forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductImageArtwork(
                                    imageKey = entry.item.imageKey,
                                    customImageUri = entry.item.customImageUri,
                                    contentDescription = entry.item.title,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.item.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(
                                        "${entry.quantity}x • ${formatRupiah(entry.item.price)}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                                    )
                                }
                                Text(
                                    formatRupiah(entry.lineTotal),
                                    style = MaterialTheme.typography.titleSmall.copy(color = PrimaryPurple, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = SoftLavenderBorder)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText))
                            Text(formatRupiah(subtotal), fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Shipping Fee", style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText))
                            Text(
                                if (shippingFee == 0L) "Free Shipping" else formatRupiah(shippingFee),
                                color = if (shippingFee == 0L) SuccessGreen else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Shipping Information Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Shipping Information",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            TextButton(
                                onClick = { showChangeAddressDialog = true },
                                modifier = Modifier.testTag("checkout_change_address")
                            ) {
                                Text("Change Address", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = "${shippingAddress.recipientName} • ${shippingAddress.phone}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = shippingAddress.fullAddress,
                            style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(color = Lavender, shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Est. 45-60 mins", style = MaterialTheme.typography.labelSmall.copy(color = DarkPurple, fontWeight = FontWeight.Bold))
                                }
                            }
                            if (shippingFee == 0L) {
                                Surface(color = SuccessContainer, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        "Free Shipping",
                                        style = MaterialTheme.typography.labelSmall.copy(color = SuccessGreen, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Payment Methods
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Payment Method",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        PaymentMethod.entries.forEach { method ->
                            val selected = selectedPayment == method
                            val icon = when (method) {
                                PaymentMethod.COD -> Icons.Filled.Payments
                                PaymentMethod.BANK_TRANSFER -> Icons.Filled.AccountBalance
                                PaymentMethod.QRIS -> Icons.Filled.QrCode2
                            }
                            Surface(
                                color = if (selected) Lavender else MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) PrimaryPurple else SoftLavenderBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        selectedPayment = method
                                        activeStep = 1
                                        if (method != PaymentMethod.QRIS) paymentConfirmed = true
                                    }
                                    .testTag("payment_method_${method.name}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(icon, contentDescription = null, tint = PrimaryPurple)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(method.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text(method.subtitle, style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText))
                                    }
                                    RadioButton(
                                        selected = selected,
                                        onClick = {
                                            selectedPayment = method
                                            activeStep = 1
                                            if (method != PaymentMethod.QRIS) paymentConfirmed = true
                                        },
                                        colors = RadioButtonDefaults.colors(selectedColor = PrimaryPurple)
                                    )
                                }
                            }
                        }

                        // Payment Method Details & Simulation
                        Spacer(modifier = Modifier.height(10.dp))
                        when (selectedPayment) {
                            PaymentMethod.COD -> {
                                Surface(color = Lavender, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        "Siapkan uang pas sejumlah ${formatRupiah(totalPayment)} saat kurir PIB tiba di lokasi Anda.",
                                        style = MaterialTheme.typography.bodySmall.copy(color = DarkPurple),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            PaymentMethod.BANK_TRANSFER -> {
                                Surface(color = Lavender, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Rekening Virtual PIBMarket (BCA Campus)", fontWeight = FontWeight.Bold, color = DarkPurple)
                                        Text("8801 0812 3456 789 • a.n. PIBMarket Ecosystem", style = MaterialTheme.typography.bodySmall)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Demo simulation: Tap Place Order after reviewing total.", style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText))
                                    }
                                }
                            }
                            PaymentMethod.QRIS -> {
                                Surface(color = Lavender, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Scan QRIS PIBMarket", fontWeight = FontWeight.Bold, color = DarkPurple)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(140.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(PureWhite)
                                                .padding(12.dp)
                                        ) {
                                            QrisMatrixCanvas(modifier = Modifier.fillMaxSize())
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Amount: ${formatRupiah(totalPayment)}",
                                            style = MaterialTheme.typography.titleSmall.copy(color = PrimaryPurple, fontWeight = FontWeight.ExtraBold)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        if (paymentConfirmed) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("QRIS Payment Simulated & Confirmed", color = SuccessGreen, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = {
                                                    paymentConfirmed = true
                                                    activeStep = 2
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.testTag("qris_confirm_sim_button")
                                            ) {
                                                Text("Simulate QRIS Scan Paid", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Security Section
            item {
                Surface(
                    color = Lavender,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = PrimaryPurple, modifier = Modifier.size(26.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.security_headline),
                                style = MaterialTheme.typography.titleSmall.copy(color = DarkPurple, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = stringResource(R.string.security_subtext),
                                style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showChangeAddressDialog) {
        var name by remember { mutableStateOf(shippingAddress.recipientName) }
        var phone by remember { mutableStateOf(shippingAddress.phone) }
        var address by remember { mutableStateOf(shippingAddress.fullAddress) }
        AlertDialog(
            onDismissRequest = { showChangeAddressDialog = false },
            title = { Text("Update Campus Address", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Recipient Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true)
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Complete Address") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && address.isNotBlank()) {
                            onUpdateAddress(ShippingAddress(name.trim(), phone.trim(), address.trim()))
                            showChangeAddressDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangeAddressDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CheckoutStepIndicator(
    activeStep: Int,
    modifier: Modifier = Modifier
) {
    val steps = listOf("Checkout", "Payment", "Confirmation", "Done")
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        steps.forEachIndexed { index, label ->
            val completed = index < activeStep
            val current = index == activeStep
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                completed || current -> PrimaryPurple
                                else -> Lavender
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (completed) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = PureWhite, modifier = Modifier.size(13.dp))
                    } else {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (current) PureWhite else PrimaryPurple,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (completed || current) PrimaryPurple else SecondaryText,
                        fontWeight = if (current) FontWeight.Bold else FontWeight.Medium
                    )
                )
            }
        }
    }
}

@Composable
private fun QrisMatrixCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val pattern = listOf(
            "111101101111",
            "100100101001",
            "101101101011",
            "111101001111",
            "000010110000",
            "101110011010",
            "011001101101",
            "100110110011",
            "111101010101",
            "100100111010",
            "101101001101",
            "111101101011"
        )
        val cellW = size.width / pattern[0].length
        val cellH = size.height / pattern.size
        pattern.forEachIndexed { r, row ->
            row.forEachIndexed { c, ch ->
                if (ch == '1') {
                    drawRect(
                        color = Charcoal,
                        topLeft = Offset(c * cellW, r * cellH),
                        size = Size(cellW * 0.9f, cellH * 0.9f)
                    )
                }
            }
        }
    }
}
