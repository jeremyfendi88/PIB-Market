package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DesignServices
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.MarketplaceItem
import com.example.model.formatRupiah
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
fun PibMarketLogo(
    modifier: Modifier = Modifier,
    showTagline: Boolean = false,
    onDarkBackground: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(PrimaryPurple, DarkPurple)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(22.dp)) {
                val w = size.width
                val h = size.height
                // Bag handle
                drawArc(
                    color = PureWhite,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.28f, h * 0.05f),
                    size = Size(w * 0.44f, h * 0.36f),
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
                // Bag body
                drawRoundRect(
                    color = PureWhite,
                    topLeft = Offset(w * 0.14f, h * 0.30f),
                    size = Size(w * 0.72f, h * 0.62f),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                // Gold diamond crest inside bag
                val diamond = Path().apply {
                    moveTo(w * 0.50f, h * 0.42f)
                    lineTo(w * 0.67f, h * 0.61f)
                    lineTo(w * 0.50f, h * 0.80f)
                    lineTo(w * 0.33f, h * 0.61f)
                    close()
                }
                drawPath(path = diamond, color = PibGold)
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "PIB",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = if (onDarkBackground) PureWhite else PrimaryPurple
                    )
                )
                Text(
                    text = "Market",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (onDarkBackground) PibGold else Charcoal
                    )
                )
            }
            if (showTagline) {
                Text(
                    text = "Connect. Shop. Grow.",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (onDarkBackground) Lavender else SecondaryText
                    )
                )
            }
        }
    }
}

@Composable
fun ProductImageArtwork(
    imageKey: String,
    customImageUri: String? = null,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (!customImageUri.isNullOrBlank()) {
        AsyncImage(
            model = Uri.parse(customImageUri),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
        return
    }

    val drawableRes = when (imageKey) {
        "brownies", "brownies_detail" -> R.drawable.img_brownies_box
        "coffee" -> R.drawable.img_iced_coffee
        "tote_bag" -> R.drawable.img_tote_bag
        else -> null
    }

    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        val (bgColors, iconVector, accentColor, labelText) = when (imageKey) {
            "hoodie" -> Quad(
                listOf(Color(0xFF3E18B8), Color(0xFF6E48F5)),
                Icons.Filled.Checkroom,
                PibGold,
                "PIB VARSITY"
            )
            "stationery" -> Quad(
                listOf(Color(0xFFEDE5FF), Color(0xFFD5C4FF)),
                Icons.Filled.EditNote,
                PrimaryPurple,
                "STUDY KIT"
            )
            "graphic_design" -> Quad(
                listOf(Color(0xFF301078), Color(0xFF5A2CEB)),
                Icons.Filled.DesignServices,
                PibGold,
                "DESIGN LAB"
            )
            "branding" -> Quad(
                listOf(Color(0xFF4B20DF), Color(0xFF835CFF)),
                Icons.Filled.Brush,
                PureWhite,
                "BRAND KIT"
            )
            "photography" -> Quad(
                listOf(Color(0xFF25232D), Color(0xFF4B20DF)),
                Icons.Filled.CameraAlt,
                PibGold,
                "CAMPUS PHOTO"
            )
            "video_edit" -> Quad(
                listOf(Color(0xFF3B1396), Color(0xFF7B4DFF)),
                Icons.Filled.MovieCreation,
                PibGold,
                "REELS EDIT"
            )
            "tutoring" -> Quad(
                listOf(Color(0xFFFFF4D6), Color(0xFFEDE5FF)),
                Icons.Filled.School,
                PrimaryPurple,
                "TUTORING"
            )
            else -> Quad(
                listOf(Lavender, Color(0xFFD8C8FF)),
                Icons.Filled.AutoAwesome,
                PrimaryPurple,
                "PIB CAMPUS"
            )
        }

        Box(
            modifier = modifier.background(Brush.linearGradient(bgColors)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = PureWhite.copy(alpha = 0.14f),
                    radius = size.minDimension * 0.45f,
                    center = Offset(size.width * 0.85f, size.height * 0.18f)
                )
                drawCircle(
                    color = PibGold.copy(alpha = 0.18f),
                    radius = size.minDimension * 0.25f,
                    center = Offset(size.width * 0.16f, size.height * 0.85f)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        letterSpacing = 0.8.sp
                    )
                )
            }
        }
    }
}

private data class Quad(
    val colors: List<Color>,
    val icon: ImageVector,
    val accent: Color,
    val label: String
)

