package qmul.marketplace.presentation.checkout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import qmul.marketplace.navigation.Destination

/**
 * Stateful bridge obtaining CheckoutViewModel via Koin and navigating to PaymentSuccess upon completed transaction.
 */
@Composable
fun CheckoutView(
    modifier: Modifier = Modifier,
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {},
    viewModel: CheckoutViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isPaymentSuccess) {
        if (uiState.isPaymentSuccess) {
            onNavigate(Destination.PaymentSuccess)
        }
    }

    CheckoutScreen(
        state = uiState,
        onEvent = viewModel::onEvent,
        onNavigate = onNavigate,
        onBack = onBack,
        modifier = modifier
    )
}
