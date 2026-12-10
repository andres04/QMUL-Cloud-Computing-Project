package qmul.marketplace.presentation.productdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import qmul.marketplace.domain.model.ProductColor
import qmul.marketplace.domain.model.ProductDetail
import qmul.marketplace.navigation.Destination
import qmul.marketplace.presentation.catalog.components.CatalogTopBar
import qmul.marketplace.presentation.productdetail.components.ProductGallery
import qmul.marketplace.presentation.productdetail.components.ProductQuantitySelector
import qmul.marketplace.presentation.productdetail.components.ProductSpecsList

/**
 * Mobile layout for Product Detail screen matching mobile wireframe mockup with top back bar and fixed bottom action button.
 */
@Composable
fun ProductDetailMobileContent(
    state: ProductDetailState,
    onEvent: (ProductDetailEvents) -> Unit,
    onBackClick: () -> Unit,
    onNavigate: (Destination) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Universal Top Navigation Bar
        CatalogTopBar(
            cartItemCount = state.cartItemCount,
            isMobile = true,
            showSearch = false,
            showBackArrow = true,
            onBackClick = onBackClick,
            currentUser = state.currentUser,
            onLoginClick = { onNavigate(Destination.Login) },
            onLogoutClick = { onEvent(ProductDetailEvents.OnLogout) },
            onMyOrdersClick = { onNavigate(Destination.Orders) },
            onDashboardClick = { onNavigate(Destination.MerchantDashboard) },
            onBasketClick = { onNavigate(Destination.Basket) }
        )

        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

        val detail = state.productDetail
        if (state.isLoading || detail == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF0F172A))
            }
        } else {
            // Scrollable Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                // Brand
                Text(
                    text = detail.brand,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF64748B)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Title
                Text(
                    text = detail.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Image Gallery (Main + Thumbnails)
                ProductGallery(
                    images = detail.images,
                    selectedIndex = state.selectedImageIndex,
                    onImageSelected = { onEvent(ProductDetailEvents.OnImageSelected(it)) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Rating & Review Count
                val fullStars = detail.rating.toInt().coerceIn(0, 5)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (i in 1..5) {
                        Icon(
                            imageVector = if (i <= fullStars) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = "Star Rating",
                            tint = if (i <= fullStars) Color(0xFF0F172A) else Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${detail.rating} · ${detail.reviewCount} reviews",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF475569)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Price Row (Price, Original Price strikethrough, Discount badge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "£${detail.price}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    detail.originalPrice?.let { orig ->
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "£$orig",
                            fontSize = 14.sp,
                            color = Color(0xFF94A3B8),
                            textDecoration = TextDecoration.LineThrough
                        )
                    }

                    detail.discountPercentage?.let { disc ->
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0891B2))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Save $disc%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Description
                Text(
                    text = detail.description,
                    fontSize = 13.sp,
                    color = Color(0xFF334155),
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Quantity Selector
                ProductQuantitySelector(
                    quantity = state.selectedQuantity,
                    stockStatus = detail.stockStatus,
                    onQuantityChanged = { onEvent(ProductDetailEvents.OnQuantityChanged(it)) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Total Price Row
                val totalPrice = (detail.price * state.selectedQuantity).let { (it * 100).toInt() / 100.0 }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Price:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "£$totalPrice",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Specifications List (Colour, Size, Delivery, Returns, Warranty, Financing)
                ProductSpecsList(
                    colorName = detail.colorName,
                    sizeInfo = detail.sizeInfo,
                    deliveryInfo = detail.deliveryInfo,
                    returnPolicy = detail.returnPolicy,
                    warranty = detail.warranty,
                    financing = detail.financing
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Fixed Bottom Action Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onEvent(ProductDetailEvents.OnAddToCart) },
                        enabled = !state.isAddingToCart,
                        modifier = Modifier
                            .weight(1.2f)
                            .height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0891B2)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (state.isAddingToCart) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Add to basket",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Add to basket",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    OutlinedButton(
                        onClick = {
                            onEvent(ProductDetailEvents.OnBuyNow)
                            onNavigate(Destination.Checkout)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Buy now",
                            color = Color(0xFF0F172A),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ProductDetailMobileContentPreview() {
    val sampleDetail = ProductDetail(
        id = "1",
        title = "Aria 2 Wireless Headphones",
        brand = "Northwind Audio",
        price = 249.00,
        originalPrice = 299.00,
        discountPercentage = 17,
        rating = 4.6,
        reviewCount = 1284,
        description = "Adaptive noise cancelling, 38 hours of playback and studio-tuned 40 mm drivers...",
        colors = listOf(
            ProductColor("Midnight Black", "#0F172A"),
            ProductColor("Chalk White", "#F1F5F9")
        ),
        category = "Electronics"
    )
    MaterialTheme {
        ProductDetailMobileContent(
            state = ProductDetailState(productDetail = sampleDetail),
            onEvent = {},
            onBackClick = {}
        )
    }
}
