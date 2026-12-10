package qmul.marketplace.presentation.orders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import qmul.marketplace.navigation.Destination

/**
 * Stateful bridge obtaining OrderDetailViewModel via Koin and passing parameters/state to OrderDetailScreen.
 */
@Composable
fun OrderDetailView(
    orderId: String,
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: OrderDetailViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(orderId) {
        viewModel.onEvent(OrderDetailEvents.LoadOrder(orderId))
    }

    OrderDetailScreen(
        state = uiState,
        onBackClick = onBack,
        onNavigate = onNavigate,
        onLogout = { viewModel.logout() },
        modifier = modifier
    )
}
