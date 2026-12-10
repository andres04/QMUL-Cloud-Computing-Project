package qmul.marketplace.presentation.basket

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
import qmul.marketplace.presentation.catalog.components.CatalogTopBar

/**
 * Mobile layout for the Basket screen featuring collapsible order summary anchored right above the bottom navigation bar.
 */
@Composable
fun BasketMobileContent(
    modifier: Modifier = Modifier,
    state: BasketState,
    onEvent: (BasketEvents) -> Unit,
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {},
    currentDestination: Destination = Destination.Basket
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // Mobile Top Bar
        CatalogTopBar(
            cartItemCount = state.summary.totalItems,
            isMobile = true,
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

        // Middle Scrollable List of Cart Items
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (state.cartItems.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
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
                }
            } else {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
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

                    // Clear Basket Button positioned IMMEDIATELY under items list
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { onEvent(BasketEvents.OnClearCart) }
                            .padding(vertical = 8.dp)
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
            }
        }

        // Collapsible Order Summary Section (Anchored above Bottom Nav Bar)
        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(1.dp, Color(0xFFE2E8F0))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Summary Expand/Collapse Header Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEvent(BasketEvents.OnToggleSummaryExpand) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Order summary",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF0F172A)
                )

                Spacer(modifier = Modifier.weight(1f))

                Icon(
                    imageVector = if (state.isSummaryExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                    contentDescription = "Toggle Summary",
                    tint = Color(0xFF0F172A),
                    modifier = Modifier.size(24.dp)
                )
            }

            // Expandable Summary Details
            AnimatedVisibility(
                visible = state.isSummaryExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("Subtotal (${state.summary.totalItems} items)", fontSize = 13.sp, color = Color(0xFF64748B))
                        Spacer(modifier = Modifier.weight(1f))
                        Text("£${state.summary.subtotal}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("Delivery", fontSize = 13.sp, color = Color(0xFF64748B))
                        Spacer(modifier = Modifier.weight(1f))
                        Text(if (state.summary.deliveryFee == 0.0) "Free" else "£${state.summary.deliveryFee}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("Estimated tax", fontSize = 13.sp, color = Color(0xFF64748B))
                        Spacer(modifier = Modifier.weight(1f))
                        Text("£${state.summary.estimatedTax}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 1.dp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Fixed Checkout Button
            Button(
                onClick = { onEvent(BasketEvents.OnCheckoutClicked) },
                enabled = state.cartItems.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "🔒 Checkout · £${state.summary.total}",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview
@Composable
private fun BasketMobileContentPreview() {
    val sampleItems = listOf(
        CartItem(Product("1", "Speckled Stoneware Mug", 129.00, 5.0, "", "Ceramics"), 1),
        CartItem(Product("2", "Linen Throw Blanket", 48.00, 4.0, "", "Home & living"), 2)
    )
    MaterialTheme {
        BasketMobileContent(
            state = BasketState(cartItems = sampleItems, summary = CartSummary.calculate(sampleItems)),
            onEvent = {}
        )
    }
}
