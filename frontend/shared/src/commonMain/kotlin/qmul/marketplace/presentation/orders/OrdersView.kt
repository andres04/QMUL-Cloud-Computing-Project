package qmul.marketplace.presentation.orders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import qmul.marketplace.domain.repository.AuthRepository
import qmul.marketplace.navigation.Destination

/**
 * Stateful bridge for Mis Compras obtaining OrdersViewModel via Koin and binding navigation callbacks.
 */
@Composable
fun OrdersView(
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: OrdersViewModel = koinInject(),
    authRepository: AuthRepository = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (!authRepository.isLoggedIn()) {
            authRepository.setReturnDestination(Destination.Orders)
            onNavigate(Destination.Login)
        } else {
            viewModel.syncSessionAndLoadOrders()
        }
    }

    OrdersScreen(
        state = uiState,
        onNavigateToCatalog = { onNavigate(Destination.Catalog) },
        onOrderClick = { orderId -> onNavigate(Destination.OrderDetail(orderId)) },
        onBack = onBack,
        onNavigate = onNavigate,
        onLogout = { viewModel.logout() },
        modifier = modifier
    )
}
