package qmul.marketplace.presentation.checkout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import qmul.marketplace.navigation.Destination

/**
 * Stateful bridge obtaining last order details and binding navigation to Destination.Orders or Destination.Catalog.
 */
@Composable
fun PaymentSuccessView(
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: CheckoutViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PaymentSuccessScreen(
        orderResult = uiState.lastOrderResult,
        onNavigateToOrders = { onNavigate(Destination.Orders) },
        onNavigateToCatalog = onBack,
        modifier = modifier
    )
}
