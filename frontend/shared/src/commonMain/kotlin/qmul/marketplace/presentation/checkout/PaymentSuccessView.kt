package qmul.marketplace.presentation.checkout

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import qmul.marketplace.domain.model.OrderResult
import qmul.marketplace.navigation.Destination

/**
 * Stateful bridge obtaining last order details and binding navigation to Destination.Orders or Destination.Catalog.
 */
@Composable
fun PaymentSuccessView(
    orderId: String,
    totalAmount: Double,
    itemCount: Int,
    date: String,
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val orderResult = OrderResult(
        orderId = orderId,
        totalAmount = totalAmount,
        itemCount = itemCount,
        date = date
    )

    PaymentSuccessScreen(
        orderResult = orderResult,
        onNavigateToOrders = { onNavigate(Destination.Orders) },
        onNavigateToCatalog = onBack,
        modifier = modifier
    )
}
