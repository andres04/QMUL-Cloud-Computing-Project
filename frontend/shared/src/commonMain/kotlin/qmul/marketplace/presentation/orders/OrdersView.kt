package qmul.marketplace.presentation.orders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import qmul.marketplace.navigation.Destination

/**
 * Stateful bridge for Mis Compras obtaining OrdersViewModel via Koin and binding navigation callbacks.
 */
@Composable
fun OrdersView(
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: OrdersViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OrdersScreen(
        state = uiState,
        onNavigateToCatalog = { onNavigate(Destination.Catalog) },
        onOrderClick = { orderId -> onNavigate(Destination.OrderDetail(orderId)) },
        onBack = onBack,
        modifier = modifier
    )
}
