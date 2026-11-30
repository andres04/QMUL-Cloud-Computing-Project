package qmul.marketplace.presentation.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import qmul.marketplace.domain.model.OrderDetail
import qmul.marketplace.domain.model.OrderItem
import qmul.marketplace.domain.model.ShippingAddress

import qmul.marketplace.presentation.catalog.components.CatalogTopBar

/**
 * Screen layout for "My Orders" displaying interactive order history cards.
 */
@Composable
fun OrdersScreen(
    state: OrdersState,
    onNavigateToCatalog: () -> Unit,
    modifier: Modifier = Modifier,
    onOrderClick: (String) -> Unit = {},
    onBack: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // Universal Top Navigation Bar
        CatalogTopBar(
            cartItemCount = 0,
            isMobile = false,
            showSearch = false,
            showBackArrow = true,
            onBackClick = onBack,
            onLoginClick = onNavigateToCatalog,
            onBasketClick = onNavigateToCatalog
        )

        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)

        val ordersList = if (state.orders.isNotEmpty()) state.orders else sampleOrders

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(
                text = "Recent Order History",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(14.dp))

            ordersList.forEach { order ->
                Card(
                    onClick = { onOrderClick(order.orderId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(10.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Completed",
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(18.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "Order #${order.orderId}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF0F172A)
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            Text(
                                text = order.status,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF16A34A)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        val summaryTitle = if (order.items.isNotEmpty()) {
                            val first = order.items.first().title
                            if (order.items.size > 1) "$first + ${order.items.size - 1} more item" else first
                        } else {
                            "Aria 2 Wireless Headphones + 1 more item"
                        }

                        Text(
                            text = summaryTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF334155)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Delivered to ${order.shippingAddress.city.ifBlank { "London" }}, UK",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "Total: £${order.total}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onNavigateToCatalog,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Browse More Products",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

private val sampleOrders = listOf(
    OrderDetail(
        orderId = "UK-849201",
        date = "Yesterday, 14:32 GMT",
        status = "Completed",
        items = listOf(
            OrderItem("1", "Aria 2 Wireless Headphones", 1, 249.00, ""),
            OrderItem("2", "Speckled Stoneware Mug", 1, 28.00, "")
        ),
        subtotal = 277.00,
        deliveryFee = 0.0,
        estimatedTax = 22.16,
        total = 84.24,
        shippingAddress = ShippingAddress("10 Downing Street", "", "London", "SW1A 2AA", "United Kingdom"),
        paymentMethod = "Credit Card (Visa ending in 1121)"
    )
)

@Preview
@Composable
private fun OrdersScreenPreview() {
    MaterialTheme {
        OrdersScreen(
            state = OrdersState(),
            onNavigateToCatalog = {}
        )
    }
}