@Composable
fun ProductCard(
    item: MarketplaceItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier,
    imageHeight: Dp = 132.dp
) {
    Card(
        modifier = modifier
            .testTag("product_card_${item.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SoftLavenderBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            ) {
                ProductImageArtwork(
                    imageKey = item.imageKey,
                    customImageUri = item.customImageUri,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )

                if (item.discountPercent > 0) {
                    Surface(
                        color = PibGold,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "${item.discountPercent}% OFF",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Charcoal
                            ),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                } else if (item.isNewArrival) {
                    Surface(
                        color = PrimaryPurple,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "NEW",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            ),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(48.dp)
                        .testTag("favorite_button_${item.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(PureWhite.copy(alpha = 0.92f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove from wishlist" else "Add to wishlist",
                            tint = if (isFavorite) Color(0xFFE11D48) else SecondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.sellerName,
                        style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (item.sellerVerified) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = "Verified PIB Seller",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = PibGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${item.rating}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "• ${item.soldDisplay} sold",
                        style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = formatRupiah(item.price),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryPurple
                            )
                        )
                        if (item.originalPrice != null && item.originalPrice > item.price) {
                            Text(
                                text = formatRupiah(item.originalPrice),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = SecondaryText,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            )
                        }
                    }
                    Surface(
                        color = Lavender,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onAddToCart)
                            .testTag("add_cart_button_${item.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AddShoppingCart,
                                contentDescription = "Add ${item.title} to cart",
                                tint = PrimaryPurple,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VerifiedMemberPill(
    label: String = "Verified PIB Member",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = GoldContainer,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = PrimaryPurple,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Charcoal
                )
            )
        }
    }
}

enum class BottomTab(val route: String, val label: String) {
    HOME("home", "Home"),
    DISCOVER("discover", "Discover"),
    MY_STORE("my_store", "My Store"),
    PROFILE("profile", "Profile")
}

@Composable
fun PibBottomNavigationBar(
    currentRoute: String?,
    onNavigateTab: (String) -> Unit,
    onCenterAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTabItem(
                selected = currentRoute == BottomTab.HOME.route,
                label = BottomTab.HOME.label,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "nav_home",
                onClick = { onNavigateTab(BottomTab.HOME.route) }
            )
            NavTabItem(
                selected = currentRoute == BottomTab.DISCOVER.route,
                label = BottomTab.DISCOVER.label,
                selectedIcon = Icons.Filled.Explore,
                unselectedIcon = Icons.Outlined.Explore,
                testTag = "nav_discover",
                onClick = { onNavigateTab(BottomTab.DISCOVER.route) }
            )

            // Center large circular purple Add (+) button
            Box(
                modifier = Modifier
                    .offset(y = (-6).dp)
                    .size(56.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(PrimaryPurple, DarkPurple))
                    )
                    .border(3.dp, PureWhite, CircleShape)
                    .clickable(onClick = onCenterAddClick)
                    .testTag("nav_add_center"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add product, service, or store",
                    tint = PureWhite,
                    modifier = Modifier.size(28.dp)
                )
            }

            NavTabItem(
                selected = currentRoute == BottomTab.MY_STORE.route,
                label = BottomTab.MY_STORE.label,
                selectedIcon = Icons.Filled.Storefront,
                unselectedIcon = Icons.Outlined.Storefront,
                testTag = "nav_my_store",
                onClick = { onNavigateTab(BottomTab.MY_STORE.route) }
            )
            NavTabItem(
                selected = currentRoute == BottomTab.PROFILE.route,
                label = BottomTab.PROFILE.label,
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "nav_profile",
                onClick = { onNavigateTab(BottomTab.PROFILE.route) }
            )
        }
    }
}

@Composable
private fun NavTabItem(
    selected: Boolean,
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = if (selected) PrimaryPurple else SecondaryText,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) PrimaryPurple else SecondaryText
            )
        )
    }
}

@Composable
fun CartHeaderIcon(
    cartCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(48.dp).testTag("header_cart_button")
    ) {
        BadgedBox(
            badge = {
                if (cartCount > 0) {
                    Badge(containerColor = PibGold, contentColor = Charcoal) {
                        Text(text = if (cartCount > 99) "99+" else cartCount.toString())
                    }
                }
            }
        ) {
            Icon(
                imageVector = Icons.Filled.AddShoppingCart,
                contentDescription = "Shopping Cart",
                tint = Charcoal
            )
        }
    }
}
