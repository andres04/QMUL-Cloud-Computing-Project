package qmul.marketplace.presentation.basket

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import qmul.marketplace.domain.model.CartItem
import qmul.marketplace.domain.model.CartSummary
import qmul.marketplace.domain.model.Product
import qmul.marketplace.navigation.Destination
import qmul.marketplace.presentation.basket.components.BasketItemCard
import qmul.marketplace.presentation.basket.components.OrderSummaryPanel
import qmul.marketplace.presentation.catalog.components.CatalogTopBar

/**
 * Desktop layout for the Basket screen featuring a 2-column view (Left: Cart Items + Actions; Right: Order Summary card) without search bar.
 */
@Composable
fun BasketDesktopContent(
    modifier: Modifier = Modifier,
    state: BasketState,
    onEvent: (BasketEvents) -> Unit,
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // Desktop Top Bar with back arrow, 'Continue shopping' button, and session controls
        CatalogTopBar(
            searchQuery = "",
            onSearchQueryChanged = {},
            cartItemCount = state.summary.totalItems,
            isMobile = false,
            showSearch = false,
            showBackArrow = true,
            isBasketScreen = true,
            onBackClick = onBack,
            currentUser = state.currentUser,
            onLoginClick = { onNavigate(Destination.Login) },
            onLogoutClick = { onEvent(BasketEvents.OnLogout) },
            onMyOrdersClick = { onNavigate(Destination.Orders) },
            onBasketClick = { onNavigate(Destination.Basket) },
            onContinueShoppingClick = { onEvent(BasketEvents.OnContinueShopping) }
        )

        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp, vertical = 24.dp)
        ) {
            // Screen Title
            Text(
                text = "Your basket",
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${state.summary.totalItems} items · Free delivery on orders over £75 · Free returns within 30 days",
                fontSize = 13.sp,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (state.cartItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingCart,
                            contentDescription = "Empty Basket",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Your basket is empty",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { onEvent(BasketEvents.OnContinueShopping) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Start Shopping", color = Color.White)
                        }
                    }
                }
            } else {
                // 2-Column Layout: Left (Cart items list + Clear basket) | Right (Order summary)
                Row(
                    modifier = Modifier.weight(1f)
                ) {
                    // Left Column
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.cartItems, key = { it.product.id }) { item ->
                                BasketItemCard(
                                    cartItem = item,
                                    onQuantityChanged = { newQty ->
                                        onEvent(BasketEvents.OnQuantityChanged(item.product.id, newQty))
                                    },
                                    onRemoveItem = {
                                        onEvent(BasketEvents.OnRemoveItem(item.product.id))
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Clear Basket Button positioned IMMEDIATELY under items list
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { onEvent(BasketEvents.OnClearCart) }
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Clear",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clear basket", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF64748B))
                        }
                    }

                    Spacer(modifier = Modifier.width(32.dp))

                    // Right Column: Order Summary Card
                    Box(
                        modifier = Modifier.width(340.dp)
                    ) {
                        OrderSummaryPanel(
                            summary = state.summary,
                            onCheckoutClicked = { onEvent(BasketEvents.OnCheckoutClicked) }
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun BasketDesktopContentPreview() {
    val sampleItems = listOf(
        CartItem(Product("1", "Speckled Stoneware Mug", 129.00, 5.0, "", "Ceramics"), 1),
        CartItem(Product("2", "Linen Throw Blanket", 48.00, 4.0, "", "Home & living"), 2),
        CartItem(Product("3", "Riso Print — Coastal Fog", 89.00, 5.0, "", "Prints"), 1),
        CartItem(Product("4", "Brass Hoop Earrings", 24.00, 4.0, "", "Jewellery"), 1)
    )
    MaterialTheme {
        BasketDesktopContent(
            state = BasketState(
                cartItems = sampleItems,
                summary = CartSummary.calculate(sampleItems)
            ),
            onEvent = {}
        )
    }
}
