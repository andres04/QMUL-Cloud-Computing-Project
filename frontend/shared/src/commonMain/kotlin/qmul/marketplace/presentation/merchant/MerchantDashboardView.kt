package qmul.marketplace.presentation.merchant

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import qmul.marketplace.domain.repository.AuthRepository
import qmul.marketplace.navigation.Destination

@Composable
fun MerchantDashboardView(
    modifier: Modifier = Modifier,
    onNavigate: (Destination) -> Unit = {},
    onBack: () -> Unit = {},
    viewModel: MerchantDashboardViewModel = koinInject(),
    authRepository: AuthRepository = koinInject()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (!authRepository.isLoggedIn()) {
            authRepository.setReturnDestination(Destination.MerchantDashboard)
            onNavigate(Destination.Login)
        } else {
            viewModel.syncSessionAndLoadProducts()
        }
    }

    LaunchedEffect(uiState.currentUser) {
        if (uiState.currentUser == null && authRepository.isLoggedIn()) {
            onNavigate(Destination.Catalog)
        }
    }

    MerchantDashboardScreen(
        state = uiState,
        onEvent = { event ->
            if (event is MerchantDashboardEvents.OnLogout) {
                viewModel.onEvent(event)
                onNavigate(Destination.Catalog)
            } else {
                viewModel.onEvent(event)
            }
        },
        onNavigate = onNavigate,
        onBack = onBack,
        modifier = modifier
    )
}
